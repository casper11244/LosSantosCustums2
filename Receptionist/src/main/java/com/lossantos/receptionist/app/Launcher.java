package com.lossantos.receptionist.app;

/**
 * Punto de entrada de la aplicacion del Recepcionista.
 *
 * <p>Esta clase intermedia es una practica habitual al empaquetar
 * aplicaciones JavaFX en un JAR: arranca {@link ReceptionistApp} sin que la
 * clase principal extienda directamente {@code Application}, evitando el
 * error de "JavaFX runtime components are missing" en ciertos entornos.</p>
 *
 * @author Los Santos Customs - Equipo de Desarrollo
 * @version 1.0.0
 */
public final class Launcher {

    private Launcher() {
        // Clase de arranque, no instanciable
    }

    /**
     * Arranca la aplicacion JavaFX.
     *
     * @param args argumentos de linea de comandos
     */
    public static void main(String[] args) {
        ReceptionistApp.main(args);
    }
}
