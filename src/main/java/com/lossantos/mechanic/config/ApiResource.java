package com.lossantos.mechanic.config;

/**
 * Enumeracion de los recursos REST a los que el rol <b>Mecanico</b> tiene
 * acceso.
 *
 * <p>Cada constante representa un endpoint de la API. Deliberadamente solo se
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
 * @version 2.0.0
 */
public enum ApiResource {

    /** Servicios de taller asignados al mecanico. */
    SERVICIO        ("servicio",         "Servicios"),

    /** Detalle de mano de obra (detalle-servicio). */
    DETALLE_SERVICIO("detalle-servicio", "Detalle de Servicio (mano de obra)"),

    /** Repuestos usados en un servicio (detalle-repuesto). */
    DETALLE_REPUESTO("detalle-repuesto", "Detalle de Repuesto (refacciones)"),

    /** Vehiculos del taller. */
    VEHICULO        ("vehiculo",         "Vehiculos"),

    /** Citas agendadas. */
    CITA            ("cita",             "Citas"),

    /** Inventario de repuestos. */
    REPUESTO        ("repuesto",         "Repuestos (inventario)"),

    /** Catalogo de tipos de servicio. */
    TIPO_SERVICIO   ("tipo-servicio",    "Tipo de Servicio (catalogo)"),

    /** Catalogo de estados de servicio. */
    ESTADO_SERVICIO ("estado-servicio",  "Estado de Servicio (catalogo)"),

    /** Perfil de mecanicos. */
    MECANICO        ("mecanico",         "Mecanico (perfil)");

    /** Clave corta del recurso (ultimo segmento de la URL). */
    private final String key;

    /** Nombre legible del recurso (para la UI de Ajustes). */
    private final String displayName;

    ApiResource(String key, String displayName) {
        this.key = key;
        this.displayName = displayName;
    }

    /** @return clave corta del recurso, ej. {@code servicio} */
    public String getKey() {
        return key;
    }

    /** @return nombre legible del recurso */
    public String getDisplayName() {
        return displayName;
    }

    /**
     * Construye la URL absoluta del recurso usando la configuracion actual.
     *
     * @return URL completa, ej. {@code http://192.168.191.15:8080/api/servicio}
     */
    public String fullUrl() {
        return ApiConfig.getInstance().resolveEndpoint(key);
    }
}
