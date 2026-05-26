package com.lossantos.login.session;

import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Escribe la sesion de login en un archivo JSON compartido entre procesos.
 */
public final class SessionFileStore {

    public static final String ENV_VAR = "LOSSANTOS_SESSION_FILE";

    private static final ObjectMapper MAPPER = new ObjectMapper();

    private SessionFileStore() { }

    public static Path defaultPath() {
        return Path.of(System.getProperty("user.home"), ".lossantos", "session.json");
    }

    public static Path write(LoginSessionSnapshot snapshot) throws IOException {
        Path file = defaultPath();
        Files.createDirectories(file.getParent());
        MAPPER.writerWithDefaultPrettyPrinter()
                .writeValue(file.toFile(), snapshot.toJson());
        return file.toAbsolutePath().normalize();
    }
}
