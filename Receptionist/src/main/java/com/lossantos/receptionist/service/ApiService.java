package com.lossantos.receptionist.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.lossantos.receptionist.config.ApiConfig;
import com.lossantos.receptionist.config.ApiResource;
import com.lossantos.receptionist.model.Models;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Capa de servicio del Recepcionista: fachada unica de acceso a datos.
 */
public final class ApiService {

    private static final ObjectMapper MAPPER = new ObjectMapper()
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
    private static final HttpClient CLIENT = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(ApiConfig.TIMEOUT_SECONDS))
            .build();

    private ApiService() { }

    // ════════════════════════════════════════════════════════════════
    // CONSULTAS (lectura)
    // ════════════════════════════════════════════════════════════════

    public static List<Models.Cliente> clientes() {
        if (ApiConfig.USE_MOCK_DATA) return MockDataProvider.clientes();
        try {
            CatalogResolver ctx = CatalogCache.get();
            return fetchMaps(ApiResource.CLIENTE).stream()
                    .map(ctx::mapCliente)
                    .toList();
        } catch (Exception ex) {
            logError("GET", ApiResource.CLIENTE, ex);
            return MockDataProvider.clientes();
        }
    }

    public static List<Models.Vehiculo> vehiculos() {
        if (ApiConfig.USE_MOCK_DATA) return MockDataProvider.vehiculos();
        try {
            CatalogResolver ctx = CatalogCache.get();
            return fetchMaps(ApiResource.VEHICULO).stream()
                    .map(ctx::mapVehiculo)
                    .toList();
        } catch (Exception ex) {
            logError("GET", ApiResource.VEHICULO, ex);
            return MockDataProvider.vehiculos();
        }
    }

    public static List<Models.Marca> marcas() {
        if (ApiConfig.USE_MOCK_DATA) return Collections.emptyList();
        try {
            return getList(ApiResource.MARCA).stream()
                    .map(ApiService::mapMarca)
                    .toList();
        } catch (Exception ex) {
            logError("GET", ApiResource.MARCA, ex);
            return Collections.emptyList();
        }
    }

    public static List<Models.Categoria> categorias() {
        if (ApiConfig.USE_MOCK_DATA) return Collections.emptyList();
        try {
            return getList(ApiResource.CATEGORIA).stream()
                    .map(ApiService::mapCategoria)
                    .toList();
        } catch (Exception ex) {
            logError("GET", ApiResource.CATEGORIA, ex);
            return Collections.emptyList();
        }
    }

    public static List<Models.Modelo> modelos() {
        if (ApiConfig.USE_MOCK_DATA) return Collections.emptyList();
        try {
            return getList(ApiResource.MODELO).stream()
                    .map(ApiService::mapModelo)
                    .toList();
        } catch (Exception ex) {
            logError("GET", ApiResource.MODELO, ex);
            return Collections.emptyList();
        }
    }

    public static List<Models.Cita> citas() {
        if (ApiConfig.USE_MOCK_DATA) return MockDataProvider.citas();
        try {
            CatalogResolver ctx = CatalogCache.get();
            return fetchMaps(ApiResource.CITA).stream()
                    .map(ctx::mapCita)
                    .toList();
        } catch (Exception ex) {
            logError("GET", ApiResource.CITA, ex);
            return MockDataProvider.citas();
        }
    }

    public static List<Models.Servicio> servicios() {
        if (ApiConfig.USE_MOCK_DATA) return MockDataProvider.servicios();
        try {
            CatalogResolver ctx = CatalogCache.get();
            return fetchMaps(ApiResource.SERVICIO).stream()
                    .map(ctx::mapServicio)
                    .toList();
        } catch (Exception ex) {
            logError("GET", ApiResource.SERVICIO, ex);
            return MockDataProvider.servicios();
        }
    }

    public static List<Models.Pago> pagos() {
        if (ApiConfig.USE_MOCK_DATA) return MockDataProvider.pagos();
        try {
            CatalogResolver ctx = CatalogCache.get();
            return fetchMaps(ApiResource.PAGO).stream()
                    .map(ctx::mapPago)
                    .toList();
        } catch (Exception ex) {
            logError("GET", ApiResource.PAGO, ex);
            return MockDataProvider.pagos();
        }
    }

    public static List<Models.CatalogoItem> catalogoTiposPago() {
        return catalogoLista(ApiResource.TIPO_PAGO, "idTipoPago");
    }

    public static List<Models.CatalogoItem> catalogoEstadosPago() {
        return catalogoLista(ApiResource.ESTADO_PAGO, "idEstadoPago");
    }

    public static List<Models.CatalogoItem> catalogoMetodosPago() {
        return catalogoLista(ApiResource.METODO, "idMetodo");
    }

    public static List<Models.CatalogoItem> catalogoEstadosCita() {
        return catalogoLista(ApiResource.ESTADO_CITA, "idEstadoCita");
    }

    public static List<Models.CatalogoItem> catalogoTiposServicio() {
        return catalogoLista(ApiResource.TIPO_SERVICIO, "idTipoServicio");
    }

    public static List<Models.CatalogoItem> catalogoEstadosServicio() {
        return catalogoLista(ApiResource.ESTADO_SERVICIO, "idEstadoServicio");
    }

    public static List<Models.CatalogoItem> catalogoTalleres() {
        return catalogoLista(ApiResource.TALLER, "idTaller");
    }

    public static List<Models.CatalogoItem> catalogoDirecciones() {
        if (ApiConfig.USE_MOCK_DATA) {
            return MockDataProvider.direccionesCatalogo();
        }
        try {
            return CatalogCache.get().direccionesLista();
        } catch (Exception ex) {
            return catalogoLista(ApiResource.DIRECCION, "idDireccion");
        }
    }

    public static List<Models.VersionModelo> versionesModelo() {
        if (ApiConfig.USE_MOCK_DATA) {
            return MockDataProvider.versionesModelo();
        }
        try {
            return CatalogCache.get().versionesModelo();
        } catch (Exception ex) {
            logError("GET", ApiResource.VERSION_MODELO, ex);
            return List.of();
        }
    }

    static List<Models.CatalogoItem> catalogoLista(
            ApiResource resource, String idKey) {
        if (ApiConfig.USE_MOCK_DATA) {
            return MockDataProvider.catalogo(resource);
        }
        try {
            CatalogResolver ctx = CatalogCache.get();
            List<Models.CatalogoItem> cached = ctx.catalogo(resource, idKey);
            if (!cached.isEmpty()) {
                return cached;
            }
            return fetchMaps(resource).stream()
                    .map(m -> mapCatalogoItem(m, idKey))
                    .filter(c -> c.id() > 0)
                    .toList();
        } catch (Exception ex) {
            logError("GET", resource, ex);
            return List.of();
        }
    }

    static List<Map<String, Object>> fetchMaps(ApiResource resource)
            throws IOException, InterruptedException {
        return getList(resource);
    }

    private static Models.CatalogoItem mapCatalogoItem(
            Map<String, Object> m, String idKey) {
        int id = ApiMaps.firstInt(m, idKey, "id");
        String nombre = ApiMaps.nombreCatalogo(m);
        return new Models.CatalogoItem(id, nombre);
    }

    public static List<Models.Facturacion> facturacion() {
        if (ApiConfig.USE_MOCK_DATA) return MockDataProvider.facturacion();
        try {
            String url = ApiConfig.getInstance().resolveEndpoint("facturacion/detalle");
            return getList(url).stream()
                    .map(ApiService::mapFacturacion)
                    .toList();
        } catch (Exception ex) {
            logError("GET", ApiResource.FACTURACION, ex);
            return MockDataProvider.facturacion();
        }
    }

    /**
     * Detalle completo de facturas de un cliente (repuestos, servicios, pago).
     * Endpoint: GET /api/facturacion/detalleFact/{idCliente}
     */
    public static List<Models.DetalleFacturaCompleta> detalleFactPorCliente(int idCliente) {
        if (ApiConfig.USE_MOCK_DATA) {
            return MockDataProvider.detalleFact(idCliente);
        }
        try {
            String url = ApiConfig.getInstance()
                    .resolveEndpoint("facturacion/detalleFact/" + idCliente);
            return getList(url).stream()
                    .map(ApiService::mapDetalleFactura)
                    .toList();
        } catch (Exception ex) {
            logError("GET detalleFact", ApiResource.FACTURACION, ex);
            return MockDataProvider.detalleFact(idCliente);
        }
    }

    /**
     * Busca el detalle imprimible de una factura concreta dentro del cliente.
     */
    public static Optional<Models.DetalleFacturaCompleta> detalleFacturaParaImprimir(
            int idCliente, int idFacturacion) {
        return detalleFactPorCliente(idCliente).stream()
                .filter(d -> d.idFacturacion() == idFacturacion)
                .findFirst();
    }

    /**
     * Resuelve {@code idCliente} a partir del listado de facturas si la fila no lo trae.
     */
    public static int idClientePorFacturacion(int idFacturacion) {
        for (Models.Facturacion f : facturacion()) {
            if (f.idFacturacion() == idFacturacion
                    && f.idCliente() != null
                    && f.idCliente() > 0) {
                return f.idCliente();
            }
        }
        return 0;
    }

    public static List<Models.Mecanico> mecanicos() {
        if (ApiConfig.USE_MOCK_DATA) return MockDataProvider.mecanicos();
        try {
            CatalogResolver ctx = CatalogCache.get();
            return fetchMaps(ApiResource.MECANICO).stream()
                    .map(ctx::mapMecanico)
                    .toList();
        } catch (Exception ex) {
            logError("GET", ApiResource.MECANICO, ex);
            return MockDataProvider.mecanicos();
        }
    }

    public static List<Models.Repuesto> repuestos() {
        if (ApiConfig.USE_MOCK_DATA) return MockDataProvider.repuestos();
        try {
            CatalogResolver ctx = CatalogCache.get();
            return fetchMaps(ApiResource.REPUESTO).stream()
                    .map(ctx::mapRepuesto)
                    .toList();
        } catch (Exception ex) {
            logError("GET", ApiResource.REPUESTO, ex);
            return MockDataProvider.repuestos();
        }
    }

    public static List<Models.Taller> talleres() {
        if (ApiConfig.USE_MOCK_DATA) return MockDataProvider.talleres();
        try {
            CatalogResolver ctx = CatalogCache.get();
            return fetchMaps(ApiResource.TALLER).stream()
                    .map(ctx::mapTaller)
                    .toList();
        } catch (Exception ex) {
            logError("GET", ApiResource.TALLER, ex);
            return MockDataProvider.talleres();
        }
    }

    public static List<Models.Rol> roles() {
        if (ApiConfig.USE_MOCK_DATA) {
            return List.of(
                    new Models.Rol("admin", "Administrador"),
                    new Models.Rol("cliente", "Cliente"),
                    new Models.Rol("mecanico", "Mecanico"),
                    new Models.Rol("supervisor", "Supervisor"));
        }
        try {
            return getList(ApiResource.ROL).stream()
                    .map(ApiService::mapRol)
                    .toList();
        } catch (Exception ex) {
            logError("GET", ApiResource.ROL, ex);
            return Collections.emptyList();
        }
    }

    public static List<Models.Autenticacion> autenticaciones() {
        if (ApiConfig.USE_MOCK_DATA) return Collections.emptyList();
        try {
            return getList(ApiResource.AUTENTICACION).stream()
                    .map(ApiService::mapAutenticacion)
                    .toList();
        } catch (Exception ex) {
            logError("GET", ApiResource.AUTENTICACION, ex);
            return Collections.emptyList();
        }
    }

    public static List<Models.HistorialVehiculo> historialVehiculo() {
        if (ApiConfig.USE_MOCK_DATA) return MockDataProvider.historialVehiculo();
        try {
            CatalogResolver ctx = CatalogCache.get();
            return fetchMaps(ApiResource.HISTORIAL_VEHICULO).stream()
                    .map(ctx::mapHistorial)
                    .toList();
        } catch (Exception ex) {
            logError("GET", ApiResource.HISTORIAL_VEHICULO, ex);
            return MockDataProvider.historialVehiculo();
        }
    }

    // ════════════════════════════════════════════════════════════════
    // ESCRITURA (creacion / actualizacion / eliminacion)
    // ════════════════════════════════════════════════════════════════

    /**
     * POST /api/autenticacion — alta de cuenta de acceso.
     *
     * @return cuerpo JSON de la respuesta (puede incluir idAutenticacion)
     */
    public static String crearAutenticacion(Map<String, Object> data) {
        if (ApiConfig.USE_MOCK_DATA) {
            logPendiente("POST", ApiResource.AUTENTICACION);
            return "{\"idAutenticacion\":1}";
        }
        try {
            HttpRequest request = baseRequest(ApiResource.AUTENTICACION.fullUrl())
                    .POST(HttpRequest.BodyPublishers.ofString(MAPPER.writeValueAsString(data)))
                    .build();
            HttpResponse<String> response = CLIENT.send(request, HttpResponse.BodyHandlers.ofString());
            ensureSuccess(response, "POST", ApiResource.AUTENTICACION.fullUrl());
            return response.body();
        } catch (Exception ex) {
            logError("POST", ApiResource.AUTENTICACION, ex);
            throw new RuntimeException("No se pudo crear la cuenta de acceso: " + ex.getMessage(), ex);
        }
    }

    /**
     * Obtiene idAutenticacion tras POST /api/autenticacion: primero del cuerpo;
     * si no viene, busca en GET /api/autenticacion por email.
     */
    public static Integer resolveIdAutenticacion(String createResponseBody, String email) {
        if (createResponseBody != null && !createResponseBody.isBlank()) {
            Integer id = parseIntField(createResponseBody, "idAutenticacion");
            if (id != null && id >= 1) return id;
            id = parseIntField(createResponseBody, "id");
            if (id != null && id >= 1) return id;
        }
        if (email == null || email.isBlank()) return null;
        String normalized = email.trim().toLowerCase();
        for (Models.Autenticacion cuenta : autenticaciones()) {
            if (cuenta.email() != null
                    && cuenta.email().trim().toLowerCase().equals(normalized)) {
                return cuenta.idAutenticacion();
            }
        }
        return null;
    }

    public static Integer parseIntField(String jsonBody, String fieldName) {
        if (jsonBody == null || jsonBody.isBlank() || fieldName == null || fieldName.isBlank()) {
            return null;
        }
        try {
            JsonNode node = MAPPER.readTree(jsonBody);
            if (node.has(fieldName)) return node.get(fieldName).asInt();
            String snake = fieldName.replaceAll("([a-z])([A-Z])", "$1_$2").toLowerCase();
            if (!snake.equals(fieldName) && node.has(snake)) {
                return node.get(snake).asInt();
            }
        } catch (Exception ex) {
            System.err.println("ApiService: no se pudo leer " + fieldName + " -> " + ex.getMessage());
        }
        return null;
    }

    /** Valor de idRol para registro-completo (acepta id numerico o clave como {@code cliente}). */
    public static Object idRolParaRegistro(String idRol) {
        if (idRol == null || idRol.isBlank()) return null;
        try {
            return Integer.parseInt(idRol.trim());
        } catch (NumberFormatException ex) {
            if ("cliente".equalsIgnoreCase(idRol.trim())) return 2;
            return idRol.trim();
        }
    }

    public static <T> T create(ApiResource resource,
                               Map<String, Object> data,
                               Class<T> type) {
        if (ApiConfig.USE_MOCK_DATA) {
            logPendiente("POST", resource);
            return null;
        }
        try {
            HttpRequest request = baseRequest(resource.fullUrl())
                    .POST(HttpRequest.BodyPublishers.ofString(MAPPER.writeValueAsString(data)))
                    .build();
            HttpResponse<String> response = CLIENT.send(request, HttpResponse.BodyHandlers.ofString());
            ensureSuccess(response, "POST", resource.fullUrl());
            return parseObject(response.body(), type);
        } catch (Exception ex) {
            logError("POST", resource, ex);
            throw new RuntimeException("No se pudo registrar: " + ex.getMessage(), ex);
        }
    }

    public static <T> T create(String endpoint,
                               Map<String, Object> data,
                               Class<T> type) {
        if (ApiConfig.USE_MOCK_DATA) {
            System.out.println("[ApiService] POST " + ApiConfig.getInstance().resolveEndpoint(endpoint)
                    + " -> modo mock activado.");
            return null;
        }
        String url = ApiConfig.getInstance().resolveEndpoint(endpoint);
        try {
            HttpRequest request = baseRequest(url)
                    .POST(HttpRequest.BodyPublishers.ofString(MAPPER.writeValueAsString(data)))
                    .build();
            HttpResponse<String> response = CLIENT.send(request, HttpResponse.BodyHandlers.ofString());
            ensureSuccess(response, "POST", url);
            return parseObject(response.body(), type);
        } catch (Exception ex) {
            System.err.println("[ApiService] POST " + url + " -> " + ex.getMessage());
            throw new RuntimeException("No se pudo registrar: " + ex.getMessage(), ex);
        }
    }

    public static <T> T update(ApiResource resource,
                               int id,
                               Map<String, Object> data,
                               Class<T> type) {
        if (ApiConfig.USE_MOCK_DATA) {
            logPendiente("PATCH", resource);
            return null;
        }
        String url = resource.fullUrl() + "/" + id;
        try {
            HttpRequest request = baseRequest(url)
                    .method("PATCH", HttpRequest.BodyPublishers.ofString(MAPPER.writeValueAsString(data)))
                    .build();
            HttpResponse<String> response = CLIENT.send(request, HttpResponse.BodyHandlers.ofString());
            ensureSuccess(response, "PATCH", url);
            return parseObject(response.body(), type);
        } catch (Exception ex) {
            logError("PATCH", resource, ex);
            throw new RuntimeException("No se pudo actualizar: " + ex.getMessage(), ex);
        }
    }

    public static boolean delete(ApiResource resource, int id) {
        if (ApiConfig.USE_MOCK_DATA) {
            logPendiente("DELETE", resource);
            return false;
        }
        String url = resource.fullUrl() + "/" + id;
        try {
            HttpRequest request = baseRequest(url).DELETE().build();
            HttpResponse<String> response = CLIENT.send(request, HttpResponse.BodyHandlers.ofString());
            ensureSuccess(response, "DELETE", url);
            return true;
        } catch (Exception ex) {
            logError("DELETE", resource, ex);
            throw new RuntimeException("No se pudo eliminar: " + ex.getMessage(), ex);
        }
    }

    private static HttpRequest.Builder baseRequest(String url) {
        return HttpRequest.newBuilder(URI.create(url))
                .timeout(Duration.ofSeconds(ApiConfig.TIMEOUT_SECONDS))
                .header("Content-Type", "application/json")
                .header("Accept", "application/json")
                .header("Authorization", ApiConfig.getInstance().getBasicAuthHeader());
    }

    private static List<Map<String, Object>> getList(ApiResource resource)
            throws IOException, InterruptedException {
        return getList(resource.fullUrl());
    }

    private static List<Map<String, Object>> getList(String url)
            throws IOException, InterruptedException {
        HttpRequest request = baseRequest(url).GET().build();
        HttpResponse<String> response = CLIENT.send(request, HttpResponse.BodyHandlers.ofString());
        ensureSuccess(response, "GET", url);
        if (response.body() == null || response.body().isBlank()) return Collections.emptyList();
        return MAPPER.readValue(response.body(), new TypeReference<List<Map<String, Object>>>() {});
    }

    private static void ensureSuccess(HttpResponse<String> response, String method, String url)
            throws IOException {
        int code = response.statusCode();
        if (code < 200 || code >= 300) {
            throw new IOException(method + " " + url + " respondio " + code + ": " + response.body());
        }
    }

    private static <T> T parseObject(String body, Class<T> type) throws IOException {
        if (body == null || body.isBlank() || type == Void.class) return null;
        return MAPPER.readValue(body, type);
    }

    // ════════════════════════════════════════════════════════════════
    // MAPEO FLEXIBLE DE DTO JSON -> MODELOS DE TABLA
    // ════════════════════════════════════════════════════════════════

    private static Models.Rol mapRol(Map<String, Object> m) {
        String id = firstText(m, "idRol", "id_rol", "id");
        if (id.isBlank() && m.get("idRol") instanceof Number n) {
            id = String.valueOf(n.intValue());
        }
        return new Models.Rol(id, firstText(m, "nombre"));
    }

    private static Models.Autenticacion mapAutenticacion(Map<String, Object> m) {
        return new Models.Autenticacion(
                firstInt(m, "idAutenticacion", "id_autenticacion", "id"),
                firstText(m, "email"),
                firstText(m, "idRol", "id_rol", "rol"));
    }

    private static Models.Marca mapMarca(Map<String, Object> m) {
        return new Models.Marca(
                firstInt(m, "idMarca", "id"),
                firstText(m, "nombre")
        );
    }

    private static Models.Categoria mapCategoria(Map<String, Object> m) {
        return new Models.Categoria(
                firstInt(m, "idCategoria", "id"),
                firstText(m, "nombre")
        );
    }

    private static Models.Modelo mapModelo(Map<String, Object> m) {
        return new Models.Modelo(
                firstInt(m, "idModelo", "idVersion", "id"),
                firstText(m, "nombre", "modelo", "nombreModelo"),
                firstInt(m, "idMarca"),
                firstText(m, "marca", "nombreMarca"),
                firstInt(m, "idCategoria"),
                firstText(m, "categoria", "nombreCategoria")
        );
    }

    private static Models.Facturacion mapFacturacion(Map<String, Object> m) {
        Integer idCliente = nullableInt(m, "idCliente");
        return new Models.Facturacion(
                firstInt(m, "idFacturacion", "id"),
                firstInt(m, "idPago"),
                idCliente,
                (firstText(m, "nombreC", "clienteNombre") + " "
                        + firstText(m, "apellidoPC") + " "
                        + firstText(m, "apellidoMC")).trim(),
                firstText(m, "rfcC", "rfcCliente"),
                firstDouble(m, "montoPago", "monto"),
                firstText(m, "fechaPago", "fecha"),
                firstText(m, "nombreTaller", "taller"));
    }

    @SuppressWarnings("unchecked")
    private static Models.DetalleFacturaCompleta mapDetalleFactura(Map<String, Object> m) {
        Map<String, Object> cliente = mapOrEmpty(m.get("cliente"));
        Map<String, Object> pago = mapOrEmpty(m.get("pago"));
        Map<String, Object> taller = mapOrEmpty(m.get("taller"));
        List<Map<String, Object>> repuestos = listOrEmpty(m.get("detallesRepuesto"));
        List<Map<String, Object>> servicios = listOrEmpty(m.get("detallesServicio"));

        return new Models.DetalleFacturaCompleta(
                firstInt(m, "idFacturacion", "id"),
                new Models.FacturaCliente(
                        firstText(cliente, "nombre"),
                        firstText(cliente, "apellidoP", "apellido_p"),
                        firstText(cliente, "apellidoM", "apellido_m"),
                        firstText(cliente, "rfc"),
                        firstText(cliente, "correo", "email"),
                        firstText(cliente, "telefono")),
                new Models.FacturaPago(
                        firstInt(pago, "idPago", "id"),
                        firstText(pago, "fecha", "fechaPago"),
                        firstDouble(pago, "monto", "montoPago")),
                new Models.FacturaTaller(
                        firstText(taller, "nombre", "nombreTaller"),
                        firstText(taller, "rfc", "rfcTaller")),
                repuestos.stream().map(ApiService::mapLineaRepuesto).toList(),
                servicios.stream().map(ApiService::mapLineaServicio).toList());
    }

    private static Models.FacturaLineaRepuesto mapLineaRepuesto(Map<String, Object> m) {
        return new Models.FacturaLineaRepuesto(
                firstInt(m, "cantidad", "cant"),
                firstText(m, "nombre", "descripcion"),
                firstDouble(m, "precioUnitario", "precio_unitario"),
                nullableDouble(m, "subtotal"));
    }

    private static Models.FacturaLineaServicio mapLineaServicio(Map<String, Object> m) {
        return new Models.FacturaLineaServicio(
                firstInt(m, "cantidad", "cant"),
                firstText(m, "concepto", "nombre", "descripcion"),
                firstDouble(m, "precioUnitario", "precio_unitario"),
                nullableDouble(m, "subtotal"));
    }

    @SuppressWarnings("unchecked")
    private static Map<String, Object> mapOrEmpty(Object value) {
        if (value instanceof Map<?, ?> map) {
            return (Map<String, Object>) map;
        }
        return Collections.emptyMap();
    }

    @SuppressWarnings("unchecked")
    private static List<Map<String, Object>> listOrEmpty(Object value) {
        if (value instanceof List<?> list) {
            return list.stream()
                    .filter(Map.class::isInstance)
                    .map(item -> (Map<String, Object>) item)
                    .toList();
        }
        return Collections.emptyList();
    }

    private static Integer nullableInt(Map<String, Object> m, String... keys) {
        for (String key : keys) {
            if (m.containsKey(key) && m.get(key) != null) {
                int v = asInt(m.get(key));
                return v > 0 ? v : null;
            }
        }
        return null;
    }

    private static Double nullableDouble(Map<String, Object> m, String... keys) {
        for (String key : keys) {
            if (m.containsKey(key) && m.get(key) != null) {
                return asDouble(m.get(key));
            }
        }
        return null;
    }

    private static int firstInt(Map<String, Object> m, String... keys) {
        for (String key : keys) {
            if (m.containsKey(key) && m.get(key) != null) return asInt(m.get(key));
        }
        return 0;
    }

    private static double firstDouble(Map<String, Object> m, String... keys) {
        for (String key : keys) {
            if (m.containsKey(key) && m.get(key) != null) return asDouble(m.get(key));
        }
        return 0.0;
    }

    private static String firstText(Map<String, Object> m, String... keys) {
        for (String key : keys) {
            if (m.containsKey(key) && m.get(key) != null) return String.valueOf(m.get(key));
        }
        return "";
    }

    private static String nullableText(Map<String, Object> m, String key) {
        Object value = m.get(key);
        return value == null ? null : String.valueOf(value);
    }

    private static boolean firstBool(Map<String, Object> m, String key) {
        Object value = m.get(key);
        if (value instanceof Boolean b) return b;
        return value != null && Boolean.parseBoolean(String.valueOf(value));
    }

    private static int asInt(Object value) {
        if (value instanceof Number n) return n.intValue();
        try { return Integer.parseInt(String.valueOf(value)); }
        catch (Exception ex) { return 0; }
    }

    private static double asDouble(Object value) {
        if (value instanceof Number n) return n.doubleValue();
        try { return Double.parseDouble(String.valueOf(value)); }
        catch (Exception ex) { return 0.0; }
    }

    private static void logPendiente(String metodo, ApiResource resource) {
        System.out.println("[ApiService] " + metodo + " "
                + resource.fullUrl()
                + " -> modo mock activado.");
    }

    private static void logError(String metodo, ApiResource resource, Exception ex) {
        System.err.println("[ApiService] " + metodo + " " + resource.fullUrl()
                + " -> " + ex.getMessage());
    }
}
