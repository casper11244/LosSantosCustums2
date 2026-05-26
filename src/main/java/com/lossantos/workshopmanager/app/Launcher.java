package com.lossantos.workshopmanager.app;

/**
 * Launcher de WorkshopManager.
 *
 * Clase intermedia que NO extiende javafx.application.Application.
 * Sirve para poder ejecutar la aplicacion empaquetada como JAR sin que el
 * runtime exija el module-path de JavaFX explicitamente.
 *
 * Es el mainClass declarado en el pom.xml.
 */
public final class Launcher {

    private Launcher() { }

    public static void main(String[] args) {
        WorkshopManagerApp.main(args);
    }
}
