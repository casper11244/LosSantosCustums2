package com.lossantos.login.view.components;

import com.lossantos.login.config.AccentPalette;
import javafx.animation.AnimationTimer;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.RadialGradient;
import javafx.scene.paint.Stop;

import java.util.Random;

/**
 * Fondo animado de la pantalla de login.
 *
 * Disenado como PUNTO MEDIO entre el login vistoso y la interfaz de
 * trabajadores: el fondo es NEGRO y los efectos son SOBRIOS. En lugar de
 * competir con la tarjeta, el fondo solo le da profundidad.
 *
 * Capas (de atras a adelante):
 *   1. Resplandor radial muy tenue detras de la tarjeta (da foco al centro).
 *   2. Rejilla de perspectiva apenas perceptible (estilo synthwave discreto).
 *   3. Pocas particulas de luz, tenues, que ascienden muy despacio.
 *
 * La rejilla y las particulas son OPCIONALES (panel de Ajustes). Los colores
 * se toman de la paleta de acento elegida por el usuario.
 */
public final class AnimatedBackground extends Pane {

    /** Pocas particulas: presencia, no fiesta. */
    private static final int PARTICLE_COUNT = 22;

    private final Canvas canvas = new Canvas();
    private final Random rnd = new Random();
    private final Particle[] particles = new Particle[PARTICLE_COUNT];

    private AccentPalette palette;
    private boolean particlesOn;
    private boolean gridOn;
    private double gridPhase = 0;

    private AnimationTimer timer;
    private long lastNanos = 0;

    public AnimatedBackground(AccentPalette palette,
                              boolean particlesOn,
                              boolean gridOn) {
        this.palette = palette;
        this.particlesOn = particlesOn;
        this.gridOn = gridOn;

        canvas.setMouseTransparent(true);
        getChildren().add(canvas);

        widthProperty().addListener((o, a, b) -> resize());
        heightProperty().addListener((o, a, b) -> resize());

        for (int i = 0; i < PARTICLE_COUNT; i++) {
            particles[i] = newParticle(true);
        }
        startTimer();
    }

    // =====================================================================
    //  API PUBLICA
    // =====================================================================
    public void setPalette(AccentPalette palette) {
        this.palette = palette;
    }

    public void setParticlesOn(boolean on) {
        this.particlesOn = on;
    }

    public void setGridOn(boolean on) {
        this.gridOn = on;
    }

    public void dispose() {
        if (timer != null) {
            timer.stop();
        }
    }

    // =====================================================================
    //  INTERNOS
    // =====================================================================
    private void resize() {
        canvas.setWidth(getWidth());
        canvas.setHeight(getHeight());
    }

    private void startTimer() {
        timer = new AnimationTimer() {
            @Override
            public void handle(long now) {
                if (lastNanos == 0) {
                    lastNanos = now;
                    return;
                }
                double dt = (now - lastNanos) / 1_000_000_000.0;
                lastNanos = now;
                update(dt);
                render();
            }
        };
        timer.start();
    }

    private void update(double dt) {
        gridPhase += dt * 14;          // rejilla: desplazamiento lento
        double h = getHeight();
        for (Particle p : particles) {
            p.y -= p.speed * dt;
            p.x += p.drift * dt;
            p.twinkle += dt * p.twinkleSpeed;
            if (p.y < -12) {
                Particle np = newParticle(false);
                p.x = np.x;
                p.y = h + 12;
                p.speed = np.speed;
                p.drift = np.drift;
                p.radius = np.radius;
                p.colorIndex = np.colorIndex;
            }
        }
    }

    private void render() {
        double w = getWidth();
        double h = getHeight();
        if (w <= 0 || h <= 0) {
            return;
        }
        GraphicsContext g = canvas.getGraphicsContext2D();

        // ---- Base: NEGRO solido ----
        g.setFill(Color.web("#000000"));
        g.fillRect(0, 0, w, h);

        // ---- Resplandor radial muy tenue detras de la tarjeta ----
        drawCenterGlow(g, w, h);

        if (gridOn) {
            drawGrid(g, w, h);
        }
        if (particlesOn) {
            drawParticles(g);
        }
    }

    /**
     * Halo radial sutil centrado donde aparece la tarjeta de login.
     * Da foco y profundidad sin llamar la atencion.
     */
    private void drawCenterGlow(GraphicsContext g, double w, double h) {
        String[] cols = palette.colors();
        double cx = w / 2.0;
        double cy = h * 0.42;
        double radius = Math.max(w, h) * 0.55;

        RadialGradient grad = new RadialGradient(
                0, 0, cx, cy, radius, false, CycleMethod.NO_CYCLE,
                new Stop(0.0, Color.web(cols[0]).deriveColor(0, 1, 1, 0.10)),
                new Stop(0.45, Color.web(cols[1]).deriveColor(0, 1, 1, 0.045)),
                new Stop(1.0, Color.web("#000000").deriveColor(0, 1, 1, 0.0)));
        g.setFill(grad);
        g.fillRect(0, 0, w, h);
    }

    /** Rejilla en perspectiva MUY tenue hacia un horizonte central. */
    private void drawGrid(GraphicsContext g, double w, double h) {
        String[] cols = palette.colors();
        g.setLineWidth(1);

        double horizon = h * 0.66;

        // lineas horizontales que se compactan hacia el horizonte
        int rows = 16;
        for (int i = 1; i <= rows; i++) {
            double t = i / (double) rows;
            double yy = horizon + Math.pow(t, 2.4) * (h - horizon)
                    + (gridPhase % 48);
            if (yy > h) {
                yy -= (h - horizon);
            }
            if (yy < horizon) {
                continue;
            }
            // opacidad maxima muy baja: apenas un susurro
            double a = 0.018 + 0.055 * ((yy - horizon) / (h - horizon));
            g.setStroke(Color.web(cols[1]).deriveColor(0, 1, 1, a));
            g.strokeLine(0, yy, w, yy);
        }

        // lineas verticales en abanico, tambien muy tenues
        double cx = w / 2.0;
        int verts = 22;
        for (int i = -verts; i <= verts; i++) {
            double spread = i / (double) verts;
            double xBottom = cx + spread * w * 1.4;
            double a = 0.020 + 0.030 * (1 - Math.abs(spread));
            g.setStroke(Color.web(cols[2]).deriveColor(0, 1, 1, a));
            g.strokeLine(cx, horizon, xBottom, h);
        }
    }

    /** Particulas de luz tenues que ascienden despacio. */
    private void drawParticles(GraphicsContext g) {
        String[] cols = palette.colors();
        for (Particle p : particles) {
            double pulse = 0.35 + 0.45 * Math.abs(Math.sin(p.twinkle));
            Color base = Color.web(cols[p.colorIndex]);
            // halo difuso muy tenue
            g.setFill(base.deriveColor(0, 1, 1, 0.055 * pulse));
            g.fillOval(p.x - p.radius * 3.2, p.y - p.radius * 3.2,
                    p.radius * 6.4, p.radius * 6.4);
            // nucleo discreto
            g.setFill(base.deriveColor(0, 1, 1.15, 0.5 * pulse));
            g.fillOval(p.x - p.radius, p.y - p.radius,
                    p.radius * 2, p.radius * 2);
        }
    }

    private Particle newParticle(boolean anywhere) {
        Particle p = new Particle();
        double w = Math.max(getWidth(), 1280);
        double h = Math.max(getHeight(), 800);
        p.x = rnd.nextDouble() * w;
        p.y = anywhere ? rnd.nextDouble() * h : h + 12;
        p.speed = 7 + rnd.nextDouble() * 20;       // mas lento
        p.drift = (rnd.nextDouble() - 0.5) * 8;    // menos deriva
        p.radius = 0.7 + rnd.nextDouble() * 1.6;   // mas pequenas
        p.twinkle = rnd.nextDouble() * Math.PI * 2;
        p.twinkleSpeed = 0.4 + rnd.nextDouble() * 1.1;
        p.colorIndex = rnd.nextInt(4);
        return p;
    }

    /** Estructura ligera de cada particula. */
    private static final class Particle {
        double x, y, speed, drift, radius, twinkle, twinkleSpeed;
        int colorIndex;
    }
}
