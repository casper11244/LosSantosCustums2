package com.lossantos.app;

/**
 * Punto de entrada unificado del JAR de Los Santos Customs.
 *
 * <p>El proyecto agrupa cinco interfaces (Login, Mecanico, Recepcionista,
 * Almacen y Jefe de Taller) dentro de un unico JAR ejecutable. Cada interfaz
 * conserva su propia clase {@code Launcher} y su propia clase
 * {@code Application} de JavaFX, tal y como estaban en los proyectos
 * originales.</p>
 *
 * <p>Esta clase decide cual de ellas arrancar a partir del primer argumento
 * de linea de comandos:</p>
 * <pre>
 *   java -jar LosSantosCustoms.jar            -&gt; Login (por defecto)
 *   java -jar LosSantosCustoms.jar LOGIN      -&gt; Login
 *   java -jar LosSantosCustoms.jar MECANICO   -&gt; Interfaz de Mecanico
 *   java -jar LosSantosCustoms.jar RECEPCIONISTA -&gt; Interfaz de Recepcion
 *   java -jar LosSantosCustoms.jar ALMACEN    -&gt; Interfaz de Almacen
 *   java -jar LosSantosCustoms.jar ADMIN      -&gt; Interfaz de Jefe de Taller
 * </pre>
 *
 * <p>El login utiliza este mecanismo para abrir la interfaz del rol
 * autenticado: en lugar de buscar un proyecto Maven hermano, vuelve a
 * lanzar <em>este mismo JAR</em> con el argumento del rol. De esta forma
 * todo el sistema vive en un unico ejecutable.</p>
 *
 * @author Los Santos Customs - Equipo de Desarrollo
 * @version 1.0.0
 */
public final class AppEntry {

    private AppEntry() {
        // Clase de arranque, no instanciable
    }

    /**
     * Argumento que identifica a cada interfaz. Coincide con los nombres de
     * rol que maneja el login ({@code com.lossantos.login.service.UserRole}).
     */
    public enum Target {
        LOGIN,
        MECANICO,
        RECEPCIONISTA,
        ALMACEN,
        ADMIN;

        /** Convierte el texto de un argumento en un destino valido. */
        public static Target from(String value) {
            if (value == null || value.isBlank()) {
                return LOGIN;
            }
            return switch (value.trim().toUpperCase()) {
                case "MECANICO"            -> MECANICO;
                case "RECEPCIONISTA"       -> RECEPCIONISTA;
                case "ALMACEN"             -> ALMACEN;
                case "ADMIN", "WORKSHOP"   -> ADMIN;
                default                    -> LOGIN;
            };
        }
    }

    /**
     * Arranca la interfaz indicada por el primer argumento.
     *
     * @param args el primer elemento (opcional) selecciona la interfaz;
     *             el resto se reenvia tal cual a la aplicacion destino.
     */
    public static void main(String[] args) {
        Target target = Target.from(args.length > 0 ? args[0] : null);

        // Reenvia los argumentos restantes a la aplicacion destino.
        String[] rest = args.length > 1
                ? java.util.Arrays.copyOfRange(args, 1, args.length)
                : new String[0];

        switch (target) {
            case MECANICO ->
                    com.lossantos.mechanic.app.Launcher.main(rest);
            case RECEPCIONISTA ->
                    com.lossantos.receptionist.app.Launcher.main(rest);
            case ALMACEN ->
                    com.lossantos.warehouse.app.Launcher.main(rest);
            case ADMIN ->
                    com.lossantos.workshopmanager.app.Launcher.main(rest);
            case LOGIN ->
                    com.lossantos.login.app.Launcher.main(rest);
        }
    }
}
