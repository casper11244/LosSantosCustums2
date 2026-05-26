package com.lossantos.workshopmanager.util;

import javafx.animation.FadeTransition;
import javafx.animation.Interpolator;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.ParallelTransition;
import javafx.animation.PauseTransition;
import javafx.animation.RotateTransition;
import javafx.animation.ScaleTransition;
import javafx.animation.Timeline;
import javafx.animation.TranslateTransition;
import javafx.scene.Node;
import javafx.scene.effect.DropShadow;
import javafx.scene.paint.Color;
import javafx.util.Duration;

/**
 * Coleccion de animaciones modernas reutilizables en toda la interfaz.
 *
 * Estilo: transiciones suaves, entradas con desplazamiento, glow neon
 * al hacer hover (tematica Los Santos Customs).
 *
 * Todos los metodos son estaticos: Animations.fadeIn(nodo), etc.
 */
public final class Animations {

    private Animations() { }

    private static final Interpolator EASE = Interpolator.SPLINE(0.25, 0.1, 0.25, 1);

    // =====================================================================
    //  ENTRADAS
    // =====================================================================

    /** Aparicion suave con fundido. */
    public static void fadeIn(Node node, double millis) {
        node.setOpacity(0);
        FadeTransition ft = new FadeTransition(Duration.millis(millis), node);
        ft.setFromValue(0);
        ft.setToValue(1);
        ft.setInterpolator(EASE);
        ft.play();
    }

    public static void fadeIn(Node node) {
        fadeIn(node, 350);
    }

    /** Entrada deslizando desde abajo + fundido. */
    public static void slideInUp(Node node, double millis, double offset) {
        node.setOpacity(0);
        node.setTranslateY(offset);

        FadeTransition fade = new FadeTransition(Duration.millis(millis), node);
        fade.setFromValue(0);
        fade.setToValue(1);

        TranslateTransition slide = new TranslateTransition(Duration.millis(millis), node);
        slide.setFromY(offset);
        slide.setToY(0);
        slide.setInterpolator(EASE);

        new ParallelTransition(fade, slide).play();
    }

    public static void slideInUp(Node node) {
        slideInUp(node, 420, 28);
    }

    /** Entrada deslizando desde la izquierda. */
    public static void slideInLeft(Node node, double millis) {
        node.setOpacity(0);
        node.setTranslateX(-40);

        FadeTransition fade = new FadeTransition(Duration.millis(millis), node);
        fade.setFromValue(0);
        fade.setToValue(1);

        TranslateTransition slide = new TranslateTransition(Duration.millis(millis), node);
        slide.setFromX(-40);
        slide.setToX(0);
        slide.setInterpolator(EASE);

        new ParallelTransition(fade, slide).play();
    }

    /** Entrada con escala tipo "pop". */
    public static void popIn(Node node, double millis) {
        node.setOpacity(0);
        node.setScaleX(0.85);
        node.setScaleY(0.85);

        FadeTransition fade = new FadeTransition(Duration.millis(millis), node);
        fade.setFromValue(0);
        fade.setToValue(1);

        ScaleTransition scale = new ScaleTransition(Duration.millis(millis), node);
        scale.setFromX(0.85);
        scale.setFromY(0.85);
        scale.setToX(1);
        scale.setToY(1);
        scale.setInterpolator(EASE);

        new ParallelTransition(fade, scale).play();
    }

    /**
     * Anima la aparicion en cascada de varios nodos (efecto stagger),
     * cada uno con un pequeno retraso respecto al anterior.
     */
    public static void staggerInUp(double delayStepMs, Node... nodes) {
        for (int i = 0; i < nodes.length; i++) {
            final Node n = nodes[i];
            n.setOpacity(0);
            PauseTransition delay = new PauseTransition(Duration.millis(delayStepMs * i));
            delay.setOnFinished(e -> slideInUp(n, 420, 24));
            delay.play();
        }
    }

    // =====================================================================
    //  INTERACCION (HOVER / PRESS)
    // =====================================================================

    /** Efecto de elevacion + glow al pasar el cursor. */
    public static void attachHoverGlow(Node node, Color glowColor) {
        DropShadow glow = new DropShadow();
        glow.setColor(glowColor);
        glow.setRadius(0);
        glow.setSpread(0.25);

        node.setOnMouseEntered(e -> {
            node.setEffect(glow);
            Timeline t = new Timeline(new KeyFrame(Duration.millis(220),
                    new KeyValue(glow.radiusProperty(), 22, EASE)));
            ScaleTransition s = new ScaleTransition(Duration.millis(180), node);
            s.setToX(1.03);
            s.setToY(1.03);
            t.play();
            s.play();
        });

        node.setOnMouseExited(e -> {
            Timeline t = new Timeline(new KeyFrame(Duration.millis(220),
                    new KeyValue(glow.radiusProperty(), 0, EASE)));
            t.setOnFinished(ev -> node.setEffect(null));
            ScaleTransition s = new ScaleTransition(Duration.millis(180), node);
            s.setToX(1);
            s.setToY(1);
            t.play();
            s.play();
        });
    }

    /** Pequeno hundimiento al hacer click. */
    public static void attachPressBounce(Node node) {
        node.setOnMousePressed(e -> {
            ScaleTransition s = new ScaleTransition(Duration.millis(90), node);
            s.setToX(0.96);
            s.setToY(0.96);
            s.play();
        });
        node.setOnMouseReleased(e -> {
            ScaleTransition s = new ScaleTransition(Duration.millis(140), node);
            s.setToX(1);
            s.setToY(1);
            s.setInterpolator(EASE);
            s.play();
        });
    }

    // =====================================================================
    //  EFECTOS CONTINUOS
    // =====================================================================

    /** Pulso de glow infinito (para badges, indicadores LIVE, etc). */
    public static void pulseGlow(Node node, Color color) {
        DropShadow glow = new DropShadow();
        glow.setColor(color);
        glow.setRadius(8);
        glow.setSpread(0.2);
        node.setEffect(glow);

        Timeline tl = new Timeline(
                new KeyFrame(Duration.ZERO, new KeyValue(glow.radiusProperty(), 6)),
                new KeyFrame(Duration.millis(900), new KeyValue(glow.radiusProperty(), 20)),
                new KeyFrame(Duration.millis(1800), new KeyValue(glow.radiusProperty(), 6))
        );
        tl.setCycleCount(Timeline.INDEFINITE);
        tl.play();
    }

    /** Rotacion continua (para spinners / iconos de carga). */
    public static RotateTransition spinForever(Node node) {
        RotateTransition rt = new RotateTransition(Duration.seconds(1.6), node);
        rt.setByAngle(360);
        rt.setCycleCount(RotateTransition.INDEFINITE);
        rt.setInterpolator(Interpolator.LINEAR);
        rt.play();
        return rt;
    }

    // =====================================================================
    //  TRANSICIONES ENTRE VISTAS
    // =====================================================================

    /** Reemplaza el contenido animando un crossfade suave. */
    public static void crossFade(Node outgoing, Node incoming, Runnable swap) {
        FadeTransition fadeOut = new FadeTransition(Duration.millis(170), outgoing);
        fadeOut.setFromValue(1);
        fadeOut.setToValue(0);
        fadeOut.setOnFinished(e -> {
            swap.run();
            incoming.setOpacity(0);
            incoming.setTranslateY(18);
            ParallelTransition in = new ParallelTransition(
                    fadeTo(incoming, 1, 260),
                    translateYTo(incoming, 0, 260));
            in.play();
        });
        fadeOut.play();
    }

    private static FadeTransition fadeTo(Node n, double to, double ms) {
        FadeTransition ft = new FadeTransition(Duration.millis(ms), n);
        ft.setToValue(to);
        ft.setInterpolator(EASE);
        return ft;
    }

    private static TranslateTransition translateYTo(Node n, double to, double ms) {
        TranslateTransition tt = new TranslateTransition(Duration.millis(ms), n);
        tt.setToY(to);
        tt.setInterpolator(EASE);
        return tt;
    }
}
