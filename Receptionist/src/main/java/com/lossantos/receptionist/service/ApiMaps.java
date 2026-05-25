package com.lossantos.receptionist.service;

import java.util.Map;

/** Utilidades de lectura flexible de mapas JSON de la API. */
final class ApiMaps {

    private ApiMaps() { }

    static int firstInt(Map<String, Object> m, String... keys) {
        for (String key : keys) {
            if (m.containsKey(key) && m.get(key) != null) {
                return asInt(m.get(key));
            }
        }
        return 0;
    }

    static double firstDouble(Map<String, Object> m, String... keys) {
        for (String key : keys) {
            if (m.containsKey(key) && m.get(key) != null) {
                return asDouble(m.get(key));
            }
        }
        return 0.0;
    }

    static String firstText(Map<String, Object> m, String... keys) {
        for (String key : keys) {
            if (m.containsKey(key) && m.get(key) != null) {
                return String.valueOf(m.get(key)).trim();
            }
        }
        return "";
    }

    static String nullableText(Map<String, Object> m, String key) {
        if (!m.containsKey(key) || m.get(key) == null) {
            return null;
        }
        String t = String.valueOf(m.get(key)).trim();
        return t.isEmpty() ? null : t;
    }

    static boolean firstBool(Map<String, Object> m, String... keys) {
        for (String key : keys) {
            if (m.containsKey(key) && m.get(key) != null) {
                Object v = m.get(key);
                if (v instanceof Boolean b) {
                    return b;
                }
                return Boolean.parseBoolean(String.valueOf(v));
            }
        }
        return false;
    }

    static int resolverId(Map<String, Object> m, String idKey, String... textKeys) {
        int id = firstInt(m, idKey);
        if (id > 0) {
            return id;
        }
        for (String key : textKeys) {
            if (!m.containsKey(key) || m.get(key) == null) {
                continue;
            }
            Object raw = m.get(key);
            if (raw instanceof Number n) {
                return n.intValue();
            }
            String text = String.valueOf(raw).trim();
            if (text.matches("\\d+")) {
                return Integer.parseInt(text);
            }
        }
        return 0;
    }

    static String nombrePorId(Map<Integer, String> mapa, int id, String fallback) {
        if (id > 0 && mapa.containsKey(id)) {
            return mapa.get(id);
        }
        if (fallback != null && !fallback.isBlank() && !fallback.matches("\\d+")) {
            return fallback;
        }
        if (id > 0) {
            return "#" + id;
        }
        return fallback == null || fallback.isBlank() ? "—" : fallback;
    }

    static String nombreCatalogo(Map<String, Object> m) {
        String nombre = firstText(m, "nombre", "descripcion", "nombreEstado",
                "descripcionEstado", "nombreEmpresa", "nombreTaller");
        if (nombre.isBlank()) {
            int id = firstInt(m, "id");
            nombre = id > 0 ? "#" + id : "—";
        }
        return nombre;
    }

    static String formatDireccion(Map<String, Object> m) {
        String calle = firstText(m, "calle", "nombreCalle");
        String ext = firstText(m, "numeroExt", "numero_ext");
        String colonia = firstText(m, "colonia", "nombreColonia");
        String municipio = firstText(m, "municipio", "nombreMunicipio");
        String estado = firstText(m, "estado", "nombreEstado");
        String cp = firstText(m, "cp");
        StringBuilder sb = new StringBuilder();
        appendPart(sb, calle);
        if (!ext.isBlank()) {
            appendPart(sb, "#" + ext);
        }
        appendPart(sb, colonia);
        appendPart(sb, municipio);
        appendPart(sb, estado);
        if (!cp.isBlank()) {
            appendPart(sb, "CP " + cp);
        }
        String refs = firstText(m, "referencias");
        if (!refs.isBlank()) {
            appendPart(sb, "(" + refs + ")");
        }
        return sb.isEmpty() ? "—" : sb.toString();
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

    private static int asInt(Object value) {
        if (value instanceof Number n) {
            return n.intValue();
        }
        try {
            return Integer.parseInt(String.valueOf(value).trim());
        } catch (Exception ex) {
            return 0;
        }
    }

    private static double asDouble(Object value) {
        if (value instanceof Number n) {
            return n.doubleValue();
        }
        try {
            return Double.parseDouble(String.valueOf(value).trim());
        } catch (Exception ex) {
            return 0.0;
        }
    }
}
