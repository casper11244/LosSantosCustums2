package com.lossantos.login.util;

import javafx.beans.binding.Bindings;
import javafx.beans.value.ObservableNumberValue;
import javafx.geometry.Rectangle2D;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.layout.Region;
import javafx.stage.Screen;
import javafx.stage.Stage;

/**
 * Dimensiones relativas al area visible de la pantalla (porcentaje),
 * en lugar de pixeles fijos. Las proporciones se calibraron con el
 * layout original de referencia 1320×820.
 */
public final class ViewportLayout {

    public static final double INITIAL_WIDTH_RATIO = 0.88;
    public static final double INITIAL_HEIGHT_RATIO = 0.82;
    public static final double MIN_WIDTH_RATIO = 0.53;
    public static final double MIN_HEIGHT_RATIO = 0.63;

    public static final double CONTENT_MAX_RATIO = 640.0 / 1320.0;
    public static final double SETTINGS_PANEL_RATIO = 420.0 / 1320.0;
    public static final double LOGIN_FORM_RATIO = 420.0 / 1320.0;
    public static final double STATUS_LABEL_RATIO = 420.0 / 1320.0;
    public static final double WELCOME_CARD_RATIO = 420.0 / 1320.0;
    public static final double WELCOME_TITLE_RATIO = 560.0 / 1320.0;
    public static final double WELCOME_SUB_RATIO = 440.0 / 1320.0;
    public static final double PORTAL_TITLE_RATIO = 560.0 / 1320.0;
    public static final double PORTAL_CARD_RATIO = 520.0 / 1320.0;
    public static final double THEME_CARD_RATIO = 170.0 / 1320.0;

    private ViewportLayout() {
    }

    public static Rectangle2D visualBounds() {
        return Screen.getPrimary().getVisualBounds();
    }

    public static double screenWidth() {
        return visualBounds().getWidth();
    }

    public static double screenHeight() {
        return visualBounds().getHeight();
    }

    public static double widthPercent(double ratio) {
        return screenWidth() * ratio;
    }

    public static double heightPercent(double ratio) {
        return screenHeight() * ratio;
    }

    public static Scene createScene(Parent root) {
        return new Scene(root,
                widthPercent(INITIAL_WIDTH_RATIO),
                heightPercent(INITIAL_HEIGHT_RATIO));
    }

    public static void configureStage(Stage stage) {
        stage.setMinWidth(widthPercent(MIN_WIDTH_RATIO));
        stage.setMinHeight(heightPercent(MIN_HEIGHT_RATIO));
    }

    public static void whenOnScene(Region node, java.util.function.Consumer<Scene> action) {
        node.sceneProperty().addListener((obs, oldScene, scene) -> {
            if (scene != null) {
                action.accept(scene);
            }
        });
        Scene current = node.getScene();
        if (current != null) {
            action.accept(current);
        }
    }

    public static void bindMaxWidth(Region region, ObservableNumberValue refWidth, double ratio) {
        region.maxWidthProperty().bind(Bindings.multiply(refWidth, ratio));
    }

    public static void bindPrefWidth(Region region, ObservableNumberValue refWidth, double ratio) {
        region.prefWidthProperty().bind(Bindings.multiply(refWidth, ratio));
        region.maxWidthProperty().bind(Bindings.multiply(refWidth, ratio));
    }
}
