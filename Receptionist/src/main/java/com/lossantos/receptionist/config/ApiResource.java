package com.lossantos.receptionist.config;

/**
 * Enumeracion de los recursos REST a los que el rol <b>Recepcionista</b>
 * tiene acceso.
 *
 * <p>El recepcionista es la cara del taller: atiende al cliente, registra su
 * vehiculo, agenda las citas y gestiona los cobros. Por eso solo se incluyen
 * los recursos relacionados con esa atencion:</p>
 *
 * <ul>
 *   <li>{@link #CLIENTE} — alta, edicion y consulta de clientes.</li>
 *   <li>{@link #VEHICULO} — registro de los vehiculos de los clientes.</li>
 *   <li>{@link #CITA} — agenda de citas del taller.</li>
 *   <li>{@link #SERVICIO} — consulta de los servicios (para conocer el cobro).</li>
 *   <li>{@link #PAGO} — registro de pagos y abonos.</li>
 *   <li>{@link #FACTURACION} — generacion y consulta de facturas.</li>
 * </ul>
 *
 * <p>Recursos como {@code /api/detalle-servicio}, {@code /api/repuesto},
 * {@code /api/proveedor}, {@code /api/movimiento-inventario} o
 * {@code /api/empleado} NO se exponen aqui porque estan fuera de las
 * responsabilidades de la recepcion.</p>
 *
 * @author Los Santos Customs - Equipo de Desarrollo
 * @version 1.0.0
 */
public enum ApiResource {

    /** Clientes del taller. */
    CLIENTE     ("clientes",    "Clientes"),

    /** Vehiculos de los clientes. */
    VEHICULO    ("vehiculos",   "Vehiculos"),

    /** Citas agendadas. */
    CITA        ("cita",        "Citas"),

    /** Servicios del taller (consulta). */
    SERVICIO    ("servicio",    "Servicios"),

    /** Pagos de los servicios. */
    PAGO        ("pago",        "Pagos"),

    /** Facturacion de los pagos. */
    FACTURACION ("facturacion", "Facturacion");

    /** Clave corta del recurso (ultimo segmento de la URL). */
    private final String key;

    /** Nombre legible del recurso (para la UI de Ajustes). */
    private final String displayName;

    ApiResource(String key, String displayName) {
        this.key = key;
        this.displayName = displayName;
    }

    /** @return clave corta del recurso, ej. {@code clientes} */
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
     * @return URL completa, ej. {@code http://192.168.191.15:8080/api/clientes}
     */
    public String fullUrl() {
        return ApiConfig.getInstance().resolveEndpoint(key);
    }
}
