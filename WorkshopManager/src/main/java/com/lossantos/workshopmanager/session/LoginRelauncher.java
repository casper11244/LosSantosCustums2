package com.lossantos.workshopmanager.session;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.stream.Stream;

/**
 * Vuelve a arrancar la interfaz de Login ({@code log}) como un proceso
 * independiente.
 *
 * <p>Esta clase es la contraparte de {@code DesktopAppLauncher} del modulo
 * {@code log}: alli el login abre la app de escritorio del rol; aqui la app
 * de escritorio vuelve a abrir el login al cerrar sesion.</p>
 *
 * <p>Busca el proyecto {@code log} entre las carpetas hermanas y lo lanza,
 * preferentemente desde su fat-jar de {@code target/}; si no existe, recurre
 * a {@code mvn -f log/pom.xml javafx:run}.</p>
 *
 * @author Los Santos Customs - Equipo de Desarrollo
 * @version 1.0.0
 */
public final class LoginRelauncher {

    /** Carpeta del modulo Maven del login. */
    private static final String LOGIN_FOLDER = "log";

    /** Resultado del intento de relanzamiento. */
    public record Result(boolean ok, String message) { }

    private LoginRelauncher() {
        // Clase de utilidad, no instanciable
    }

    /**
     * Lanza el login como proceso nuevo.
     *
     * @return resultado del intento, con un mensaje legible si falla
     */
    public static Result relaunch() {
        Path root = resolveAppsRoot();
        Path projectDir = root.resolve(LOGIN_FOLDER);
        Path pom = projectDir.resolve("pom.xml");

        if (!Files.isRegularFile(pom)) {
            return new Result(false,
                    "No se encontro el proyecto de login (log) en "
                    + root.toAbsolutePath() + ".");
        }

        Path fatJar = findFatJar(projectDir);
        List<String> command = buildCommand(pom, fatJar);

        try {
            ProcessBuilder pb = new ProcessBuilder(command);
            pb.directory(projectDir.toFile());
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
     * Construye el comando de arranque: fat-jar si existe, si no Maven.
     */
    private static List<String> buildCommand(Path pom, Path fatJar) {
        List<String> cmd = new ArrayList<>();
        if (fatJar != null) {
            cmd.add(resolveJavaBinary());
            cmd.add("-jar");
            cmd.add(fatJar.toAbsolutePath().toString());
            return cmd;
        }
        cmd.add(resolveMavenBinary());
        cmd.add("-q");
        cmd.add("-f");
        cmd.add(pom.toAbsolutePath().toString());
        cmd.add("javafx:run");
        return cmd;
    }

    /**
     * Busca un fat-jar ejecutable dentro de {@code target/} del login.
     */
    private static Path findFatJar(Path projectDir) {
        Path target = projectDir.resolve("target");
        if (!Files.isDirectory(target)) {
            return null;
        }
        try (Stream<Path> jars = Files.list(target)) {
            return jars
                    .filter(p -> {
                        String name = p.getFileName().toString()
                                .toLowerCase(Locale.ROOT);
                        return name.endsWith(".jar")
                                && !name.endsWith("-original.jar")
                                && !name.contains("javadoc")
                                && !name.contains("sources");
                    })
                    .filter(p -> {
                        try {
                            return Files.size(p) > 500_000;
                        } catch (IOException e) {
                            return false;
                        }
                    })
                    .findFirst()
                    .orElse(null);
        } catch (IOException ex) {
            return null;
        }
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

    /** Ruta del binario de Maven. */
    private static String resolveMavenBinary() {
        String env = System.getenv("MAVEN_CMD");
        if (env != null && !env.isBlank()) {
            return env;
        }
        return "mvn";
    }

    /**
     * Localiza la carpeta raiz donde conviven {@code log}, {@code Mechanic},
     * {@code WorkshopManager}, etc. Orden de busqueda: propiedad del sistema,
     * variable de entorno y, por ultimo, heuristica desde el directorio
     * de trabajo actual.
     *
     * @return carpeta raiz de los proyectos
     */
    static Path resolveAppsRoot() {
        String prop = System.getProperty("lossantos.apps.root");
        if (prop != null && !prop.isBlank()) {
            return Path.of(prop).toAbsolutePath().normalize();
        }
        String env = System.getenv("LOSSANTOS_APPS_ROOT");
        if (env != null && !env.isBlank()) {
            return Path.of(env).toAbsolutePath().normalize();
        }

        Path cwd = Path.of("").toAbsolutePath().normalize();
        if (hasLogin(cwd)) {
            return cwd;
        }
        if (hasLogin(cwd.getParent())) {
            return cwd.getParent();
        }
        return cwd.getParent() != null ? cwd.getParent() : cwd;
    }

    /** Indica si la carpeta dada contiene el proyecto del login. */
    private static boolean hasLogin(Path root) {
        if (root == null) {
            return false;
        }
        return Files.isDirectory(root.resolve(LOGIN_FOLDER))
                && Files.isRegularFile(
                        root.resolve(LOGIN_FOLDER).resolve("pom.xml"));
    }
}
