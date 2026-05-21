package com.lossantos.warehouse.service;

import com.lossantos.warehouse.config.ApiConfig;
import com.lossantos.warehouse.config.ApiResource;
import com.lossantos.warehouse.model.Models;

import java.util.List;
import java.util.Map;

/**
 * Capa de servicio del Almacen: fachada unica de acceso a datos.
 *
 * <p>Todas las vistas consumen esta clase, nunca la fuente de datos directa.
 * Mientras {@link ApiConfig#USE_MOCK_DATA} sea {@code true}, las consultas se
 * resuelven con {@link MockDataProvider}. Cuando la API este disponible solo
 * habra que implementar las llamadas HTTP aqui, sin tocar las vistas.</p>
 *
 * @author Los Santos Customs - Equipo de Desarrollo
 * @version 1.0.0
 */
public final class ApiService {

    private ApiService() {
        // Clase de servicio estatica, no instanciable
    }

    // ════════════════════════════════════════════════════════════════
    // CONSULTAS (lectura)
    // ════════════════════════════════════════════════════════════════

    /**
     * Devuelve todos los repuestos del inventario.
     *
     * @return lista de repuestos
     */
    public static List<Models.Repuesto> repuestos() {
        // TODO: cuando la API este conectada -> GET /api/repuesto
        return MockDataProvider.repuestos();
    }

    /**
     * Devuelve todos los proveedores registrados.
     *
     * @return lista de proveedores
     */
    public static List<Models.Proveedor> proveedores() {
        // TODO: cuando la API este conectada -> GET /api/proveedor
        return MockDataProvider.proveedores();
    }

    /**
     * Devuelve todas las categorias de repuestos.
     *
     * @return lista de categorias
     */
    public static List<Models.Categoria> categorias() {
        // TODO: cuando la API este conectada -> GET /api/categoria
        return MockDataProvider.categorias();
    }

    /**
     * Devuelve todos los movimientos de inventario.
     *
     * @return lista de movimientos
     */
    public static List<Models.MovimientoInventario> movimientos() {
        // TODO: cuando la API este conectada -> GET /api/movimiento-inventario
        return MockDataProvider.movimientos();
    }

    /**
     * Devuelve el historial de inventario.
     *
     * @return lista de registros de historial
     */
    public static List<Models.HistorialInventario> historial() {
        // TODO: cuando la API este conectada -> GET /api/historial-inventario
        return MockDataProvider.historial();
    }

    // ════════════════════════════════════════════════════════════════
    // ESCRITURA (creacion / actualizacion / eliminacion)
    // ════════════════════════════════════════════════════════════════

    /**
     * Crea un registro nuevo en la API.
     *
     * <p><b>No implementado:</b> la API no esta conectada todavia.</p>
     *
     * @param resource recurso REST destino
     * @param data     datos del nuevo registro
     * @param type     clase del objeto esperado en la respuesta
     * @param <T>      tipo del objeto resultante
     * @return el objeto creado, o {@code null} mientras la API no exista
     */
    public static <T> T create(ApiResource resource,
                               Map<String, Object> data,
                               Class<T> type) {
        // TODO: implementar POST resource.fullUrl() con HttpClient + Jackson
        logPendiente("POST", resource);
        return null;
    }

    /**
     * Actualiza un registro existente en la API.
     *
     * <p><b>No implementado:</b> la API no esta conectada todavia.</p>
     *
     * @param resource recurso REST destino
     * @param id       identificador del registro a actualizar
     * @param data     campos a modificar
     * @param type     clase del objeto esperado en la respuesta
     * @param <T>      tipo del objeto resultante
     * @return el objeto actualizado, o {@code null} mientras la API no exista
     */
    public static <T> T update(ApiResource resource,
                               int id,
                               Map<String, Object> data,
                               Class<T> type) {
        // TODO: implementar PATCH resource.fullUrl()/{id} con HttpClient
        logPendiente("PATCH", resource);
        return null;
    }

    /**
     * Elimina un registro de la API.
     *
     * <p><b>No implementado:</b> la API no esta conectada todavia.</p>
     *
     * @param resource recurso REST destino
     * @param id       identificador del registro a eliminar
     * @return {@code false} mientras la API no exista
     */
    public static boolean delete(ApiResource resource, int id) {
        // TODO: implementar DELETE resource.fullUrl()/{id} con HttpClient
        logPendiente("DELETE", resource);
        return false;
    }

    /**
     * Registra en consola que una operacion de escritura aun no esta
     * disponible (la API no esta conectada).
     *
     * @param metodo   metodo HTTP intentado
     * @param resource recurso destino
     */
    private static void logPendiente(String metodo, ApiResource resource) {
        System.out.println("[ApiService] " + metodo + " "
                + resource.fullUrl()
                + " -> API no conectada (modo solo interfaz).");
    }
}
