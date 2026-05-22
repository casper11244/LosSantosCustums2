package com.lossantos.login.app;

import com.lossantos.login.service.AuthService;
import com.lossantos.login.util.Animations;
import com.lossantos.login.view.LoginView;
import com.lossantos.login.view.WelcomeView;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

/**
 * Punto de entrada JavaFX - Interfaz de Login de Los Santos Customs.
 *
 * Esta entrega es UNICAMENTE la interfaz de inicio de sesion del personal
 * (recepcionista, jefe de taller, almacen, mecanicos). Tematica GTA VI.
 *
 * FLUJO:
 *   1. Arranca en la pantalla de LOGIN.
 *   2. Al autenticarse contra la API, en lugar de abrir el panel real del
 *      area se muestra una WelcomeView que confirma el acceso e indica
 *      que interfaz deberia abrirse (ej. "Abriste interfaz Almacen").
 *   3. El desarrollador conecta aqui la interfaz real de cada area.
 *
 * La IP del servidor NO es fija: el usuario la captura en el panel de
 * Ajustes del login. La paleta de color y los efectos visuales tambien se
 * personalizan ahi.
 */
public class LoginApp extends Application {

    private static final String APP_TITLE = "Los Santos Customs - Acceso";

    private Scene scene;
    private StackPane sceneRoot;

    @Override
    public void start(Stage stage) {
        sceneRoot = new StackPane();
        scene = new Scene(sceneRoot, 1320, 820);

        // Hoja de estilos del login
        try {
            scene.getStylesheets().add(getClass().getResource(
                    "/com/lossantos/login/styles/login.css").toExternalForm());
        } catch (Exception ex) {
            System.err.println("No se encontro login.css: " + ex.getMessage());
        }

        showLogin();

        stage.setTitle(APP_TITLE);
        stage.setScene(scene);
        stage.setMinWidth(1024);
        stage.setMinHeight(680);
        stage.show();
    }

    /** Muestra la pantalla de login. */
    private void showLogin() {
        LoginView login = new LoginView();
        login.setOnBack(Platform::exit);
        login.setOnLoginSuccess(sesion -> {
            login.dispose();
            showWelcome(sesion);
        });
        sceneRoot.getChildren().setAll(login.getRoot());
    }

    /**
     * Pantalla de bienvenida (placeholder). Aqui el desarrollador conecta
     * la interfaz real correspondiente al rol del usuario.
     */
    private void showWelcome(AuthService.Sesion sesion) {
        WelcomeView welcome = new WelcomeView(sesion);
        welcome.setOnLogout(this::showLogin);

        StackPane wrap = new StackPane(welcome.getRoot());
        sceneRoot.getChildren().setAll(wrap);
        Animations.fadeIn(wrap, 320);
    }

    public static void main(String[] args) {
        launch(args);
    }
}
