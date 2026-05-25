package com.lossantos.workshopmanager.model;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * Modelos de dominio (DTOs) de WorkshopManager.
 *
 * Cada record refleja la estructura de las respuestas JSON descritas en
 * POSTMAN-JSON. Se usan @JsonAlias para tolerar tanto camelCase como
 * snake_case, porque la API puede devolver cualquiera de los dos.
 *
 * Los IDs de llaves foraneas (idCliente, idTaller, etc.) se incluyen para
 * poder precargar los formularios de edicion correctamente.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public final class Models {

    private Models() { }

    // ===================================================================
    //  CLIENTE  -> /api/clientes
    // ===================================================================
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Cliente(
            @JsonAlias({"id_cliente", "idCliente", "id"}) int idCliente,
            String nombre,
            @JsonAlias({"apellido_p", "apellidoP"}) String apellidoP,
            @JsonAlias({"apellido_m", "apellidoM"}) String apellidoM,
            String rfc,
            String telefono,
            String correo,
            @JsonAlias({"id_direccion", "idDireccion"}) Integer idDireccion,
            @JsonAlias({"id_autenticacion", "idAutenticacion"}) Integer idAutenticacion) {

        public String nombreCompleto() {
            return safe(nombre) + " " + safe(apellidoP) + " " + safe(apellidoM);
        }
    }

    // ===================================================================
    //  VEHICULO  -> /api/vehiculo
    // ===================================================================
    @JsonIgnoreProperties(ignoreUnknown = true)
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
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Cita(
            @JsonAlias({"id_cita", "idCita", "id"}) int idCita,
            @JsonAlias({"id_vehiculo", "idVehiculo"}) int idVehiculo,
            @JsonAlias({"vehiculo_descripcion", "vehiculoDescripcion"}) String vehiculoDescripcion,
            @JsonAlias({"fecha_hora", "fechaHora"}) String fechaHora,
            @JsonAlias({"motivo_cancelacion", "motivoCancelacion"}) String motivoCancelacion,
            @JsonAlias({"estado_cita", "estadoCita"}) String estadoCita,
            @JsonAlias({"id_estado_cita", "idEstadoCita"}) Integer idEstadoCita,
            @JsonAlias({"id_taller", "idTaller"}) int idTaller) { }

    // ===================================================================
    //  SERVICIO  -> /api/servicio
    //  GET devuelve mecanico anidado; POST/PATCH usan idMecanico plano.
    // ===================================================================
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record ServicioMecanicoRef(
            @JsonAlias({"id_mecanico", "idMecanico"}) int idMecanico,
            @JsonAlias({"nombre_completo", "nombreCompleto"}) String nombreCompleto) { }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Servicio(
            @JsonAlias({"id_servicio", "idServicio", "id"}) int idServicio,
            @JsonAlias({"id_cita", "idCita"}) int idCita,
            @JsonAlias({"id_tipo_servicio", "idTipoServicio"}) Integer idTipoServicio,
            ServicioMecanicoRef mecanico,
            @JsonAlias({"id_estado_servicio", "idEstadoServicio"}) Integer idEstadoServicio,
            @JsonAlias({"precio_aplicado", "precioAplicado"}) double precioAplicado,
            @JsonAlias({"fecha_registro", "fechaRegistro"}) String fechaRegistro,
            @JsonAlias({"fecha_entrega", "fechaEntrega"}) String fechaEntrega,
            String observaciones,
            @JsonAlias({"id_taller", "idTaller"}) Integer idTaller) {

        /** Id del mecanico (desde el objeto anidado del GET). */
        public Integer idMecanico() {
            return mecanico == null ? null : mecanico.idMecanico();
        }

        /** Nombre legible del mecanico (desde el objeto anidado del GET). */
        public String nombreMecanico() {
            if (mecanico == null || mecanico.nombreCompleto() == null) {
                return null;
            }
            String nombre = mecanico.nombreCompleto().trim();
            return nombre.isEmpty() ? null : nombre;
        }
    }

    // ===================================================================
    //  REPUESTO  -> /api/repuesto
    // ===================================================================
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Repuesto(
            @JsonAlias({"id_repuesto", "idRepuesto", "id"}) int idRepuesto,
            String nombre,
            String marca,
            @JsonAlias({"precio_unitario", "precioUnitario"}) double precioUnitario,
            int stock,
            @JsonAlias({"min_stock", "minStock"}) int minStock,
            @JsonAlias({"codigo_fabricante", "codigoFabricante"}) String codigoFabricante,
            String proveedor,
            @JsonAlias({"id_proveedor", "idProveedor"}) Integer idProveedor,
            @JsonAlias({"id_taller", "idTaller"}) Integer idTaller) {

        public boolean bajoStock() {
            return stock <= minStock;
        }
    }

    // ===================================================================
    //  PROVEEDOR  -> /api/proveedor
    // ===================================================================
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Proveedor(
            @JsonAlias({"id_proveedor", "idProveedor", "id"}) int idProveedor,
            @JsonAlias({"nombre", "nombre_empresa", "nombreEmpresa"}) String nombre,
            String contacto,
            String telefono,
            @JsonAlias({"correo", "email"}) String correo,
            @JsonAlias({"id_taller", "idTaller"}) Integer idTaller) { }

    // ===================================================================
    //  PAGO  -> /api/pago
    // ===================================================================
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Pago(
            @JsonAlias({"id_pago", "idPago", "id"}) int idPago,
            @JsonAlias({"id_servicio", "idServicio"}) int idServicio,
            @JsonAlias({"tipo_pago", "tipoPago"}) String tipoPago,
            @JsonAlias({"id_tipo_pago", "idTipoPago"}) Integer idTipoPago,
            @JsonAlias({"estado_pago", "estadoPago"}) String estadoPago,
            @JsonAlias({"id_estado_pago", "idEstadoPago"}) Integer idEstadoPago,
            @JsonAlias({"metodo", "metodo_pago", "metodoPago"}) String metodo,
            @JsonAlias({"id_metodo", "idMetodo"}) Integer idMetodo,
            double monto,
            String fecha,
            String referencia) { }

    // ===================================================================
    //  FACTURACION DETALLADA  -> /api/facturacion/detalle
    // ===================================================================
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Facturacion(
            @JsonAlias({"id_facturacion", "idFacturacion", "id"}) int idFacturacion,
            @JsonAlias({"id_pago", "idPago"}) int idPago,
            @JsonAlias({"monto_pago", "montoPago"}) double montoPago,
            @JsonAlias({"fecha_pago", "fechaPago"}) String fechaPago,
            @JsonAlias({"cliente_nombre", "clienteNombre"}) String clienteNombre,
            @JsonAlias({"id_cliente", "idCliente"}) Integer idCliente,
            @JsonAlias({"rfc_cliente", "rfcCliente"}) String rfcCliente,
            @JsonAlias({"taller_nombre", "tallerNombre"}) String tallerNombre,
            @JsonAlias({"id_taller", "idTaller"}) Integer idTaller,
            @JsonAlias({"rfc_taller", "rfcTaller"}) String rfcTaller,
            @JsonAlias({"regimen_fiscal", "regimenFiscal"}) String regimenFiscal) { }

    // ===================================================================
    //  AUTENTICACION  -> /api/autenticacion
    // ===================================================================
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Autenticacion(
            @JsonAlias({"id_autenticacion", "idAutenticacion", "id"}) int idAutenticacion,
            String email,
            @JsonAlias({"id_rol", "idRol"}) String idRol) { }

    // ===================================================================
    //  EMPLEADO  -> /api/empleado
    // ===================================================================
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Empleado(
            @JsonAlias({"id_empleado", "idEmpleado", "id"}) int idEmpleado,
            String nombre,
            @JsonAlias({"apellido_p", "apellidoP"}) String apellidoP,
            @JsonAlias({"apellido_m", "apellidoM"}) String apellidoM,
            String curp,
            String rfc,
            String telefono,
            @JsonAlias({"id_autenticacion", "idAutenticacion"}) Integer idAutenticacion,
            @JsonAlias({"fecha_contratacion", "fechaContratacion"}) String fechaContratacion,
            @JsonAlias({"salario_mensual", "salarioMensual"}) double salarioMensual,
            String rol,
            String puesto,
            @JsonAlias({"id_puesto", "idPuesto"}) Integer idPuesto,
            @JsonAlias({"id_taller", "idTaller"}) Integer idTaller) {

        public String nombreCompleto() {
            return safe(nombre) + " " + safe(apellidoP) + " " + safe(apellidoM);
        }
    }

    // ===================================================================
    //  MECANICO  -> /api/mecanico
    // ===================================================================
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record MecanicoEmpleadoRef(
            @JsonAlias({"id_empleado", "idEmpleado"}) Integer idEmpleado,
            @JsonAlias({"nombre_completo", "nombreCompleto", "empleadoNombre"}) String nombreCompleto) { }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Mecanico(
            @JsonAlias({"id_mecanico", "idMecanico", "id"}) int idMecanico,
            @JsonAlias({"id_empleado", "idEmpleado"}) int idEmpleado,
            @JsonAlias({"empleado_nombre", "empleadoNombre"}) String empleadoNombre,
            @JsonAlias({"nombre_completo", "nombreCompleto"}) String nombreCompleto,
            MecanicoEmpleadoRef empleado,
            String especialidad,
            String certificaciones,
            Boolean disponible) {

        public boolean disponibleSafe() {
            return disponible != null && disponible;
        }
    }

    // ===================================================================
    //  DIRECCION  -> /api/direccion
    // ===================================================================
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Direccion(
            @JsonAlias({"id_direccion", "idDireccion", "id"}) int idDireccion,
            String calle,
            @JsonAlias({"numero_ext", "numeroExt"}) String numeroExt,
            @JsonAlias({"numero_int", "numeroInt"}) String numeroInt,
            String colonia,
            String municipio,
            String estado,
            String cp) {

        public String etiqueta() {
            StringBuilder sb = new StringBuilder();
            appendPart(sb, calle);
            appendPart(sb, numeroExt);
            appendPart(sb, colonia);
            appendPart(sb, municipio);
            appendPart(sb, estado);
            if (cp != null && !cp.isBlank()) {
                if (!sb.isEmpty()) {
                    sb.append(", ");
                }
                sb.append("CP ").append(cp.trim());
            }
            return sb.isEmpty() ? "Direccion #" + idDireccion : sb.toString();
        }

        private static void appendPart(StringBuilder sb, String part) {
            if (part == null || part.isBlank()) {
                return;
            }
            if (!sb.isEmpty()) {
                sb.append(", ");
            }
            sb.append(part.trim());
        }
    }

    // ===================================================================
    //  TALLER  -> /api/taller
    // ===================================================================
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Taller(
            @JsonAlias({"id_taller", "idTaller", "id"}) int idTaller,
            String nombre,
            String rfc,
            @JsonAlias({"regimen_fiscal", "regimenFiscal"}) String regimenFiscal,
            String direccion,
            @JsonAlias({"id_direccion", "idDireccion"}) Integer idDireccion) { }

    // ===================================================================
    //  ENTRADA DE CATALOGO simple (marca, modelo, estado, etc.)
    // ===================================================================
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record CatalogoItem(String id, String nombre) { }

    // ---- util interno ----
    private static String safe(String s) {
        return s == null ? "" : s.trim();
    }
}
