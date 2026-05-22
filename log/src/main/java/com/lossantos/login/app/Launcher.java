package com.lossantos.login.app;

/**
 * Launcher de la aplicacion.
 *
 * Arrancar la app por esta clase (en lugar de directamente por LoginApp)
 * evita el error "JavaFX runtime components are missing" cuando se ejecuta
 * el fat-jar, ya que esta clase NO extiende javafx.application.Application.
 */
public final class Launcher {

    private Launcher() { }

    public static void main(String[] args) {
        LoginApp.main(args);
    }
}
