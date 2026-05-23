package com.lossantos.warehouse.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.lossantos.warehouse.model.Models;

/**
 * Traductor entre los nodos JSON de la API y los {@code record} del dominio.
 *
 * <p>La API de Santos Customs puede devolver los campos con nombres distintos
 * segun el endpoint (por ejemplo {@code id}, {@code idRepuesto} o
 * {@code repuestoId}). Este mapper es <b>tolerante</b>: prueba varios nombres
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
    // REPUESTO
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
                asText(n, "marca", "marcaRepuesto"),
                asDouble(n, "precioUnitario", "precio"),
                asInt(n, "stock", "existencias"),
                asText(n, "codigoFabricante", "codigo"),
                asInt(n, "idProveedor", "proveedorId"),
                asText(n, "proveedorNombre", "nombreProveedor",
                        "nombreEmpresa"),
                asInt(n, "idCategoria", "categoriaId"),
                asText(n, "categoriaNombre", "nombreCategoria", "categoria"),
                asInt(n, "minStock", "stockMinimo"),
                asInt(n, "idTaller", "tallerId"));
    }

    // ════════════════════════════════════════════════════════════════
    // PROVEEDOR
    // ════════════════════════════════════════════════════════════════
    /**
     * Convierte un nodo JSON en un {@link Models.Proveedor}.
     *
     * @param n nodo JSON de un proveedor
     * @return proveedor del dominio
     */
    public static Models.Proveedor proveedor(JsonNode n) {
        return new Models.Proveedor(
                asInt(n, "idProveedor", "id"),
                asText(n, "nombreEmpresa", "nombre", "razonSocial"),
                asText(n, "contacto", "personaContacto"),
                asText(n, "telefono", "tel"),
                asText(n, "email", "correo", "correoElectronico"),
                asInt(n, "idTaller", "tallerId"));
    }

    // ════════════════════════════════════════════════════════════════
    // CATEGORIA
    // ════════════════════════════════════════════════════════════════
    /**
     * Convierte un nodo JSON en una {@link Models.Categoria}.
     *
     * @param n nodo JSON de una categoria
     * @return categoria del dominio
     */
    public static Models.Categoria categoria(JsonNode n) {
        return new Models.Categoria(
                asInt(n, "idCategoria", "id"),
                asText(n, "nombre", "nombreCategoria"),
                asInt(n, "totalRepuestos", "repuestos", "cantidadRepuestos"));
    }

    // ════════════════════════════════════════════════════════════════
    // MOVIMIENTO DE INVENTARIO
    // ════════════════════════════════════════════════════════════════
    /**
     * Convierte un nodo JSON en un {@link Models.MovimientoInventario}.
     *
     * @param n nodo JSON de un movimiento
     * @return movimiento del dominio
     */
    public static Models.MovimientoInventario movimiento(JsonNode n) {
        return new Models.MovimientoInventario(
                asInt(n, "idMovimiento", "id"),
                asInt(n, "idRepuesto", "repuestoId"),
                asText(n, "repuestoNombre", "nombreRepuesto", "repuesto"),
                asInt(n, "cantidad"),
                asText(n, "tipo", "tipoMovimiento"),
                asText(n, "motivo", "descripcion"),
                asText(n, "fecha", "fechaMovimiento"),
                asInt(n, "idTaller", "tallerId"));
    }

    // ════════════════════════════════════════════════════════════════
    // HISTORIAL DE INVENTARIO
    // ════════════════════════════════════════════════════════════════
    /**
     * Convierte un nodo JSON en un {@link Models.HistorialInventario}.
     *
     * @param n nodo JSON de un registro de historial
     * @return registro de historial del dominio
     */
    public static Models.HistorialInventario historial(JsonNode n) {
        return new Models.HistorialInventario(
                asInt(n, "idHistorial", "id"),
                asText(n, "nombreRepuesto", "repuestoNombre", "repuesto"),
                asText(n, "tipoMovimiento", "tipo"),
                asInt(n, "cantidadMovimiento", "cantidad"),
                asInt(n, "stockResultante", "stockFinal", "stock"),
                asText(n, "fechaMovimiento", "fecha"));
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
