package com.lossantos.login.view.components;

import com.lossantos.login.config.AccentPalette;
import javafx.animation.AnimationTimer;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;

import java.util.Random;

/**
 * Fondo animado de la pantalla de login.
 *
 * Dibuja sobre un Canvas que ocupa toda la ventana:
 *   - una rejilla con perspectiva sutil (estilo synthwave / GTA VI),
 *   - particulas de luz flotantes que ascienden lentamente.
 *
 * Ambos elementos son OPCIONALES y se activan / desactivan desde el
 * panel de Ajustes del login (LoginConfig). Los colores se toman de la
 * paleta de acento elegida por el usuario.
 */
public final class AnimatedBackground extends Pane {

    private static final int PARTICLE_COUNT = 46;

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
        gridPhase += dt * 22;          // desplazamiento de la rejilla
        double h = getHeight();
        for (Particle p : particles) {
            p.y -= p.speed * dt;
            p.x += p.drift * dt;
            p.twinkle += dt * p.twinkleSpeed;
            if (p.y < -10) {
                Particle np = newParticle(false);
                p.x = np.x;
                p.y = h + 10;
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
        g.clearRect(0, 0, w, h);

        if (gridOn) {
            drawGrid(g, w, h);
        }
        if (particlesOn) {
            drawParticles(g);
        }
    }

    /** Rejilla en perspectiva que se aleja hacia un horizonte central. */
    private void drawGrid(GraphicsContext g, double w, double h) {
        String[] cols = palette.colors();
        Color line = Color.web(cols[1]).deriveColor(0, 1, 1, 0.10);
        g.setStroke(line);
        g.setLineWidth(1);

        double horizon = h * 0.62;
        // lineas horizontales que se compactan hacia el horizonte
        int rows = 18;
        for (int i = 1; i <= rows; i++) {
            double t = i / (double) rows;
            double yy = horizon + Math.pow(t, 2.3) * (h - horizon)
                    + (gridPhase % 60);
            if (yy > h) {
                yy -= (h - horizon);
            }
            if (yy < horizon) {
                continue;
            }
            double a = 0.04 + 0.12 * ((yy - horizon) / (h - horizon));
            g.setStroke(Color.web(cols[1]).deriveColor(0, 1, 1, a));
            g.strokeLine(0, yy, w, yy);
        }
        // lineas verticales en abanico
        double cx = w / 2.0;
        int verts = 26;
        for (int i = -verts; i <= verts; i++) {
            double spread = i / (double) verts;
            double xBottom = cx + spread * w * 1.4;
            double a = 0.05 + 0.07 * (1 - Math.abs(spread));
            g.setStroke(Color.web(cols[2]).deriveColor(0, 1, 1, a));
            g.strokeLine(cx, horizon, xBottom, h);
        }
    }

    private void drawParticles(GraphicsContext g) {
        String[] cols = palette.colors();
        for (Particle p : particles) {
            double pulse = 0.45 + 0.55 * Math.abs(Math.sin(p.twinkle));
            Color base = Color.web(cols[p.colorIndex]);
            // halo difuso
            g.setFill(base.deriveColor(0, 1, 1, 0.10 * pulse));
            g.fillOval(p.x - p.radius * 3, p.y - p.radius * 3,
                    p.radius * 6, p.radius * 6);
            // nucleo
            g.setFill(base.deriveColor(0, 1, 1.25, 0.85 * pulse));
            g.fillOval(p.x - p.radius, p.y - p.radius,
                    p.radius * 2, p.radius * 2);
        }
    }

    private Particle newParticle(boolean anywhere) {
        Particle p = new Particle();
        double w = Math.max(getWidth(), 1280);
        double h = Math.max(getHeight(), 800);
        p.x = rnd.nextDouble() * w;
        p.y = anywhere ? rnd.nextDouble() * h : h + 10;
        p.speed = 12 + rnd.nextDouble() * 36;
        p.drift = (rnd.nextDouble() - 0.5) * 14;
        p.radius = 0.8 + rnd.nextDouble() * 2.0;
        p.twinkle = rnd.nextDouble() * Math.PI * 2;
        p.twinkleSpeed = 0.6 + rnd.nextDouble() * 1.8;
        p.colorIndex = rnd.nextInt(4);
        return p;
    }

    /** Estructura ligera de cada particula. */
    private static final class Particle {
        double x, y, speed, drift, radius, twinkle, twinkleSpeed;
        int colorIndex;
    }
}
