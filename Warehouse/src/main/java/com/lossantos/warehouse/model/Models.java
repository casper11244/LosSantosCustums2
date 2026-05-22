package com.lossantos.warehouse.model;

/**
 * Contenedor de los modelos de dominio del rol <b>Almacen</b>.
 *
 * <p>Cada modelo es un {@code record} inmutable que refleja la estructura de
 * los recursos de la API SantosCustoms relevantes para el almacen. Los
 * nombres de los campos siguen los cuerpos JSON de la coleccion Postman.</p>
 *
 * @author Los Santos Customs - Equipo de Desarrollo
 * @version 2.0.0
 */
public final class Models {

    private Models() {
        // Clase contenedora, no instanciable
    }

    // ════════════════════════════════════════════════════════════════
    // REPUESTO  ->  refaccion del inventario
    // Endpoint: /api/repuesto
    // ════════════════════════════════════════════════════════════════
    /**
     * Repuesto registrado en el inventario del taller.
     *
     * @param idRepuesto       identificador unico del repuesto
     * @param nombre           nombre del repuesto
     * @param marca            marca del repuesto
     * @param precioUnitario   precio por unidad
     * @param stock            unidades disponibles en inventario
     * @param codigoFabricante codigo del fabricante
     * @param idProveedor      proveedor que surte el repuesto
     * @param proveedorNombre  nombre legible del proveedor
     * @param idCategoria      categoria a la que pertenece
     * @param categoriaNombre  nombre legible de la categoria
     * @param minStock         stock minimo antes de alertar
     * @param idTaller         taller dueno del registro
     */
    public record Repuesto(
            int idRepuesto,
            String nombre,
            String marca,
            double precioUnitario,
            int stock,
            String codigoFabricante,
            int idProveedor,
            String proveedorNombre,
            int idCategoria,
            String categoriaNombre,
            int minStock,
            int idTaller
    ) { }

    // ════════════════════════════════════════════════════════════════
    // PROVEEDOR  ->  quien surte las refacciones
    // Endpoint: /api/proveedor
    // ════════════════════════════════════════════════════════════════
    /**
     * Proveedor de refacciones del taller.
     *
     * @param idProveedor   identificador unico del proveedor
     * @param nombre        razon social o nombre del proveedor
     * @param contacto      persona de contacto
     * @param telefono      telefono de contacto
     * @param correo        correo electronico
     * @param idTaller      taller dueno del registro
     */
    public record Proveedor(
            int idProveedor,
            String nombre,
            String contacto,
            String telefono,
            String correo,
            int idTaller
    ) { }

    // ════════════════════════════════════════════════════════════════
    // CATEGORIA  ->  catalogo de tipos de repuesto
    // Endpoint: /api/categoria
    // ════════════════════════════════════════════════════════════════
    /**
     * Categoria de repuestos (catalogo simple).
     *
     * @param idCategoria    identificador unico de la categoria
     * @param nombre         nombre de la categoria
     * @param totalRepuestos cantidad de repuestos en esta categoria
     */
    public record Categoria(
            int idCategoria,
            String nombre,
            int totalRepuestos
    ) { }

    // ════════════════════════════════════════════════════════════════
    // MOVIMIENTO INVENTARIO  ->  entrada o salida de stock
    // Endpoint: /api/movimiento-inventario
    // ════════════════════════════════════════════════════════════════
    /**
     * Movimiento de inventario (entrada o salida de stock).
     *
     * @param idMovimiento   identificador unico del movimiento
     * @param idRepuesto     repuesto afectado
     * @param repuestoNombre nombre legible del repuesto
     * @param cantidad       cantidad movida (positiva entrada, negativa salida)
     * @param tipoMovimiento tipo de movimiento ({@code entrada} o {@code salida})
     * @param motivo         motivo o descripcion del movimiento
     * @param fecha          fecha del movimiento
     * @param idTaller       taller dueno del registro
     */
    public record MovimientoInventario(
            int idMovimiento,
            int idRepuesto,
            String repuestoNombre,
            int cantidad,
            String tipoMovimiento,
            String motivo,
            String fecha,
            int idTaller
    ) { }

    // ════════════════════════════════════════════════════════════════
    // HISTORIAL INVENTARIO  ->  auditoria de movimientos
    // Endpoint: /api/historial-inventario
    // ════════════════════════════════════════════════════════════════
    /**
     * Registro del historial de inventario (auditoria).
     *
     * @param idHistorial     identificador unico del registro
     * @param repuestoNombre  nombre del repuesto afectado
     * @param tipoMovimiento  tipo de movimiento aplicado
     * @param cantidad        cantidad movida
     * @param stockResultante stock que quedo tras el movimiento
     * @param fecha           fecha y hora del registro
     */
    public record HistorialInventario(
            int idHistorial,
            String repuestoNombre,
            String tipoMovimiento,
            int cantidad,
            int stockResultante,
            String fecha
    ) { }
}
