package com.lossantos.login.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.lossantos.login.config.LoginConfig;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

/**
 * Busca el empleado vinculado a {@code idAutenticacion} en GET /api/empleado.
 */
public final class EmpleadoLookup {

    private static final HttpClient CLIENT = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(6))
            .build();

    private static final ObjectMapper MAPPER = new ObjectMapper();

    private EmpleadoLookup() { }

    /**
     * @param idAutenticacion id devuelto por POST /api/autenticacion/login
     * @return nodo del empleado o {@code null} si no se encuentra
     */
    public static JsonNode buscarPorAutenticacion(int idAutenticacion) {
        if (idAutenticacion < 1) {
            return null;
        }
        LoginConfig cfg = LoginConfig.getInstance();
        String url = cfg.getBaseUrl() + cfg.getApiPrefix() + "/empleado";

        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .timeout(Duration.ofSeconds(12))
                .header("Accept", "application/json")
                .header("Authorization", cfg.getBasicAuthHeader())
                .GET()
                .build();

        try {
            HttpResponse<String> resp =
                    CLIENT.send(req, HttpResponse.BodyHandlers.ofString());
            if (resp.statusCode() < 200 || resp.statusCode() >= 300) {
                return null;
            }
            JsonNode root = MAPPER.readTree(resp.body());
            JsonNode array = root.isArray() ? root : root.path("content");
            if (!array.isArray()) {
                array = root.path("data");
            }
            if (!array.isArray()) {
                return null;
            }
            for (JsonNode item : array) {
                int idAuth = item.path("idAutenticacion").asInt(-1);
                if (idAuth < 0) {
                    idAuth = item.path("id_autenticacion").asInt(-1);
                }
                if (idAuth == idAutenticacion) {
                    return item;
                }
            }
        } catch (Exception ex) {
            System.err.println("[EmpleadoLookup] " + ex.getMessage());
        }
        return null;
    }
}
