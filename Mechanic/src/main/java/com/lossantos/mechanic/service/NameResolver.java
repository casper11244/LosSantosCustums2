package com.lossantos.mechanic.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.lossantos.mechanic.config.ApiConfig;
import com.lossantos.mechanic.model.Models;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Resolutor de <b>nombres legibles a partir de identificadores</b> para la
 * interfaz del Mecanico.
 *
 * <p>El endpoint {@code GET /api/servicio} devuelve cada servicio con los
 * catalogos como ids ({@code idTipoServicio}, {@code idEstadoServicio}) y la
 * cita como {@code idCita}, sin el texto legible. Para que la tabla "Mis
 * Servicios" muestre el tipo de trabajo, el estado y el vehiculo, esta clase
 * hace los <b>GET adicionales</b> necesarios ({@code /tipo-servicio},
 * {@code /estado-servicio}, {@code /cita}, {@code /vehiculo}) y cachea los
 * mapas {@code id -> nombre}.</p>
 *
 * <p>Todos los metodos son null-safe: si un id no se resuelve, devuelven un
 * texto de respaldo claro ({@code "Tipo #3"}) en vez de cadena vacia.</p>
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

    /** Cache de descripcion de vehiculo por idCita. */
    private static volatile Map<Integer, String> vehiculoPorCita;

    private NameResolver() {
        // Clase de utilidad, no instanciable
    }

    /** Limpia toda la cache (llamar tras operaciones de escritura). */
    public static void invalidate() {
        CACHE.clear();
        vehiculoPorCita = null;
    }

    // ════════════════════════════════════════════════════════════════
    // TIPO Y ESTADO DE SERVICIO
    // ════════════════════════════════════════════════════════════════

    /**
     * Nombre del tipo de servicio a partir de su id.
     *
     * @param id id del tipo de servicio (puede ser {@code null})
     * @return nombre legible, respaldo {@code "Tipo #id"}, o {@code "-"}
     */
    public static String tipoServicio(Integer id) {
        return catalogo("tipo-servicio", "Tipo", id);
    }

    /**
     * Nombre del estado de servicio a partir de su id.
     *
     * @param id id del estado de servicio (puede ser {@code null})
     * @return nombre legible, respaldo {@code "Estado #id"}, o {@code "-"}
     */
    public static String estadoServicio(Integer id) {
        return catalogo("estado-servicio", "Estado", id);
    }

    // ════════════════════════════════════════════════════════════════
    // VEHICULO DE UNA CITA
    // ════════════════════════════════════════════════════════════════

    /**
     * Descripcion legible del vehiculo asociado a una cita.
     *
     * <p>Cruza {@code /cita} (para obtener el {@code idVehiculo}) con
     * {@code /vehiculo} (para armar marca/modelo/placas).</p>
     *
     * @param idCita id de la cita
     * @return descripcion del vehiculo, o {@code "Cita #id"} si no se resuelve
     */
    public static String vehiculoDeCita(int idCita) {
        if (idCita <= 0) {
            return "-";
        }
        String desc = mapaVehiculoPorCita().get(idCita);
        return desc != null ? desc : "Cita #" + idCita;
    }

    /**
     * Descripcion legible de un vehiculo a partir del objeto.
     *
     * @param v vehiculo (puede ser {@code null})
     * @return marca + modelo + placas, con respaldos sensatos
     */
    public static String vehiculo(Models.Vehiculo v) {
        if (v == null) {
            return "-";
        }
        StringBuilder sb = new StringBuilder();
        appendIfPresent(sb, v.marca());
        appendIfPresent(sb, v.modelo());
        if (v.placas() != null && !v.placas().isBlank()) {
            if (sb.length() > 0) {
                sb.append(" \u00b7 ");
            }
            sb.append(v.placas().trim());
        }
        return sb.length() == 0 ? "Vehiculo #" + v.idVehiculo() : sb.toString();
    }

    private static Map<Integer, String> mapaVehiculoPorCita() {
        Map<Integer, String> cached = vehiculoPorCita;
        if (cached != null) {
            return cached;
        }
        // 1) vehiculos: idVehiculo -> descripcion legible
        Map<Integer, String> vehiculos = new HashMap<>();
        for (Models.Vehiculo v : ApiService.vehiculos()) {
            vehiculos.put(v.idVehiculo(), vehiculo(v));
        }
        // 2) citas: idCita -> descripcion del vehiculo
        Map<Integer, String> resultado = new HashMap<>();
        for (JsonNode n : fetchArray("cita")) {
            Integer idCita = intField(n, "idCita", "id_cita", "id");
            if (idCita == null) {
                continue;
            }
            Integer idVehiculo = intField(n, "idVehiculo", "id_vehiculo");
            String desc = idVehiculo == null ? null : vehiculos.get(idVehiculo);
            if (desc == null || desc.isBlank()) {
                desc = textField(n, "vehiculoDescripcion",
                        "vehiculo_descripcion");
            }
            resultado.put(idCita,
                    (desc == null || desc.isBlank())
                            ? "Cita #" + idCita : desc);
        }
        Map<Integer, String> inmutable = Collections.unmodifiableMap(resultado);
        vehiculoPorCita = inmutable;
        return inmutable;
    }

    // ════════════════════════════════════════════════════════════════
    // ENRIQUECIMIENTO DE SERVICIOS
    // ════════════════════════════════════════════════════════════════

    /**
     * Devuelve un texto legible del tipo de servicio de un servicio: usa el
     * texto si la API lo incluyo, o lo resuelve por id.
     *
     * @param s servicio de referencia
     * @return nombre del tipo de servicio
     */
    public static String tipoDe(Models.Servicio s) {
        if (s.tipoServicio() != null && !s.tipoServicio().isBlank()) {
            return s.tipoServicio().trim();
        }
        return tipoServicio(s.idTipoServicio());
    }

    /**
     * Devuelve un texto legible del estado de un servicio: usa el texto si la
     * API lo incluyo, o lo resuelve por id.
     *
     * @param s servicio de referencia
     * @return nombre del estado del servicio
     */
    public static String estadoDe(Models.Servicio s) {
        if (s.estadoServicio() != null && !s.estadoServicio().isBlank()) {
            return s.estadoServicio().trim();
        }
        return estadoServicio(s.idEstadoServicio());
    }

    /**
     * Devuelve la descripcion del vehiculo de un servicio: usa el texto si la
     * API lo incluyo, o lo resuelve a traves de la cita.
     *
     * @param s servicio de referencia
     * @return descripcion del vehiculo
     */
    public static String vehiculoDe(Models.Servicio s) {
        if (s.vehiculoDescripcion() != null
                && !s.vehiculoDescripcion().isBlank()) {
            return s.vehiculoDescripcion().trim();
        }
        return vehiculoDeCita(s.idCita());
    }

    // ════════════════════════════════════════════════════════════════
    // INFRAESTRUCTURA
    // ════════════════════════════════════════════════════════════════

    /**
     * Resuelve un catalogo simple {@code id -> nombre} cacheado.
     *
     * @param recurso segmento de ruta (ej. "estado-servicio")
     * @param prefijo prefijo del texto de respaldo
     * @param id      id buscado
     * @return nombre legible, respaldo {@code "prefijo #id"}, o {@code "-"}
     */
    private static String catalogo(String recurso, String prefijo,
                                   Integer id) {
        if (id == null || id <= 0) {
            return "-";
        }
        Map<Integer, String> mapa = CACHE.computeIfAbsent(recurso,
                k -> Collections.unmodifiableMap(fetchIdNombre(recurso)));
        String nombre = mapa.get(id);
        return nombre != null ? nombre : prefijo + " #" + id;
    }

    /**
     * GET de un recurso y mapeo a {@code id -> nombre}.
     *
     * @param recurso segmento de ruta
     * @return mapa id->nombre (vacio si fallo la peticion)
     */
    private static Map<Integer, String> fetchIdNombre(String recurso) {
        Map<Integer, String> map = new HashMap<>();
        String idSnake = "id_" + recurso.replace('-', '_');
        String idCamel = toCamel("id-" + recurso);
        for (JsonNode n : fetchArray(recurso)) {
            Integer id = intField(n, "id", idCamel, idSnake);
            if (id == null) {
                continue;
            }
            String nombre = textField(n, "nombre", "descripcion");
            map.put(id, (nombre == null || nombre.isBlank())
                    ? recurso + " #" + id : nombre);
        }
        return map;
    }

    /**
     * Hace {@code GET /api/<recurso>} y devuelve el JSON como lista de nodos.
     * Devuelve lista vacia ante cualquier error.
     *
     * @param recurso segmento de ruta despues de /api/
     * @return nodos del arreglo JSON (nunca {@code null})
     */
    private static Iterable<JsonNode> fetchArray(String recurso) {
        try {
            String url = ApiConfig.getInstance().resolveEndpoint(recurso);
            JsonNode root = ApiHttpClient.getTree(url);
            JsonNode array = extractArray(root);
            if (array != null && array.isArray()) {
                return array;
            }
        } catch (Exception ex) {
            System.err.println("[NameResolver] GET " + recurso
                    + " fallo -> " + ex.getMessage());
        }
        return Collections.emptyList();
    }

    /**
     * Extrae el arreglo de datos de una respuesta JSON (directo o envuelto).
     *
     * @param root nodo raiz
     * @return el nodo arreglo, o {@code null}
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
     * Extrae el primer entero presente entre varios nombres de campo.
     *
     * @param node   nodo JSON
     * @param campos nombres de campo a probar en orden
     * @return el entero hallado, o {@code null}
     */
    private static Integer intField(JsonNode node, String... campos) {
        for (String campo : campos) {
            JsonNode v = node.get(campo);
            if (v != null && !v.isNull() && v.canConvertToInt()) {
                return v.asInt();
            }
        }
        return null;
    }

    /**
     * Extrae el primer texto no vacio entre varios nombres de campo.
     *
     * @param node   nodo JSON
     * @param campos nombres de campo a probar en orden
     * @return el texto hallado y recortado, o {@code null}
     */
    private static String textField(JsonNode node, String... campos) {
        for (String campo : campos) {
            JsonNode v = node.get(campo);
            if (v != null && !v.isNull()) {
                String texto = v.asText("");
                if (texto != null && !texto.isBlank()) {
                    return texto.trim();
                }
            }
        }
        return null;
    }

    private static void appendIfPresent(StringBuilder sb, String parte) {
        if (parte == null || parte.isBlank()) {
            return;
        }
        if (sb.length() > 0) {
            sb.append(' ');
        }
        sb.append(parte.trim());
    }

    /**
     * Convierte "id-tipo-servicio" en "idTipoServicio".
     *
     * @param kebab texto en kebab-case
     * @return texto en camelCase
     */
    private static String toCamel(String kebab) {
        StringBuilder sb = new StringBuilder();
        boolean upper = false;
        for (char c : kebab.toCharArray()) {
            if (c == '-') {
                upper = true;
            } else if (upper) {
                sb.append(Character.toUpperCase(c));
                upper = false;
            } else {
                sb.append(c);
            }
        }
        return sb.toString();
    }

    /**
     * Precarga los catalogos mas usados para que la primera vista no espere.
     */
    public static void preload() {
        catalogo("tipo-servicio", "Tipo", 1);
        catalogo("estado-servicio", "Estado", 1);
        mapaVehiculoPorCita();
    }
}
