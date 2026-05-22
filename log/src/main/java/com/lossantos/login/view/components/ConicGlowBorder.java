package com.lossantos.login.view.components;

import com.lossantos.login.config.AccentPalette;
import javafx.animation.AnimationTimer;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.effect.GaussianBlur;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;

/**
 * Borde de cristal con un degradado CONICO GIRATORIO.
 *
 * Recrea en JavaFX el efecto CSS de la referencia web:
 *
 *     .glow-card::before {
 *         background: conic-gradient(cyan, purple, pink, orange, cyan);
 *         animation: spin-border 4s linear infinite;
 *     }
 *
 * JavaFX no soporta gradientes conicos de forma nativa, asi que el anillo
 * se dibuja por sectores sobre un Canvas y se rota con un AnimationTimer.
 * Un GaussianBlur suave funde los sectores en un degradado continuo, y un
 * segundo Canvas mas grande y difuminado produce el HALO exterior (glow).
 *
 * El componente es un StackPane: coloca el contenido (la tarjeta de cristal)
 * encima del anillo, dejando ver solo un fino marco de luz alrededor.
 */
public final class ConicGlowBorder extends StackPane {

    /** Numero de sectores del anillo: mas = degradado mas fino. */
    private static final int SECTORS = 240;

    /** Grosor del marco de luz visible en pixeles. */
    private static final double BORDER_THICKNESS = 1.8;

    private final Canvas haloCanvas = new Canvas();
    private final Canvas ringCanvas = new Canvas();

    private AccentPalette palette;
    private double rotationSeconds;
    private double glow01;             // 0..1 intensidad del halo
    private boolean animated = true;

    private double angle = 0;
    private AnimationTimer timer;
    private long lastNanos = 0;

    private double arcRadius = 22;     // radio de las esquinas

    /**
     * @param content          la tarjeta interior (contenido)
     * @param palette          paleta de colores del degradado
     * @param rotationSeconds  segundos por vuelta completa
     * @param glow01           intensidad del halo exterior (0..1)
     * @param animated         si false, el anillo queda estatico
     */
    public ConicGlowBorder(Region content,
                           AccentPalette palette,
                           double rotationSeconds,
                           double glow01,
                           boolean animated) {
        this.palette = palette;
        this.rotationSeconds = rotationSeconds;
        this.glow01 = glow01;
        this.animated = animated;

        haloCanvas.setMouseTransparent(true);
        ringCanvas.setMouseTransparent(true);
        // Los canvas no deben influir en el tamano del StackPane: el tamano
        // lo manda la tarjeta de contenido. Por eso van como no-managed y se
        // redimensionan a mano cuando cambia el tamano del componente.
        haloCanvas.setManaged(false);
        ringCanvas.setManaged(false);
        haloCanvas.setEffect(new GaussianBlur(34));
        ringCanvas.setEffect(new GaussianBlur(3.5));

        // La tarjeta se separa BORDER_THICKNESS del borde: ese hueco es por
        // donde asoma el marco de luz del degradado conico.
        StackPane.setMargin(content, new javafx.geometry.Insets(BORDER_THICKNESS));

        getChildren().addAll(haloCanvas, ringCanvas, content);

        // Redibuja cuando cambia el tamano del componente
        widthProperty().addListener((o, a, b) -> redraw());
        heightProperty().addListener((o, a, b) -> redraw());

        startTimer();
    }

    // =====================================================================
    //  API PUBLICA  (la usa el panel de ajustes para refrescar en vivo)
    // =====================================================================
    public void setPalette(AccentPalette palette) {
        this.palette = palette;
        redraw();
    }

    public void setRotationSeconds(double seconds) {
        this.rotationSeconds = Math.max(0.5, seconds);
    }

    public void setGlow(double glow01) {
        this.glow01 = Math.max(0, Math.min(1, glow01));
        redraw();
    }

    public void setAnimated(boolean animated) {
        this.animated = animated;
        if (animated) {
            startTimer();
        } else if (timer != null) {
            timer.stop();
        }
        redraw();
    }

    public void setArcRadius(double r) {
        this.arcRadius = r;
        redraw();
    }

    /** Ajusta el desenfoque gaussiano del halo exterior (sensacion de cristal). */
    public void setHaloBlur(double radius) {
        haloCanvas.setEffect(new GaussianBlur(Math.max(4, radius)));
    }

    /** Libera el AnimationTimer (llamar al salir del login). */
    public void dispose() {
        if (timer != null) {
            timer.stop();
        }
    }

    // =====================================================================
    //  MOTOR DE ANIMACION
    // =====================================================================
    private void startTimer() {
        if (timer != null) {
            timer.stop();
        }
        lastNanos = 0;
        timer = new AnimationTimer() {
            @Override
            public void handle(long now) {
                if (!animated) {
                    return;
                }
                if (lastNanos == 0) {
                    lastNanos = now;
                    return;
                }
                double dt = (now - lastNanos) / 1_000_000_000.0;
                lastNanos = now;
                // grados por segundo = 360 / segundos-por-vuelta
                angle += (360.0 / rotationSeconds) * dt;
                if (angle >= 360) {
                    angle -= 360;
                }
                redraw();
            }
        };
        timer.start();
    }

    // =====================================================================
    //  DIBUJO DEL ANILLO Y EL HALO
    // =====================================================================
    private void redraw() {
        double w = getWidth();
        double h = getHeight();
        if (w <= 0 || h <= 0) {
            return;
        }

        haloCanvas.setWidth(w);
        haloCanvas.setHeight(h);
        ringCanvas.setWidth(w);
        ringCanvas.setHeight(h);

        // ---- HALO exterior: degradado difuminado que desborda la tarjeta ----
        GraphicsContext gh = haloCanvas.getGraphicsContext2D();
        gh.clearRect(0, 0, w, h);
        gh.setGlobalAlpha(0.10 + glow01 * 0.34);
        paintConicFill(gh, 5, 5, w - 10, h - 10, arcRadius + 8);
        gh.setGlobalAlpha(1);

        // ---- ANILLO: degradado completo recortado al rect exterior.
        //      La tarjeta de cristal (semi-opaca) se coloca encima: tapa el
        //      centro y deja ver solo el fino marco de luz que sobresale,
        //      mientras el color se filtra tenuemente al interior (igual que
        //      el efecto ::before del CSS de referencia).
        GraphicsContext gr = ringCanvas.getGraphicsContext2D();
        gr.clearRect(0, 0, w, h);
        paintConicFill(gr, 0, 0, w, h, arcRadius);
    }

    /**
     * Rellena un rectangulo redondeado simulando un conic-gradient: se dibuja
     * sector por sector como triangulos que parten del centro.
     */
    private void paintConicFill(GraphicsContext g,
                                double x, double y, double w, double h,
                                double radius) {
        g.save();
        g.beginPath();
        roundRectPath(g, x, y, w, h, radius);
        g.clip();

        double cx = x + w / 2.0;
        double cy = y + h / 2.0;
        double reach = Math.hypot(w, h);   // cubre las esquinas con holgura
        double step = 360.0 / SECTORS;

        for (int i = 0; i < SECTORS; i++) {
            double a0 = Math.toRadians(i * step + angle);
            double a1 = Math.toRadians((i + 1.6) * step + angle); // solape suave
            Color col = sampleConic(i / (double) SECTORS);
            g.setFill(col);
            g.beginPath();
            g.moveTo(cx, cy);
            g.lineTo(cx + Math.cos(a0) * reach, cy + Math.sin(a0) * reach);
            g.lineTo(cx + Math.cos(a1) * reach, cy + Math.sin(a1) * reach);
            g.closePath();
            g.fill();
        }
        g.restore();
    }

    /** Anade al path actual el contorno de un rectangulo redondeado. */
    private void roundRectPath(GraphicsContext g,
                               double x, double y, double w, double h, double r) {
        r = Math.min(r, Math.min(w, h) / 2.0);
        g.moveTo(x + r, y);
        g.lineTo(x + w - r, y);
        g.arcTo(x + w, y, x + w, y + r, r);
        g.lineTo(x + w, y + h - r);
        g.arcTo(x + w, y + h, x + w - r, y + h, r);
        g.lineTo(x + r, y + h);
        g.arcTo(x, y + h, x, y + h - r, r);
        g.lineTo(x, y + r);
        g.arcTo(x, y, x + r, y, r);
        g.closePath();
    }

    /**
     * Devuelve el color del degradado conico para una posicion t en [0,1).
     * Interpola entre los 4 colores de la paleta formando un loop cerrado:
     * c1 -> c2 -> c3 -> c4 -> c1.
     */
    private Color sampleConic(double t) {
        String[] hex = palette.colors();
        Color[] stops = {
                Color.web(hex[0]), Color.web(hex[1]),
                Color.web(hex[2]), Color.web(hex[3]), Color.web(hex[0])
        };
        double scaled = t * 4.0;          // 4 tramos
        int idx = (int) Math.floor(scaled);
        double local = scaled - idx;
        if (idx >= 4) {
            idx = 3;
            local = 1;
        }
        return stops[idx].interpolate(stops[idx + 1], local);
    }
}
