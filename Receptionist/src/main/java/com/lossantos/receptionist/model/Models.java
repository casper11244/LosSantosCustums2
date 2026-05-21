package com.lossantos.receptionist.model;

/**
 * Contenedor de los modelos de dominio del rol <b>Recepcionista</b>.
 *
 * <p>Cada modelo es un {@code record} inmutable que refleja la estructura de
 * los recursos de la API SantosCustoms relevantes para la recepcion. Los
 * nombres de los campos siguen los cuerpos JSON de la coleccion Postman.</p>
 *
 * @author Los Santos Customs - Equipo de Desarrollo
 * @version 1.0.0
 */
public final class Models {

    private Models() {
        // Clase contenedora, no instanciable
    }

    // ════════════════════════════════════════════════════════════════
    // CLIENTE  ->  cliente del taller
    // Endpoint: /api/clientes
    // ════════════════════════════════════════════════════════════════
    /**
     * Cliente registrado en el taller.
     *
     * @param idCliente identificador unico del cliente
     * @param nombre    nombre(s) del cliente
     * @param apellidoP apellido paterno
     * @param apellidoM apellido materno
     * @param rfc       RFC del cliente
     * @param telefono  telefono de contacto
     * @param correo    correo electronico
     * @param direccion direccion legible del cliente
     */
    public record Cliente(
            int idCliente,
            String nombre,
            String apellidoP,
            String apellidoM,
            String rfc,
            String telefono,
            String correo,
            String direccion
    ) {
        /** @return nombre completo del cliente */
        public String nombreCompleto() {
            return (nombre + " " + apellidoP + " " + apellidoM).trim();
        }
    }

    // ════════════════════════════════════════════════════════════════
    // VEHICULO  ->  vehiculo de un cliente
    // Endpoint: /api/vehiculos
    // ════════════════════════════════════════════════════════════════
    /**
     * Vehiculo registrado por un cliente.
     *
     * @param idVehiculo     identificador unico del vehiculo
     * @param idCliente      cliente propietario
     * @param clienteNombre  nombre legible del propietario
     * @param placas         placas del vehiculo
     * @param marca          marca del vehiculo
     * @param modelo         modelo del vehiculo
     * @param anio           anio del vehiculo
     * @param color          color del vehiculo
     * @param kilometraje    kilometraje actual
     */
    public record Vehiculo(
            int idVehiculo,
            int idCliente,
            String clienteNombre,
            String placas,
            String marca,
            String modelo,
            int anio,
            String color,
            int kilometraje
    ) {
        /** @return descripcion corta del vehiculo */
        public String descripcion() {
            return marca + " " + modelo + " " + anio;
        }
    }

    // ════════════════════════════════════════════════════════════════
    // CITA  ->  cita de un vehiculo en el taller
    // Endpoint: /api/cita
    // ════════════════════════════════════════════════════════════════
    /**
     * Cita agendada para un vehiculo.
     *
     * @param idCita             identificador unico de la cita
     * @param idVehiculo         vehiculo de la cita
     * @param vehiculoDescripcion descripcion legible del vehiculo
     * @param clienteNombre      nombre del cliente
     * @param fechaHora          fecha y hora de la cita
     * @param estadoCita         estado de la cita
     * @param motivoCancelacion  motivo si fue cancelada (puede ser null)
     */
    public record Cita(
            int idCita,
            int idVehiculo,
            String vehiculoDescripcion,
            String clienteNombre,
            String fechaHora,
            String estadoCita,
            String motivoCancelacion
    ) { }

    // ════════════════════════════════════════════════════════════════
    // SERVICIO  ->  servicio de taller (solo lectura para recepcion)
    // Endpoint: /api/servicio
    // ════════════════════════════════════════════════════════════════
    /**
     * Servicio de taller realizado sobre un vehiculo.
     *
     * @param idServicio          identificador unico del servicio
     * @param vehiculoDescripcion descripcion del vehiculo atendido
     * @param clienteNombre       nombre del cliente
     * @param tipoServicio        tipo de servicio
     * @param estadoServicio      estado actual del servicio
     * @param total               monto total del servicio
     * @param fechaRegistro       fecha de registro del servicio
     */
    public record Servicio(
            int idServicio,
            String vehiculoDescripcion,
            String clienteNombre,
            String tipoServicio,
            String estadoServicio,
            double total,
            String fechaRegistro
    ) { }

    // ════════════════════════════════════════════════════════════════
    // PAGO  ->  pago o abono a un servicio
    // Endpoint: /api/pago
    // ════════════════════════════════════════════════════════════════
    /**
     * Pago o abono registrado para un servicio.
     *
     * @param idPago      identificador unico del pago
     * @param idServicio  servicio al que se abona
     * @param clienteNombre nombre del cliente que paga
     * @param tipoPago    tipo de pago (contado, abono, etc.)
     * @param estadoPago  estado del pago
     * @param metodo      metodo de pago (efectivo, tarjeta, etc.)
     * @param monto       monto del pago
     * @param referencia  referencia del pago
     */
    public record Pago(
            int idPago,
            int idServicio,
            String clienteNombre,
            String tipoPago,
            String estadoPago,
            String metodo,
            double monto,
            String referencia
    ) { }

    // ════════════════════════════════════════════════════════════════
    // FACTURACION  ->  factura de un pago
    // Endpoint: /api/facturacion
    // ════════════════════════════════════════════════════════════════
    /**
     * Factura generada a partir de un pago.
     *
     * @param idFacturacion identificador unico de la factura
     * @param idPago        pago facturado
     * @param clienteNombre nombre del cliente facturado
     * @param rfcCliente    RFC del cliente
     * @param monto         monto facturado
     * @param fecha         fecha de la facturacion
     * @param taller        nombre del taller emisor
     */
    public record Facturacion(
            int idFacturacion,
            int idPago,
            String clienteNombre,
            String rfcCliente,
            double monto,
            String fecha,
            String taller
    ) { }
}
