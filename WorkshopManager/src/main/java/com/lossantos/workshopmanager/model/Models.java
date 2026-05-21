package com.lossantos.workshopmanager.model;

/**
 * Modelos de dominio (DTOs) de WorkshopManager.
 *
 * Cada record refleja la estructura de las respuestas JSON descritas en
 * POSTMAN_COLLECTION. Por ahora la interfaz se alimenta de datos de muestra
 * (ver com.lossantos.workshopmanager.service.MockDataProvider), pero estos
 * modelos quedan listos para deserializar directamente con Jackson cuando
 * se conecte la API real.
 *
 * Se agrupan aqui por brevedad; cada uno es publico para uso en toda la app.
 */
public final class Models {

    private Models() { }

    // ===================================================================
    //  CLIENTE  -> /api/clientes
    // ===================================================================
    public record Cliente(
            int idCliente,
            String nombre,
            String apellidoP,
            String apellidoM,
            String rfc,
            String telefono,
            String correo,
            Integer idDireccion,
            Integer idAutenticacion) {

        public String nombreCompleto() {
            return (nombre + " " + apellidoP + " " + apellidoM).trim();
        }
    }

    // ===================================================================
    //  VEHICULO  -> /api/vehiculos
    // ===================================================================
    public record Vehiculo(
            int idVehiculo,
            int idCliente,
            String clienteNombre,
            Integer idVersion,
            String marca,
            String modelo,
            String placas,
            int anio,
            String color,
            int kilometraje) { }

    // ===================================================================
    //  CITA  -> /api/cita
    // ===================================================================
    public record Cita(
            int idCita,
            int idVehiculo,
            String vehiculoDescripcion,
            String fechaHora,
            String motivoCancelacion,
            String estadoCita,
            int idTaller) { }

    // ===================================================================
    //  SERVICIO  -> /api/servicio
    // ===================================================================
    public record Servicio(
            int idServicio,
            int idCita,
            String tipoServicio,
            String mecanico,
            String estadoServicio,
            double precioAplicado,
            String fechaRegistro,
            String fechaEntrega,
            String observaciones) { }

    // ===================================================================
    //  REPUESTO  -> /api/repuesto
    // ===================================================================
    public record Repuesto(
            int idRepuesto,
            String nombre,
            String marca,
            double precioUnitario,
            int stock,
            int minStock,
            String codigoFabricante,
            String proveedor) {

        public boolean bajoStock() {
            return stock <= minStock;
        }
    }

    // ===================================================================
    //  PROVEEDOR  -> /api/proveedor
    // ===================================================================
    public record Proveedor(
            int idProveedor,
            String nombre,
            String contacto,
            String telefono,
            String correo) { }

    // ===================================================================
    //  PAGO  -> /api/pago
    // ===================================================================
    public record Pago(
            int idPago,
            int idServicio,
            String tipoPago,
            String estadoPago,
            String metodo,
            double monto,
            String referencia) { }

    // ===================================================================
    //  FACTURACION DETALLADA  -> /api/facturacion/detalle
    // ===================================================================
    public record Facturacion(
            int idFacturacion,
            int idPago,
            double montoPago,
            String fechaPago,
            String clienteNombre,
            String rfcCliente,
            String tallerNombre,
            String rfcTaller,
            String regimenFiscal) { }

    // ===================================================================
    //  EMPLEADO  -> /api/empleado
    // ===================================================================
    public record Empleado(
            int idEmpleado,
            String nombre,
            String apellidoP,
            String apellidoM,
            String curp,
            String rfc,
            String telefono,
            String fechaContratacion,
            double salarioMensual,
            String rol,
            String puesto) {

        public String nombreCompleto() {
            return (nombre + " " + apellidoP + " " + apellidoM).trim();
        }
    }

    // ===================================================================
    //  MECANICO  -> /api/mecanico
    // ===================================================================
    public record Mecanico(
            int idMecanico,
            int idEmpleado,
            String empleadoNombre,
            String especialidad,
            String certificaciones,
            boolean disponible) { }

    // ===================================================================
    //  TALLER  -> /api/taller
    // ===================================================================
    public record Taller(
            int idTaller,
            String nombre,
            String rfc,
            String regimenFiscal,
            String direccion) { }

    // ===================================================================
    //  ENTRADA DE CATALOGO simple (marca, modelo, estado, etc.)
    // ===================================================================
    public record CatalogoItem(
            String id,
            String nombre) { }
}
