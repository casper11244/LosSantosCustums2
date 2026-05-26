package com.lossantos.mechanic.model;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * Modelos de datos (DTOs) usados por la interfaz del Mecanico.
 *
 * <p>Solo se declaran las entidades que el rol <b>Mecanico</b> necesita
 * para operar. Otras entidades del sistema (Pagos, Facturacion,
 * Proveedores, Clientes con datos fiscales, etc.) NO se incluyen porque
 * estan fuera del alcance de este rol.</p>
 *
 * <p>Se modelan como {@code record} inmutables siguiendo la convencion del
 * documento de arquitectura (Models.java -> Models.Cliente, etc.).</p>
 *
 * @author Los Santos Customs - Equipo de Desarrollo
 * @version 1.0.0
 */
public final class Models {

    private Models() {
        // Clase contenedora, no instanciable
    }

    // ════════════════════════════════════════════════════════════════
    // SERVICIO  ->  el trabajo asignado al mecanico
    // Endpoint: /api/servicio
    // ════════════════════════════════════════════════════════════════
    /**
     * Referencia anidada al mecanico dentro de un servicio.
     *
     * <p>El endpoint {@code GET /api/servicio} devuelve el mecanico como un
     * objeto anidado ({@code "mecanico": { "idMecanico": 1, "nombreCompleto":
     * "..." }}), no como campos planos. Este record refleja esa estructura.</p>
     *
     * @param idMecanico     id del mecanico asignado
     * @param nombreCompleto nombre legible del mecanico
     */
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record ServicioMecanicoRef(
            @JsonAlias({"id_mecanico", "idMecanico"}) int idMecanico,
            @JsonAlias({"nombre_completo", "nombreCompleto"}) String nombreCompleto) { }

    /**
     * Servicio de taller asignado a un mecanico.
     *
     * <p>El {@code GET} de la API devuelve los catalogos como ids
     * ({@code idTipoServicio}, {@code idEstadoServicio}, {@code idTaller}) y
     * el mecanico como objeto anidado. Los campos legibles
     * ({@code tipoServicio}, {@code estadoServicio},
     * {@code vehiculoDescripcion}) se resuelven aparte con GETs adicionales,
     * por eso aqui pueden venir vacios.</p>
     *
     * @param idServicio          identificador unico del servicio
     * @param idCita              cita que origino el servicio
     * @param vehiculoDescripcion descripcion legible del vehiculo (resuelta aparte)
     * @param idTipoServicio      id del tipo de trabajo
     * @param tipoServicio        nombre del tipo de trabajo (resuelto aparte)
     * @param mecanico            referencia anidada al mecanico asignado
     * @param idEstadoServicio    id del estado del servicio
     * @param estadoServicio      nombre del estado (resuelto aparte)
     * @param precioAplicado      precio total aplicado al servicio
     * @param fechaRegistro       fecha/hora en que se registro el servicio
     * @param fechaEntrega        fecha/hora de entrega (null si no se ha entregado)
     * @param observaciones       notas tecnicas del servicio (max. 500 caracteres)
     * @param idTaller            id del taller donde se realiza el servicio
     */
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Servicio(
            int idServicio,
            int idCita,
            String vehiculoDescripcion,
            Integer idTipoServicio,
            String tipoServicio,
            ServicioMecanicoRef mecanico,
            Integer idEstadoServicio,
            String estadoServicio,
            double precioAplicado,
            String fechaRegistro,
            String fechaEntrega,
            String observaciones,
            Integer idTaller
    ) {
        /** @return id del mecanico asignado (desde el objeto anidado), o 0 */
        public int idMecanico() {
            return mecanico == null ? 0 : mecanico.idMecanico();
        }

        /** @return nombre del mecanico asignado (desde el objeto anidado) */
        public String mecanicoNombre() {
            return mecanico == null ? "" : safeText(mecanico.nombreCompleto());
        }

        private static String safeText(String s) {
            return s == null ? "" : s.trim();
        }
    }

    // ════════════════════════════════════════════════════════════════
    // VEHICULO  ->  el carro que el mecanico va a reparar (solo lectura)
    // Endpoint: /api/vehiculos
    // ════════════════════════════════════════════════════════════════
    /**
     * Vehiculo registrado en el taller.
     *
     * @param idVehiculo    identificador unico del vehiculo
     * @param placas        placas del vehiculo
     * @param clienteNombre nombre del cliente propietario (de quien es el carro)
     * @param marca         marca del vehiculo
     * @param modelo        modelo del vehiculo
     * @param version       version del modelo
     * @param anio          anio del vehiculo
     * @param color         color del vehiculo
     * @param kilometraje   kilometraje actual registrado
     */
    public record Vehiculo(
            int idVehiculo,
            String placas,
            String clienteNombre,
            String marca,
            String modelo,
            String version,
            int anio,
            String color,
            int kilometraje
    ) { }

    // ════════════════════════════════════════════════════════════════
    // CITA  ->  cuando entra el vehiculo al taller (solo lectura)
    // Endpoint: /api/cita
    // ════════════════════════════════════════════════════════════════
    /**
     * Cita agendada para un vehiculo.
     *
     * @param idCita              identificador unico de la cita
     * @param vehiculoDescripcion descripcion legible del vehiculo
     * @param fechaHora           fecha/hora de la cita (ISO 8601)
     * @param estadoCita          estado de la cita (Programada, En Curso...)
     * @param motivoCancelacion   motivo si la cita fue cancelada (puede ser null)
     */
    public record Cita(
            int idCita,
            String vehiculoDescripcion,
            String fechaHora,
            String estadoCita,
            String motivoCancelacion
    ) { }

    // ════════════════════════════════════════════════════════════════
    // DETALLE SERVICIO  ->  mano de obra que el mecanico registra
    // Endpoint: /api/detalle-servicio
    // ════════════════════════════════════════════════════════════════
    /**
     * Detalle de mano de obra de un servicio.
     *
     * @param idDetalleServicio identificador unico del detalle
     * @param idServicio        servicio al que pertenece
     * @param concepto          descripcion del trabajo realizado
     * @param precioUnitario    precio por unidad de trabajo
     * @param tiempoHoras       horas invertidas en la tarea
     * @param subtotal          subtotal calculado del detalle
     */
    public record DetalleServicio(
            int idDetalleServicio,
            int idServicio,
            String concepto,
            double precioUnitario,
            double tiempoHoras,
            double subtotal
    ) { }

    // ════════════════════════════════════════════════════════════════
    // DETALLE REPUESTO  ->  refacciones usadas por el mecanico
    // Endpoint: /api/detalle-repuesto
    // ════════════════════════════════════════════════════════════════
    /**
     * Detalle de un repuesto utilizado en un servicio.
     *
     * @param idDetalleRepuesto identificador unico del detalle
     * @param idServicio        servicio al que pertenece
     * @param idRepuesto        repuesto utilizado
     * @param repuestoNombre    nombre legible del repuesto
     * @param cantidad          cantidad de unidades usadas
     * @param precioUnitario    precio por unidad
     * @param subtotal          subtotal calculado del detalle
     */
    public record DetalleRepuesto(
            int idDetalleRepuesto,
            int idServicio,
            int idRepuesto,
            String repuestoNombre,
            int cantidad,
            double precioUnitario,
            double subtotal
    ) { }

    // ════════════════════════════════════════════════════════════════
    // REPUESTO  ->  inventario disponible (solo consulta para el mecanico)
    // Endpoint: /api/repuesto
    // ════════════════════════════════════════════════════════════════
    /**
     * Repuesto del inventario del taller.
     *
     * @param idRepuesto       identificador unico del repuesto
     * @param nombre           nombre del repuesto
     * @param marca            marca del repuesto
     * @param precioUnitario   precio por unidad
     * @param stock            unidades disponibles en inventario
     * @param codigoFabricante codigo del fabricante
     * @param minStock         stock minimo antes de alerta
     */
    public record Repuesto(
            int idRepuesto,
            String nombre,
            String marca,
            double precioUnitario,
            int stock,
            String codigoFabricante,
            int minStock
    ) { }

    // ════════════════════════════════════════════════════════════════
    // EMPLEADO  ->  datos personales (GET /api/empleado, sesion login)
    // ════════════════════════════════════════════════════════════════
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
            @JsonAlias({"id_puesto", "idPuesto"}) Integer idPuesto,
            @JsonAlias({"id_taller", "idTaller"}) Integer idTaller) {

        public String nombreCompleto() {
            return safe(nombre) + " " + safe(apellidoP) + " " + safe(apellidoM);
        }

        private static String safe(String s) {
            return s == null ? "" : s.trim();
        }
    }

    // ════════════════════════════════════════════════════════════════
    // MECANICO  ->  perfil del mecanico que ha iniciado sesion
    // Endpoint: /api/mecanico
    // ════════════════════════════════════════════════════════════════
    /**
     * Perfil de un mecanico.
     *
     * @param idMecanico      identificador unico del mecanico
     * @param idEmpleado      empleado asociado
     * @param nombreCompleto  nombre completo del mecanico
     * @param especialidad    especialidad tecnica (ej. "Motores a gasolina")
     * @param certificaciones certificaciones obtenidas
     * @param disponible      true si esta disponible para nuevos trabajos
     */
    public record Mecanico(
            int idMecanico,
            int idEmpleado,
            String nombreCompleto,
            String especialidad,
            String certificaciones,
            boolean disponible
    ) { }
}
