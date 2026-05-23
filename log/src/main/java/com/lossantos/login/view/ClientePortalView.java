package com.lossantos.login.view;

import com.lossantos.login.config.LoginConfig;
import com.lossantos.login.service.AuthService;
import com.lossantos.login.util.Animations;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;
import javafx.scene.text.TextFlow;

/**
 * Pantalla para usuarios con rol {@code cliente}: el acceso de clientes
 * es por el portal web simulado, no por esta app de escritorio del personal.
 */
public final class ClientePortalView {

    private final StackPane root = new StackPane();
    private final LoginConfig cfg = LoginConfig.getInstance();

    private Runnable onBack = () -> { };

    public ClientePortalView(AuthService.Sesion sesion) {
        build(sesion);
    }

    public StackPane getRoot() {
        return root;
    }

    public void setOnBack(Runnable handler) {
        this.onBack = handler != null ? handler : () -> { };
    }

    private void build(AuthService.Sesion sesion) {
        root.getStyleClass().addAll("root", "cliente-root");
        applyAccentVariables();

        Label eyebrow = new Label("R O L   C L I E N T E");
        eyebrow.getStyleClass().add("cliente-eyebrow");

        Text t1 = new Text("Acceso solo para ");
        t1.getStyleClass().add("cliente-title");
        Text t2 = new Text("personal del taller");
        t2.getStyleClass().add("cliente-title-accent");
        TextFlow title = new TextFlow(t1, t2);
        title.setTextAlignment(javafx.scene.text.TextAlignment.CENTER);
        title.setMaxWidth(560);

        String portalUrl = cfg.getClientePortalUrl();

        Label sub = new Label(
                "Tu cuenta esta registrada como cliente. Para agendar citas, "
              + "consultar servicios o pagar en linea debes iniciar sesion en "
              + "el portal web (simulado en esta entrega).");
        sub.getStyleClass().add("cliente-sub");
        sub.setWrapText(true);
        sub.setMaxWidth(480);
        sub.setTextAlignment(javafx.scene.text.TextAlignment.CENTER);

        VBox urlCard = new VBox(8);
        urlCard.getStyleClass().add("cliente-url-card");
        urlCard.setMaxWidth(520);
        urlCard.setAlignment(Pos.CENTER);

        Label urlLabel = new Label("Portal de cliente (simulado)");
        urlLabel.getStyleClass().add("cliente-url-label");

        Label urlValue = new Label(portalUrl);
        urlValue.getStyleClass().add("cliente-url");
        urlValue.setWrapText(true);
        urlValue.setTextAlignment(javafx.scene.text.TextAlignment.CENTER);

        Label hint = new Label(
                "Endpoint de referencia: POST /api/clientes/registro-completo "
              + "y login web segun POSTMAN-JSON.md");
        hint.getStyleClass().add("cliente-hint");
        hint.setWrapText(true);
        hint.setMaxWidth(480);
        hint.setTextAlignment(javafx.scene.text.TextAlignment.CENTER);

        Label emailRow = new Label("Sesion: " + sesion.email());
        emailRow.getStyleClass().add("cliente-session");

        Label back = new Label("Volver al login");
        back.getStyleClass().addAll("welcome-btn", "cliente-back");
        back.setOnMouseClicked(e -> onBack.run());
        Animations.attachPressBounce(back);

        VBox center = new VBox(16, eyebrow, title, sub, urlCard, hint, emailRow, back);
        center.setAlignment(Pos.CENTER);
        center.setPadding(new Insets(40));
        urlCard.getChildren().addAll(urlLabel, urlValue);

        root.getChildren().add(center);
        Animations.staggerInUp(80, eyebrow, title, sub, urlCard, hint, emailRow, back);
    }

    private void applyAccentVariables() {
        String[] c = cfg.getPalette().colors();
        root.setStyle(
                "-a-c1: " + c[0] + ";"
              + "-a-c2: " + c[1] + ";"
              + "-a-c3: " + c[2] + ";"
              + "-a-c4: " + c[3] + ";");
    }
}
