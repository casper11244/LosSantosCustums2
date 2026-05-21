package com.lossantos.workshopmanager.config;

/**
 * Catalogo de todos los recursos REST que expone la API SantosCustoms.
 *
 * Cada recurso conoce:
 *  - su clave de ruta (segmento que va despues de /api/)
 *  - un nombre legible para mostrarlo en la interfaz
 *
 * Se basa directamente en el indice de endpoints del POSTMAN_COLLECTION.
 * El apartado de Ajustes itera este enum para permitir override manual de URLs.
 */
public enum ApiResource {

    AUTENTICACION       ("autenticacion",         "Autenticacion"),
    ROL                 ("rol",                   "Roles"),
    PUESTO              ("puesto",                 "Puestos"),
    DIRECCION           ("direccion",              "Direcciones"),
    CLIENTES            ("clientes",               "Clientes"),
    VEHICULOS           ("vehiculos",              "Vehiculos"),
    CITA                ("cita",                   "Citas"),
    SERVICIO            ("servicio",               "Servicios"),
    DETALLE_SERVICIO    ("detalle-servicio",       "Detalle Servicio"),
    DETALLE_REPUESTO    ("detalle-repuesto",       "Detalle Repuesto"),
    REPUESTO            ("repuesto",               "Repuestos"),
    PROVEEDOR           ("proveedor",              "Proveedores"),
    CATEGORIA           ("categoria",              "Categorias"),
    MOVIMIENTO_INV      ("movimiento-inventario",  "Movimiento Inventario"),
    HISTORIAL_INV       ("historial-inventario",   "Historial Inventario"),
    PAGO                ("pago",                   "Pagos"),
    FACTURACION         ("facturacion",            "Facturacion"),
    EMPLEADO            ("empleado",               "Empleados"),
    MECANICO            ("mecanico",               "Mecanicos"),
    TALLER              ("taller",                 "Talleres"),
    HISTORIAL_VEHICULO  ("historial-vehiculo",     "Historial Vehiculo"),
    TIPO_SERVICIO       ("tipo-servicio",          "Cat: Tipo Servicio"),
    ESTADO_SERVICIO     ("estado-servicio",        "Cat: Estado Servicio"),
    ESTADO_CITA         ("estado-cita",            "Cat: Estado Cita"),
    TIPO_PAGO           ("tipo-pago",              "Cat: Tipo Pago"),
    ESTADO_PAGO         ("estado-pago",            "Cat: Estado Pago"),
    METODO              ("metodo",                 "Cat: Metodo Pago"),
    MARCA               ("marca",                  "Cat: Marca"),
    MODELO              ("modelo",                 "Cat: Modelo"),
    VERSION_MODELO      ("version-modelo",         "Cat: Version Modelo"),
    ESTADO              ("estado",                 "Cat: Estado"),
    MUNICIPIO           ("municipio",              "Cat: Municipio"),
    PAIS                ("pais",                   "Cat: Pais");

    private final String key;
    private final String displayName;

    ApiResource(String key, String displayName) {
        this.key = key;
        this.displayName = displayName;
    }

    public String getKey() {
        return key;
    }

    public String getDisplayName() {
        return displayName;
    }

    @Override
    public String toString() {
        return displayName;
    }
}
