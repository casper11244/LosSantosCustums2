package com.lossantos.login.session;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.lossantos.login.config.LoginConfig;
import com.lossantos.login.service.AuthService;

/**
 * Datos de sesion que el login pasa a las apps de escritorio (JSON en disco).
 */
public record LoginSessionSnapshot(
        int idAutenticacion,
        String email,
        String idRol,
        String apiHost,
        String apiScheme,
        String apiPrefix,
        String apiBasicUser,
        String apiBasicPass,
        JsonNode empleado) {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    public static LoginSessionSnapshot from(
            AuthService.Sesion sesion,
            JsonNode empleado,
            LoginConfig cfg) {
        return new LoginSessionSnapshot(
                sesion.idAutenticacion(),
                sesion.email(),
                sesion.idRol() == null ? "" : sesion.idRol(),
                cfg.getHost(),
                cfg.getScheme(),
                cfg.getApiPrefix(),
                cfg.getBasicUser(),
                cfg.getBasicPassword(),
                empleado == null || empleado.isNull() ? null : empleado);
    }

    public ObjectNode toJson() {
        ObjectNode root = MAPPER.createObjectNode();
        root.put("version", 1);
        root.put("idAutenticacion", idAutenticacion);
        root.put("email", email);
        root.put("idRol", idRol);
        root.put("apiHost", apiHost);
        root.put("apiScheme", apiScheme);
        root.put("apiPrefix", apiPrefix);
        root.put("apiBasicUser", apiBasicUser);
        root.put("apiBasicPass", apiBasicPass);
        if (empleado != null && !empleado.isNull()) {
            root.set("empleado", empleado);
        }
        return root;
    }
}
