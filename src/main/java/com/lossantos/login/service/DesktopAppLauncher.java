package com.lossantos.login.service;

import com.lossantos.login.session.SessionFileStore;

import java.io.File;
import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Arranca la interfaz de escritorio correspondiente a cada rol.
 *
 * <p>Desde que todo el sistema vive en un unico JAR, esta clase ya no busca
 * proyectos Maven hermanos: vuelve a lanzar <em>el mismo JAR</em> que esta
 * en ejecucion, pasandole como argumento el rol cuya interfaz debe abrirse
 * (ver {@code com.lossantos.app.AppEntry}).</p>
 *
 * <p>Si la aplicacion no se esta ejecutando desde un JAR (por ejemplo,
 * durante el desarrollo con {@code mvn javafx:run}), recurre a relanzar la
 * clase {@code AppEntry} con el classpath actual.</p>
 *
 * @author Los Santos Customs - Equipo de Desarrollo
 * @version 1.0.0
 */
public final class DesktopAppLauncher {

    /** Clase de entrada unica del JAR que enruta hacia cada interfaz. */
    private static final String ENTRY_CLASS = "com.lossantos.app.AppEntry";

    public record LaunchResult(boolean ok, String message) { }

    private DesktopAppLauncher() { }

    /**
     * Abre la interfaz de escritorio del rol indicado.
     *
     * @param role        rol del usuario autenticado
     * @param sessionFile archivo JSON con la sesion a compartir
     * @return resultado del intento, con un mensaje legible
     */
    public static LaunchResult launch(UserRole role, Path sessionFile) {
        if (!role.abreAppEscritorio()) {
            return new LaunchResult(false, "El rol no tiene interfaz de escritorio.");
        }
        if (sessionFile == null || !Files.isRegularFile(sessionFile)) {
            return new LaunchResult(false,
                    "No se guardo el archivo de sesion para la aplicacion.");
        }

        List<String> command = buildCommand(role);
        if (command == null) {
            return new LaunchResult(false,
                    "No se pudo localizar el ejecutable de la aplicacion.");
        }

        try {
            ProcessBuilder pb = new ProcessBuilder(command);
            pb.environment().put(
                    SessionFileStore.ENV_VAR,
                    sessionFile.toAbsolutePath().toString());
            pb.redirectOutput(ProcessBuilder.Redirect.DISCARD);
            pb.redirectError(ProcessBuilder.Redirect.DISCARD);
            pb.start();
            return new LaunchResult(true,
                    "Se abrio la interfaz de " + role.interfazLegible() + ".");
        } catch (IOException ex) {
            return new LaunchResult(false,
                    "No se pudo iniciar la aplicacion: " + ex.getMessage());
        }
    }

    /**
     * Construye el comando que relanza este mismo JAR pidiendo la interfaz
     * del rol. El argumento de rol se corresponde con el nombre del enum
     * {@link UserRole}, que {@code AppEntry} sabe interpretar.
     */
    private static List<String> buildCommand(UserRole role) {
        List<String> cmd = new ArrayList<>();
        cmd.add(resolveJavaBinary());

        Path jar = resolveOwnJar();
        if (jar != null) {
            // Ejecucion normal: java -jar LosSantosCustoms.jar <ROL>
            cmd.add("-jar");
            cmd.add(jar.toAbsolutePath().toString());
        } else {
            // Modo desarrollo (sin JAR): reutiliza el classpath actual.
            cmd.add("-cp");
            cmd.add(System.getProperty("java.class.path"));
            cmd.add(ENTRY_CLASS);
        }
        cmd.add(role.name());
        return cmd;
    }

    /**
     * Devuelve la ruta del JAR desde el que se ejecuta la aplicacion, o
     * {@code null} si no se esta ejecutando empaquetada.
     */
    static Path resolveOwnJar() {
        try {
            File location = new File(DesktopAppLauncher.class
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
