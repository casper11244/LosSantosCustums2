package com.lossantos.receptionist.model;

import java.util.List;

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
            String direccion,
            Integer idDireccion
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
            int kilometraje,
            Integer idVersion
    ) {
        /** @return descripcion corta del vehiculo */
        public String descripcion() {
            return marca + " " + modelo + " " + anio;
        }
    }



    // ════════════════════════════════════════════════════════════════
    // CATALOGOS DE VEHICULOS
    // Endpoints: /api/marca, /api/modelo, /api/categoria
    // ════════════════════════════════════════════════════════════════

    public record Marca(
            int idMarca,
            String nombre
    ) {
        @Override public String toString() { return nombre; }
    }

    public record Categoria(
            int idCategoria,
            String nombre
    ) {
        @Override public String toString() { return nombre; }
    }

    public record Modelo(
            int idModelo,
            String nombre,
            int idMarca,
            String marca,
            int idCategoria,
            String categoria
    ) {
        public String descripcion() {
            String prefijo = marca == null || marca.isBlank() ? "" : marca + " ";
            String sufijo = categoria == null || categoria.isBlank() ? "" : " (" + categoria + ")";
            return (prefijo + nombre + sufijo).trim();
        }
    }

    /** Version de modelo (GET /api/version-modelo) para alta de vehiculos. */
    public record VersionModelo(int idVersion, String etiqueta) {
        @Override
        public String toString() {
            return etiqueta == null || etiqueta.isBlank()
                    ? String.valueOf(idVersion) : etiqueta;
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
            String motivoCancelacion,
            Integer idEstadoCita,
            Integer idTaller,
            String tallerNombre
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
            String fechaRegistro,
            Integer idCita,
            Integer idTipoServicio,
            Integer idMecanico,
            Integer idEstadoServicio,
            String mecanicoNombre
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
            Integer idTipoPago,
            String tipoPago,
            Integer idEstadoPago,
            String estadoPago,
            Integer idMetodo,
            String metodo,
            double monto,
            String referencia
    ) { }

    // ════════════════════════════════════════════════════════════════
    // CATALOGO  ->  tipo-pago, estado-pago, metodo, etc.
    // ════════════════════════════════════════════════════════════════
    /**
     * Entrada de catalogo con id numerico y nombre legible.
     */
    public record CatalogoItem(int id, String nombre) {
        @Override
        public String toString() {
            return nombre == null || nombre.isBlank() ? String.valueOf(id) : nombre;
        }
    }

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
            Integer idCliente,
            String clienteNombre,
            String rfcCliente,
            double monto,
            String fecha,
            String taller
    ) { }

    // ════════════════════════════════════════════════════════════════
    // DETALLE FACTURA PARA IMPRESION  ->  /api/facturacion/detalleFact/{idCliente}
    // ════════════════════════════════════════════════════════════════
    public record DetalleFacturaCompleta(
            int idFacturacion,
            FacturaCliente cliente,
            FacturaPago pago,
            FacturaTaller taller,
            List<FacturaLineaRepuesto> detallesRepuesto,
            List<FacturaLineaServicio> detallesServicio
    ) { }

    public record FacturaCliente(
            String nombre,
            String apellidoP,
            String apellidoM,
            String rfc,
            String correo,
            String telefono
    ) {
        public String nombreCompleto() {
            return (safe(nombre) + " " + safe(apellidoP) + " " + safe(apellidoM)).trim();
        }

        private static String safe(String s) {
            return s == null ? "" : s.trim();
        }
    }

    public record FacturaPago(int idPago, String fecha, double monto) { }

    public record FacturaTaller(String nombre, String rfc) { }

    public record FacturaLineaRepuesto(
            int cantidad,
            String nombre,
            double precioUnitario,
            Double subtotal
    ) {
        public double subtotalCalculado() {
            if (subtotal != null) return subtotal;
            return cantidad * precioUnitario;
        }
    }

    public record FacturaLineaServicio(
            int cantidad,
            String concepto,
            double precioUnitario,
            Double subtotal
    ) {
        public double subtotalCalculado() {
            if (subtotal != null) return subtotal;
            return cantidad * precioUnitario;
        }
    }

    // ════════════════════════════════════════════════════════════════
    // MECANICO  ->  disponibilidad para asignar o informar al cliente
    // Endpoint: /api/mecanico
    // ════════════════════════════════════════════════════════════════
    /**
     * Mecanico registrado en el taller.
     *
     * @param idMecanico     identificador del mecanico
     * @param nombreCompleto nombre del empleado mecanico
     * @param especialidad   especialidad principal
     * @param certificaciones certificaciones registradas
     * @param disponible     disponibilidad actual
     */
    public record Mecanico(
            int idMecanico,
            String nombreCompleto,
            String especialidad,
            String certificaciones,
            boolean disponible,
            Integer idEmpleado
    ) {
        /** @return texto legible de disponibilidad */
        public String disponibilidadTexto() {
            return disponible ? "Disponible" : "No disponible";
        }
    }

    // ════════════════════════════════════════════════════════════════
    // REPUESTO  ->  inventario visible para recepcion
    // Endpoint: /api/repuesto
    // ════════════════════════════════════════════════════════════════
    /**
     * Repuesto de inventario.
     *
     * @param idRepuesto       identificador del repuesto
     * @param nombre           nombre del repuesto
     * @param marca            marca comercial
     * @param precioUnitario   precio de venta o referencia
     * @param stock            existencias actuales
     * @param minStock         stock minimo recomendado
     * @param codigoFabricante codigo del fabricante
     * @param proveedor        proveedor asociado
     */
    public record Repuesto(
            int idRepuesto,
            String nombre,
            String marca,
            double precioUnitario,
            int stock,
            int minStock,
            String codigoFabricante,
            String proveedor,
            Integer idProveedor
    ) {
        /** @return estado de inventario para mostrarse en recepcion */
        public String estadoStock() {
            if (stock <= 0) {
                return "Agotado";
            }
            return stock <= minStock ? "Stock bajo" : "Disponible";
        }
    }

    // ════════════════════════════════════════════════════════════════
    // TALLER  ->  sucursales / puntos de atencion
    // Endpoint: /api/taller
    // ════════════════════════════════════════════════════════════════
    /**
     * Taller o sucursal de atencion.
     *
     * @param idTaller      identificador del taller
     * @param nombre        nombre comercial
     * @param rfc           RFC del taller
     * @param regimenFiscal regimen fiscal
     * @param direccion     direccion legible
     */
    public record Taller(
            int idTaller,
            String nombre,
            String rfc,
            String regimenFiscal,
            String direccion,
            Integer idDireccion
    ) { }

    // ════════════════════════════════════════════════════════════════
    // HISTORIAL VEHICULO  ->  historial de servicios por auto
    // Endpoint: /api/historial-vehiculo
    // ════════════════════════════════════════════════════════════════
    /**
     * Registro de historial de servicio de un vehiculo.
     *
     * @param idHistorial          identificador del registro
     * @param vehiculoDescripcion  vehiculo atendido
     * @param clienteNombre        propietario del vehiculo
     * @param tipoServicio         tipo de servicio realizado
     * @param estadoServicio       estado del servicio
     * @param fechaServicio        fecha del servicio
     * @param observaciones        observaciones principales
     */
    public record HistorialVehiculo(
            int idHistorial,
            String vehiculoDescripcion,
            String clienteNombre,
            String tipoServicio,
            String estadoServicio,
            String fechaServicio,
            String observaciones
    ) { }

    // ════════════════════════════════════════════════════════════════
    // ROL / AUTENTICACION
    // ════════════════════════════════════════════════════════════════

    /** Rol de acceso (GET /api/rol). */
    public record Rol(String idRol, String nombre) {
        @Override
        public String toString() {
            return nombre != null && !nombre.isBlank() ? nombre : idRol;
        }
    }

    /** Cuenta de acceso (GET /api/autenticacion). */
    public record Autenticacion(int idAutenticacion, String email, String idRol) { }

}
