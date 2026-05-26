package com.lossantos.mechanic.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.lossantos.mechanic.model.Models;

/**
 * Traductor entre los nodos JSON de la API y los {@code record} del dominio
 * del Mecanico.
 *
 * <p>La API de Santos Customs puede devolver los campos con nombres distintos
 * segun el endpoint. Este mapper es <b>tolerante</b>: prueba varios nombres
 * posibles para cada campo y nunca falla aunque alguno venga ausente o nulo,
 * de modo que la interfaz siempre puede pintar la tabla.</p>
 *
 * @author Los Santos Customs - Equipo de Desarrollo
 * @version 1.0.0
 */
public final class ApiMapper {

    private ApiMapper() {
        // Clase de utilidad, no instanciable
    }

    // ════════════════════════════════════════════════════════════════
    // SERVICIO
    // ════════════════════════════════════════════════════════════════
    /**
     * Convierte un nodo JSON en un {@link Models.Servicio}.
     *
     * <p>La API devuelve el mecanico como objeto anidado y los catalogos
     * (tipo de servicio, estado, taller) como ids. Los nombres legibles se
     * resuelven despues con {@code NameResolver}.</p>
     *
     * @param n nodo JSON de un servicio
     * @return servicio del dominio
     */
    public static Models.Servicio servicio(JsonNode n) {
        return new Models.Servicio(
                asInt(n, "idServicio", "id"),
                asInt(n, "idCita", "citaId"),
                asText(n, "vehiculoDescripcion", "vehiculo",
                        "descripcionVehiculo"),
                asIntObj(n, "idTipoServicio", "tipoServicioId"),
                asText(n, "tipoServicio", "nombreTipoServicio", "tipo"),
                mecanicoRef(n),
                asIntObj(n, "idEstadoServicio", "estadoServicioId"),
                asText(n, "estadoServicio", "nombreEstadoServicio",
                        "estado"),
                asDouble(n, "precioAplicado", "precio"),
                asTextOrNull(n, "fechaRegistro"),
                asTextOrNull(n, "fechaEntrega"),
                asText(n, "observaciones", "notas"),
                asIntObj(n, "idTaller", "tallerId"));
    }

    /**
     * Lee la referencia anidada del mecanico de un servicio.
     *
     * <p>Soporta tanto el objeto anidado {@code "mecanico": { ... }} como el
     * formato plano antiguo ({@code idMecanico} + {@code mecanicoNombre}).</p>
     *
     * @param n nodo JSON del servicio
     * @return referencia al mecanico (nunca null)
     */
    private static Models.ServicioMecanicoRef mecanicoRef(JsonNode n) {
        JsonNode mec = find(n, "mecanico");
        if (mec != null && mec.isObject()) {
            return new Models.ServicioMecanicoRef(
                    asInt(mec, "idMecanico", "id_mecanico", "id"),
                    asText(mec, "nombreCompleto", "nombre_completo",
                            "nombre"));
        }
        // Respaldo: formato plano
        return new Models.ServicioMecanicoRef(
                asInt(n, "idMecanico", "mecanicoId"),
                asText(n, "mecanicoNombre", "nombreMecanico"));
    }

    // ════════════════════════════════════════════════════════════════
    // VEHICULO
    // ════════════════════════════════════════════════════════════════
    /**
     * Convierte un nodo JSON en un {@link Models.Vehiculo}.
     *
     * @param n nodo JSON de un vehiculo
     * @return vehiculo del dominio
     */
    public static Models.Vehiculo vehiculo(JsonNode n) {
        return new Models.Vehiculo(
                asInt(n, "idVehiculo", "id"),
                asText(n, "placas", "placa"),
                asText(n, "clienteNombre", "nombreCliente", "cliente"),
                asText(n, "marca", "nombreMarca"),
                asText(n, "modelo", "nombreModelo"),
                asText(n, "version", "nombreVersion", "versionModelo"),
                asInt(n, "anio", "ano", "year"),
                asText(n, "color"),
                asInt(n, "kilometraje", "km"));
    }

    // ════════════════════════════════════════════════════════════════
    // CITA
    // ════════════════════════════════════════════════════════════════
    /**
     * Convierte un nodo JSON en una {@link Models.Cita}.
     *
     * @param n nodo JSON de una cita
     * @return cita del dominio
     */
    public static Models.Cita cita(JsonNode n) {
        return new Models.Cita(
                asInt(n, "idCita", "id"),
                asText(n, "vehiculoDescripcion", "vehiculo",
                        "descripcionVehiculo"),
                asText(n, "fechaHora", "fecha"),
                asText(n, "estadoCita", "nombreEstadoCita", "estado"),
                asTextOrNull(n, "motivoCancelacion", "motivo"));
    }

    // ════════════════════════════════════════════════════════════════
    // DETALLE DE SERVICIO (mano de obra)
    // ════════════════════════════════════════════════════════════════
    /**
     * Convierte un nodo JSON en un {@link Models.DetalleServicio}.
     *
     * <p>La API expresa la mano de obra con {@code cantidad} y
     * {@code precioUnitario}. En la interfaz, {@code cantidad} se interpreta
     * como las horas de trabajo y el subtotal se calcula localmente.</p>
     *
     * @param n nodo JSON de un detalle de servicio
     * @return detalle de servicio del dominio
     */
    public static Models.DetalleServicio detalleServicio(JsonNode n) {
        double precio = asDouble(n, "precioUnitario", "precio");
        // "cantidad" de la API = tiempo en horas para la mano de obra
        double horas = asDouble(n, "tiempoHoras", "cantidad", "horas");
        double subtotal = asDouble(n, "subtotal");
        if (subtotal == 0.0) {
            subtotal = precio * horas;
        }
        return new Models.DetalleServicio(
                asInt(n, "idDetalleServicio", "id"),
                asInt(n, "idServicio", "servicioId"),
                asText(n, "concepto", "descripcion"),
                precio,
                horas,
                subtotal);
    }

    // ════════════════════════════════════════════════════════════════
    // DETALLE DE REPUESTO (refacciones usadas)
    // ════════════════════════════════════════════════════════════════
    /**
     * Convierte un nodo JSON en un {@link Models.DetalleRepuesto}.
     *
     * @param n nodo JSON de un detalle de repuesto
     * @return detalle de repuesto del dominio
     */
    public static Models.DetalleRepuesto detalleRepuesto(JsonNode n) {
        double precio = asDouble(n, "precioUnitario", "precio");
        int cantidad = asInt(n, "cantidad");
        double subtotal = asDouble(n, "subtotal");
        if (subtotal == 0.0) {
            subtotal = precio * cantidad;
        }
        return new Models.DetalleRepuesto(
                asInt(n, "idDetalleRepuesto", "id"),
                asInt(n, "idServicio", "servicioId"),
                asInt(n, "idRepuesto", "repuestoId"),
                asText(n, "repuestoNombre", "nombreRepuesto", "repuesto"),
                cantidad,
                precio,
                subtotal);
    }

    // ════════════════════════════════════════════════════════════════
    // REPUESTO (inventario)
    // ════════════════════════════════════════════════════════════════
    /**
     * Convierte un nodo JSON en un {@link Models.Repuesto}.
     *
     * @param n nodo JSON de un repuesto
     * @return repuesto del dominio
     */
    public static Models.Repuesto repuesto(JsonNode n) {
        return new Models.Repuesto(
                asInt(n, "idRepuesto", "id"),
                asText(n, "nombre", "nombreRepuesto"),
                asText(n, "marca"),
                asDouble(n, "precioUnitario", "precio"),
                asInt(n, "stock", "existencias"),
                asText(n, "codigoFabricante", "codigo"),
                asInt(n, "minStock", "stockMinimo"));
    }

    // ════════════════════════════════════════════════════════════════
    // MECANICO (perfil)
    // ════════════════════════════════════════════════════════════════
    /**
     * Convierte un nodo JSON en un {@link Models.Mecanico}.
     *
     * @param n nodo JSON de un mecanico
     * @return mecanico del dominio
     */
    public static Models.Mecanico mecanico(JsonNode n) {
        return new Models.Mecanico(
                asInt(n, "idMecanico", "id"),
                asInt(n, "idEmpleado", "empleadoId"),
                asText(n, "nombreCompleto", "nombre", "empleadoNombre"),
                asText(n, "especialidad"),
                asText(n, "certificaciones", "certificacion"),
                asBool(n, "disponible", "estaDisponible"));
    }

    // ════════════════════════════════════════════════════════════════
    // EXTRACTORES TOLERANTES
    // ════════════════════════════════════════════════════════════════

    /**
     * Lee un campo de texto probando varios nombres posibles.
     *
     * @param node  nodo JSON
     * @param names nombres candidatos del campo
     * @return texto del primer campo encontrado, o cadena vacia
     */
    private static String asText(JsonNode node, String... names) {
        JsonNode found = find(node, names);
        if (found == null || found.isNull()) {
            return "";
        }
        return found.asText("");
    }

    /**
     * Lee un campo de texto que puede ser {@code null} legitimamente.
     *
     * @param node  nodo JSON
     * @param names nombres candidatos del campo
     * @return texto encontrado, o {@code null} si no existe o es nulo
     */
    private static String asTextOrNull(JsonNode node, String... names) {
        JsonNode found = find(node, names);
        if (found == null || found.isNull()) {
            return null;
        }
        String value = found.asText("");
        return value.isBlank() ? null : value;
    }

    /**
     * Lee un campo entero probando varios nombres posibles.
     *
     * @param node  nodo JSON
     * @param names nombres candidatos del campo
     * @return valor entero, o 0 si no existe o no es numerico
     */
    private static int asInt(JsonNode node, String... names) {
        JsonNode found = find(node, names);
        if (found == null || found.isNull()) {
            return 0;
        }
        return found.asInt(0);
    }

    /**
     * Lee un campo entero que puede ser {@code null} legitimamente.
     *
     * @param node  nodo JSON
     * @param names nombres candidatos del campo
     * @return valor {@code Integer}, o {@code null} si no existe o es nulo
     */
    private static Integer asIntObj(JsonNode node, String... names) {
        JsonNode found = find(node, names);
        if (found == null || found.isNull()) {
            return null;
        }
        return found.asInt(0);
    }

    /**
     * Lee un campo decimal probando varios nombres posibles.
     *
     * @param node  nodo JSON
     * @param names nombres candidatos del campo
     * @return valor decimal, o 0.0 si no existe o no es numerico
     */
    private static double asDouble(JsonNode node, String... names) {
        JsonNode found = find(node, names);
        if (found == null || found.isNull()) {
            return 0.0;
        }
        return found.asDouble(0.0);
    }

    /**
     * Lee un campo booleano probando varios nombres posibles.
     *
     * @param node  nodo JSON
     * @param names nombres candidatos del campo
     * @return valor booleano, o {@code false} si no existe
     */
    private static boolean asBool(JsonNode node, String... names) {
        JsonNode found = find(node, names);
        if (found == null || found.isNull()) {
            return false;
        }
        return found.asBoolean(false);
    }

    /**
     * Busca el primer nombre de campo que exista en el nodo.
     *
     * @param node  nodo JSON
     * @param names nombres candidatos
     * @return el nodo hijo encontrado, o {@code null}
     */
    private static JsonNode find(JsonNode node, String... names) {
        if (node == null) {
            return null;
        }
        for (String name : names) {
            if (node.has(name)) {
                return node.get(name);
            }
        }
        return null;
    }
}
