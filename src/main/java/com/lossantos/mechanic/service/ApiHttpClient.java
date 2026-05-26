package com.lossantos.mechanic.service;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.lossantos.mechanic.config.ApiConfig;
import com.lossantos.mechanic.config.ApiResource;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Map;

/**
 * Cliente HTTP de bajo nivel para la API REST de Santos Customs.
 *
 * <p>Encapsula toda la comunicacion con el servidor: construye las peticiones
 * {@code GET}, {@code POST}, {@code PATCH} y {@code DELETE}, agrega la
 * cabecera de autenticacion {@code Basic Auth}, serializa y deserializa el
 * JSON con Jackson y traduce los errores en {@link ApiException}.</p>
 *
 * <p>La URL de cada recurso se resuelve dinamicamente con {@link ApiConfig},
 * de modo que el host (IP:PUERTO), el esquema y el prefijo se pueden cambiar
 * en caliente desde la pantalla de Ajustes.</p>
 *
 * @author Los Santos Customs - Equipo de Desarrollo
 * @version 1.0.0
 */
public final class ApiHttpClient {

    /** Mapper Jackson reutilizable, configurado para JSON tolerante. */
    private static final ObjectMapper MAPPER = buildMapper();

    /** Cliente HTTP unico de la JVM (reutiliza conexiones). */
    private static final HttpClient HTTP = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(ApiConfig.TIMEOUT_SECONDS))
            .followRedirects(HttpClient.Redirect.NORMAL)
            .build();

    private ApiHttpClient() {
        // Clase de utilidad, no instanciable
    }

    /**
     * Excepcion lanzada cuando una operacion contra la API falla.
     */
    public static final class ApiException extends RuntimeException {
        /**
         * @param message descripcion del error
         */
        public ApiException(String message) {
            super(message);
        }

        /**
         * @param message descripcion del error
         * @param cause   causa original
         */
        public ApiException(String message, Throwable cause) {
            super(message, cause);
        }
    }

    // ════════════════════════════════════════════════════════════════
    // CONFIGURACION DE JACKSON
    // ════════════════════════════════════════════════════════════════

    /**
     * Construye el {@link ObjectMapper} usado en toda la app.
     *
     * @return mapper configurado para ignorar campos desconocidos
     */
    private static ObjectMapper buildMapper() {
        ObjectMapper mapper = new ObjectMapper();
        mapper.registerModule(new JavaTimeModule());
        mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        mapper.disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES);
        return mapper;
    }

    /** @return el mapper Jackson compartido */
    public static ObjectMapper mapper() {
        return MAPPER;
    }

    // ════════════════════════════════════════════════════════════════
    // OPERACIONES HTTP POR ApiResource
    // ════════════════════════════════════════════════════════════════

    /**
     * Ejecuta un {@code GET} sobre un recurso y devuelve la respuesta JSON
     * como arbol {@link JsonNode}.
     *
     * @param resource recurso REST a consultar
     * @return arbol JSON con la respuesta del servidor
     * @throws ApiException si la peticion falla
     */
    public static JsonNode getTree(ApiResource resource) {
        return getTree(resource.fullUrl());
    }

    /**
     * Ejecuta un {@code POST} para crear un registro.
     *
     * @param resource recurso REST destino
     * @param body     mapa de campos a enviar como JSON
     * @return arbol JSON con el registro creado por el servidor
     * @throws ApiException si la peticion falla
     */
    public static JsonNode post(ApiResource resource,
                                Map<String, Object> body) {
        String url = resource.fullUrl();
        HttpResponse<String> response = send(
                baseRequest(url).POST(jsonBody(body)).build(), url);
        return parseOrNull(response.body());
    }

    /**
     * Ejecuta un {@code PATCH} para actualizar parcialmente un registro.
     *
     * @param resource recurso REST destino
     * @param id       identificador del registro a actualizar
     * @param body     mapa de campos a modificar
     * @return arbol JSON con el registro actualizado, o {@code null}
     * @throws ApiException si la peticion falla
     */
    public static JsonNode patch(ApiResource resource, Object id,
                                 Map<String, Object> body) {
        String url = resource.fullUrl() + "/" + id;
        HttpResponse<String> response = send(
                baseRequest(url)
                        .method("PATCH", jsonBody(body))
                        .build(), url);
        return parseOrNull(response.body());
    }

    /**
     * Ejecuta un {@code DELETE} para eliminar un registro.
     *
     * @param resource recurso REST destino
     * @param id       identificador del registro a eliminar
     * @throws ApiException si la peticion falla
     */
    public static void delete(ApiResource resource, Object id) {
        String url = resource.fullUrl() + "/" + id;
        send(baseRequest(url).DELETE().build(), url);
    }

    // ════════════════════════════════════════════════════════════════
    // OPERACIONES HTTP POR URL ARBITRARIA
    // ════════════════════════════════════════════════════════════════

    /**
     * Ejecuta un {@code GET} sobre una URL absoluta.
     *
     * <p>Util para recursos auxiliares que el mecanico solo consulta y que
     * no estan en {@link ApiResource}, como el catalogo de estados de
     * servicio.</p>
     *
     * @param url URL absoluta a consultar
     * @return arbol JSON con la respuesta
     * @throws ApiException si la peticion falla
     */
    public static JsonNode getTree(String url) {
        HttpResponse<String> response = send(
                baseRequest(url).GET().build(), url);
        return parse(response.body(), url);
    }

    // ════════════════════════════════════════════════════════════════
    // CONSTRUCCION DE PETICIONES
    // ════════════════════════════════════════════════════════════════

    /**
     * Crea un constructor de peticion con cabeceras comunes.
     *
     * @param url URL absoluta de la peticion
     * @return constructor de {@link HttpRequest}
     * @throws ApiException si la URL no es valida
     */
    private static HttpRequest.Builder baseRequest(String url) {
        try {
            return HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .timeout(Duration.ofSeconds(ApiConfig.TIMEOUT_SECONDS))
                    .header("Content-Type", "application/json")
                    .header("Accept", "application/json")
                    .header("Authorization",
                            ApiConfig.getInstance().getBasicAuthHeader());
        } catch (IllegalArgumentException ex) {
            throw new ApiException("URL invalida: " + url, ex);
        }
    }

    /**
     * Serializa un mapa de datos a un cuerpo JSON para la peticion.
     *
     * @param body mapa de campos
     * @return publicador del cuerpo JSON
     * @throws ApiException si la serializacion falla
     */
    private static HttpRequest.BodyPublisher jsonBody(
            Map<String, Object> body) {
        try {
            String json = MAPPER.writeValueAsString(body);
            return HttpRequest.BodyPublishers.ofString(json);
        } catch (Exception ex) {
            throw new ApiException("No se pudo serializar el cuerpo JSON",
                    ex);
        }
    }

    /**
     * Envia una peticion y valida que el codigo de estado sea 2xx.
     *
     * @param request peticion ya construida
     * @param url     URL para los mensajes de error
     * @return respuesta del servidor
     * @throws ApiException si hay un fallo de red o un codigo de error
     */
    private static HttpResponse<String> send(HttpRequest request,
                                             String url) {
        try {
            HttpResponse<String> response = HTTP.send(
                    request, HttpResponse.BodyHandlers.ofString());
            int code = response.statusCode();
            if (code < 200 || code >= 300) {
                throw new ApiException(
                        "El servidor respondio " + code + " en " + url
                        + (response.body() == null
                                || response.body().isBlank()
                                ? ""
                                : " -> " + recortar(response.body())));
            }
            return response;
        } catch (IOException ex) {
            throw new ApiException(
                    "No se pudo conectar con el servidor (" + url
                    + "). Verifica la IP:PUERTO en Ajustes.", ex);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new ApiException("La peticion fue interrumpida.", ex);
        }
    }

    /**
     * Convierte texto JSON en un arbol {@link JsonNode}.
     *
     * @param text texto JSON
     * @param url  URL de origen, para los mensajes de error
     * @return arbol JSON
     * @throws ApiException si el texto no es JSON valido
     */
    private static JsonNode parse(String text, String url) {
        if (text == null || text.isBlank()) {
            throw new ApiException(
                    "El servidor no devolvio datos desde " + url);
        }
        try {
            return MAPPER.readTree(text);
        } catch (Exception ex) {
            throw new ApiException(
                    "La respuesta de " + url + " no es JSON valido.", ex);
        }
    }

    /**
     * Convierte texto JSON en un arbol, o devuelve {@code null} si el texto
     * esta vacio (respuestas {@code 204 No Content}).
     *
     * @param text texto JSON, posiblemente vacio
     * @return arbol JSON, o {@code null}
     */
    private static JsonNode parseOrNull(String text) {
        if (text == null || text.isBlank()) {
            return null;
        }
        try {
            return MAPPER.readTree(text);
        } catch (Exception ex) {
            return null;
        }
    }

    /**
     * Recorta un texto largo para no saturar los mensajes de error.
     *
     * @param text texto a recortar
     * @return texto recortado a 200 caracteres como maximo
     */
    private static String recortar(String text) {
        return text.length() > 200 ? text.substring(0, 200) + "..." : text;
    }
}
