package com.lossantos.workshopmanager.util;
import javafx.animation.*;
import javafx.scene.Node;
import javafx.util.Duration;
public class Animations {
    public static final Duration FAST = Duration.millis(150);
    public static final Duration NORMAL = Duration.millis(300);
    public static final Duration SLOW = Duration.millis(500);
    public static FadeTransition fadeIn(Node node, Duration duration) {
        FadeTransition fade = new FadeTransition(duration, node);
        fade.setFromValue(0);
        fade.setToValue(1);
        return fade;
    }
    public static FadeTransition fadeOut(Node node, Duration duration) {
        FadeTransition fade = new FadeTransition(duration, node);
        fade.setFromValue(1);
        fade.setToValue(0);
        return fade;
    }
    public static ScaleTransition scaleIn(Node node, Duration duration) {
        ScaleTransition scale = new ScaleTransition(duration, node);
        scale.setFromX(0.8);
        scale.setFromY(0.8);
        scale.setToX(1.0);
        scale.setToY(1.0);
        return scale;
    }
    public static ScaleTransition scalePulse(Node node) {
        ScaleTransition scale = new ScaleTransition(Duration.millis(200), node);
        scale.setFromX(1.0);
        scale.setFromY(1.0);
        scale.setToX(1.05);
        scale.setToY(1.05);
        scale.setCycleCount(2);
        scale.setAutoReverse(true);
        return scale;
    }
    public static TranslateTransition slideLeft(Node node, Duration duration, double distance) {
        TranslateTransition translate = new TranslateTransition(duration, node);
        translate.setFromX(0);
        translate.setToX(-distance);
        return translate;
    }
    public static TranslateTransition slideRight(Node node, Duration duration, double distance) {
        TranslateTransition translate = new TranslateTransition(duration, node);
        translate.setFromX(0);
        translate.setToX(distance);
        return translate;
    }
    public static void addHoverEffect(Node node) {
        node.setOnMouseEntered(event -> {
            ScaleTransition scale = new ScaleTransition(Duration.millis(200), node);
            scale.setToX(1.05);
            scale.setToY(1.05);
            scale.play();
        });
        node.setOnMouseExited(event -> {
            ScaleTransition scale = new ScaleTransition(Duration.millis(200), node);
            scale.setToX(1.0);
            scale.setToY(1.0);
            scale.play();
        });
    }
}
