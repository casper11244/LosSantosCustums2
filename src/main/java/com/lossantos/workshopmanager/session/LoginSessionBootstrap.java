package com.lossantos.workshopmanager.session;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.lossantos.workshopmanager.config.ApiConfig;

import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Lee la sesion generada por el login y aplica API + empleado al arranque.
 */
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
            UserSession.empleado().ifPresent(emp ->
                    ApiConfig.getInstance().setEmpleadoId(emp.idEmpleado()));
            return UserSession.isLoaded();
        } catch (Exception ex) {
            System.err.println("[LoginSessionBootstrap] " + ex.getMessage());
            return false;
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
