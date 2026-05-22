package com.lossantos.workshopmanager.service;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.module.SimpleModule;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.lossantos.workshopmanager.config.ApiConfig;
import com.lossantos.workshopmanager.config.ApiResource;
import com.lossantos.workshopmanager.model.Models;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Collections;
import java.util.List;

/**
 * Servicio HTTP para consumir la API SantosCustoms.
 *
 * Esta clase expone los mismos métodos de lectura que el antiguo
 * MockDataProvider pero realiza peticiones HTTP GET a los endpoints
 * configurados en ApiConfig. En caso de error devuelve listas vacías
 * para evitar que la interfaz explote. Las llamadas son síncronas —
 * la UI puede bloquearse si la red es lenta; en una siguiente iteración
 * conviene llamar estos métodos desde un task/Thread y mostrar un
 * indicador de carga.
 */
public final class ApiService {

    private static final HttpClient CLIENT = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(5))
            .build();

    private static final ObjectMapper MAPPER;

    static {
        MAPPER = new ObjectMapper()
                .registerModule(new JavaTimeModule())
                .setPropertyNamingStrategy(PropertyNamingStrategies.SNAKE_CASE)
                .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false)
                .configure(DeserializationFeature.ACCEPT_EMPTY_STRING_AS_NULL_OBJECT, true)
                .configure(DeserializationFeature.READ_UNKNOWN_ENUM_VALUES_USING_DEFAULT_VALUE, true);

        // Registrar deserializador personalizado para Vehiculo
        SimpleModule module = new SimpleModule();
        module.addDeserializer(Models.Vehiculo.class, new VehiculoDeserializer());
        MAPPER.registerModule(module);
    }

    private ApiService() { }

    // ---- Util genérica ----
    private static <T> List<T> fetchList(ApiResource resource, TypeReference<List<T>> typeRef) {
        String url = ApiConfig.getInstance().resolveEndpoint(resource.getKey());
        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .timeout(Duration.ofSeconds(8))
                .header("Accept", "application/json")
                .header("Authorization", ApiConfig.getInstance().getBasicAuthHeader())
                .GET()
                .build();

        try {
            HttpResponse<String> resp = CLIENT.send(req, HttpResponse.BodyHandlers.ofString());
            if (resp.statusCode() >= 200 && resp.statusCode() < 300) {
                return MAPPER.readValue(resp.body(), typeRef);
            } else {
                System.err.println("ApiService: error http " + resp.statusCode() + " for " + url);
            }
        } catch (IOException | InterruptedException ex) {
            System.err.println("ApiService: request failed for " + url + " -> " + ex.getMessage());
            Thread.currentThread().interrupt();
        } catch (Exception ex) {
            System.err.println("ApiService: unexpected error -> " + ex.getMessage());
        }
        return Collections.emptyList();
    }

    // ---- Métodos públicos que usa la UI (nombres compatibles con MockDataProvider) ----
    public static List<Models.Cliente> clientes() {
        return fetchList(ApiResource.CLIENTES, new TypeReference<>() {});
    }

    public static List<Models.Vehiculo> vehiculos() {
        return fetchList(ApiResource.VEHICULOS, new TypeReference<>() {});
    }

    public static List<Models.Cita> citas() {
        return fetchList(ApiResource.CITA, new TypeReference<>() {});
    }

    public static List<Models.Servicio> servicios() {
        return fetchList(ApiResource.SERVICIO, new TypeReference<>() {});
    }

    public static List<Models.Repuesto> repuestos() {
        return fetchList(ApiResource.REPUESTO, new TypeReference<>() {});
    }

    public static List<Models.Proveedor> proveedores() {
        return fetchList(ApiResource.PROVEEDOR, new TypeReference<>() {});
    }

    public static List<Models.Pago> pagos() {
        return fetchList(ApiResource.PAGO, new TypeReference<>() {});
    }

    public static List<Models.Facturacion> facturaciones() {
        return fetchList(ApiResource.FACTURACION, new TypeReference<>() {});
    }

    public static List<Models.Empleado> empleados() {
        return fetchList(ApiResource.EMPLEADO, new TypeReference<>() {});
    }

    public static List<Models.Mecanico> mecanicos() {
        return fetchList(ApiResource.MECANICO, new TypeReference<>() {});
    }

    public static List<Models.Taller> talleres() {
        return fetchList(ApiResource.TALLER, new TypeReference<>() {});
    }

    // catalogos
    public static List<Models.CatalogoItem> tipoServicio() {
        return fetchList(ApiResource.TIPO_SERVICIO, new TypeReference<>() {});
    }

    public static List<Models.CatalogoItem> marcas() {
        return fetchList(ApiResource.MARCA, new TypeReference<>() {});
    }

    // ---- Métodos genéricos para POST, PATCH, DELETE ----

    /**
     * POST: Crea un nuevo registro
     */
    public static <T> T create(ApiResource resource, Object body, Class<T> responseType) {
        String url = ApiConfig.getInstance().resolveEndpoint(resource.getKey());
        String jsonBody;
        try {
            jsonBody = MAPPER.writeValueAsString(body);
        } catch (Exception ex) {
            System.err.println("ApiService: serialization error -> " + ex.getMessage());
            return null;
        }

        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .timeout(Duration.ofSeconds(8))
                .header("Accept", "application/json")
                .header("Content-Type", "application/json")
                .header("Authorization", ApiConfig.getInstance().getBasicAuthHeader())
                .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                .build();

        try {
            HttpResponse<String> resp = CLIENT.send(req, HttpResponse.BodyHandlers.ofString());
            if (resp.statusCode() >= 200 && resp.statusCode() < 300) {
                return MAPPER.readValue(resp.body(), responseType);
            } else {
                System.err.println("ApiService: POST error " + resp.statusCode() + " for " + url);
            }
        } catch (IOException | InterruptedException ex) {
            System.err.println("ApiService: POST request failed for " + url + " -> " + ex.getMessage());
            Thread.currentThread().interrupt();
        } catch (Exception ex) {
            System.err.println("ApiService: POST unexpected error -> " + ex.getMessage());
        }
        return null;
    }

    /**
     * PATCH: Actualiza un registro existente
     */
    public static <T> T update(ApiResource resource, int id, Object body, Class<T> responseType) {
        String url = ApiConfig.getInstance().resolveEndpoint(resource.getKey()) + "/" + id;
        String jsonBody;
        try {
            jsonBody = MAPPER.writeValueAsString(body);
        } catch (Exception ex) {
            System.err.println("ApiService: serialization error -> " + ex.getMessage());
            return null;
        }

        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .timeout(Duration.ofSeconds(8))
                .header("Accept", "application/json")
                .header("Content-Type", "application/json")
                .header("Authorization", ApiConfig.getInstance().getBasicAuthHeader())
                .method("PATCH", HttpRequest.BodyPublishers.ofString(jsonBody))
                .build();

        try {
            HttpResponse<String> resp = CLIENT.send(req, HttpResponse.BodyHandlers.ofString());
            if (resp.statusCode() >= 200 && resp.statusCode() < 300) {
                return MAPPER.readValue(resp.body(), responseType);
            } else {
                System.err.println("ApiService: PATCH error " + resp.statusCode() + " for " + url);
            }
        } catch (IOException | InterruptedException ex) {
            System.err.println("ApiService: PATCH request failed for " + url + " -> " + ex.getMessage());
            Thread.currentThread().interrupt();
        } catch (Exception ex) {
            System.err.println("ApiService: PATCH unexpected error -> " + ex.getMessage());
        }
        return null;
    }

    /**
     * DELETE: Elimina un registro
     */
    public static boolean delete(ApiResource resource, int id) {
        String url = ApiConfig.getInstance().resolveEndpoint(resource.getKey()) + "/" + id;
        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .timeout(Duration.ofSeconds(8))
                .header("Authorization", ApiConfig.getInstance().getBasicAuthHeader())
                .DELETE()
                .build();

        try {
            HttpResponse<String> resp = CLIENT.send(req, HttpResponse.BodyHandlers.ofString());
            if (resp.statusCode() >= 200 && resp.statusCode() < 300) {
                return true;
            } else {
                System.err.println("ApiService: DELETE error " + resp.statusCode() + " for " + url);
                return false;
            }
        } catch (IOException | InterruptedException ex) {
            System.err.println("ApiService: DELETE request failed for " + url + " -> " + ex.getMessage());
            Thread.currentThread().interrupt();
            return false;
        } catch (Exception ex) {
            System.err.println("ApiService: DELETE unexpected error -> " + ex.getMessage());
            return false;
        }
    }
}

