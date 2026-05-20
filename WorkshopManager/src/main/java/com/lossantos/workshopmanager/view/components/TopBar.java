package com.lossantos.workshopmanager.view.components;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.paint.Color;
import javafx.scene.shape.SVGPath;
import javafx.scene.text.Font;
import com.lossantos.workshopmanager.util.Animations;
import com.lossantos.workshopmanager.util.Icons;
public class TopBar extends HBox {
    private Button menuButton, settingsButton, logoutButton;
    private Label titleLabel;
    private Runnable onMenuClick, onSettingsClick, onLogoutClick;
    public TopBar() {
        super(15);
        initializeUI();
    }
    private void initializeUI() {
        this.setPadding(new Insets(15, 20, 15, 20));
        this.setStyle("-fx-background-color: #1a1a2e; -fx-border-color: #2d4059; -fx-border-width: 0 0 2 0;");
        this.setAlignment(Pos.CENTER_LEFT);
        menuButton = createIconButton(Icons.getMenuIcon(), "Menú");
        menuButton.setOnAction(event -> { if (onMenuClick != null) onMenuClick.run(); });
        titleLabel = new Label("LOS SANTOS CUSTOMS");
        titleLabel.setStyle("-fx-font-size: 20; -fx-font-family: 'Arial Black'; -fx-text-fill: #fbbf24; -fx-font-weight: bold;");
        titleLabel.setFont(Font.font("Arial Black", 20));
        HBox spacer = new HBox();
        settingsButton = createIconButton(Icons.getSettingsIcon(), "Ajustes");
        settingsButton.setOnAction(event -> { if (onSettingsClick != null) onSettingsClick.run(); });
        logoutButton = createIconButton(Icons.getLogoutIcon(), "Salir");
        logoutButton.setStyle("-fx-padding: 8; -fx-background-color: rgba(239, 68, 68, 0.1);");
        logoutButton.setOnAction(event -> { if (onLogoutClick != null) onLogoutClick.run(); });
        this.getChildren().addAll(menuButton, titleLabel);
        HBox.setHgrow(spacer, Priority.ALWAYS);
        this.getChildren().addAll(spacer, settingsButton, logoutButton);
    }
    private Button createIconButton(SVGPath icon, String tooltip) {
        Button button = new Button();
        button.setGraphic(icon);
        button.setStyle("-fx-padding: 8; -fx-background-color: transparent;");
        icon.setScaleX(1.8);
        icon.setScaleY(1.8);
        icon.setFill(Color.web("#b8b8b8"));
        button.setOnMouseEntered(event -> {
            icon.setFill(Color.web("#7c3aed"));
            Animations.scalePulse(button).play();
        });
        button.setOnMouseExited(event -> {
            icon.setFill(Color.web("#b8b8b8"));
        });
        return button;
    }
    public void setOnMenuClick(Runnable action) { this.onMenuClick = action; }
    public void setOnSettingsClick(Runnable action) { this.onSettingsClick = action; }
    public void setOnLogoutClick(Runnable action) { this.onLogoutClick = action; }
}
