package com.lossantos.receptionist.util;

import javafx.geometry.Rectangle2D;
import javafx.stage.Screen;
import javafx.stage.Stage;

/**
 * Dimensionado de ventana adaptable para Los Santos Customs.
 *
 * <p>Problema que resuelve: las ventanas estaban fijadas en 1320x820 px. En
 * pantallas mas pequenas que ese tamano (o con la barra de tareas restando
 * alto util), la ventana se salia del area visible y partes de la interfaz
 * quedaban inaccesibles.</p>
 *
 * <p>Estrategia (hibrida, no un % puro):</p>
 * <ul>
 *   <li>Se parte del tamano de diseno original {@code 1320x820}. En tu equipo
 *       y en cualquier monitor donde ese tamano quepa, la ventana se ve
 *       <b>exactamente igual que antes</b>: ni mas grande ni mas chica.</li>
 *   <li>Si la pantalla es mas pequena, el tamano se reduce (clamp) para no
 *       superar un {@link #SCREEN_USAGE_RATIO} del area visible, dejando un
 *       margen para que la ventana nunca sobresalga.</li>
 *   <li>Los minimos del Stage se acotan tambien al area visible, de modo que
 *       JavaFX nunca exija una ventana mas grande de la que cabe.</li>
 *   <li>La ventana se centra en la pantalla.</li>
 * </ul>
 *
 * <p>Resultado: misma apariencia en equipos normales, y degradado seguro
 * en pantallas reducidas.</p>
 */
public final class WindowSizing {

    /** Ancho de diseno de referencia, en pixeles. */
    public static final double DESIGN_WIDTH = 1320;

    /** Alto de diseno de referencia, en pixeles. */
    public static final double DESIGN_HEIGHT = 820;

    /** Ancho minimo de diseno, en pixeles. */
    public static final double DESIGN_MIN_WIDTH = 1080;

    /** Alto minimo de diseno, en pixeles. */
    public static final double DESIGN_MIN_HEIGHT = 680;

    /**
     * Fraccion maxima del area visible que la ventana puede ocupar cuando la
     * pantalla obliga a reducir. 0.92 = deja un 8% de margen total.
     */
    public static final double SCREEN_USAGE_RATIO = 0.92;

    private WindowSizing() {
    }

    /** Area visible de la pantalla principal (sin barra de tareas). */
    private static Rectangle2D visualBounds() {
        return Screen.getPrimary().getVisualBounds();
    }

    /**
     * Ancho inicial de la ventana: el de diseno, reducido solo si la pantalla
     * no da para tanto.
     *
     * @return ancho en pixeles, nunca mayor que el area visible disponible
     */
    public static double initialWidth() {
        double maxUsable = visualBounds().getWidth() * SCREEN_USAGE_RATIO;
        return Math.min(DESIGN_WIDTH, maxUsable);
    }

    /**
     * Alto inicial de la ventana: el de diseno, reducido solo si la pantalla
     * no da para tanto.
     *
     * @return alto en pixeles, nunca mayor que el area visible disponible
     */
    public static double initialHeight() {
        double maxUsable = visualBounds().getHeight() * SCREEN_USAGE_RATIO;
        return Math.min(DESIGN_HEIGHT, maxUsable);
    }

    /**
     * Ancho minimo seguro: el de diseno, pero sin exceder el area visible.
     *
     * @return ancho minimo en pixeles
     */
    public static double minWidth() {
        return Math.min(DESIGN_MIN_WIDTH,
                visualBounds().getWidth() * SCREEN_USAGE_RATIO);
    }

    /**
     * Alto minimo seguro: el de diseno, pero sin exceder el area visible.
     *
     * @return alto minimo en pixeles
     */
    public static double minHeight() {
        return Math.min(DESIGN_MIN_HEIGHT,
                visualBounds().getHeight() * SCREEN_USAGE_RATIO);
    }

    /**
     * Aplica tamano inicial, minimos y centrado a un Stage ya con escena.
     *
     * <p>Debe llamarse <b>antes</b> de {@code stage.show()}; el centrado se
     * recalcula tras mostrar la ventana para que use sus dimensiones reales.</p>
     *
     * @param stage escenario a configurar (no nulo)
     */
    public static void apply(Stage stage) {
        double w = initialWidth();
        double h = initialHeight();

        stage.setWidth(w);
        stage.setHeight(h);

        // Los minimos nunca deben superar el tamano inicial calculado.
        stage.setMinWidth(Math.min(minWidth(), w));
        stage.setMinHeight(Math.min(minHeight(), h));

        centerOnScreen(stage);
        // Tras show(), las decoraciones de la ventana ya estan medidas:
        // recentramos para un encuadre exacto.
        stage.setOnShown(e -> centerOnScreen(stage));
    }

    /**
     * Centra el Stage dentro del area visible de la pantalla principal.
     *
     * @param stage escenario a centrar
     */
    public static void centerOnScreen(Stage stage) {
        Rectangle2D vb = visualBounds();
        double w = stage.getWidth() > 0 ? stage.getWidth() : initialWidth();
        double h = stage.getHeight() > 0 ? stage.getHeight() : initialHeight();
        stage.setX(vb.getMinX() + (vb.getWidth() - w) / 2.0);
        stage.setY(vb.getMinY() + (vb.getHeight() - h) / 2.0);
    }

    /**
     * Tamano amplio para vista previa de factura (casi pantalla completa).
     */
    public static void applyFacturaPreview(Stage stage) {
        Rectangle2D vb = visualBounds();
        double w = Math.min(1240, vb.getWidth() * SCREEN_USAGE_RATIO);
        double h = Math.min(940, vb.getHeight() * SCREEN_USAGE_RATIO);
        stage.setWidth(w);
        stage.setHeight(h);
        stage.setMinWidth(Math.min(960, w));
        stage.setMinHeight(Math.min(720, h));
        centerOnScreen(stage);
        stage.setOnShown(e -> centerOnScreen(stage));
    }
}
