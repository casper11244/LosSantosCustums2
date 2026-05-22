package com.lossantos.warehouse.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.lossantos.warehouse.config.ApiConfig;
import com.lossantos.warehouse.config.ApiResource;
import com.lossantos.warehouse.model.Models;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

/**
 * Capa de servicio del Almacen: fachada unica de acceso a datos.
 *
 * <p>Todas las vistas consumen esta clase, nunca el servidor directamente.
 * Cuando {@link ApiConfig#USE_MOCK_DATA} es {@code false} (modo produccion),
 * las consultas y operaciones de escritura viajan por HTTP real a la API de
 * Santos Customs a traves de {@link ApiHttpClient}. Cuando es {@code true},
 * se resuelven con {@link MockDataProvider} para trabajar sin servidor.</p>
 *
 * <p>Si la API falla (servidor caido, IP incorrecta, etc.) las consultas de
 * lectura caen automaticamente a los datos simulados para que la interfaz
 * nunca quede en blanco; las operaciones de escritura si propagan el error
 * para que el usuario sepa que no se guardo.</p>
 *
 * @author Los Santos Customs - Equipo de Desarrollo
 * @version 3.0.0
 */
public final class ApiService {

    private ApiService() {
        // Clase de servicio estatica, no instanciable
    }

    // ════════════════════════════════════════════════════════════════
    // CONSULTAS (lectura)  ->  GET
    // ════════════════════════════════════════════════════════════════

    /**
     * Devuelve todos los repuestos del inventario.
     *
     * @return lista de repuestos (de la API o, si falla, del mock)
     */
    public static List<Models.Repuesto> repuestos() {
        return fetchList(ApiResource.REPUESTO, ApiMapper::repuesto,
                MockDataProvider::repuestos);
    }

    /**
     * Devuelve todos los proveedores registrados.
     *
     * @return lista de proveedores (de la API o, si falla, del mock)
     */
    public static List<Models.Proveedor> proveedores() {
        return fetchList(ApiResource.PROVEEDOR, ApiMapper::proveedor,
                MockDataProvider::proveedores);
    }

    /**
     * Devuelve todas las categorias de repuestos.
     *
     * @return lista de categorias (de la API o, si falla, del mock)
     */
    public static List<Models.Categoria> categorias() {
        return fetchList(ApiResource.CATEGORIA, ApiMapper::categoria,
                MockDataProvider::categorias);
    }

    /**
     * Devuelve todos los movimientos de inventario.
     *
     * @return lista de movimientos (de la API o, si falla, del mock)
     */
    public static List<Models.MovimientoInventario> movimientos() {
        return fetchList(ApiResource.MOVIMIENTO_INVENTARIO,
                ApiMapper::movimiento, MockDataProvider::movimientos);
    }

    /**
     * Devuelve el historial de inventario.
     *
     * @return lista de registros de historial (de la API o del mock)
     */
    public static List<Models.HistorialInventario> historial() {
        return fetchList(ApiResource.HISTORIAL_INVENTARIO,
                ApiMapper::historial, MockDataProvider::historial);
    }

    // ════════════════════════════════════════════════════════════════
    // ESCRITURA  ->  POST / PATCH / DELETE
    // ════════════════════════════════════════════════════════════════

    /**
     * Crea un registro nuevo en la API.
     *
     * @param resource recurso REST destino
     * @param data     datos del nuevo registro (cuerpo JSON)
     * @throws ApiHttpClient.ApiException si la API esta activa y falla
     */
    public static void create(ApiResource resource,
                              Map<String, Object> data) {
        if (ApiConfig.USE_MOCK_DATA) {
            logMock("POST", resource);
            return;
        }
        ApiHttpClient.post(resource, data);
    }

    /**
     * Actualiza un registro existente en la API mediante {@code PATCH}.
     *
     * @param resource recurso REST destino
     * @param id       identificador del registro a actualizar
     * @param data     campos a modificar
     * @throws ApiHttpClient.ApiException si la API esta activa y falla
     */
    public static void update(ApiResource resource, Object id,
                              Map<String, Object> data) {
        if (ApiConfig.USE_MOCK_DATA) {
            logMock("PATCH", resource);
            return;
        }
        ApiHttpClient.patch(resource, id, data);
    }

    /**
     * Elimina un registro de la API mediante {@code DELETE}.
     *
     * @param resource recurso REST destino
     * @param id       identificador del registro a eliminar
     * @throws ApiHttpClient.ApiException si la API esta activa y falla
     */
    public static void delete(ApiResource resource, Object id) {
        if (ApiConfig.USE_MOCK_DATA) {
            logMock("DELETE", resource);
            return;
        }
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
     * @return {@code true} si la API respondio; {@code false} en caso
     *         contrario o si la app esta en modo mock
     */
    public static boolean isApiOnline() {
        if (ApiConfig.USE_MOCK_DATA) {
            return false;
        }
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
     * objetos del dominio. Si la API falla, devuelve los datos simulados.
     *
     * @param resource recurso REST a consultar
     * @param mapper   funcion que convierte cada nodo JSON en un objeto
     * @param fallback proveedor de datos simulados de respaldo
     * @param <T>      tipo de objeto del dominio
     * @return lista de objetos
     */
    private static <T> List<T> fetchList(ApiResource resource,
                                         Function<JsonNode, T> mapper,
                                         java.util.function.Supplier<List<T>>
                                                 fallback) {
        if (ApiConfig.USE_MOCK_DATA) {
            return fallback.get();
        }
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
                    + resource.fullUrl() + " -> usando datos locales. "
                    + ex.getMessage());
            return fallback.get();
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

    /**
     * Registra en consola que una operacion se omitio por estar en modo
     * mock (sin servidor).
     *
     * @param metodo   metodo HTTP simulado
     * @param resource recurso destino
     */
    private static void logMock(String metodo, ApiResource resource) {
        System.out.println("[ApiService] " + metodo + " "
                + resource.fullUrl()
                + " -> modo mock, no se envio al servidor.");
    }
}
