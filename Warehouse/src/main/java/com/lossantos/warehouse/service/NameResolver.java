package com.lossantos.warehouse.service;

import com.lossantos.warehouse.model.Models;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Resolutor de <b>nombres legibles a partir de identificadores</b> para la
 * interfaz del Almacen.
 *
 * <p>Los recursos de la API SantosCustoms se devuelven con <b>solo sus
 * llaves foraneas</b>. Por ejemplo, un repuesto llega con {@code idProveedor}
 * e {@code idCategoria} pero sin el texto legible de esas relaciones, y un
 * movimiento de inventario llega con {@code idRepuesto} pero sin el nombre
 * del repuesto. Por eso esas columnas aparecian vacias.</p>
 *
 * <p>Esta clase hace los {@code GET} adicionales necesarios
 * ({@code /repuesto}, {@code /categoria}, {@code /proveedor}), arma mapas
 * {@code id -> nombre} y los <b>cachea</b> para que la interfaz nunca quede
 * con celdas vacias sin martillar la API en cada fila.</p>
 *
 * <p>Todos los metodos son null-safe: si un id no se resuelve, devuelven un
 * texto de respaldo claro ({@code "Categoria #3"}) en vez de cadena vacia.</p>
 *
 * <p>Llamar {@link #invalidate()} tras crear, editar o eliminar registros
 * para que el proximo acceso lea datos frescos.</p>
 *
 * @author Los Santos Customs - Equipo de Desarrollo
 * @version 1.0.0
 */
public final class NameResolver {

    /** Cache de mapas id->nombre por recurso. */
    private static final ConcurrentHashMap<String, Map<Integer, String>> CACHE =
            new ConcurrentHashMap<>();

    private NameResolver() {
        // Clase de utilidad, no instanciable
    }

    /** Limpia toda la cache (llamar tras operaciones de escritura). */
    public static void invalidate() {
        CACHE.clear();
    }

    // ════════════════════════════════════════════════════════════════
    // REPUESTO
    // ════════════════════════════════════════════════════════════════

    /**
     * Nombre del repuesto a partir de su id.
     *
     * @param idRepuesto id del repuesto (puede ser {@code null})
     * @return nombre legible, respaldo {@code "Repuesto #id"}, o {@code "-"}
     */
    public static String repuesto(Integer idRepuesto) {
        if (idRepuesto == null || idRepuesto <= 0) {
            return "-";
        }
        String nombre = mapaRepuestos().get(idRepuesto);
        return nombre != null ? nombre : "Repuesto #" + idRepuesto;
    }

    private static Map<Integer, String> mapaRepuestos() {
        return CACHE.computeIfAbsent("repuesto", k -> {
            Map<Integer, String> map = new HashMap<>();
            for (Models.Repuesto r : ApiService.repuestos()) {
                String nombre = r.nombre();
                map.put(r.idRepuesto(),
                        (nombre == null || nombre.isBlank())
                                ? "Repuesto #" + r.idRepuesto()
                                : nombre.trim());
            }
            return Collections.unmodifiableMap(map);
        });
    }

    // ════════════════════════════════════════════════════════════════
    // CATEGORIA
    // ════════════════════════════════════════════════════════════════

    /**
     * Nombre de la categoria a partir de su id.
     *
     * @param idCategoria id de la categoria (puede ser {@code null})
     * @return nombre legible, respaldo {@code "Categoria #id"}, o {@code "-"}
     */
    public static String categoria(Integer idCategoria) {
        if (idCategoria == null || idCategoria <= 0) {
            return "-";
        }
        String nombre = mapaCategorias().get(idCategoria);
        return nombre != null ? nombre : "Categoria #" + idCategoria;
    }

    private static Map<Integer, String> mapaCategorias() {
        return CACHE.computeIfAbsent("categoria", k -> {
            Map<Integer, String> map = new HashMap<>();
            for (Models.Categoria c : ApiService.categorias()) {
                String nombre = c.nombre();
                map.put(c.idCategoria(),
                        (nombre == null || nombre.isBlank())
                                ? "Categoria #" + c.idCategoria()
                                : nombre.trim());
            }
            return Collections.unmodifiableMap(map);
        });
    }

    // ════════════════════════════════════════════════════════════════
    // PROVEEDOR
    // ════════════════════════════════════════════════════════════════

    /**
     * Nombre del proveedor a partir de su id.
     *
     * @param idProveedor id del proveedor (puede ser {@code null})
     * @return nombre legible, respaldo {@code "Proveedor #id"}, o {@code "-"}
     */
    public static String proveedor(Integer idProveedor) {
        if (idProveedor == null || idProveedor <= 0) {
            return "-";
        }
        String nombre = mapaProveedores().get(idProveedor);
        return nombre != null ? nombre : "Proveedor #" + idProveedor;
    }

    private static Map<Integer, String> mapaProveedores() {
        return CACHE.computeIfAbsent("proveedor", k -> {
            Map<Integer, String> map = new HashMap<>();
            for (Models.Proveedor p : ApiService.proveedores()) {
                String nombre = p.nombre();
                map.put(p.idProveedor(),
                        (nombre == null || nombre.isBlank())
                                ? "Proveedor #" + p.idProveedor()
                                : nombre.trim());
            }
            return Collections.unmodifiableMap(map);
        });
    }

    // ════════════════════════════════════════════════════════════════
    // ENRIQUECIMIENTO DE OBJETOS DEL DOMINIO
    // ════════════════════════════════════════════════════════════════

    /**
     * Nombre de la categoria de un repuesto: usa el texto si la API lo
     * incluyo, o lo resuelve por id.
     *
     * @param r repuesto de referencia
     * @return nombre de la categoria
     */
    public static String categoriaDe(Models.Repuesto r) {
        if (r.categoriaNombre() != null
                && !r.categoriaNombre().isBlank()) {
            return r.categoriaNombre().trim();
        }
        return categoria(r.idCategoria());
    }

    /**
     * Nombre del proveedor de un repuesto: usa el texto si la API lo
     * incluyo, o lo resuelve por id.
     *
     * @param r repuesto de referencia
     * @return nombre del proveedor
     */
    public static String proveedorDe(Models.Repuesto r) {
        if (r.proveedorNombre() != null
                && !r.proveedorNombre().isBlank()) {
            return r.proveedorNombre().trim();
        }
        return proveedor(r.idProveedor());
    }

    /**
     * Nombre del repuesto de un movimiento de inventario: usa el texto si la
     * API lo incluyo, o lo resuelve por id.
     *
     * @param m movimiento de referencia
     * @return nombre del repuesto
     */
    public static String repuestoDe(Models.MovimientoInventario m) {
        if (m.repuestoNombre() != null
                && !m.repuestoNombre().isBlank()) {
            return m.repuestoNombre().trim();
        }
        return repuesto(m.idRepuesto());
    }

    /**
     * Precarga los catalogos para que la primera vista no espere.
     */
    public static void preload() {
        mapaRepuestos();
        mapaCategorias();
        mapaProveedores();
    }
}
