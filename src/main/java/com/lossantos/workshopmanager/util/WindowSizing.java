package com.lossantos.workshopmanager.util;

import javafx.geometry.Rectangle2D;
import javafx.stage.Modality;
import javafx.stage.Screen;
import javafx.stage.Stage;
import javafx.stage.Window;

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

    /** Panel "Detalle 360": ancho inicial (% de la ventana principal). */
    public static final double DETAIL_DIALOG_WIDTH_RATIO = 0.90;

    /** Panel "Detalle 360": alto inicial (% de la ventana principal). */
    public static final double DETAIL_DIALOG_HEIGHT_RATIO = 0.98;

    /** Ancho minimo del panel de detalle (% de la ventana principal). */
    public static final double DETAIL_DIALOG_MIN_WIDTH_RATIO = 0.75;

    /** Alto minimo del panel de detalle (% de la ventana principal). */
    public static final double DETAIL_DIALOG_MIN_HEIGHT_RATIO = 0.82;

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
     * Busca el Stage principal de la aplicacion (ventana sin owner y sin modalidad).
     *
     * @return ventana principal visible, o {@code null} si aun no hay ninguna
     */
    public static Stage findApplicationStage() {
        for (Window w : Window.getWindows()) {
            if (w instanceof Stage s
                    && s.isShowing()
                    && s.getScene() != null
                    && s.getOwner() == null
                    && s.getModality() == Modality.NONE) {
                return s;
            }
        }
        return null;
    }

    /**
     * Configura el panel modal de detalle 360 (tamano y centrado sobre la app).
     * Los valores se controlan solo con porcentajes:
     * {@link #DETAIL_DIALOG_WIDTH_RATIO}, {@link #DETAIL_DIALOG_HEIGHT_RATIO},
     * {@link #DETAIL_DIALOG_MIN_WIDTH_RATIO} y {@link #DETAIL_DIALOG_MIN_HEIGHT_RATIO}.
     *
     * @param dialog escenario del detalle (no nulo)
     */
    public static void applyDetailDialog(Stage dialog) {
        Stage owner = findApplicationStage();
        double refW = owner != null && owner.getWidth() > 0
                ? owner.getWidth() : initialWidth();
        double refH = owner != null && owner.getHeight() > 0
                ? owner.getHeight() : initialHeight();

        double w = refW * DETAIL_DIALOG_WIDTH_RATIO;
        double h = refH * DETAIL_DIALOG_HEIGHT_RATIO;
        double minW = refW * DETAIL_DIALOG_MIN_WIDTH_RATIO;
        double minH = refH * DETAIL_DIALOG_MIN_HEIGHT_RATIO;

        // No superar el area util de la pantalla (mismo criterio que la ventana principal).
        double maxW = visualBounds().getWidth() * SCREEN_USAGE_RATIO;
        double maxH = visualBounds().getHeight() * SCREEN_USAGE_RATIO;
        w = Math.min(w, maxW);
        h = Math.min(h, maxH);
        minW = Math.min(minW, w);
        minH = Math.min(minH, h);

        dialog.setWidth(w);
        dialog.setHeight(h);
        dialog.setMinWidth(minW);
        dialog.setMinHeight(minH);

        if (owner != null) {
            dialog.initOwner(owner);
            centerOnOwner(dialog, owner);
            dialog.setOnShown(e -> centerOnOwner(dialog, owner));
        } else {
            centerOnScreen(dialog);
            dialog.setOnShown(e -> centerOnScreen(dialog));
        }
    }

    /**
     * Centra un Stage hijo dentro de los limites de su ventana owner.
     *
     * @param dialog ventana modal
     * @param owner  ventana principal
     */
    public static void centerOnOwner(Stage dialog, Stage owner) {
        double w = dialog.getWidth() > 0 ? dialog.getWidth() : dialog.getMinWidth();
        double h = dialog.getHeight() > 0 ? dialog.getHeight() : dialog.getMinHeight();
        dialog.setX(owner.getX() + (owner.getWidth() - w) / 2.0);
        dialog.setY(owner.getY() + (owner.getHeight() - h) / 2.0);
    }
}
