package com.lossantos.mechanic.app;

import com.lossantos.mechanic.session.LoginSessionBootstrap;
import com.lossantos.mechanic.util.ThemeManager;
import com.lossantos.mechanic.util.WindowSizing;
import com.lossantos.mechanic.view.MechanicMainView;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Stage;

/**
 * Aplicacion JavaFX de la interfaz del Mecanico - Los Santos Customs.
 *
 * <p>Punto de arranque grafico: construye la ventana principal, monta el
 * contenedor {@link MechanicMainView} y registra la escena en el gestor de
 * temas.</p>
 *
 * <p><b>Alcance actual:</b> esta version es <b>solo interfaz</b>. Trabaja con
 * datos simulados y no realiza peticiones a la API.</p>
 *
 * @author Los Santos Customs - Equipo de Desarrollo
 * @version 1.0.0
 */
public class MechanicApp extends Application {

    /** Ancho de diseno de la ventana, en pixeles (referencia). */
    private static final double WINDOW_WIDTH = WindowSizing.DESIGN_WIDTH;

    /** Alto de diseno de la ventana, en pixeles (referencia). */
    private static final double WINDOW_HEIGHT = WindowSizing.DESIGN_HEIGHT;

    /**
     * Inicializa y muestra la ventana principal de la aplicacion.
     *
     * @param stage escenario principal proporcionado por JavaFX
     */
    @Override
    public void start(Stage stage) {
        LoginSessionBootstrap.applyIfPresent();
        MechanicMainView mainView = new MechanicMainView();

        Scene scene = new Scene(mainView.getRoot(),
                WindowSizing.initialWidth(), WindowSizing.initialHeight());

        // Aplica el tema (nocturno por defecto) a la escena
        ThemeManager.getInstance().register(scene);

        // Icono de la ventana
        try {
            stage.getIcons().add(new Image(getClass()
                    .getResourceAsStream("/com/lossantos/mechanic/images/logo.png")));
        } catch (Exception ex) {
            System.err.println("[MechanicApp] No se pudo cargar el icono.");
        }

        stage.setTitle("MechanicApp - Los Santos Customs");
        stage.setScene(scene);
        // Tamano inicial, minimos seguros y centrado segun la pantalla.
        WindowSizing.apply(stage);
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
