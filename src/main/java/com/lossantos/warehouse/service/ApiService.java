package com.lossantos.warehouse.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.lossantos.warehouse.config.ApiResource;
import com.lossantos.warehouse.model.Models;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

/**
 * Capa de servicio del Almacen: fachada unica de acceso a datos.
 *
 * <p>Todas las vistas consumen esta clase, nunca el servidor directamente.
 * Las consultas y operaciones de escritura viajan por HTTP a la API de
 * Santos Customs a traves de {@link ApiHttpClient}.</p>
 *
 * <p>Si la API no responde en una lectura, se devuelve una lista vacia y el
 * error se registra en consola; las operaciones de escritura propagan el
 * error para que el usuario sepa que no se guardo.</p>
 *
 * @author Los Santos Customs - Equipo de Desarrollo
 * @version 3.1.0
 */
public final class ApiService {

    private ApiService() {
        // Clase de servicio estatica, no instanciable
    }

    // ════════════════════════════════════════════════════════════════
    // CONSULTAS (lectura)  ->  GET
    // ════════════════════════════════════════════════════════════════

    /**
     * Devuelve todos los repuestos del inventario desde la API.
     *
     * @return lista de repuestos; vacia si la API falla
     */
    public static List<Models.Repuesto> repuestos() {
        return fetchList(ApiResource.REPUESTO, ApiMapper::repuesto);
    }

    /**
     * Devuelve todos los proveedores registrados desde la API.
     *
     * @return lista de proveedores; vacia si la API falla
     */
    public static List<Models.Proveedor> proveedores() {
        return fetchList(ApiResource.PROVEEDOR, ApiMapper::proveedor);
    }

    /**
     * Devuelve todas las categorias de repuestos desde la API.
     *
     * @return lista de categorias; vacia si la API falla
     */
    public static List<Models.Categoria> categorias() {
        return fetchList(ApiResource.CATEGORIA, ApiMapper::categoria);
    }

    /**
     * Devuelve todos los movimientos de inventario desde la API.
     *
     * @return lista de movimientos; vacia si la API falla
     */
    public static List<Models.MovimientoInventario> movimientos() {
        return fetchList(ApiResource.MOVIMIENTO_INVENTARIO,
                ApiMapper::movimiento);
    }

    /**
     * Devuelve el historial de inventario desde la API.
     *
     * @return lista de registros de historial; vacia si la API falla
     */
    public static List<Models.HistorialInventario> historial() {
        return fetchList(ApiResource.HISTORIAL_INVENTARIO,
                ApiMapper::historial);
    }

    // ════════════════════════════════════════════════════════════════
    // ESCRITURA  ->  POST / PATCH / DELETE
    // ════════════════════════════════════════════════════════════════

    /**
     * Crea un registro nuevo en la API.
     *
     * @param resource recurso REST destino
     * @param data     datos del nuevo registro (cuerpo JSON)
     * @throws ApiHttpClient.ApiException si la API falla
     */
    public static void create(ApiResource resource,
                              Map<String, Object> data) {
        ApiHttpClient.post(resource, data);
    }

    /**
     * Actualiza un registro existente en la API mediante {@code PATCH}.
     *
     * @param resource recurso REST destino
     * @param id       identificador del registro a actualizar
     * @param data     campos a modificar
     * @throws ApiHttpClient.ApiException si la API falla
     */
    public static void update(ApiResource resource, Object id,
                              Map<String, Object> data) {
        ApiHttpClient.patch(resource, id, data);
    }

    /**
     * Elimina un registro de la API mediante {@code DELETE}.
     *
     * @param resource recurso REST destino
     * @param id       identificador del registro a eliminar
     * @throws ApiHttpClient.ApiException si la API falla
     */
    public static void delete(ApiResource resource, Object id) {
        ApiHttpClient.delete(resource, id);
    }

    // ════════════════════════════════════════════════════════════════
    // DIAGNOSTICO DE CONEXION
    // ════════════════════════════════════════════════════════════════

    /**
     * Comprueba si el servidor de la API responde correctamente.
     *
     * <p>Intenta un {@code GET} al recurso de repuestos. Util para el
     * indicador de estado del servidor en la barra superior.</p>
     *
     * @return {@code true} si la API respondio; {@code false} en caso contrario
     */
    public static boolean isApiOnline() {
        try {
            ApiHttpClient.getTree(ApiResource.REPUESTO);
            return true;
        } catch (Exception ex) {
            return false;
        }
    }

    // ════════════════════════════════════════════════════════════════
    // INTERNOS
    // ════════════════════════════════════════════════════════════════

    /**
     * Realiza un {@code GET} a un recurso y mapea la respuesta a una lista de
     * objetos del dominio.
     *
     * @param resource recurso REST a consultar
     * @param mapper   funcion que convierte cada nodo JSON en un objeto
     * @param <T>      tipo de objeto del dominio
     * @return lista de objetos; vacia si la API falla
     */
    private static <T> List<T> fetchList(ApiResource resource,
                                         Function<JsonNode, T> mapper) {
        try {
            JsonNode root = ApiHttpClient.getTree(resource);
            JsonNode array = extractArray(root);
            List<T> resultado = new ArrayList<>();
            if (array != null && array.isArray()) {
                for (JsonNode item : array) {
                    resultado.add(mapper.apply(item));
                }
            }
            return resultado;
        } catch (Exception ex) {
            System.err.println("[ApiService] Fallo GET "
                    + resource.fullUrl() + ": " + ex.getMessage());
            return Collections.emptyList();
        }
    }

    /**
     * Extrae el arreglo de datos de una respuesta JSON.
     *
     * <p>Soporta tanto respuestas que son un arreglo directo
     * ({@code [ ... ]}) como respuestas envueltas en un objeto
     * ({@code { "data": [ ... ] }} o {@code { "content": [ ... ] }}).</p>
     *
     * @param root nodo raiz de la respuesta
     * @return el nodo arreglo, o {@code null} si no se encontro
     */
    private static JsonNode extractArray(JsonNode root) {
        if (root == null) {
            return null;
        }
        if (root.isArray()) {
            return root;
        }
        for (String key : new String[]{"data", "content", "items",
                "results", "result"}) {
            if (root.has(key) && root.get(key).isArray()) {
                return root.get(key);
            }
        }
        return null;
    }
}
