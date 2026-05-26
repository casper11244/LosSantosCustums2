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
    VEHICULO    ("vehiculo",    "Vehiculos"),

    /** Citas agendadas. */
    CITA        ("cita",        "Citas"),

    /** Servicios del taller (consulta). */
    SERVICIO    ("servicio",    "Servicios"),

    /** Pagos de los servicios. */
    PAGO        ("pago",        "Pagos"),

    /** Catalogo: tipo de pago (efectivo, tarjeta, etc.). */
    TIPO_PAGO   ("tipo-pago",   "Tipos de Pago"),

    /** Catalogo: estado del pago (pagado, pendiente, etc.). */
    ESTADO_PAGO ("estado-pago", "Estados de Pago"),

    /** Catalogo: metodo de pago (transferencia, deposito, etc.). */
    METODO      ("metodo",      "Metodos de Pago"),

    /** Facturacion de los pagos. */
    FACTURACION ("facturacion", "Facturacion"),

    /** Mecanicos disponibles para asignacion e informacion al cliente. */
    MECANICO    ("mecanico", "Mecanicos"),

    /** Repuestos de inventario para consulta de disponibilidad. */
    REPUESTO    ("repuesto", "Inventario"),

    /** Talleres o sucursales disponibles. */
    TALLER      ("taller", "Talleres"),

    /** Historial de servicios de vehiculos. */
    HISTORIAL_VEHICULO ("historial-vehiculo", "Historial Vehiculo"),

    /** Catalogo de marcas de vehiculos. */
    MARCA       ("marca",      "Marcas"),

    /** Catalogo de modelos de vehiculos. */
    MODELO      ("modelo",     "Modelos"),

    /** Catalogo de categorias de vehiculos. */
    CATEGORIA   ("categoria",  "Categorias"),

    /** Versiones de modelo (alta de vehiculos). */
    VERSION_MODELO ("version-modelo", "Versiones de Modelo"),

    /** Direcciones postales. */
    DIRECCION   ("direccion",   "Direcciones"),

    /** Catalogo: estado de cita. */
    ESTADO_CITA ("estado-cita", "Estados de Cita"),

    /** Catalogo: tipo de servicio. */
    TIPO_SERVICIO ("tipo-servicio", "Tipos de Servicio"),

    /** Catalogo: estado de servicio. */
    ESTADO_SERVICIO ("estado-servicio", "Estados de Servicio"),

    /** Empleados (nombre de mecanicos). */
    EMPLEADO    ("empleado",    "Empleados"),

    /** Proveedores de repuestos. */
    PROVEEDOR   ("proveedor",   "Proveedores"),

    /** Cuentas de acceso al sistema. */
    AUTENTICACION ("autenticacion", "Autenticacion"),

    /** Roles de usuario (admin, cliente, mecanico, ...). */
    ROL           ("rol",           "Roles");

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
