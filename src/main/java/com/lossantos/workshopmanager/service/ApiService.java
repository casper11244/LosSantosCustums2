package com.lossantos.workshopmanager.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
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
 * Expone metodos de lectura (GET de listas) y operaciones de escritura
 * genericas (POST, PATCH, PUT, DELETE) para TODAS las entidades de la API.
 *
 * IMPORTANTE sobre serializacion:
 *  - La API SantosCustoms usa nombres de campo en camelCase (apellidoP,
 *    idDireccion, etc.). Por eso NO se aplica SNAKE_CASE al ObjectMapper:
 *    los formularios construyen Map<String,Object> con las claves EXACTAS
 *    que pide el POSTMAN-JSON y se envian tal cual.
 *  - Para la LECTURA, los modelos usan @JsonAlias / @JsonProperty para
 *    aceptar tanto camelCase como snake_case (ver Models.java).
 *
 * Todas las operaciones devuelven un ApiResult con codigo HTTP y cuerpo,
 * para que la UI pueda mostrar mensajes de error utiles.
 */
public final class ApiService {

    private static final HttpClient CLIENT = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(6))
            .build();

    /** ObjectMapper publico para que los formularios puedan reusarlo. */
    public static final ObjectMapper MAPPER;

    static {
        MAPPER = new ObjectMapper()
                .registerModule(new JavaTimeModule())
                .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false)
                .configure(DeserializationFeature.ACCEPT_EMPTY_STRING_AS_NULL_OBJECT, true)
                .configure(DeserializationFeature.READ_UNKNOWN_ENUM_VALUES_USING_DEFAULT_VALUE, true)
                .configure(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS, false);

        // Deserializador personalizado para Vehiculo (campos variables del API)
        SimpleModule module = new SimpleModule();
        module.addDeserializer(Models.Vehiculo.class, new VehiculoDeserializer());
        module.addDeserializer(Models.CatalogoItem.class, new CatalogoItemDeserializer());
        MAPPER.registerModule(module);
    }

    private ApiService() { }

    // =====================================================================
    //  RESULTADO DE UNA OPERACION
    // =====================================================================

    /** Resultado de una llamada HTTP de escritura. */
    public static final class ApiResult {
        public final boolean ok;
        public final int status;
        public final String body;
        public final String error;

        private ApiResult(boolean ok, int status, String body, String error) {
            this.ok = ok;
            this.status = status;
            this.body = body;
            this.error = error;
        }

        static ApiResult success(int status, String body) {
            return new ApiResult(true, status, body, null);
        }

        static ApiResult failure(int status, String body, String error) {
            return new ApiResult(false, status, body, error);
        }

        /** Mensaje legible para mostrar al usuario. */
        public String message() {
            if (ok) {
                return "Operacion realizada correctamente.";
            }
            if (error != null && !error.isBlank()) {
                return error;
            }
            String detail = (body == null || body.isBlank()) ? "" : "\n" + body.trim();
            return "El servidor respondio con codigo HTTP " + status + "." + detail;
        }
    }

    // =====================================================================
    //  LECTURA GENERICA
    // =====================================================================

    private static <T> List<T> fetchList(ApiResource resource, TypeReference<List<T>> typeRef) {
        return fetchListFrom(resource.getKey(), typeRef);
    }

    private static <T> List<T> fetchListFrom(String resourceKey, TypeReference<List<T>> typeRef) {
        String url = ApiConfig.getInstance().resolveEndpoint(resourceKey);
        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .timeout(Duration.ofSeconds(10))
                .header("Accept", "application/json")
                .header("Authorization", ApiConfig.getInstance().getBasicAuthHeader())
                .GET()
                .build();
        try {
            HttpResponse<String> resp = CLIENT.send(req, HttpResponse.BodyHandlers.ofString());
            if (resp.statusCode() >= 200 && resp.statusCode() < 300) {
                String body = resp.body();
                if (body == null || body.isBlank()) {
                    return Collections.emptyList();
                }
                return MAPPER.readValue(body, typeRef);
            } else {
                System.err.println("ApiService GET " + url + " -> HTTP " + resp.statusCode());
            }
        } catch (IOException | InterruptedException ex) {
            System.err.println("ApiService GET " + url + " fallo -> " + ex.getMessage());
            Thread.currentThread().interrupt();
        } catch (Exception ex) {
            System.err.println("ApiService GET error inesperado -> " + ex.getMessage());
        }
        return Collections.emptyList();
    }

    // ---- Metodos de lista por entidad (los usa la UI) ----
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
        // La API expone el detalle completo en /facturacion/detalle
        return fetchListFrom("facturacion/detalle", new TypeReference<>() {});
    }

    public static List<Models.Empleado> empleados() {
        return fetchList(ApiResource.EMPLEADO, new TypeReference<>() {});
    }

    /**
     * Empleado del jefe de taller para la tarjeta de usuario y la vista de perfil.
     * Usa {@link com.lossantos.workshopmanager.config.ApiConfig#getEmpleadoId()} si
     * esta configurado; si no, busca por rol/puesto en la lista de empleados.
     */
    public static Models.Empleado jefeDeTaller() {
        var sesion = com.lossantos.workshopmanager.session.UserSession.empleado();
        if (sesion.isPresent()) {
            return sesion.get();
        }
        int configuredId = ApiConfig.getInstance().getEmpleadoId();
        List<Models.Empleado> lista = empleados();
        if (lista.isEmpty()) {
            return null;
        }
        if (configuredId >= 1) {
            for (Models.Empleado e : lista) {
                if (e.idEmpleado() == configuredId) {
                    return e;
                }
            }
        }
        for (Models.Empleado e : lista) {
            if (esJefeDeTaller(e)) {
                return e;
            }
        }
        return lista.get(0);
    }

    /** Correo de acceso ligado al empleado (GET /api/autenticacion). */
    public static String correoDeEmpleado(Models.Empleado empleado) {
        if (empleado == null || empleado.idAutenticacion() == null) {
            return null;
        }
        int idAuth = empleado.idAutenticacion();
        List<Models.Autenticacion> cuentas =
                fetchList(ApiResource.AUTENTICACION, new TypeReference<>() {});
        for (Models.Autenticacion cuenta : cuentas) {
            if (cuenta.idAutenticacion() == idAuth) {
                return cuenta.email();
            }
        }
        return null;
    }

    /** Nombre del taller asignado al empleado. */
    public static String nombreTallerDeEmpleado(Models.Empleado empleado) {
        if (empleado == null || empleado.idTaller() == null) {
            return null;
        }
        int idTaller = empleado.idTaller();
        for (Models.Taller taller : talleres()) {
            if (taller.idTaller() == idTaller) {
                return taller.nombre();
            }
        }
        return "Taller #" + idTaller;
    }

    private static boolean esJefeDeTaller(Models.Empleado e) {
        String rol = e.rol() == null ? "" : e.rol().toLowerCase().trim();
        String puesto = e.puesto() == null ? "" : e.puesto().toLowerCase().trim();
        return rol.contains("jefe") || rol.contains("gerente")
                || rol.equals("admin") || rol.equals("administrador")
                || puesto.contains("jefe");
    }

    public static List<Models.Mecanico> mecanicos() {
        return fetchList(ApiResource.MECANICO, new TypeReference<>() {});
    }

    public static List<Models.Taller> talleres() {
        return fetchList(ApiResource.TALLER, new TypeReference<>() {});
    }

    public static List<Models.Direccion> direcciones() {
        return fetchList(ApiResource.DIRECCION, new TypeReference<>() {});
    }

    public static List<Models.Autenticacion> autenticaciones() {
        return fetchList(ApiResource.AUTENTICACION, new TypeReference<>() {});
    }

    // ---- Catalogos ----
    public static List<Models.CatalogoItem> catalogo(ApiResource resource) {
        return fetchList(resource, new TypeReference<>() {});
    }

    public static List<Models.CatalogoItem> tipoServicio() {
        return catalogo(ApiResource.TIPO_SERVICIO);
    }

    public static List<Models.CatalogoItem> marcas() {
        return catalogo(ApiResource.MARCA);
    }

    public static List<Models.CatalogoItem> roles() {
        return catalogo(ApiResource.ROL);
    }

    public static List<Models.CatalogoItem> puestos() {
        return catalogo(ApiResource.PUESTO);
    }

    // =====================================================================
    //  ESCRITURA GENERICA
    // =====================================================================

    /** POST: crea un registro nuevo. */
    public static ApiResult create(ApiResource resource, Object body) {
        String url = ApiConfig.getInstance().resolveEndpoint(resource.getKey());
        return send("POST", url, body);
    }

    /**
     * POST a una sub-ruta del recurso (ej. "clientes/registro-completo").
     * Usa el recurso base para resolver el host y le anade el sufijo.
     */
    public static ApiResult createAt(ApiResource resource, String subPath, Object body) {
        String base = ApiConfig.getInstance().resolveEndpoint(resource.getKey());
        String url = base + "/" + subPath;
        return send("POST", url, body);
    }

    /** PATCH: actualiza parcialmente un registro. id numerico. */
    public static ApiResult update(ApiResource resource, int id, Object body) {
        return update(resource, String.valueOf(id), body);
    }

    /** PATCH: actualiza parcialmente un registro. id como texto (ej. Rol). */
    public static ApiResult update(ApiResource resource, String id, Object body) {
        String url = ApiConfig.getInstance().resolveEndpoint(resource.getKey()) + "/" + id;
        return send("PATCH", url, body);
    }

    /** PUT: reemplaza completamente un registro (Puesto, EstadoCita, etc.). */
    public static ApiResult replace(ApiResource resource, int id, Object body) {
        return replace(resource, String.valueOf(id), body);
    }

    /** PUT: reemplaza completamente un registro. id como texto. */
    public static ApiResult replace(ApiResource resource, String id, Object body) {
        String url = ApiConfig.getInstance().resolveEndpoint(resource.getKey()) + "/" + id;
        return send("PUT", url, body);
    }

    /** DELETE: elimina un registro. id numerico. */
    public static ApiResult delete(ApiResource resource, int id) {
        return delete(resource, String.valueOf(id));
    }

    /** DELETE: elimina un registro. id como texto (ej. Rol). */
    public static ApiResult delete(ApiResource resource, String id) {
        String url = ApiConfig.getInstance().resolveEndpoint(resource.getKey()) + "/" + id;
        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .timeout(Duration.ofSeconds(10))
                .header("Accept", "application/json")
                .header("Authorization", ApiConfig.getInstance().getBasicAuthHeader())
                .DELETE()
                .build();
        try {
            HttpResponse<String> resp = CLIENT.send(req, HttpResponse.BodyHandlers.ofString());
            if (resp.statusCode() >= 200 && resp.statusCode() < 300) {
                return ApiResult.success(resp.statusCode(), resp.body());
            }
            return ApiResult.failure(resp.statusCode(), resp.body(),
                    "No se pudo eliminar el registro (HTTP " + resp.statusCode()
                    + "). Puede que tenga datos relacionados.");
        } catch (IOException | InterruptedException ex) {
            Thread.currentThread().interrupt();
            return ApiResult.failure(0, null,
                    "No hay conexion con el servidor. Revisa la IP en Ajustes.\n" + ex.getMessage());
        } catch (Exception ex) {
            return ApiResult.failure(0, null, "Error inesperado: " + ex.getMessage());
        }
    }

    /**
     * Extrae un entero del cuerpo JSON de una respuesta POST (ej. idAutenticacion).
     * Prueba el nombre indicado y variantes snake_case.
     */
    public static Integer parseIntField(String jsonBody, String fieldName) {
        if (jsonBody == null || jsonBody.isBlank() || fieldName == null || fieldName.isBlank()) {
            return null;
        }
        try {
            JsonNode node = MAPPER.readTree(jsonBody);
            if (node.has(fieldName)) {
                return node.get(fieldName).asInt();
            }
            String snake = fieldName.replaceAll("([a-z])([A-Z])", "$1_$2").toLowerCase();
            if (!snake.equals(fieldName) && node.has(snake)) {
                return node.get(snake).asInt();
            }
        } catch (Exception ex) {
            System.err.println("ApiService: no se pudo leer " + fieldName + " -> " + ex.getMessage());
        }
        return null;
    }

    /**
     * Obtiene idAutenticacion tras POST /api/autenticacion: primero del cuerpo de
     * la respuesta; si no viene el id, busca en GET /api/autenticacion por email.
     */
    public static Integer resolveIdAutenticacion(ApiResult createResult, String email) {
        if (createResult != null && createResult.ok && createResult.body != null) {
            Integer id = parseIntField(createResult.body, "idAutenticacion");
            if (id != null && id >= 1) {
                return id;
            }
            id = parseIntField(createResult.body, "id");
            if (id != null && id >= 1) {
                return id;
            }
        }
        if (email == null || email.isBlank()) {
            return null;
        }
        String normalized = email.trim().toLowerCase();
        List<Models.Autenticacion> cuentas =
                fetchList(ApiResource.AUTENTICACION, new TypeReference<>() {});
        for (Models.Autenticacion cuenta : cuentas) {
            if (cuenta.email() != null
                    && cuenta.email().trim().toLowerCase().equals(normalized)) {
                return cuenta.idAutenticacion();
            }
        }
        return null;
    }

    /** Envia una peticion con cuerpo JSON usando el metodo indicado. */
    private static ApiResult send(String method, String url, Object body) {
        String jsonBody;
        try {
            jsonBody = MAPPER.writeValueAsString(body);
        } catch (Exception ex) {
            return ApiResult.failure(0, null, "Error al preparar los datos: " + ex.getMessage());
        }

        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .timeout(Duration.ofSeconds(10))
                .header("Accept", "application/json")
                .header("Content-Type", "application/json")
                .header("Authorization", ApiConfig.getInstance().getBasicAuthHeader())
                .method(method, HttpRequest.BodyPublishers.ofString(jsonBody))
                .build();
        try {
            HttpResponse<String> resp = CLIENT.send(req, HttpResponse.BodyHandlers.ofString());
            if (resp.statusCode() >= 200 && resp.statusCode() < 300) {
                return ApiResult.success(resp.statusCode(), resp.body());
            }
            return ApiResult.failure(resp.statusCode(), resp.body(),
                    "El servidor rechazo la operacion (HTTP " + resp.statusCode() + ").");
        } catch (IOException | InterruptedException ex) {
            Thread.currentThread().interrupt();
            return ApiResult.failure(0, null,
                    "No hay conexion con el servidor. Revisa la IP en Ajustes.\n" + ex.getMessage());
        } catch (Exception ex) {
            return ApiResult.failure(0, null, "Error inesperado: " + ex.getMessage());
        }
    }
}
