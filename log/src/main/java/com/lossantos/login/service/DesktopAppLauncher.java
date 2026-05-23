package com.lossantos.login.service;

import com.lossantos.login.session.SessionFileStore;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.stream.Stream;

/**
 * Arranca la interfaz de escritorio correspondiente a cada rol
 * como proceso independiente (modulo Maven hermano de {@code log}).
 */
public final class DesktopAppLauncher {

    public record LaunchResult(boolean ok, String message) { }

    private DesktopAppLauncher() { }

    public static LaunchResult launch(UserRole role, Path sessionFile) {
        if (!role.abreAppEscritorio()) {
            return new LaunchResult(false, "El rol no tiene interfaz de escritorio.");
        }
        if (sessionFile == null || !Files.isRegularFile(sessionFile)) {
            return new LaunchResult(false,
                    "No se guardo el archivo de sesion para la aplicacion.");
        }

        Path root = resolveAppsRoot();
        Path projectDir = root.resolve(role.projectFolder());
        Path pom = projectDir.resolve("pom.xml");

        if (!Files.isRegularFile(pom)) {
            return new LaunchResult(false,
                    "No se encontro el proyecto " + role.projectFolder()
                            + " en " + root.toAbsolutePath()
                            + ". Verifica que los modulos esten en la misma carpeta que log.");
        }

        Path fatJar = findFatJar(projectDir);
        List<String> command = buildCommand(projectDir, pom, fatJar);

        try {
            ProcessBuilder pb = new ProcessBuilder(command);
            pb.directory(projectDir.toFile());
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

    private static List<String> buildCommand(Path projectDir, Path pom, Path fatJar) {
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

    private static Path findFatJar(Path projectDir) {
        Path target = projectDir.resolve("target");
        if (!Files.isDirectory(target)) {
            return null;
        }
        try (Stream<Path> jars = Files.list(target)) {
            return jars
                    .filter(p -> {
                        String name = p.getFileName().toString().toLowerCase(Locale.ROOT);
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

    private static String resolveMavenBinary() {
        String env = System.getenv("MAVEN_CMD");
        if (env != null && !env.isBlank()) {
            return env;
        }
        return "mvn";
    }

    /**
     * Raiz donde conviven log, Mechanic, WorkshopManager, etc.
     * Orden: propiedad del sistema, variable de entorno, heuristica desde cwd.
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
        if (hasSiblingApps(cwd)) {
            return cwd;
        }
        if (hasSiblingApps(cwd.getParent())) {
            return cwd.getParent();
        }
        if ("log".equalsIgnoreCase(cwd.getFileName().toString())
                && hasSiblingApps(cwd.getParent())) {
            return cwd.getParent();
        }
        return cwd.getParent() != null ? cwd.getParent() : cwd;
    }

    private static boolean hasSiblingApps(Path root) {
        if (root == null) {
            return false;
        }
        return Files.isDirectory(root.resolve("Mechanic"))
                && Files.isDirectory(root.resolve("WorkshopManager"));
    }
}
