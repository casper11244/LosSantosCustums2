package com.lossantos.mechanic.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.lossantos.mechanic.config.ApiConfig;
import com.lossantos.mechanic.config.ApiResource;
import com.lossantos.mechanic.model.Models;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * Capa de servicio de la aplicacion del Mecanico: fachada unica de datos.
 *
 * <p>Todas las vistas consumen esta clase, nunca el servidor directamente.
 * Cuando {@link ApiConfig#USE_MOCK_DATA} es {@code false} (modo produccion),
 * las consultas y operaciones de escritura viajan por HTTP real a la API de
 * Santos Customs a traves de {@link ApiHttpClient}. Cuando es {@code true},
 * se resuelven con {@link MockDataProvider} para trabajar sin servidor.</p>
 *
 * <p>Si la API falla (servidor caido, IP incorrecta, etc.) las consultas de
 * lectura caen automaticamente a los datos simulados para que la interfaz
 * nunca quede en blanco; las operaciones de escritura si propagan el error
 * para que el usuario sepa que no se guardo.</p>
 *
 * @author Los Santos Customs - Equipo de Desarrollo
 * @version 2.0.0
 */
public final class ApiService {

    private ApiService() {
        // Clase de servicio estatico, no instanciable
    }

    // ════════════════════════════════════════════════════════════════
    // LECTURA (GET)  ->  recursos accesibles para el mecanico
    // ════════════════════════════════════════════════════════════════

    /**
     * Obtiene los servicios asignados al mecanico que ha iniciado sesion.
     *
     * @return lista de servicios del mecanico actual
     */
    public static List<Models.Servicio> misServicios() {
        if (ApiConfig.USE_MOCK_DATA) {
            return MockDataProvider.misServicios();
        }
        int idMecanico = ApiConfig.getInstance().getMecanicoId();
        return servicios().stream()
                .filter(s -> s.idMecanico() == idMecanico)
                .toList();
    }

    /**
     * Obtiene todos los servicios del taller.
     *
     * @return lista completa de servicios
     */
    public static List<Models.Servicio> servicios() {
        return fetchList(ApiResource.SERVICIO, ApiMapper::servicio,
                MockDataProvider::servicios);
    }

    /**
     * Obtiene los vehiculos registrados en el taller (solo lectura).
     *
     * @return lista de vehiculos
     */
    public static List<Models.Vehiculo> vehiculos() {
        return fetchList(ApiResource.VEHICULO, ApiMapper::vehiculo,
                MockDataProvider::vehiculos);
    }

    /**
     * Obtiene las citas agendadas (solo lectura).
     *
     * @return lista de citas
     */
    public static List<Models.Cita> citas() {
        return fetchList(ApiResource.CITA, ApiMapper::cita,
                MockDataProvider::citas);
    }

    /**
     * Obtiene los detalles de mano de obra registrados.
     *
     * @return lista de detalles de servicio
     */
    public static List<Models.DetalleServicio> detallesServicio() {
        return fetchList(ApiResource.DETALLE_SERVICIO,
                ApiMapper::detalleServicio,
                MockDataProvider::detallesServicio);
    }

    /**
     * Obtiene los repuestos usados en los servicios.
     *
     * @return lista de detalles de repuesto
     */
    public static List<Models.DetalleRepuesto> detallesRepuesto() {
        return fetchList(ApiResource.DETALLE_REPUESTO,
                ApiMapper::detalleRepuesto,
                MockDataProvider::detallesRepuesto);
    }

    /**
     * Obtiene el inventario de repuestos (solo consulta).
     *
     * @return lista de repuestos
     */
    public static List<Models.Repuesto> repuestos() {
        return fetchList(ApiResource.REPUESTO, ApiMapper::repuesto,
                MockDataProvider::repuestos);
    }

    /**
     * Obtiene el perfil del mecanico que ha iniciado sesion.
     *
     * @return perfil del mecanico actual (de la API o, si falla, del mock)
     */
    public static Models.Mecanico mecanicoActual() {
        if (ApiConfig.USE_MOCK_DATA) {
            return MockDataProvider.mecanicoActual();
        }
        try {
            int idMecanico = ApiConfig.getInstance().getMecanicoId();
            JsonNode root = ApiHttpClient.getTree(ApiResource.MECANICO);
            JsonNode array = extractArray(root);
            if (array != null && array.isArray()) {
                for (JsonNode item : array) {
                    Models.Mecanico m = ApiMapper.mecanico(item);
                    if (m.idMecanico() == idMecanico) {
                        return m;
                    }
                }
                // Si no encontramos el id configurado, devolvemos el primero
                if (array.size() > 0) {
                    return ApiMapper.mecanico(array.get(0));
                }
            }
        } catch (Exception ex) {
            System.err.println("[ApiService] Fallo GET mecanico -> mock. "
                    + ex.getMessage());
        }
        return MockDataProvider.mecanicoActual();
    }

    // ════════════════════════════════════════════════════════════════
    // ESCRITURA (POST / PATCH / DELETE)
    // ════════════════════════════════════════════════════════════════

    /**
     * Crea un registro nuevo en la API.
     *
     * @param resource recurso REST destino
     * @param data     datos del nuevo registro (cuerpo JSON)
     * @throws ApiHttpClient.ApiException si la API esta activa y falla
     */
    public static void create(ApiResource resource,
                              Map<String, Object> data) {
        if (ApiConfig.USE_MOCK_DATA) {
            logMock("POST", resource);
            return;
        }
        ApiHttpClient.post(resource, data);
    }

    /**
     * Actualiza un registro existente en la API mediante {@code PATCH}.
     *
     * @param resource recurso REST destino
     * @param id       identificador del registro a actualizar
     * @param data     campos a modificar
     * @throws ApiHttpClient.ApiException si la API esta activa y falla
     */
    public static void update(ApiResource resource, Object id,
                              Map<String, Object> data) {
        if (ApiConfig.USE_MOCK_DATA) {
            logMock("PATCH", resource);
            return;
        }
        ApiHttpClient.patch(resource, id, data);
    }

    /**
     * Elimina un registro de la API mediante {@code DELETE}.
     *
     * @param resource recurso REST destino
     * @param id       identificador del registro a eliminar
     * @throws ApiHttpClient.ApiException si la API esta activa y falla
     */
    public static void delete(ApiResource resource, Object id) {
        if (ApiConfig.USE_MOCK_DATA) {
            logMock("DELETE", resource);
            return;
        }
        ApiHttpClient.delete(resource, id);
    }

    // ════════════════════════════════════════════════════════════════
    // CATALOGO DE ESTADOS DE SERVICIO
    // ════════════════════════════════════════════════════════════════

    /**
     * Resuelve el identificador numerico de un estado de servicio a partir
     * de su nombre, consultando el catalogo {@code /api/estado-servicio}.
     *
     * <p>El endpoint {@code PATCH /api/servicio/{id}} espera el campo
     * {@code idEstadoServicio} como numero, pero la interfaz trabaja con el
     * nombre del estado ("En Progreso", "Completado", etc.). Este metodo
     * hace la traduccion.</p>
     *
     * @param nombreEstado nombre del estado (ej. "Completado")
     * @return id del estado, o {@code 0} si no se pudo resolver
     */
    public static int resolverIdEstadoServicio(String nombreEstado) {
        if (nombreEstado == null || nombreEstado.isBlank()
                || ApiConfig.USE_MOCK_DATA) {
            return 0;
        }
        try {
            String url = ApiConfig.getInstance()
                    .resolveEndpoint("estado-servicio");
            JsonNode array = extractArray(ApiHttpClient.getTree(url));
            if (array != null && array.isArray()) {
                for (JsonNode item : array) {
                    String nombre = item.has("nombre")
                            ? item.get("nombre").asText("") : "";
                    if (nombreEstado.equalsIgnoreCase(nombre)) {
                        if (item.has("idEstadoServicio")) {
                            return item.get("idEstadoServicio").asInt(0);
                        }
                        if (item.has("id")) {
                            return item.get("id").asInt(0);
                        }
                    }
                }
            }
        } catch (Exception ex) {
            System.err.println("[ApiService] No se pudo resolver el estado '"
                    + nombreEstado + "': " + ex.getMessage());
        }
        return 0;
    }

    // ════════════════════════════════════════════════════════════════
    // DIAGNOSTICO DE CONEXION
    // ════════════════════════════════════════════════════════════════

    /**
     * Comprueba si el servidor de la API responde correctamente.
     *
     * @return {@code true} si la API respondio; {@code false} en modo mock o
     *         si el servidor no contesta
     */
    public static boolean isApiOnline() {
        if (ApiConfig.USE_MOCK_DATA) {
            return false;
        }
        try {
            ApiHttpClient.getTree(ApiResource.SERVICIO);
            return true;
        } catch (Exception ex) {
            return false;
        }
    }

    // ════════════════════════════════════════════════════════════════
    // INTERNOS
    // ════════════════════════════════════════════════════════════════

    /**
     * Realiza un {@code GET} a un recurso y mapea la respuesta a una lista de
     * objetos del dominio. Si la API falla, devuelve los datos simulados.
     *
     * @param resource recurso REST a consultar
     * @param mapper   funcion que convierte cada nodo JSON en un objeto
     * @param fallback proveedor de datos simulados de respaldo
     * @param <T>      tipo de objeto del dominio
     * @return lista de objetos
     */
    private static <T> List<T> fetchList(ApiResource resource,
                                         Function<JsonNode, T> mapper,
                                         Supplier<List<T>> fallback) {
        if (ApiConfig.USE_MOCK_DATA) {
            return fallback.get();
        }
        try {
            JsonNode array = extractArray(ApiHttpClient.getTree(resource));
            List<T> resultado = new ArrayList<>();
            if (array != null && array.isArray()) {
                for (JsonNode item : array) {
                    resultado.add(mapper.apply(item));
                }
            }
            return resultado;
        } catch (Exception ex) {
            System.err.println("[ApiService] Fallo GET "
                    + resource.fullUrl() + " -> usando datos locales. "
                    + ex.getMessage());
            return fallback.get();
        }
    }

    /**
     * Extrae el arreglo de datos de una respuesta JSON.
     *
     * <p>Soporta tanto respuestas que son un arreglo directo como respuestas
     * envueltas en un objeto ({@code data}, {@code content}, etc.).</p>
     *
     * @param root nodo raiz de la respuesta
     * @return el nodo arreglo, o {@code null} si no se encontro
     */
    private static JsonNode extractArray(JsonNode root) {
        if (root == null) {
            return null;
        }
        if (root.isArray()) {
            return root;
        }
        for (String key : new String[]{"data", "content", "items",
                "results", "result"}) {
            if (root.has(key) && root.get(key).isArray()) {
                return root.get(key);
            }
        }
        return null;
    }

    /**
     * Registra en consola que una operacion se omitio por estar en modo
     * mock (sin servidor).
     *
     * @param metodo   metodo HTTP simulado
     * @param resource recurso destino
     */
    private static void logMock(String metodo, ApiResource resource) {
        System.out.println("[ApiService] " + metodo + " "
                + resource.fullUrl()
                + " -> modo mock, no se envio al servidor.");
    }
}
