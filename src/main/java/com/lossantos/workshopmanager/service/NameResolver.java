package com.lossantos.workshopmanager.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.lossantos.workshopmanager.config.ApiConfig;
import com.lossantos.workshopmanager.model.Models;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Resolutor central de <b>nombres legibles a partir de identificadores</b>.
 *
 * <p>La API SantosCustoms devuelve cada recurso con <b>solo sus llaves
 * foraneas</b> ({@code idCliente}, {@code idVersion}, {@code idVehiculo},
 * {@code idEstadoCita}, {@code idTipoPago}, ...). No incluye el texto
 * legible de esas relaciones. Por eso un vehiculo llega asi:</p>
 *
 * <pre>
 *   { "id": 1002, "idCliente": 1, "idVersion": null, "placas": "NEX-789-KL" }
 * </pre>
 *
 * <p>...sin nombre de cliente ni marca/modelo. Esta clase hace los
 * {@code GET} adicionales necesarios ({@code /api/clientes},
 * {@code /api/version-modelo}, {@code /api/modelo}, {@code /api/marca},
 * {@code /api/estado-cita}, etc.), arma mapas {@code id -> nombre} y los
 * <b>cachea</b> para que la interfaz nunca quede con celdas vacias y sin
 * martillar la API en cada fila.</p>
 *
 * <p>Todo metodo publico es null-safe: si el id es {@code null} o no se
 * encuentra, devuelve un texto de respaldo claro (ej. {@code "Cliente #5"})
 * en lugar de cadena vacia.</p>
 *
 * <p>Llamar {@link #invalidate()} tras un alta/edicion/baja para que el
 * proximo acceso vuelva a leer datos frescos.</p>
 *
 * @author Los Santos Customs - Equipo de Desarrollo
 * @version 1.0.0
 */
public final class NameResolver {

    private static final HttpClient CLIENT = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(6))
            .build();

    /** Cache de mapas id->nombre por "tema" (clientes, marcas, etc.). */
    private static final ConcurrentHashMap<String, Map<Integer, String>> CACHE =
            new ConcurrentHashMap<>();

    /** Cache de la cadena version-modelo: idVersion -> "Marca Modelo Version". */
    private static volatile Map<Integer, String> versionDescCache;

    private NameResolver() {
        // Clase de utilidad, no instanciable
    }

    /** Limpia toda la cache (llamar tras crear/editar/eliminar registros). */
    public static void invalidate() {
        CACHE.clear();
        versionDescCache = null;
    }

    // ════════════════════════════════════════════════════════════════
    // CLIENTE
    // ════════════════════════════════════════════════════════════════

    /**
     * Nombre completo del cliente a partir de su id.
     *
     * @param idCliente id del cliente (puede ser {@code null})
     * @return nombre completo, o {@code "Cliente #id"} si no se encuentra,
     *         o {@code "-"} si el id es null
     */
    public static String cliente(Integer idCliente) {
        if (idCliente == null || idCliente <= 0) {
            return "-";
        }
        String nombre = mapaClientes().get(idCliente);
        return nombre != null ? nombre : "Cliente #" + idCliente;
    }

    private static Map<Integer, String> mapaClientes() {
        return CACHE.computeIfAbsent("clientes", k -> {
            Map<Integer, String> map = new HashMap<>();
            for (Models.Cliente c : ApiService.clientes()) {
                String nombre = c.nombreCompleto().trim();
                map.put(c.idCliente(),
                        nombre.isBlank() ? "Cliente #" + c.idCliente() : nombre);
            }
            return Collections.unmodifiableMap(map);
        });
    }

    // ════════════════════════════════════════════════════════════════
    // VEHICULO
    // ════════════════════════════════════════════════════════════════

    /**
     * Descripcion legible de un vehiculo a partir de su id.
     *
     * <p>Combina marca, modelo, anio y placas resolviendo la cadena
     * vehiculo -> version -> modelo -> marca.</p>
     *
     * @param idVehiculo id del vehiculo (puede ser {@code null})
     * @return descripcion del vehiculo, o {@code "Vehiculo #id"} si no se
     *         encuentra, o {@code "-"} si el id es null
     */
    public static String vehiculo(Integer idVehiculo) {
        if (idVehiculo == null || idVehiculo <= 0) {
            return "-";
        }
        String desc = mapaVehiculos().get(idVehiculo);
        return desc != null ? desc : "Vehiculo #" + idVehiculo;
    }

    /**
     * Descripcion legible de un vehiculo a partir del objeto.
     *
     * @param v vehiculo (puede ser {@code null})
     * @return marca + modelo + anio + placas, con respaldos sensatos
     */
    public static String vehiculo(Models.Vehiculo v) {
        if (v == null) {
            return "-";
        }
        String marcaModelo = versionDescripcion(v.idVersion());
        String placas = (v.placas() == null || v.placas().isBlank())
                ? "" : v.placas().trim();
        StringBuilder sb = new StringBuilder();
        if (marcaModelo != null && !marcaModelo.isBlank()) {
            sb.append(marcaModelo);
        }
        if (v.anio() > 0) {
            if (sb.length() > 0) {
                sb.append(' ');
            }
            sb.append(v.anio());
        }
        if (!placas.isEmpty()) {
            if (sb.length() > 0) {
                sb.append(" \u00b7 ");
            }
            sb.append(placas);
        }
        return sb.length() == 0 ? "Vehiculo #" + v.idVehiculo() : sb.toString();
    }

    private static Map<Integer, String> mapaVehiculos() {
        return CACHE.computeIfAbsent("vehiculos", k -> {
            Map<Integer, String> map = new HashMap<>();
            for (Models.Vehiculo v : ApiService.vehiculos()) {
                map.put(v.idVehiculo(), vehiculo(v));
            }
            return Collections.unmodifiableMap(map);
        });
    }

    // ════════════════════════════════════════════════════════════════
    // VERSION-MODELO -> MODELO -> MARCA  (cadena de catalogos)
    // ════════════════════════════════════════════════════════════════

    /**
     * Devuelve "Marca Modelo Version" a partir del id de version del modelo.
     *
     * @param idVersion id de la version (puede ser {@code null})
     * @return texto legible, o {@code "Sin version"} si el id es null,
     *         o {@code "Version #id"} si no se resolvio
     */
    public static String versionDescripcion(Integer idVersion) {
        if (idVersion == null || idVersion <= 0) {
            return "Sin version";
        }
        String desc = mapaVersiones().get(idVersion);
        return desc != null ? desc : "Version #" + idVersion;
    }

    private static Map<Integer, String> mapaVersiones() {
        Map<Integer, String> cached = versionDescCache;
        if (cached != null) {
            return cached;
        }
        // 1) marcas: idMarca -> nombre
        Map<Integer, String> marcas = fetchIdNombre("marca",
                "id_marca", "idMarca", "id");
        // 2) modelos: idModelo -> { nombre, idMarca }
        Map<Integer, ModeloRef> modelos = fetchModelos();
        // 3) versiones: idVersion -> { nombre, idModelo }
        List<VersionRef> versiones = fetchVersiones();

        Map<Integer, String> resultado = new HashMap<>();
        for (VersionRef ver : versiones) {
            ModeloRef modelo = ver.idModelo == null
                    ? null : modelos.get(ver.idModelo);
            String nombreMarca = modelo != null && modelo.idMarca != null
                    ? marcas.get(modelo.idMarca) : null;
            String nombreModelo = modelo != null ? modelo.nombre : null;

            StringBuilder sb = new StringBuilder();
            appendIfPresent(sb, nombreMarca);
            appendIfPresent(sb, nombreModelo);
            appendIfPresent(sb, ver.nombre);
            resultado.put(ver.idVersion,
                    sb.length() == 0 ? "Version #" + ver.idVersion : sb.toString());
        }
        Map<Integer, String> inmutable = Collections.unmodifiableMap(resultado);
        versionDescCache = inmutable;
        return inmutable;
    }

    /** Modelo reducido: nombre + marca a la que pertenece. */
    private record ModeloRef(String nombre, Integer idMarca) { }

    /** Version reducida: nombre + modelo al que pertenece. */
    private record VersionRef(int idVersion, String nombre, Integer idModelo) { }

    private static Map<Integer, ModeloRef> fetchModelos() {
        Map<Integer, ModeloRef> map = new HashMap<>();
        for (JsonNode n : fetchArray("modelo")) {
            Integer id = intField(n, "id_modelo", "idModelo", "id");
            if (id == null) {
                continue;
            }
            String nombre = textField(n, "nombre", "nombre_modelo", "nombreModelo");
            Integer idMarca = intField(n, "id_marca", "idMarca");
            map.put(id, new ModeloRef(nombre, idMarca));
        }
        return map;
    }

    private static List<VersionRef> fetchVersiones() {
        List<VersionRef> lista = new java.util.ArrayList<>();
        for (JsonNode n : fetchArray("version-modelo")) {
            Integer id = intField(n, "id_version", "idVersion",
                    "id_version_modelo", "idVersionModelo", "id");
            if (id == null) {
                continue;
            }
            String nombre = textField(n, "nombre", "nombre_version", "nombreVersion");
            Integer idModelo = intField(n, "id_modelo", "idModelo");
            lista.add(new VersionRef(id, nombre, idModelo));
        }
        return lista;
    }

    // ════════════════════════════════════════════════════════════════
    // CATALOGOS SIMPLES (estado-cita, estado-pago, tipo-pago, metodo...)
    // ════════════════════════════════════════════════════════════════

    /**
     * Nombre del estado de cita a partir de su id.
     *
     * @param id id del estado de cita (puede ser {@code null})
     * @return nombre legible, respaldo {@code "Estado #id"}, o {@code "-"}
     */
    public static String estadoCita(Integer id) {
        return catalogo("estado-cita", "Estado", id);
    }

    /**
     * Nombre del tipo de pago a partir de su id.
     *
     * @param id id del tipo de pago (puede ser {@code null})
     * @return nombre legible, respaldo {@code "Tipo #id"}, o {@code "-"}
     */
    public static String tipoPago(Integer id) {
        return catalogo("tipo-pago", "Tipo", id);
    }

    /**
     * Nombre del estado de pago a partir de su id.
     *
     * @param id id del estado de pago (puede ser {@code null})
     * @return nombre legible, respaldo {@code "Estado #id"}, o {@code "-"}
     */
    public static String estadoPago(Integer id) {
        return catalogo("estado-pago", "Estado", id);
    }

    /**
     * Nombre del metodo de pago a partir de su id.
     *
     * @param id id del metodo (puede ser {@code null})
     * @return nombre legible, respaldo {@code "Metodo #id"}, o {@code "-"}
     */
    public static String metodoPago(Integer id) {
        return catalogo("metodo", "Metodo", id);
    }

    /**
     * Nombre del taller a partir de su id.
     *
     * @param id id del taller (puede ser {@code null})
     * @return nombre legible, respaldo {@code "Taller #id"}, o {@code "-"}
     */
    public static String taller(Integer id) {
        if (id == null || id <= 0) {
            return "-";
        }
        String nombre = mapaTalleres().get(id);
        return nombre != null ? nombre : "Taller #" + id;
    }

    /**
     * Nombre de la empresa proveedora a partir de su id.
     *
     * @param id id del proveedor (puede ser {@code null})
     * @return nombre de la empresa, respaldo {@code "Proveedor #id"}
     */
    public static String proveedor(Integer id) {
        if (id == null || id <= 0) {
            return "-";
        }
        String nombre = mapaProveedores().get(id);
        return nombre != null ? nombre : "Proveedor #" + id;
    }

    private static Map<Integer, String> mapaTalleres() {
        return CACHE.computeIfAbsent("talleres", k -> {
            Map<Integer, String> map = new HashMap<>();
            for (Models.Taller t : ApiService.talleres()) {
                String nombre = t.nombre();
                map.put(t.idTaller(),
                        (nombre == null || nombre.isBlank())
                                ? "Taller #" + t.idTaller() : nombre.trim());
            }
            return Collections.unmodifiableMap(map);
        });
    }

    private static Map<Integer, String> mapaProveedores() {
        return CACHE.computeIfAbsent("proveedores", k -> {
            Map<Integer, String> map = new HashMap<>();
            for (Models.Proveedor p : ApiService.proveedores()) {
                String nombre = p.nombre();
                map.put(p.idProveedor(),
                        (nombre == null || nombre.isBlank())
                                ? "Proveedor #" + p.idProveedor() : nombre.trim());
            }
            return Collections.unmodifiableMap(map);
        });
    }

    /**
     * Resuelve un catalogo simple {@code id -> nombre} cacheado.
     *
     * @param recurso  segmento de ruta (ej. "estado-cita")
     * @param prefijo  prefijo del texto de respaldo
     * @param id       id buscado
     * @return nombre legible, respaldo {@code "prefijo #id"}, o {@code "-"}
     */
    private static String catalogo(String recurso, String prefijo, Integer id) {
        if (id == null || id <= 0) {
            return "-";
        }
        Map<Integer, String> mapa = CACHE.computeIfAbsent(recurso,
                k -> Collections.unmodifiableMap(fetchIdNombre(recurso)));
        String nombre = mapa.get(id);
        return nombre != null ? nombre : prefijo + " #" + id;
    }

    // ════════════════════════════════════════════════════════════════
    // INFRAESTRUCTURA HTTP / JSON
    // ════════════════════════════════════════════════════════════════

    /**
     * GET generico de un recurso y mapeo a {@code id -> nombre}.
     *
     * @param recurso segmento de ruta
     * @return mapa id->nombre (vacio si fallo la peticion)
     */
    private static Map<Integer, String> fetchIdNombre(String recurso) {
        return fetchIdNombre(recurso,
                "id", "id_" + recurso.replace('-', '_'));
    }

    /**
     * GET generico de un recurso y mapeo a {@code id -> nombre} probando
     * varios nombres de campo de id.
     *
     * @param recurso     segmento de ruta
     * @param camposIdExt nombres alternativos del campo id
     * @return mapa id->nombre (vacio si fallo la peticion)
     */
    private static Map<Integer, String> fetchIdNombre(
            String recurso, String... camposIdExt) {
        Map<Integer, String> map = new HashMap<>();
        for (JsonNode n : fetchArray(recurso)) {
            Integer id = intField(n, camposIdExt);
            if (id == null) {
                id = intField(n, "id");
            }
            if (id == null) {
                continue;
            }
            String nombre = textField(n,
                    "nombre", "nombre_estado", "nombreEstado",
                    "descripcion", "nombre_empresa", "nombreEmpresa");
            map.put(id, nombre == null || nombre.isBlank()
                    ? recurso + " #" + id : nombre);
        }
        return map;
    }

    /**
     * Hace {@code GET /api/<recurso>} y devuelve el JSON como arreglo de
     * nodos. Devuelve lista vacia ante cualquier error de red o parseo.
     *
     * @param recurso segmento de ruta despues de /api/
     * @return nodos del arreglo JSON (nunca {@code null})
     */
    private static List<JsonNode> fetchArray(String recurso) {
        String url = ApiConfig.getInstance().resolveEndpoint(recurso);
        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .timeout(Duration.ofSeconds(10))
                .header("Accept", "application/json")
                .header("Authorization",
                        ApiConfig.getInstance().getBasicAuthHeader())
                .GET()
                .build();
        try {
            HttpResponse<String> resp =
                    CLIENT.send(req, HttpResponse.BodyHandlers.ofString());
            if (resp.statusCode() < 200 || resp.statusCode() >= 300) {
                System.err.println("NameResolver GET " + url
                        + " -> HTTP " + resp.statusCode());
                return Collections.emptyList();
            }
            String body = resp.body();
            if (body == null || body.isBlank()) {
                return Collections.emptyList();
            }
            JsonNode root = ApiService.MAPPER.readTree(body);
            if (root.isArray()) {
                List<JsonNode> nodos = new java.util.ArrayList<>();
                root.forEach(nodos::add);
                return nodos;
            }
            return Collections.emptyList();
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            return Collections.emptyList();
        } catch (Exception ex) {
            System.err.println("NameResolver GET " + url
                    + " fallo -> " + ex.getMessage());
            return Collections.emptyList();
        }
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
                String texto = v.asText();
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
     * Mantiene la firma esperada por {@code LookupCaches}: precarga los
     * mapas mas usados para que la primera vista no espere.
     */
    public static void preload() {
        mapaClientes();
        mapaTalleres();
        mapaProveedores();
        mapaVersiones();
    }
}
