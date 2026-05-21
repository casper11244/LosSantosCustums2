package com.lossantos.receptionist.service;

import com.lossantos.receptionist.config.ApiConfig;
import com.lossantos.receptionist.config.ApiResource;
import com.lossantos.receptionist.model.Models;

import java.util.List;
import java.util.Map;

/**
 * Capa de servicio del Recepcionista: fachada unica de acceso a datos.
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
     * Devuelve todos los clientes registrados.
     *
     * @return lista de clientes
     */
    public static List<Models.Cliente> clientes() {
        // TODO: cuando la API este conectada -> GET /api/clientes
        return MockDataProvider.clientes();
    }

    /**
     * Devuelve todos los vehiculos registrados.
     *
     * @return lista de vehiculos
     */
    public static List<Models.Vehiculo> vehiculos() {
        // TODO: cuando la API este conectada -> GET /api/vehiculos
        return MockDataProvider.vehiculos();
    }

    /**
     * Devuelve todas las citas agendadas.
     *
     * @return lista de citas
     */
    public static List<Models.Cita> citas() {
        // TODO: cuando la API este conectada -> GET /api/cita
        return MockDataProvider.citas();
    }

    /**
     * Devuelve todos los servicios (solo lectura para recepcion).
     *
     * @return lista de servicios
     */
    public static List<Models.Servicio> servicios() {
        // TODO: cuando la API este conectada -> GET /api/servicio
        return MockDataProvider.servicios();
    }

    /**
     * Devuelve todos los pagos registrados.
     *
     * @return lista de pagos
     */
    public static List<Models.Pago> pagos() {
        // TODO: cuando la API este conectada -> GET /api/pago
        return MockDataProvider.pagos();
    }

    /**
     * Devuelve todas las facturas generadas.
     *
     * @return lista de facturas
     */
    public static List<Models.Facturacion> facturacion() {
        // TODO: cuando la API este conectada -> GET /api/facturacion
        return MockDataProvider.facturacion();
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
