package com.lossantos.login.view;

import com.lossantos.login.config.LoginConfig;
import com.lossantos.login.service.UserRole;
import com.lossantos.login.util.Animations;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Arc;
import javafx.scene.text.Text;
import javafx.scene.text.TextFlow;

/**
 * Pantalla breve mientras se arranca la interfaz de escritorio del rol.
 */
public final class LaunchingView {

    private final StackPane root = new StackPane();
    private final VBox center = new VBox(18);
    private final LoginConfig cfg = LoginConfig.getInstance();
    private final Label statusLabel = new Label();

    public LaunchingView(UserRole role) {
        build(role);
    }

    public StackPane getRoot() {
        return root;
    }

    public void setStatus(String text) {
        if (Platform.isFxApplicationThread()) {
            statusLabel.setText(text);
        } else {
            Platform.runLater(() -> statusLabel.setText(text));
        }
    }

    public void showFailure(String message, Runnable onBack) {
        statusLabel.getStyleClass().add("login-status-error");
        setStatus(message);
        Label back = new Label("Volver al login");
        back.getStyleClass().addAll("welcome-btn", "cliente-back");
        back.setOnMouseClicked(e -> {
            if (onBack != null) {
                onBack.run();
            }
        });
        Animations.attachPressBounce(back);
        center.getChildren().add(back);
    }

    private void build(UserRole role) {
        root.getStyleClass().addAll("root", "welcome-root", "launching-root");
        applyAccentVariables();

        Arc spinner = new Arc(0, 0, 18, 18, 0, 270);
        spinner.getStyleClass().add("spinner-arc");
        spinner.setRotate(-90);

        Label eyebrow = new Label("I N I C I A N D O");
        eyebrow.getStyleClass().add("welcome-eyebrow");

        Text t1 = new Text("Abriendo interfaz de ");
        t1.getStyleClass().add("welcome-title");
        Text t2 = new Text(role.interfazLegible());
        t2.getStyleClass().add("welcome-role");
        TextFlow title = new TextFlow(t1, t2);
        title.setTextAlignment(javafx.scene.text.TextAlignment.CENTER);

        statusLabel.setText("Preparando aplicacion...");
        statusLabel.getStyleClass().add("welcome-sub");
        statusLabel.setWrapText(true);
        statusLabel.setMaxWidth(420);
        statusLabel.setTextAlignment(javafx.scene.text.TextAlignment.CENTER);

        center.getChildren().addAll(spinner, eyebrow, title, statusLabel);
        center.setAlignment(Pos.CENTER);
        center.setPadding(new Insets(40));
        root.getChildren().add(center);

        Animations.staggerInUp(70, spinner, eyebrow, title, statusLabel);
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
