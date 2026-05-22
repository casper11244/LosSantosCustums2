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

        // Hoja de estilos del login. Se intenta por varias rutas para que
        // funcione tanto al ejecutar como modulo (jlink) como en classpath.
        cargarHojaDeEstilos();

        showLogin();

        stage.setTitle(APP_TITLE);
        stage.setScene(scene);
        stage.setMinWidth(1024);
        stage.setMinHeight(680);
        stage.show();
    }

    /**
     * Carga {@code login.css} en la escena de forma resiliente.
     *
     * <p>Al ejecutar la aplicacion como modulo, {@code getResource} solo
     * encuentra el recurso si su paquete esta abierto (ver
     * {@code module-info.java}). Este metodo prueba varias estrategias y, si
     * todas fallan, registra el problema sin tumbar la aplicacion.</p>
     */
    private void cargarHojaDeEstilos() {
        String ruta = "/com/lossantos/login/styles/login.css";
        java.net.URL css = LoginApp.class.getResource(ruta);
        if (css == null) {
            // Segundo intento: cargador de clases del modulo
            css = Thread.currentThread().getContextClassLoader()
                    .getResource("com/lossantos/login/styles/login.css");
        }
        if (css != null) {
            scene.getStylesheets().add(css.toExternalForm());
        } else {
            System.err.println("Advertencia: no se encontro login.css. "
                    + "Verifica que el paquete de estilos este 'opens' en "
                    + "module-info.java.");
        }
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
