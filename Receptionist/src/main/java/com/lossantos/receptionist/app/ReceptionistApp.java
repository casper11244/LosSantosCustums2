package com.lossantos.receptionist.app;

import com.lossantos.receptionist.session.LoginSessionBootstrap;
import com.lossantos.receptionist.util.ThemeManager;
import com.lossantos.receptionist.view.ReceptionistMainView;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Stage;

/**
 * Aplicacion JavaFX de la interfaz del Recepcionista - Los Santos Customs.
 *
 * <p>Punto de arranque grafico: construye la ventana principal, monta el
 * contenedor {@link ReceptionistMainView} y registra la escena en el gestor
 * de temas.</p>
 *
 * <p><b>Alcance actual:</b> esta version es <b>solo interfaz</b>. Trabaja con
 * datos simulados y no realiza peticiones a la API.</p>
 *
 * @author Los Santos Customs - Equipo de Desarrollo
 * @version 1.0.0
 */
public class ReceptionistApp extends Application {

    /** Ancho inicial de la ventana, en pixeles. */
    private static final double WINDOW_WIDTH = 1320;

    /** Alto inicial de la ventana, en pixeles. */
    private static final double WINDOW_HEIGHT = 820;

    /**
     * Inicializa y muestra la ventana principal de la aplicacion.
     *
     * @param stage escenario principal proporcionado por JavaFX
     */
    @Override
    public void start(Stage stage) {
        LoginSessionBootstrap.applyIfPresent();
        ReceptionistMainView mainView = new ReceptionistMainView();

        Scene scene = new Scene(mainView.getRoot(),
                WINDOW_WIDTH, WINDOW_HEIGHT);

        // Aplica el tema (nocturno por defecto) a la escena
        ThemeManager.getInstance().register(scene);

        // Icono de la ventana
        try {
            stage.getIcons().add(new Image(getClass()
                    .getResourceAsStream(
                            "/com/lossantos/receptionist/images/logo.png")));
        } catch (Exception ex) {
            System.err.println("[ReceptionistApp] No se pudo cargar el icono.");
        }

        stage.setTitle("ReceptionistApp - Los Santos Customs");
        stage.setScene(scene);
        stage.setMinWidth(1080);
        stage.setMinHeight(680);
        stage.show();
    }

    /**
     * Metodo main alternativo para arrancar la aplicacion.
     *
     * @param args argumentos de linea de comandos
     */
    public static void main(String[] args) {
        launch(args);
    }
}
