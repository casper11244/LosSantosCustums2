package com.lossantos.workshopmanager.session;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.lossantos.workshopmanager.model.Models;

import java.util.Optional;

/**
 * Sesion del usuario que inicio en la app de login (archivo JSON compartido).
 */
public final class UserSession {

    private static final ObjectMapper MAPPER = new ObjectMapper()
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

    private static boolean loaded;
    private static int idAutenticacion = -1;
    private static String email = "";
    private static String idRol = "";
    private static Models.Empleado empleado;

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
        if (emp != null && !emp.isNull() && !emp.isMissingNode()) {
            empleado = MAPPER.convertValue(emp, Models.Empleado.class);
        }
    }

    public static void reset() {
        loaded = false;
        idAutenticacion = -1;
        email = "";
        idRol = "";
        empleado = null;
    }

    public static boolean isLoaded() {
        return loaded;
    }

    public static int idAutenticacion() {
        return idAutenticacion;
    }

    public static String email() {
        return email;
    }

    public static String idRol() {
        return idRol;
    }

    public static Optional<Models.Empleado> empleado() {
        return Optional.ofNullable(empleado);
    }
}
