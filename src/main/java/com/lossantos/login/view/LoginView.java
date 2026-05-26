package com.lossantos.login.view;

import com.lossantos.login.config.AccentPalette;
import com.lossantos.login.config.LoginConfig;
import com.lossantos.login.service.AuthService;
import com.lossantos.login.util.Animations;
import com.lossantos.login.view.components.AnimatedBackground;
import com.lossantos.login.view.components.ConicGlowBorder;
import javafx.animation.Interpolator;
import javafx.animation.RotateTransition;
import javafx.application.Platform;
import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Arc;
import javafx.scene.shape.SVGPath;
import javafx.scene.text.Text;
import javafx.scene.text.TextFlow;
import javafx.util.Duration;

import java.util.function.Consumer;

/**
 * Pantalla de LOGIN del personal de Los Santos Customs.
 *
 * Recrea en JavaFX el login web de referencia (tematica GTA VI):
 *   - tarjeta de cristal con desenfoque (glassmorphism),
 *   - BORDE conico de color que GIRA continuamente (efecto "glow-card"),
 *   - halo de luz que late alrededor de la tarjeta,
 *   - fondo animado con rejilla synthwave y particulas,
 *   - titulo con palabra de acento en degradado.
 *
 * Pensada para recepcionista, jefe de taller, almacen y mecanicos: todos
 * entran por aqui y la API devuelve su rol.
 *
 * Incluye un panel de Ajustes (engrane arriba a la derecha) para configurar
 * la IP del servidor — que NO es localhost y cambia — y personalizar la
 * apariencia (paleta de acento, glow, velocidad, blur, fondo...).
 *
 * El fondo es SIEMPRE oscuro para garantizar el contraste del texto claro.
 *
 * Al autenticarse con exito se invoca {@code onLoginSuccess}; conectar la
 * interfaz real de cada area es trabajo posterior.
 */
public final class LoginView {

    private final StackPane root = new StackPane();
    private final LoginConfig cfg = LoginConfig.getInstance();

    // Componentes que se refrescan al cambiar ajustes
    private AnimatedBackground background;
    private ConicGlowBorder glowBorder;

    // Campos del formulario
    private TextField emailField;
    private PasswordField passwordField;
    private TextField passwordVisible;
    private StackPane passwordStack;
    private boolean passwordShown = false;

    // Boton y estado
    private StackPane submitButton;
    private Label submitLabel;
    private Arc spinnerArc;
    private RotateTransition spinnerSpin;
    private Label statusLabel;

    private final LoginSettingsPanel settingsPanel = new LoginSettingsPanel();
    private Label serverChipText;

    // Callbacks
    private Consumer<AuthService.Sesion> onLoginSuccess = s -> { };
    private Runnable onBack = () -> { };

    public LoginView() {
        build();
        wireSettings();
    }

    public Region getRoot() {
        return root;
    }

    /** Se invoca cuando un usuario se autentica correctamente. */
    public void setOnLoginSuccess(Consumer<AuthService.Sesion> handler) {
        this.onLoginSuccess = handler != null ? handler : s -> { };
    }

    /** Se invoca al pulsar "Volver" en la barra superior. */
    public void setOnBack(Runnable handler) {
        this.onBack = handler != null ? handler : () -> { };
    }

    /** Libera animaciones (llamar al abandonar la pantalla). */
    public void dispose() {
        if (background != null) background.dispose();
        if (glowBorder != null) glowBorder.dispose();
    }

    // =====================================================================
    //  CONSTRUCCION DE LA INTERFAZ
    // =====================================================================
    private void build() {
        root.getStyleClass().addAll("root", "login-root");

        background = new AnimatedBackground(
                cfg.getPalette(),
                cfg.isParticlesEnabled(),
                cfg.isGridEnabled());

        VBox layout = new VBox();
        layout.getChildren().addAll(buildTopBar(), buildCenter());
        VBox.setVgrow(layout.getChildren().get(1), Priority.ALWAYS);

        root.getChildren().addAll(background, layout, settingsPanel);

        applyAccentVariables();
        playEntrance();
    }

    // ---------------------------------------------------------------------
    //  BARRA SUPERIOR
    // ---------------------------------------------------------------------
    private Region buildTopBar() {
        Label brand1 = new Label("Los Santos ");
        brand1.getStyleClass().add("login-brand");
        Label brand2 = new Label("Customs");
        brand2.getStyleClass().add("login-brand-accent");
        HBox brand = new HBox(brand1, brand2);
        brand.setAlignment(Pos.CENTER_LEFT);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        // chip del servidor
        Region dot = new Region();
        dot.getStyleClass().add("dot");
        // El color del punto lo aplica login.css (clase .dot). No se usa
        // setStyle inline porque las variables -fx (-c-success) no se
        // resuelven de forma fiable en estilos inline.
        serverChipText = new Label();
        serverChipText.getStyleClass().add("txt");
        HBox serverChip = new HBox(7, dot, serverChipText);
        serverChip.setAlignment(Pos.CENTER);
        serverChip.getStyleClass().add("server-status-chip");
        refreshServerChip();

        // boton ajustes
        HBox settingsBtn = topbarButton(
                "M19.14 12.94c.04-.3.06-.61.06-.94 0-.32-.02-.64-.07-.94l2.03-1.58"
              + "c.18-.14.23-.41.12-.61l-1.92-3.32c-.12-.22-.37-.29-.59-.22l-2.39.96"
              + "c-.5-.38-1.03-.7-1.62-.94l-.36-2.54c-.04-.24-.24-.41-.48-.41h-3.84"
              + "c-.24 0-.43.17-.47.41l-.36 2.54c-.59.24-1.13.57-1.62.94l-2.39-.96"
              + "c-.22-.08-.47 0-.59.22L2.74 8.87c-.12.21-.08.47.12.61l2.03 1.58"
              + "c-.05.3-.09.63-.09.94s.02.64.07.94l-2.03 1.58c-.18.14-.23.41-.12.61"
              + "l1.92 3.32c.12.22.37.29.59.22l2.39-.96c.5.38 1.03.7 1.62.94l.36 2.54"
              + "c.05.24.24.41.48.41h3.84c.24 0 .44-.17.47-.41l.36-2.54c.59-.24 1.13-.56"
              + " 1.62-.94l2.39.96c.22.08.47 0 .59-.22l1.92-3.32c.12-.22.07-.47-.12-.61"
              + "l-2.01-1.58zM12 15.6c-1.98 0-3.6-1.62-3.6-3.6s1.62-3.6 3.6-3.6"
              + " 3.6 1.62 3.6 3.6-1.62 3.6-3.6 3.6z",
                "Ajustes");
        settingsBtn.setOnMouseClicked(e -> settingsPanel.show());

        // boton salir
        HBox backBtn = topbarButton(
                "M19 12H5M12 19l-7-7 7-7", "Salir");
        backBtn.setOnMouseClicked(e -> onBack.run());

        HBox bar = new HBox(14, brand, spacer, serverChip, settingsBtn, backBtn);
        bar.setAlignment(Pos.CENTER_LEFT);
        bar.getStyleClass().add("login-topbar");
        return bar;
    }

    private HBox topbarButton(String svgPath, String text) {
        SVGPath ico = new SVGPath();
        ico.setContent(svgPath);
        ico.getStyleClass().add("ico");
        Label lbl = new Label(text);
        HBox btn = new HBox(6, ico, lbl);
        btn.setAlignment(Pos.CENTER);
        btn.getStyleClass().add("login-topbar-btn");
        Animations.attachPressBounce(btn);
        return btn;
    }

    // ---------------------------------------------------------------------
    //  ZONA CENTRAL
    // ---------------------------------------------------------------------
    private Region buildCenter() {
        VBox center = new VBox(8);
        center.setAlignment(Pos.TOP_CENTER);
        center.setPadding(new Insets(40, 24, 24, 24));

        Label eyebrow = new Label("A C C E S O");
        eyebrow.getStyleClass().add("login-eyebrow");

        Text titlePlain = new Text("Inicia ");
        titlePlain.getStyleClass().add("login-title");
        Text titleAccent = new Text("sesion");
        titleAccent.getStyleClass().add("login-title-accent");
        applyTitleGradient(titleAccent);
        TextFlow title = new TextFlow(titlePlain, titleAccent);
        title.setTextAlignment(javafx.scene.text.TextAlignment.CENTER);
        title.setMaxWidth(Region.USE_PREF_SIZE);

        Label subtitle = new Label(
                "Ingresa tu correo y contrasena para continuar.");
        subtitle.getStyleClass().add("login-subtitle");

        VBox headerBox = new VBox(6, eyebrow, title, subtitle);
        headerBox.setAlignment(Pos.CENTER);
        VBox.setMargin(headerBox, new Insets(0, 0, 22, 0));

        Region cardWithGlow = buildLoginCard();

        center.getChildren().addAll(headerBox, cardWithGlow);
        return center;
    }

    /** Construye la tarjeta de cristal envuelta en el borde conico giratorio. */
    private Region buildLoginCard() {
        VBox form = new VBox(16);
        form.getStyleClass().add("glass-card");
        form.setMaxWidth(420);
        form.setPrefWidth(420);

        // Campo correo
        Label emailLbl = new Label("Correo Electronico *");
        emailLbl.getStyleClass().add("login-field-label");
        emailField = new TextField();
        emailField.setPromptText("tu@correo.com");
        emailField.getStyleClass().add("login-input");
        emailField.setText(cfg.isRememberEmail() ? cfg.getLastEmail() : "");
        VBox emailBox = new VBox(6, emailLbl, emailField);

        // Campo contrasena (con boton de ojo)
        Label passLbl = new Label("Contrasena *");
        passLbl.getStyleClass().add("login-field-label");
        VBox passBox = new VBox(6, passLbl, buildPasswordField());

        // Boton iniciar sesion
        submitButton = buildSubmitButton();

        // Estado / error
        statusLabel = new Label();
        statusLabel.getStyleClass().add("login-status");
        statusLabel.setWrapText(true);
        statusLabel.setMaxWidth(Double.MAX_VALUE);
        statusLabel.setManaged(false);
        statusLabel.setVisible(false);

        // Pie: registro
        Text foot = new Text("No tienes cuenta?  ");
        foot.getStyleClass().add("login-footnote");
        Label register = new Label("Contacta a administracion");
        register.getStyleClass().add("login-link");
        register.setOnMouseClicked(e -> showStatus(
                "El registro de personal lo realiza el administrador.", "info"));
        HBox footRow = new HBox(2, new TextFlow(foot), register);
        footRow.setAlignment(Pos.CENTER);

        form.getChildren().addAll(emailBox, passBox, submitButton,
                statusLabel, footRow);

        // borde conico giratorio
        glowBorder = new ConicGlowBorder(
                form,
                cfg.getPalette(),
                cfg.getRotationSeconds(),
                cfg.getGlowIntensity() / 100.0,
                cfg.isBorderAnimEnabled());
        glowBorder.setArcRadius(22);
        glowBorder.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
        glowBorder.setHaloBlur(cfg.getBlurRadius() + 14);

        glowBorder.setOnMouseEntered(e -> liftCard(true));
        glowBorder.setOnMouseExited(e -> liftCard(false));

        StackPane holder = new StackPane(glowBorder);
        holder.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
        return holder;
    }

    /** Campo de contrasena con boton de mostrar/ocultar (ojo). */
    private Region buildPasswordField() {
        passwordField = new PasswordField();
        passwordField.setPromptText("Tu contrasena");
        passwordField.getStyleClass().add("pass-field");
        HBox.setHgrow(passwordField, Priority.ALWAYS);

        passwordVisible = new TextField();
        passwordVisible.setPromptText("Tu contrasena");
        passwordVisible.getStyleClass().add("pass-field");
        passwordVisible.setManaged(false);
        passwordVisible.setVisible(false);
        HBox.setHgrow(passwordVisible, Priority.ALWAYS);
        passwordVisible.textProperty().bindBidirectional(
                passwordField.textProperty());

        passwordStack = new StackPane(passwordField, passwordVisible);
        HBox.setHgrow(passwordStack, Priority.ALWAYS);

        SVGPath eyeIcon = new SVGPath();
        eyeIcon.getStyleClass().add("ico");
        eyeIcon.setContent(EYE_OPEN);
        StackPane eyeBtn = new StackPane(eyeIcon);
        eyeBtn.getStyleClass().add("eye-btn");
        eyeBtn.setOnMouseClicked(e -> {
            passwordShown = !passwordShown;
            passwordVisible.setManaged(passwordShown);
            passwordVisible.setVisible(passwordShown);
            passwordField.setManaged(!passwordShown);
            passwordField.setVisible(!passwordShown);
            eyeIcon.setContent(passwordShown ? EYE_OFF : EYE_OPEN);
        });

        HBox wrap = new HBox(passwordStack, eyeBtn);
        wrap.setAlignment(Pos.CENTER_LEFT);
        wrap.getStyleClass().add("pass-wrap");

        // JavaFX no soporta :focus-within; iluminamos el borde a mano.
        javafx.beans.value.ChangeListener<Boolean> focusWatcher =
                (o, was, is) -> {
                    boolean focused = passwordField.isFocused()
                            || passwordVisible.isFocused();
                    wrap.getStyleClass().remove("pass-wrap-focused");
                    if (focused) {
                        wrap.getStyleClass().add("pass-wrap-focused");
                    }
                };
        passwordField.focusedProperty().addListener(focusWatcher);
        passwordVisible.focusedProperty().addListener(focusWatcher);

        passwordField.setOnAction(e -> attemptLogin());
        passwordVisible.setOnAction(e -> attemptLogin());
        return wrap;
    }

    /** Boton principal con icono, etiqueta y spinner de carga oculto. */
    private StackPane buildSubmitButton() {
        SVGPath loginIcon = new SVGPath();
        loginIcon.getStyleClass().add("ico");
        loginIcon.setContent(
                "M15 3h4a2 2 0 0 1 2 2v14a2 2 0 0 1-2 2h-4M10 17l5-5-5-5M15 12H3");
        submitLabel = new Label("Iniciar Sesion");

        HBox normalContent = new HBox(9, loginIcon, submitLabel);
        normalContent.setAlignment(Pos.CENTER);

        spinnerArc = new Arc(0, 0, 9, 9, 90, 280);
        spinnerArc.getStyleClass().add("spinner-arc");
        spinnerArc.setVisible(false);
        spinnerSpin = new RotateTransition(Duration.seconds(0.9), spinnerArc);
        spinnerSpin.setByAngle(360);
        spinnerSpin.setCycleCount(RotateTransition.INDEFINITE);
        spinnerSpin.setInterpolator(Interpolator.LINEAR);

        StackPane btn = new StackPane(normalContent, spinnerArc);
        btn.getStyleClass().add("login-submit");
        btn.setMaxWidth(Double.MAX_VALUE);
        btn.setOnMouseClicked(e -> attemptLogin());
        Animations.attachPressBounce(btn);
        Animations.attachHoverGlow(btn, Color.web(cfg.getPalette().c3()));
        return btn;
    }

    // =====================================================================
    //  LOGICA DE LOGIN
    // =====================================================================
    private void attemptLogin() {
        String email = emailField.getText() == null
                ? "" : emailField.getText().trim();
        String pass = passwordField.getText() == null
                ? "" : passwordField.getText();

        if (email.isEmpty()) {
            showStatus("Escribe tu correo electronico.", "error");
            shake(emailField);
            emailField.requestFocus();
            return;
        }
        if (!email.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) {
            showStatus("El formato del correo no es valido.", "error");
            shake(emailField);
            return;
        }
        if (pass.isEmpty()) {
            showStatus("Escribe tu contrasena.", "error");
            shake(passwordStack);
            passwordField.requestFocus();
            return;
        }

        setLoading(true);
        showStatus("Verificando credenciales...", "info");

        Task<AuthService.Resultado> task = new Task<>() {
            @Override
            protected AuthService.Resultado call() {
                return AuthService.login(email, pass);
            }
        };
        task.setOnSucceeded(ev -> {
            AuthService.Resultado res = task.getValue();
            setLoading(false);
            if (res.ok()) {
                if (cfg.isRememberEmail()) {
                    cfg.setLastEmail(email);
                }
                showStatus("Bienvenido. Abriendo interfaz "
                        + res.sesion().rolLegible() + "...", "ok");
                javafx.animation.PauseTransition p =
                        new javafx.animation.PauseTransition(Duration.millis(700));
                p.setOnFinished(e -> onLoginSuccess.accept(res.sesion()));
                p.play();
            } else {
                showStatus(res.mensaje(), "error");
                shake(glowBorder);
            }
        });
        task.setOnFailed(ev -> {
            setLoading(false);
            showStatus("Error inesperado. Intenta de nuevo.", "error");
        });

        Thread t = new Thread(task, "login-task");
        t.setDaemon(true);
        t.start();
    }

    private void setLoading(boolean loading) {
        submitButton.setDisable(loading);
        emailField.setDisable(loading);
        passwordField.setDisable(loading);
        passwordVisible.setDisable(loading);

        HBox content = (HBox) submitButton.getChildren().get(0);
        content.setVisible(!loading);
        spinnerArc.setVisible(loading);
        if (loading) {
            spinnerSpin.play();
        } else {
            spinnerSpin.stop();
            spinnerArc.setRotate(0);
        }
    }

    /** Muestra un mensaje de estado con el estilo adecuado. */
    private void showStatus(String message, String type) {
        statusLabel.setText(message);
        statusLabel.getStyleClass().removeAll(
                "login-status-error", "login-status-ok", "login-status-info");
        statusLabel.getStyleClass().add("login-status-" + type);
        if (!statusLabel.isVisible()) {
            statusLabel.setManaged(true);
            statusLabel.setVisible(true);
            Animations.fadeIn(statusLabel, 220);
        }
    }

    // =====================================================================
    //  EFECTOS VISUALES
    // =====================================================================
    private void liftCard(boolean lifted) {
        javafx.animation.TranslateTransition t =
                new javafx.animation.TranslateTransition(
                        Duration.millis(220), glowBorder);
        t.setToY(lifted ? -3 : 0);
        t.setInterpolator(Interpolator.SPLINE(0.25, 0.1, 0.25, 1));
        t.play();
    }

    /** Sacude un nodo lateralmente: feedback de error. */
    private void shake(Region node) {
        javafx.animation.Timeline tl = new javafx.animation.Timeline(
                kf(0,   node, 0),
                kf(60,  node, -9),
                kf(120, node, 8),
                kf(180, node, -6),
                kf(240, node, 4),
                kf(300, node, 0));
        tl.play();
    }

    private javafx.animation.KeyFrame kf(double ms, Region n, double x) {
        return new javafx.animation.KeyFrame(Duration.millis(ms),
                new javafx.animation.KeyValue(n.translateXProperty(), x));
    }

    /** Animacion de entrada escalonada de la pantalla. */
    private void playEntrance() {
        Platform.runLater(() -> {
            VBox layout = (VBox) root.getChildren().get(1);
            if (layout.getChildren().size() >= 2
                    && layout.getChildren().get(1) instanceof VBox vb
                    && !vb.getChildren().isEmpty()) {
                javafx.scene.Node[] nodes = vb.getChildren()
                        .toArray(new javafx.scene.Node[0]);
                Animations.staggerInUp(110, nodes);
            }
        });
    }

    // =====================================================================
    //  APLICACION DE AJUSTES
    // =====================================================================
    /** Inyecta las variables de acento (-a-c1.. -a-c4) en la raiz. */
    private void applyAccentVariables() {
        String[] c = cfg.getPalette().colors();
        root.setStyle(
                "-a-c1: " + c[0] + ";"
              + "-a-c2: " + c[1] + ";"
              + "-a-c3: " + c[2] + ";"
              + "-a-c4: " + c[3] + ";");
    }

    private void applyTitleGradient(Text accentText) {
        AccentPalette p = cfg.getPalette();
        accentText.setStyle(
                "-fx-fill: linear-gradient(to right, "
              + p.c1() + ", " + p.c2() + ", " + p.c3() + ");");
    }

    private void refreshServerChip() {
        if (serverChipText != null) {
            serverChipText.setText("Servidor:  " + cfg.getHost());
        }
    }

    /** Conecta el panel de ajustes para reflejar cambios al vuelo. */
    private void wireSettings() {
        settingsPanel.setOnConnectionChange(this::refreshServerChip);

        settingsPanel.setOnVisualChange(() -> {
            applyAccentVariables();
            AccentPalette p = cfg.getPalette();

            if (background != null) {
                background.setPalette(p);
                background.setParticlesOn(cfg.isParticlesEnabled());
                background.setGridOn(cfg.isGridEnabled());
            }
            if (glowBorder != null) {
                glowBorder.setPalette(p);
                glowBorder.setRotationSeconds(cfg.getRotationSeconds());
                glowBorder.setGlow(cfg.getGlowIntensity() / 100.0);
                glowBorder.setAnimated(cfg.isBorderAnimEnabled());
                glowBorder.setHaloBlur(cfg.getBlurRadius() + 14);
            }
            rebuildHeaderGradient();
        });
    }

    /** Reaplica el degradado del titulo tras un cambio de paleta. */
    private void rebuildHeaderGradient() {
        VBox layout = (VBox) root.getChildren().get(1);
        VBox center = (VBox) layout.getChildren().get(1);
        VBox headerBox = (VBox) center.getChildren().get(0);
        TextFlow title = (TextFlow) headerBox.getChildren().get(1);
        for (var node : title.getChildren()) {
            if (node instanceof Text txt
                    && txt.getStyleClass().contains("login-title-accent")) {
                applyTitleGradient(txt);
            }
        }
    }

    // =====================================================================
    //  PATHS DE ICONOS (ojo)
    // =====================================================================
    private static final String EYE_OPEN =
            "M1 12s4-7 11-7 11 7 11 7-4 7-11 7-11-7-11-7z"
          + "M12 15a3 3 0 1 0 0-6 3 3 0 0 0 0 6z";

    private static final String EYE_OFF =
            "M17.94 17.94A10.07 10.07 0 0 1 12 20c-7 0-11-8-11-8a18.45 18.45 0 0 1 "
          + "5.06-5.94M9.9 4.24A9.12 9.12 0 0 1 12 4c7 0 11 8 11 8a18.5 18.5 0 0 1 "
          + "-2.16 3.19m-6.72-1.07a3 3 0 1 1-4.24-4.24M1 1l22 22";
}
