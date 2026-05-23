package com.lossantos.workshopmanager.app;

import com.lossantos.workshopmanager.session.LoginSessionBootstrap;
import com.lossantos.workshopmanager.util.ThemeManager;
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

        Scene scene = new Scene(mainView.getRoot(), 1320, 820);

        // El gestor de temas aplica base.css + el tema guardado
        ThemeManager.getInstance().register(scene);

        // Cerrar sesion: por ahora solo cierra la aplicacion
        mainView.setOnLogout(() -> {
            // Aqui en el futuro se podria volver a una pantalla de login.
            // Segun lo solicitado, de momento solo cierra.
            Platform.exit();
        });

        stage.setTitle(APP_TITLE);
        stage.setScene(scene);
        stage.setMinWidth(1080);
        stage.setMinHeight(680);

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
