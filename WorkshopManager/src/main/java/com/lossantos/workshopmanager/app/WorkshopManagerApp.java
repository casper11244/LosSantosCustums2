package com.lossantos.workshopmanager.app;

import com.lossantos.workshopmanager.session.LoginSessionBootstrap;
import com.lossantos.workshopmanager.util.ThemeManager;
import com.lossantos.workshopmanager.util.WindowSizing;
import com.lossantos.workshopmanager.view.MainView;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Stage;

/**
 * Punto de entrada JavaFX de WorkshopManager.
 *
 * Sistema de gestion para taller mecanico - Los Santos Customs.
 * Interfaz del JEFE DE TALLER (sin pantalla de login, acceso total).
 *
 * La aplicacion esta conectada a la API SantosCustoms vía ApiService.
 * La IP/credenciales del servidor se configuran en la vista de Ajustes.
 */
public class WorkshopManagerApp extends Application {

    private static final String APP_TITLE = "WorkshopManager - Los Santos Customs";

    @Override
    public void start(Stage stage) {
        LoginSessionBootstrap.applyIfPresent();
        MainView mainView = new MainView();

        Scene scene = new Scene(mainView.getRoot(),
                WindowSizing.initialWidth(), WindowSizing.initialHeight());

        // El gestor de temas aplica base.css + el tema guardado
        ThemeManager.getInstance().register(scene);

        // Cerrar sesion: MainView muestra la pantalla de espera y vuelve a
        // abrir el login; aqui solo cerramos esta aplicacion al terminar.
        mainView.setOnLogout(Platform::exit);

        stage.setTitle(APP_TITLE);
        stage.setScene(scene);
        // Tamano inicial, minimos seguros y centrado segun la pantalla.
        WindowSizing.apply(stage);

        // Icono de la ventana
        try {
            stage.getIcons().add(new Image(getClass().getResourceAsStream(
                    "/com/lossantos/workshopmanager/images/logo.png")));
        } catch (Exception ignored) {
            // sin icono si no se encuentra el recurso
        }

        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
