package com.lossantos.login.view;

import com.lossantos.login.config.AccentPalette;
import com.lossantos.login.config.LoginConfig;
import com.lossantos.login.util.Animations;
import javafx.animation.Interpolator;
import javafx.animation.TranslateTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Slider;
import javafx.scene.control.TextField;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.SVGPath;
import javafx.util.Duration;

import java.util.function.Consumer;

/**
 * Panel de Ajustes del login: un cajon que se desliza desde la derecha
 * sobre un fondo oscurecido.
 *
 * Agrupa la personalizacion en tres bloques:
 *
 *   1. CONEXION    - IP:PUERTO del servidor (no es localhost; cambia).
 *                    El sistema arma la URL automaticamente. Tambien las
 *                    credenciales Basic Auth.
 *   2. APARIENCIA  - paleta de acento (8 variantes) que controla el
 *                    degradado animado del borde, el titulo y los botones.
 *   3. EFECTOS     - sliders y switches para personalizar la sensacion
 *                    visual: glow, velocidad del borde, blur del cristal,
 *                    particulas, rejilla y animacion del borde.
 *
 * Todos los cambios se aplican EN VIVO mediante callbacks.
 */
public final class LoginSettingsPanel extends StackPane {

    private static final double PANEL_WIDTH = 420;

    private final Pane scrim = new Pane();
    private final VBox panel = new VBox();

    private final LoginConfig cfg = LoginConfig.getInstance();

    private Runnable onVisualChange = () -> { };
    private Runnable onConnectionChange = () -> { };

    public LoginSettingsPanel() {
        setVisible(false);

        scrim.getStyleClass().add("settings-scrim");
        scrim.setOnMouseClicked(e -> hide());

        panel.getStyleClass().add("settings-panel");
        panel.setPrefWidth(PANEL_WIDTH);
        panel.setMaxWidth(PANEL_WIDTH);
        panel.getChildren().addAll(buildHeader(), buildBody());

        setAlignment(Pos.CENTER_RIGHT);
        getChildren().addAll(scrim, panel);
    }

    // =====================================================================
    //  CALLBACKS
    // =====================================================================
    public void setOnVisualChange(Runnable r) {
        this.onVisualChange = r != null ? r : () -> { };
    }

    public void setOnConnectionChange(Runnable r) {
        this.onConnectionChange = r != null ? r : () -> { };
    }

    // =====================================================================
    //  MOSTRAR / OCULTAR  (con deslizamiento)
    // =====================================================================
    public void show() {
        setVisible(true);
        toFront();
        scrim.setOpacity(0);
        Animations.fadeIn(scrim, 200);
        panel.setTranslateX(PANEL_WIDTH);
        TranslateTransition t = new TranslateTransition(Duration.millis(280), panel);
        t.setToX(0);
        t.setInterpolator(Interpolator.SPLINE(0.16, 1, 0.3, 1));
        t.play();
    }

    public void hide() {
        TranslateTransition t = new TranslateTransition(Duration.millis(240), panel);
        t.setToX(PANEL_WIDTH);
        t.setInterpolator(Interpolator.SPLINE(0.4, 0, 1, 1));
        t.setOnFinished(e -> setVisible(false));
        t.play();
    }

    public boolean isOpen() {
        return isVisible();
    }

    // =====================================================================
    //  CABECERA
    // =====================================================================
    private Region buildHeader() {
        VBox titles = new VBox(2);
        Label t = new Label("Ajustes");
        t.getStyleClass().add("settings-panel-title");
        Label s = new Label("Conexion y personalizacion visual");
        s.getStyleClass().add("settings-panel-sub");
        titles.getChildren().addAll(t, s);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        StackPane close = new StackPane(icon("M18 6L6 18M6 6l12 12"));
        close.getStyleClass().add("settings-close");
        close.setOnMouseClicked(e -> hide());

        HBox header = new HBox(12, titles, spacer, close);
        header.setAlignment(Pos.CENTER_LEFT);
        header.getStyleClass().add("settings-panel-header");
        return header;
    }

    // =====================================================================
    //  CUERPO (scrollable)
    // =====================================================================
    private Region buildBody() {
        VBox content = new VBox(2);
        content.getChildren().addAll(
                buildConexion(),
                divider(),
                buildApariencia(),
                divider(),
                buildEfectos());

        ScrollPane scroll = new ScrollPane(content);
        scroll.setFitToWidth(true);
        scroll.getStyleClass().add("cfg-scroll");
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        VBox.setVgrow(scroll, Priority.ALWAYS);
        return scroll;
    }

    private Region divider() {
        Region d = new Region();
        d.getStyleClass().add("cfg-section-divider");
        VBox.setMargin(d, new Insets(8, 22, 8, 22));
        return d;
    }

    // =====================================================================
    //  1. CONEXION
    // =====================================================================
    private Region buildConexion() {
        VBox box = group("CONEXION AL SERVIDOR");

        Label hint = new Label(
                "La IP del servidor NO es fija. Escribe IP:PUERTO y el "
              + "sistema arma todas las URLs automaticamente.");
        hint.getStyleClass().add("settings-row-hint");
        hint.setWrapText(true);

        TextField host = makeField(cfg.getHost(), "Ej. 192.168.191.15:8080");
        TextField scheme = makeField(cfg.getScheme(), "http o https");
        TextField user = makeField(cfg.getBasicUser(), "admin");

        PasswordField pass = new PasswordField();
        pass.setText(cfg.getBasicPassword());
        pass.setPromptText("tese2026");
        pass.getStyleClass().add("cfg-field");

        // Vista previa de la URL resultante
        Label preview = new Label();
        preview.getStyleClass().add("cfg-preview");
        preview.setWrapText(true);
        Runnable updPrev = () -> preview.setText(
                scheme.getText() + "://" + host.getText()
              + cfg.getApiPrefix() + "/autenticacion/login");
        updPrev.run();
        host.textProperty().addListener((o, a, b) -> updPrev.run());
        scheme.textProperty().addListener((o, a, b) -> updPrev.run());

        // Guardado en vivo al perder el foco
        host.focusedProperty().addListener((o, was, is) -> {
            if (!is) { cfg.setHost(host.getText()); onConnectionChange.run(); }
        });
        scheme.focusedProperty().addListener((o, was, is) -> {
            if (!is) { cfg.setScheme(scheme.getText()); onConnectionChange.run(); }
        });
        user.focusedProperty().addListener((o, was, is) -> {
            if (!is) { cfg.setBasicUser(user.getText()); }
        });
        pass.focusedProperty().addListener((o, was, is) -> {
            if (!is) { cfg.setBasicPassword(pass.getText()); }
        });

        // Restablecer conexion
        Label resetConn = new Label("Restablecer conexion por defecto");
        resetConn.getStyleClass().addAll("cfg-btn", "cfg-btn-ghost");
        resetConn.setMaxWidth(Double.MAX_VALUE);
        resetConn.setAlignment(Pos.CENTER);
        VBox.setMargin(resetConn, new Insets(8, 0, 4, 0));
        resetConn.setOnMouseClicked(e -> {
            cfg.resetConnectionDefaults();
            host.setText(cfg.getHost());
            scheme.setText(cfg.getScheme());
            user.setText(cfg.getBasicUser());
            pass.setText(cfg.getBasicPassword());
            updPrev.run();
            onConnectionChange.run();
        });
        Animations.attachPressBounce(resetConn);

        box.getChildren().addAll(
                hint,
                labeled("Servidor (IP:PUERTO)", host),
                labeled("Esquema", scheme),
                labeled("URL generada automaticamente", preview),
                labeled("Usuario (Basic Auth)", user),
                labeled("Contrasena (Basic Auth)", pass),
                resetConn);
        return box;
    }

    // =====================================================================
    //  2. APARIENCIA
    // =====================================================================
    private Region buildApariencia() {
        VBox box = group("APARIENCIA");

        Label hint = new Label(
                "El degradado de color recorre el borde de la tarjeta, el "
              + "titulo y los botones. Elige tu paleta favorita.");
        hint.getStyleClass().add("settings-row-hint");
        hint.setWrapText(true);
        box.getChildren().add(hint);

        FlowPane palettes = new FlowPane(8, 8);
        for (AccentPalette p : AccentPalette.values()) {
            palettes.getChildren().add(paletteCard(p, palettes));
        }
        box.getChildren().add(palettes);
        return box;
    }

    private VBox paletteCard(AccentPalette p, FlowPane parent) {
        VBox card = new VBox(7);
        card.getStyleClass().add("palette-card");
        card.setPrefWidth(170);
        if (cfg.getPalette() == p) {
            card.getStyleClass().add("palette-card-active");
        }

        // tira con los 4 colores de la paleta
        HBox strip = new HBox();
        strip.setPrefHeight(16);
        String[] cols = p.colors();
        for (int i = 0; i < cols.length; i++) {
            Region seg = new Region();
            HBox.setHgrow(seg, Priority.ALWAYS);
            seg.setMaxWidth(Double.MAX_VALUE);
            seg.setPrefHeight(16);
            String radius = (i == 0) ? "6 0 0 6"
                          : (i == cols.length - 1) ? "0 6 6 0" : "0";
            seg.setStyle("-fx-background-color: " + cols[i] + ";"
                       + "-fx-background-radius: " + radius + ";");
            strip.getChildren().add(seg);
        }

        Label name = new Label(p.getDisplayName());
        name.getStyleClass().add("palette-name");
        Label desc = new Label(p.getDescription());
        desc.getStyleClass().add("palette-desc");
        desc.setWrapText(true);
        desc.setMaxWidth(150);

        card.getChildren().addAll(strip, name, desc);
        card.setOnMouseClicked(e -> {
            cfg.setPalette(p);
            for (var n : parent.getChildren()) {
                n.getStyleClass().remove("palette-card-active");
            }
            card.getStyleClass().add("palette-card-active");
            onVisualChange.run();
        });
        return card;
    }

    // =====================================================================
    //  3. EFECTOS VISUALES
    // =====================================================================
    private Region buildEfectos() {
        VBox box = group("EFECTOS VISUALES");

        box.getChildren().add(slider(
                "Intensidad del resplandor",
                "Brillo del halo de color alrededor de la tarjeta",
                cfg.getGlowIntensity(),
                v -> { cfg.setGlowIntensity(v); onVisualChange.run(); }));

        box.getChildren().add(slider(
                "Velocidad del borde animado",
                "Que tan rapido gira el degradado conico",
                cfg.getAnimationSpeed(),
                v -> { cfg.setAnimationSpeed(v); onVisualChange.run(); }));

        box.getChildren().add(slider(
                "Desenfoque del cristal",
                "Difuminado del halo de fondo de la tarjeta",
                cfg.getGlassBlur(),
                v -> { cfg.setGlassBlur(v); onVisualChange.run(); }));

        box.getChildren().add(toggle(
                "Borde animado",
                "Gira el degradado de color del marco",
                cfg.isBorderAnimEnabled(),
                v -> { cfg.setBorderAnimEnabled(v); onVisualChange.run(); }));

        box.getChildren().add(toggle(
                "Particulas flotantes",
                "Luces de color que ascienden en el fondo",
                cfg.isParticlesEnabled(),
                v -> { cfg.setParticlesEnabled(v); onVisualChange.run(); }));

        box.getChildren().add(toggle(
                "Rejilla de perspectiva",
                "Cuadricula synthwave estilo GTA al fondo",
                cfg.isGridEnabled(),
                v -> { cfg.setGridEnabled(v); onVisualChange.run(); }));

        Label reset = new Label("Restablecer efectos por defecto");
        reset.getStyleClass().addAll("cfg-btn", "cfg-btn-ghost");
        reset.setMaxWidth(Double.MAX_VALUE);
        reset.setAlignment(Pos.CENTER);
        VBox.setMargin(reset, new Insets(14, 0, 22, 0));
        reset.setOnMouseClicked(e -> {
            cfg.resetVisualDefaults();
            onVisualChange.run();
            panel.getChildren().set(1, buildBody());  // refresca el panel
        });
        Animations.attachPressBounce(reset);
        box.getChildren().add(reset);
        return box;
    }

    // =====================================================================
    //  HELPERS DE CONSTRUCCION
    // =====================================================================
    private VBox group(String title) {
        VBox box = new VBox(9);
        box.getStyleClass().add("settings-group");
        Label t = new Label(title);
        t.getStyleClass().add("settings-group-title");
        box.getChildren().add(t);
        return box;
    }

    private Label rowLabel(String text) {
        Label l = new Label(text);
        l.getStyleClass().add("settings-row-label");
        return l;
    }

    private TextField makeField(String value, String prompt) {
        TextField tf = new TextField(value);
        tf.setPromptText(prompt);
        tf.getStyleClass().add("cfg-field");
        return tf;
    }

    /** Envuelve un control con su etiqueta encima, como bloque vertical. */
    private VBox labeled(String label, javafx.scene.Node control) {
        VBox box = new VBox(5, rowLabel(label), control);
        VBox.setMargin(box, new Insets(3, 0, 3, 0));
        return box;
    }

    /** Fila con etiqueta + descripcion + slider 0..100. */
    private Region slider(String label, String hint, int value,
                          Consumer<Integer> onChange) {
        VBox box = new VBox(4);
        VBox.setMargin(box, new Insets(6, 0, 6, 0));

        HBox top = new HBox();
        Label l = rowLabel(label);
        Region sp = new Region();
        HBox.setHgrow(sp, Priority.ALWAYS);
        Label valLbl = new Label(value + "%");
        valLbl.getStyleClass().add("settings-row-hint");
        top.getChildren().addAll(l, sp, valLbl);

        Label h = new Label(hint);
        h.getStyleClass().add("settings-row-hint");
        h.setWrapText(true);

        Slider sld = new Slider(0, 100, value);
        sld.getStyleClass().add("cfg-slider");
        sld.valueProperty().addListener((o, a, b) -> {
            int v = b.intValue();
            valLbl.setText(v + "%");
            onChange.accept(v);
        });

        box.getChildren().addAll(top, h, sld);
        return box;
    }

    /** Fila con etiqueta + descripcion + switch on/off. */
    private Region toggle(String label, String hint, boolean on,
                          Consumer<Boolean> onChange) {
        VBox texts = new VBox(2);
        texts.getChildren().addAll(rowLabel(label), hintLabel(hint));

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        StackPane sw = buildSwitch(on, onChange);

        HBox row = new HBox(12, texts, spacer, sw);
        row.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(texts, Priority.ALWAYS);
        VBox.setMargin(row, new Insets(7, 0, 7, 0));
        return row;
    }

    private Label hintLabel(String text) {
        Label h = new Label(text);
        h.getStyleClass().add("settings-row-hint");
        h.setWrapText(true);
        return h;
    }

    /** Switch animado tipo toggle. */
    private StackPane buildSwitch(boolean initial, Consumer<Boolean> onChange) {
        Region knob = new Region();
        knob.getStyleClass().add("knob");

        StackPane sw = new StackPane(knob);
        sw.getStyleClass().add("cfg-toggle");
        StackPane.setAlignment(knob, Pos.CENTER_LEFT);
        knob.setTranslateX(initial ? 20 : 2);
        if (initial) {
            sw.getStyleClass().add("cfg-toggle-on");
        }

        final boolean[] state = { initial };
        sw.setOnMouseClicked(e -> {
            state[0] = !state[0];
            sw.getStyleClass().remove("cfg-toggle-on");
            if (state[0]) {
                sw.getStyleClass().add("cfg-toggle-on");
            }
            TranslateTransition t =
                    new TranslateTransition(Duration.millis(160), knob);
            t.setToX(state[0] ? 20 : 2);
            // Los puntos de control de Interpolator.SPLINE deben estar en
            // el rango [0,1]; un valor fuera de rango (p. ej. 1.2 para un
            // efecto de rebote) lanza IllegalArgumentException. Se usa una
            // curva valida con salida agil pero dentro del rango permitido.
            t.setInterpolator(Interpolator.SPLINE(0.34, 0.9, 0.6, 1));
            t.play();
            onChange.accept(state[0]);
        });
        return sw;
    }

    private SVGPath icon(String path) {
        SVGPath p = new SVGPath();
        p.setContent(path);
        p.getStyleClass().add("ico");
        return p;
    }
}
