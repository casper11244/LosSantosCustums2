package com.lossantos.login.service;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.lossantos.login.config.LoginConfig;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

/**
 * Servicio de autenticacion del personal de Los Santos Customs.
 *
 * Realiza el POST a /api/autenticacion/login descrito en el POSTMAN_COLLECTION
 * y traduce la respuesta a un objeto {@link Resultado} facil de consumir por
 * la interfaz.
 *
 * Pensado para usuarios del PERSONAL del taller: recepcionista, jefe de
 * taller, almacen y mecanicos. El rol que devuelve la API determina que
 * interfaz deberia abrirse despues (eso lo implementa el desarrollador
 * aparte; esta entrega es solo el login).
 *
 * La IP del servidor NO es fija: se lee de LoginConfig, que el usuario edita
 * desde el panel de Ajustes. Por eso este servicio nunca asume "localhost".
 */
public final class AuthService {

    private static final HttpClient CLIENT = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(6))
            .build();

    private static final ObjectMapper MAPPER = new ObjectMapper()
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

    private AuthService() { }

    /**
     * Sesion de un usuario autenticado del personal.
     *
     * @param idAutenticacion id de la cuenta
     * @param email           correo con el que inicio sesion
     * @param idRol           rol crudo devuelto por la API
     */
    public record Sesion(int idAutenticacion, String email, String idRol) {

        /** Nombre legible del rol para mostrarlo en la interfaz. */
        public String rolLegible() {
            if (idRol == null) {
                return "Personal";
            }
            return switch (idRol.toLowerCase().trim()) {
                case "admin", "administrador"      -> "Administrador";
                case "gerente", "jefe"             -> "Jefe de Taller";
                case "empleado", "recepcionista"   -> "Recepcionista";
                case "almacen", "almacenista"      -> "Almacen";
                case "mecanico"                    -> "Mecanico";
                case "cliente"                     -> "Cliente";
                default -> idRol.isBlank() ? "Personal"
                        : idRol.substring(0, 1).toUpperCase() + idRol.substring(1);
            };
        }
    }

    /**
     * Resultado de un intento de login.
     * Si {@code ok} es true, {@code sesion} contiene los datos del usuario.
     * Si es false, {@code mensaje} explica el motivo del fallo.
     */
    public record Resultado(boolean ok, Sesion sesion, String mensaje) {

        public static Resultado exito(Sesion s) {
            return new Resultado(true, s, "Acceso concedido");
        }

        public static Resultado fallo(String mensaje) {
            return new Resultado(false, null, mensaje);
        }
    }

    /**
     * Intenta autenticar a un usuario contra la API.
     *
     * IMPORTANTE: hace una llamada de red BLOQUEANTE. La interfaz debe
     * invocarlo dentro de un javafx.concurrent.Task para no congelar el
     * hilo de JavaFX (la LoginView ya lo hace asi).
     *
     * @param email      correo del usuario
     * @param contrasena contrasena en claro
     * @return resultado del intento
     */
    public static Resultado login(String email, String contrasena) {
        LoginConfig cfg = LoginConfig.getInstance();
        String url = cfg.getLoginEndpoint();

        // Cuerpo JSON tal como lo espera el endpoint 1.5 del POSTMAN_COLLECTION
        String body = "{"
                + "\"email\":" + jsonString(email) + ","
                + "\"contrasena\":" + jsonString(contrasena)
                + "}";

        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .timeout(Duration.ofSeconds(10))
                .header("Content-Type", "application/json")
                .header("Accept", "application/json")
                .header("Authorization", cfg.getBasicAuthHeader())
                .POST(HttpRequest.BodyPublishers.ofString(body))
                .build();

        try {
            HttpResponse<String> resp =
                    CLIENT.send(req, HttpResponse.BodyHandlers.ofString());

            int code = resp.statusCode();
            if (code >= 200 && code < 300) {
                JsonNode node = MAPPER.readTree(resp.body());
                int id = node.path("idAutenticacion").asInt(-1);
                String mail = node.path("email").asText(email);
                String rol = node.path("idRol").asText("");
                if (id < 0 && rol.isBlank()) {
                    return Resultado.fallo("Respuesta inesperada del servidor.");
                }
                return Resultado.exito(new Sesion(id, mail, rol));
            }

            String detalle = extraerError(resp.body());
            if (code == 401 || code == 403) {
                return Resultado.fallo(detalle != null ? detalle
                        : "Correo o contrasena incorrectos.");
            }
            if (code == 404) {
                return Resultado.fallo("Endpoint no encontrado. Revisa la IP en Ajustes.");
            }
            return Resultado.fallo(detalle != null ? detalle
                    : "Error del servidor (HTTP " + code + ").");

        } catch (java.net.ConnectException ex) {
            return Resultado.fallo("No se pudo conectar con " + cfg.getHost()
                    + ". Verifica la IP en Ajustes.");
        } catch (java.net.http.HttpConnectTimeoutException ex) {
            return Resultado.fallo("Tiempo de espera agotado. El servidor no responde.");
        } catch (Exception ex) {
            return Resultado.fallo("Fallo de conexion: " + ex.getMessage());
        }
    }

    // =====================================================================
    //  HELPERS
    // =====================================================================
    private static String extraerError(String body) {
        if (body == null || body.isBlank()) {
            return null;
        }
        try {
            JsonNode node = MAPPER.readTree(body);
            if (node.has("error")) {
                return node.get("error").asText();
            }
            if (node.has("message")) {
                return node.get("message").asText();
            }
        } catch (Exception ignored) {
            // cuerpo no era JSON
        }
        return null;
    }

    /** Escapa una cadena para insertarla con seguridad en un JSON. */
    private static String jsonString(String s) {
        if (s == null) {
            return "\"\"";
        }
        StringBuilder sb = new StringBuilder("\"");
        for (char c : s.toCharArray()) {
            switch (c) {
                case '"'  -> sb.append("\\\"");
                case '\\' -> sb.append("\\\\");
                case '\n' -> sb.append("\\n");
                case '\r' -> sb.append("\\r");
                case '\t' -> sb.append("\\t");
                default   -> sb.append(c);
            }
        }
        return sb.append('"').toString();
    }
}
