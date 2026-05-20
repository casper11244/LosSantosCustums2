package com.lossantos.workshopmanager.view.components;
import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.paint.Color;
import javafx.scene.shape.SVGPath;
import com.lossantos.workshopmanager.util.Animations;
public class NavItem extends HBox {
    private SVGPath icon;
    private Label label;
    private boolean isSelected = false;
    private Runnable onClickAction;
    public NavItem(String text, SVGPath iconSvg) {
        super(10);
        this.icon = iconSvg;
        this.label = new Label(text);
        initializeUI();
    }
    private void initializeUI() {
        icon.setScaleX(1.8);
        icon.setScaleY(1.8);
        icon.setFill(Color.web("#b8b8b8"));
        label.setStyle("-fx-font-size: 13; -fx-font-family: 'Segoe UI'; -fx-text-fill: #b8b8b8;");
        this.setPadding(new Insets(10, 15, 10, 15));
        this.setStyle("-fx-border-radius: 8; -fx-background-radius: 8;");
        this.getChildren().addAll(icon, label);
        HBox.setHgrow(label, Priority.ALWAYS);
        addHoverEffect();
        this.setOnMouseClicked(event -> {
            if (onClickAction != null) onClickAction.run();
        });
    }
    private void addHoverEffect() {
        this.setOnMouseEntered(event -> {
            if (!isSelected) {
                this.setStyle("-fx-background-color: rgba(124, 58, 237, 0.1);");
                icon.setFill(Color.web("#7c3aed"));
                label.setStyle("-fx-font-size: 13; -fx-font-family: 'Segoe UI'; -fx-text-fill: #7c3aed;");
            }
        });
        this.setOnMouseExited(event -> {
            if (!isSelected) {
                this.setStyle("-fx-background-color: transparent;");
                icon.setFill(Color.web("#b8b8b8"));
                label.setStyle("-fx-font-size: 13; -fx-font-family: 'Segoe UI'; -fx-text-fill: #b8b8b8;");
            }
        });
    }
    public void setSelected(boolean selected) {
        this.isSelected = selected;
        if (selected) {
            this.setStyle("-fx-background-color: rgba(124, 58, 237, 0.2); -fx-border-color: #7c3aed; -fx-border-width: 0 2 0 0;");
            icon.setFill(Color.web("#fbbf24"));
            label.setStyle("-fx-font-size: 13; -fx-font-family: 'Segoe UI'; -fx-font-weight: bold; -fx-text-fill: #fbbf24;");
        } else {
            this.setStyle("-fx-background-color: transparent;");
            icon.setFill(Color.web("#b8b8b8"));
            label.setStyle("-fx-font-size: 13; -fx-font-family: 'Segoe UI'; -fx-text-fill: #b8b8b8;");
        }
    }
    public void setOnClickAction(Runnable action) {
        this.onClickAction = action;
    }
}
