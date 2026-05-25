package com.lossantos.warehouse.app;

import com.lossantos.warehouse.session.LoginSessionBootstrap;
import com.lossantos.warehouse.util.ThemeManager;
import com.lossantos.warehouse.util.WindowSizing;
import com.lossantos.warehouse.view.WarehouseMainView;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Stage;

/**
 * Aplicacion JavaFX de la interfaz del Almacen - Los Santos Customs.
 *
 * <p>Punto de arranque grafico: construye la ventana principal, monta el
 * contenedor {@link WarehouseMainView} y registra la escena en el gestor de
 * temas.</p>
 *
 * <p>Los datos del inventario se obtienen de la API REST configurada en
 * Ajustes ({@code ApiConfig}).</p>
 *
 * @author Los Santos Customs - Equipo de Desarrollo
 * @version 1.0.0
 */
public class WarehouseApp extends Application {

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
        WarehouseMainView mainView = new WarehouseMainView();

        Scene scene = new Scene(mainView.getRoot(),
                WindowSizing.initialWidth(), WindowSizing.initialHeight());

        // Aplica el tema (nocturno por defecto) a la escena
        ThemeManager.getInstance().register(scene);

        // Icono de la ventana
        try {
            stage.getIcons().add(new Image(getClass()
                    .getResourceAsStream("/com/lossantos/warehouse/images/logo.png")));
        } catch (Exception ex) {
            System.err.println("[WarehouseApp] No se pudo cargar el icono.");
        }

        stage.setTitle("WarehouseApp - Los Santos Customs");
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
