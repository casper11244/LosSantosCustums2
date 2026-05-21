package com.lossantos.mechanic.service;

import com.lossantos.mechanic.config.ApiConfig;
import com.lossantos.mechanic.config.ApiResource;
import com.lossantos.mechanic.model.Models;

import java.util.List;
import java.util.Map;

/**
 * Capa de servicio de la aplicacion del Mecanico.
 *
 * <p><b>Estado actual:</b> esta clase NO se conecta a la API real. Mientras
 * {@link ApiConfig#USE_MOCK_DATA} sea {@code true}, todas las llamadas se
 * resuelven con {@link MockDataProvider}.</p>
 *
 * <p>La estructura de metodos ({@code create}, {@code update}, {@code delete})
 * ya esta definida para que, cuando se habilite la API, solo haya que
 * implementar el cliente HTTP (HttpClient + Jackson) sin cambiar las vistas
 * que consumen este servicio.</p>
 *
 * <p>Los metodos de lectura ({@code misServicios}, {@code vehiculos}, etc.)
 * solo exponen los recursos a los que el rol Mecanico tiene acceso.</p>
 *
 * @author Los Santos Customs - Equipo de Desarrollo
 * @version 1.0.0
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
        // TODO: cuando la API este activa -> GET /api/servicio?idMecanico={id}
        return MockDataProvider.misServicios();
    }

    /**
     * Obtiene todos los servicios del taller.
     *
     * @return lista completa de servicios
     */
    public static List<Models.Servicio> servicios() {
        return MockDataProvider.servicios();
    }

    /**
     * Obtiene los vehiculos registrados en el taller (solo lectura).
     *
     * @return lista de vehiculos
     */
    public static List<Models.Vehiculo> vehiculos() {
        return MockDataProvider.vehiculos();
    }

    /**
     * Obtiene las citas agendadas (solo lectura).
     *
     * @return lista de citas
     */
    public static List<Models.Cita> citas() {
        return MockDataProvider.citas();
    }

    /**
     * Obtiene los detalles de mano de obra registrados.
     *
     * @return lista de detalles de servicio
     */
    public static List<Models.DetalleServicio> detallesServicio() {
        return MockDataProvider.detallesServicio();
    }

    /**
     * Obtiene los repuestos usados en los servicios.
     *
     * @return lista de detalles de repuesto
     */
    public static List<Models.DetalleRepuesto> detallesRepuesto() {
        return MockDataProvider.detallesRepuesto();
    }

    /**
     * Obtiene el inventario de repuestos (solo consulta).
     *
     * @return lista de repuestos
     */
    public static List<Models.Repuesto> repuestos() {
        return MockDataProvider.repuestos();
    }

    /**
     * Obtiene el perfil del mecanico que ha iniciado sesion.
     *
     * @return perfil del mecanico actual
     */
    public static Models.Mecanico mecanicoActual() {
        return MockDataProvider.mecanicoActual();
    }

    // ════════════════════════════════════════════════════════════════
    // ESCRITURA (POST / PATCH / DELETE)  ->  preparado, aun NO conectado
    // ════════════════════════════════════════════════════════════════

    /**
     * Crea un nuevo registro en la API.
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
