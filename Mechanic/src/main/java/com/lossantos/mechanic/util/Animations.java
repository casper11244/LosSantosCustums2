package com.lossantos.mechanic.util;

import javafx.animation.FadeTransition;
import javafx.animation.ScaleTransition;
import javafx.animation.TranslateTransition;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.util.Duration;

/**
 * Utilidades de animacion para suavizar la experiencia visual.
 *
 * <p>Provee efectos de aparicion, transicion entre vistas, entrada en
 * cascada y un rebote sutil al presionar botones.</p>
 *
 * @author Los Santos Customs - Equipo de Desarrollo
 * @version 1.0.0
 */
public final class Animations {

    private Animations() {
        // Clase de utilidad, no instanciable
    }

    /**
     * Aplica una aparicion gradual (fade in) a un nodo.
     *
     * @param node       nodo a animar
     * @param durationMs duracion en milisegundos
     */
    public static void fadeIn(Node node, double durationMs) {
        FadeTransition ft = new FadeTransition(Duration.millis(durationMs), node);
        ft.setFromValue(0.0);
        ft.setToValue(1.0);
        ft.play();
    }

    /**
     * Aplica una desaparicion gradual (fade out) a un nodo.
     *
     * @param node       nodo a animar
     * @param durationMs duracion en milisegundos
     * @param onFinish   accion a ejecutar al terminar (puede ser null)
     */
    public static void fadeOut(Node node, double durationMs, Runnable onFinish) {
        FadeTransition ft = new FadeTransition(Duration.millis(durationMs), node);
        ft.setFromValue(1.0);
        ft.setToValue(0.0);
        if (onFinish != null) {
            ft.setOnFinished(e -> onFinish.run());
        }
        ft.play();
    }

    /**
     * Realiza una transicion suave entre dos nodos: desvanece el saliente
     * y, al terminar, ejecuta el cambio y aparece el entrante.
     *
     * @param outgoing nodo que sale de pantalla
     * @param incoming nodo que entra a pantalla
     * @param onSwap   accion que efectua el intercambio de nodos
     */
    public static void crossFade(Node outgoing, Node incoming, Runnable onSwap) {
        fadeOut(outgoing, 160, () -> {
            onSwap.run();
            fadeIn(incoming, 260);
        });
    }

    /**
     * Anima la entrada de varios nodos en cascada: cada nodo aparece
     * deslizandose hacia arriba con un pequeno retraso respecto al anterior.
     *
     * @param delayMs retraso incremental entre nodos, en milisegundos
     * @param nodes   nodos a animar en orden
     */
    public static void staggerInUp(double delayMs, Node... nodes) {
        for (int i = 0; i < nodes.length; i++) {
            Node node = nodes[i];
            node.setOpacity(0.0);
            node.setTranslateY(18);

            FadeTransition fade =
                    new FadeTransition(Duration.millis(360), node);
            fade.setFromValue(0.0);
            fade.setToValue(1.0);
            fade.setDelay(Duration.millis(delayMs * i));

            TranslateTransition slide =
                    new TranslateTransition(Duration.millis(360), node);
            slide.setFromY(18);
            slide.setToY(0);
            slide.setDelay(Duration.millis(delayMs * i));

            fade.play();
            slide.play();
        }
    }

    /**
     * Asocia a un boton un rebote sutil al ser presionado, dando una
     * sensacion tactil de respuesta.
     *
     * @param button boton al que se le aplica el efecto
     */
    public static void attachPressBounce(Button button) {
        button.setOnMousePressed(e -> scale(button, 0.95));
        button.setOnMouseReleased(e -> scale(button, 1.0));
    }

    /**
     * Escala un nodo a un factor dado con una transicion corta.
     *
     * @param node   nodo a escalar
     * @param factor factor de escala objetivo
     */
    private static void scale(Node node, double factor) {
        ScaleTransition st = new ScaleTransition(Duration.millis(90), node);
        st.setToX(factor);
        st.setToY(factor);
        st.play();
    }
}
