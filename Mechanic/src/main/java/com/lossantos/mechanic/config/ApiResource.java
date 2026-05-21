package com.lossantos.mechanic.config;

/**
 * Enumeracion de los recursos REST a los que el rol <b>Mecanico</b> tiene
 * acceso.
 *
 * <p>Cada constante representa un endpoint base. Deliberadamente solo se
 * incluyen los recursos relevantes para el mecanico:</p>
 *
 * <ul>
 *   <li>{@link #SERVICIO} — el trabajo asignado al mecanico.</li>
 *   <li>{@link #DETALLE_SERVICIO} — mano de obra registrada por el mecanico.</li>
 *   <li>{@link #DETALLE_REPUESTO} — refacciones usadas en un servicio.</li>
 *   <li>{@link #VEHICULO} — consulta del vehiculo a reparar.</li>
 *   <li>{@link #CITA} — consulta de citas de los vehiculos.</li>
 *   <li>{@link #REPUESTO} — consulta del inventario de refacciones.</li>
 *   <li>{@link #MECANICO} — perfil del propio mecanico.</li>
 * </ul>
 *
 * <p>Recursos como {@code /api/pago}, {@code /api/facturacion},
 * {@code /api/proveedor} o {@code /api/empleado} NO se exponen aqui porque
 * estan fuera de las responsabilidades del mecanico.</p>
 *
 * @author Los Santos Customs - Equipo de Desarrollo
 * @version 1.0.0
 */
public enum ApiResource {

    /** Servicios de taller. Endpoint: {@code /api/servicio}. */
    SERVICIO("/api/servicio"),

    /** Detalle de mano de obra. Endpoint: {@code /api/detalle-servicio}. */
    DETALLE_SERVICIO("/api/detalle-servicio"),

    /** Repuestos usados en un servicio. Endpoint: {@code /api/detalle-repuesto}. */
    DETALLE_REPUESTO("/api/detalle-repuesto"),

    /** Vehiculos del taller. Endpoint: {@code /api/vehiculos}. */
    VEHICULO("/api/vehiculos"),

    /** Citas agendadas. Endpoint: {@code /api/cita}. */
    CITA("/api/cita"),

    /** Inventario de repuestos. Endpoint: {@code /api/repuesto}. */
    REPUESTO("/api/repuesto"),

    /** Perfil de mecanicos. Endpoint: {@code /api/mecanico}. */
    MECANICO("/api/mecanico");

    /** Ruta del endpoint relativa a la URL base. */
    private final String path;

    ApiResource(String path) {
        this.path = path;
    }

    /**
     * Devuelve la ruta relativa del recurso.
     *
     * @return ruta del endpoint (ej. {@code /api/servicio})
     */
    public String path() {
        return path;
    }

    /**
     * Construye la URL absoluta del recurso usando la URL base configurada.
     *
     * @return URL completa (ej. {@code http://localhost:8080/api/servicio})
     */
    public String fullUrl() {
        return ApiConfig.BASE_URL + path;
    }
}
