package com.lossantos.warehouse.config;

/**
 * Enumeracion de los recursos REST a los que el rol <b>Almacen</b> tiene
 * acceso.
 *
 * <p>El almacenista gestiona el inventario fisico del taller. Por eso solo se
 * incluyen los recursos relacionados con las refacciones, su abastecimiento y
 * su control de existencias:</p>
 *
 * <ul>
 *   <li>{@link #REPUESTO} — alta, edicion y consulta de refacciones.</li>
 *   <li>{@link #PROVEEDOR} — gestion de los proveedores que surten el taller.</li>
 *   <li>{@link #CATEGORIA} — catalogo de categorias de repuestos.</li>
 *   <li>{@link #MOVIMIENTO_INVENTARIO} — registro de entradas y salidas de stock.</li>
 *   <li>{@link #HISTORIAL_INVENTARIO} — consulta de auditoria de movimientos.</li>
 * </ul>
 *
 * <p>Recursos como {@code /api/servicio}, {@code /api/cliente},
 * {@code /api/pago}, {@code /api/facturacion} o {@code /api/mecanico} NO se
 * exponen aqui porque estan fuera de las responsabilidades del almacen.</p>
 *
 * @author Los Santos Customs - Equipo de Desarrollo
 * @version 1.0.0
 */
public enum ApiResource {

    /** Inventario de repuestos. */
    REPUESTO              ("repuesto",              "Repuestos (inventario)"),

    /** Proveedores de refacciones. */
    PROVEEDOR             ("proveedor",             "Proveedores"),

    /** Categorias de repuestos. */
    CATEGORIA             ("categoria",             "Categorias"),

    /** Movimientos de inventario (entradas y salidas). */
    MOVIMIENTO_INVENTARIO ("movimiento-inventario", "Movimientos de Inventario"),

    /** Historial de movimientos de inventario. */
    HISTORIAL_INVENTARIO  ("historial-inventario",  "Historial de Inventario");

    /** Clave corta del recurso (ultimo segmento de la URL). */
    private final String key;

    /** Nombre legible del recurso (para la UI de Ajustes). */
    private final String displayName;

    ApiResource(String key, String displayName) {
        this.key = key;
        this.displayName = displayName;
    }

    /** @return clave corta del recurso, ej. {@code repuesto} */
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
     * @return URL completa, ej. {@code http://192.168.191.15:8080/api/repuesto}
     */
    public String fullUrl() {
        return ApiConfig.getInstance().resolveEndpoint(key);
    }
}
