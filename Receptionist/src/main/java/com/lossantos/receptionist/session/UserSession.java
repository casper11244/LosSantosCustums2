package com.lossantos.receptionist.session;

import com.fasterxml.jackson.databind.JsonNode;

public final class UserSession {

    private static boolean loaded;
    private static int idAutenticacion = -1;
    private static String email = "";
    private static String idRol = "";
    private static int idEmpleado = -1;
    private static String nombre = "";
    private static String apellidoP = "";
    private static String apellidoM = "";
    private static String curp = "";
    private static String rfc = "";
    private static String telefono = "";
    private static String fechaContratacion = "";
    private static String rol = "";
    private static double salarioMensual;
    private static Integer idPuesto;
    private static Integer idTaller;

    private UserSession() { }

    public static void load(JsonNode root) {
        reset();
        if (root == null || root.isNull()) {
            return;
        }
        loaded = true;
        idAutenticacion = root.path("idAutenticacion").asInt(-1);
        email = root.path("email").asText("");
        idRol = root.path("idRol").asText("");
        JsonNode emp = root.path("empleado");
        if (emp == null || emp.isNull() || emp.isMissingNode()) {
            return;
        }
        idEmpleado = emp.path("idEmpleado").asInt(emp.path("id_empleado").asInt(-1));
        nombre = emp.path("nombre").asText("");
        apellidoP = emp.path("apellidoP").asText(emp.path("apellido_p").asText(""));
        apellidoM = emp.path("apellidoM").asText(emp.path("apellido_m").asText(""));
        curp = emp.path("curp").asText("");
        rfc = emp.path("rfc").asText("");
        telefono = emp.path("telefono").asText("");
        fechaContratacion = emp.path("fechaContratacion")
                .asText(emp.path("fecha_contratacion").asText(""));
        rol = emp.path("rol").asText("");
        salarioMensual = emp.path("salarioMensual")
                .asDouble(emp.path("salario_mensual").asDouble(0));
        if (emp.has("idPuesto")) {
            idPuesto = emp.path("idPuesto").asInt();
        } else if (emp.has("id_puesto")) {
            idPuesto = emp.path("id_puesto").asInt();
        }
        if (emp.has("idTaller")) {
            idTaller = emp.path("idTaller").asInt();
        } else if (emp.has("id_taller")) {
            idTaller = emp.path("id_taller").asInt();
        }
    }

    public static void reset() {
        loaded = false;
        idAutenticacion = -1;
        email = "";
        idRol = "";
        idEmpleado = -1;
        nombre = "";
        apellidoP = "";
        apellidoM = "";
        curp = "";
        rfc = "";
        telefono = "";
        fechaContratacion = "";
        rol = "";
        salarioMensual = 0;
        idPuesto = null;
        idTaller = null;
    }

    public static boolean isLoaded() {
        return loaded;
    }

    public static boolean tieneEmpleado() {
        return idEmpleado >= 1;
    }

    public static String email() {
        return email;
    }

    public static int idEmpleado() {
        return idEmpleado;
    }

    public static int idAutenticacion() {
        return idAutenticacion;
    }

    public static String nombreCompleto() {
        return (nombre + " " + apellidoP + " " + apellidoM).trim().replaceAll("\\s+", " ");
    }

    public static String rol() {
        return rol;
    }

    public static String curp() {
        return curp;
    }

    public static String rfc() {
        return rfc;
    }

    public static String telefono() {
        return telefono;
    }

    public static String fechaContratacion() {
        return fechaContratacion;
    }

    public static String formatSalario() {
        if (salarioMensual <= 0) {
            return "-";
        }
        return String.format("$%,.2f MXN", salarioMensual);
    }

    public static String tallerTexto() {
        return idTaller != null ? "Taller #" + idTaller : "-";
    }

    public static String iniciales() {
        String nc = nombreCompleto();
        if (nc.isBlank()) {
            return "RC";
        }
        String[] p = nc.split("\\s+");
        StringBuilder sb = new StringBuilder();
        sb.append(Character.toUpperCase(p[0].charAt(0)));
        if (p.length > 1) {
            sb.append(Character.toUpperCase(p[1].charAt(0)));
        }
        return sb.toString();
    }
}
