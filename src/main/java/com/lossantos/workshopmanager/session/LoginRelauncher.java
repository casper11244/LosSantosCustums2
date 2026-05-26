package com.lossantos.workshopmanager.session;

import java.io.File;
import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Vuelve a abrir la pantalla de Login al cerrar sesion.
 *
 * <p>Desde que todo el sistema vive en un unico JAR, esta clase ya no busca
 * el proyecto {@code log} entre carpetas hermanas: simplemente relanza
 * <em>el mismo JAR</em> en ejecucion sin argumentos, lo que arranca la
 * interfaz de Login (ver {@code com.lossantos.app.AppEntry}).</p>
 *
 * <p>Si la aplicacion no corre desde un JAR (modo desarrollo), recurre a
 * relanzar la clase de entrada con el classpath actual.</p>
 *
 * @author Los Santos Customs - Equipo de Desarrollo
 * @version 1.0.0
 */
public final class LoginRelauncher {

    /** Clase de entrada unica del JAR. */
    private static final String ENTRY_CLASS = "com.lossantos.app.AppEntry";

    /** Resultado del intento de relanzamiento. */
    public record Result(boolean ok, String message) { }

    private LoginRelauncher() {
        // Clase de utilidad, no instanciable
    }

    /**
     * Lanza el Login como un proceso nuevo.
     *
     * @return resultado del intento, con un mensaje legible si falla
     */
    public static Result relaunch() {
        List<String> command = buildCommand();
        if (command == null) {
            return new Result(false,
                    "No se pudo localizar el ejecutable de la aplicacion.");
        }
        try {
            ProcessBuilder pb = new ProcessBuilder(command);
            pb.redirectOutput(ProcessBuilder.Redirect.DISCARD);
            pb.redirectError(ProcessBuilder.Redirect.DISCARD);
            pb.start();
            return new Result(true, "Se abrio la pantalla de inicio de sesion.");
        } catch (IOException ex) {
            return new Result(false,
                    "No se pudo abrir el login: " + ex.getMessage());
        }
    }

    /**
     * Construye el comando que relanza este mismo JAR sin argumentos
     * (lo que hace que {@code AppEntry} arranque la interfaz de Login).
     */
    private static List<String> buildCommand() {
        List<String> cmd = new ArrayList<>();
        cmd.add(resolveJavaBinary());

        Path jar = resolveOwnJar();
        if (jar != null) {
            cmd.add("-jar");
            cmd.add(jar.toAbsolutePath().toString());
        } else {
            cmd.add("-cp");
            cmd.add(System.getProperty("java.class.path"));
            cmd.add(ENTRY_CLASS);
        }
        // Sin argumento de rol: AppEntry arranca el Login por defecto.
        return cmd;
    }

    /**
     * Devuelve la ruta del JAR desde el que se ejecuta la aplicacion, o
     * {@code null} si no se esta ejecutando empaquetada.
     */
    private static Path resolveOwnJar() {
        try {
            File location = new File(LoginRelauncher.class
                    .getProtectionDomain()
                    .getCodeSource()
                    .getLocation()
                    .toURI());
            if (location.isFile()
                    && location.getName().toLowerCase().endsWith(".jar")) {
                return location.toPath();
            }
        } catch (URISyntaxException | NullPointerException | SecurityException ex) {
            // Sin JAR localizable: se usara el modo desarrollo.
        }
        return null;
    }

    /** Ruta del binario {@code java} del JDK en uso. */
    private static String resolveJavaBinary() {
        String javaHome = System.getProperty("java.home");
        if (javaHome != null && !javaHome.isBlank()) {
            Path bin = Path.of(javaHome, "bin", "java");
            if (Files.isExecutable(bin)) {
                return bin.toAbsolutePath().toString();
            }
        }
        return "java";
    }
}
