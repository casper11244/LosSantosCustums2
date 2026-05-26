package com.lossantos.mechanic.session;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.lossantos.mechanic.config.ApiConfig;
import com.lossantos.mechanic.config.ApiResource;
import com.lossantos.mechanic.service.ApiHttpClient;
import com.lossantos.mechanic.service.ApiMapper;

import java.nio.file.Files;
import java.nio.file.Path;

public final class LoginSessionBootstrap {

    private static final String ENV_VAR = "LOSSANTOS_SESSION_FILE";
    private static final ObjectMapper MAPPER = new ObjectMapper();

    private LoginSessionBootstrap() { }

    public static boolean applyIfPresent() {
        Path file = resolveSessionFile();
        if (file == null || !Files.isRegularFile(file)) {
            return false;
        }
        try {
            JsonNode root = MAPPER.readTree(file.toFile());
            applyApiConfig(root);
            UserSession.load(root);
            UserSession.empleado().ifPresent(emp -> {
                vincularMecanico(emp.idEmpleado());
            });
            return UserSession.isLoaded();
        } catch (Exception ex) {
            System.err.println("[LoginSessionBootstrap] " + ex.getMessage());
            return false;
        }
    }

    private static void vincularMecanico(int idEmpleado) {
        if (idEmpleado < 1) {
            return;
        }
        try {
            JsonNode root = ApiHttpClient.getTree(ApiResource.MECANICO);
            JsonNode array = root.isArray() ? root : root.path("content");
            if (!array.isArray()) {
                return;
            }
            for (JsonNode item : array) {
                var m = ApiMapper.mecanico(item);
                if (m.idEmpleado() == idEmpleado) {
                    ApiConfig.getInstance().setMecanicoId(m.idMecanico());
                    return;
                }
            }
        } catch (Exception ex) {
            System.err.println("[LoginSessionBootstrap] mecanico: " + ex.getMessage());
        }
    }

    private static void applyApiConfig(JsonNode root) {
        ApiConfig cfg = ApiConfig.getInstance();
        if (!root.path("apiHost").asText("").isBlank()) {
            cfg.setHost(root.path("apiHost").asText());
        }
        if (!root.path("apiScheme").asText("").isBlank()) {
            cfg.setScheme(root.path("apiScheme").asText());
        }
        if (!root.path("apiPrefix").asText("").isBlank()) {
            cfg.setApiPrefix(root.path("apiPrefix").asText());
        }
        if (!root.path("apiBasicUser").asText("").isBlank()) {
            cfg.setBasicUser(root.path("apiBasicUser").asText());
        }
        if (root.has("apiBasicPass")) {
            cfg.setBasicPassword(root.path("apiBasicPass").asText(""));
        }
    }

    private static Path resolveSessionFile() {
        String env = System.getenv(ENV_VAR);
        if (env != null && !env.isBlank()) {
            return Path.of(env.trim());
        }
        return Path.of(System.getProperty("user.home"), ".lossantos", "session.json");
    }
}
