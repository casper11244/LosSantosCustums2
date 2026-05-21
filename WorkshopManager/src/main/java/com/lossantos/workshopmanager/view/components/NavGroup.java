package com.lossantos.workshopmanager.view.components;

import javafx.animation.Interpolator;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.RotateTransition;
import javafx.animation.Timeline;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.SVGPath;
import javafx.util.Duration;

import com.lossantos.workshopmanager.util.Icons;

/**
 * Grupo desplegable (acordeon) del menu lateral.
 *
 * Tiene una cabecera clickeable con icono + flecha que rota, y un contenedor
 * de subitems que se expande/colapsa con animacion de altura suave.
 */
public class NavGroup extends VBox {

    private final VBox content = new VBox();
    private final SVGPath chevron = Icons.chevronRight();
    private boolean expanded;

    public NavGroup(SVGPath icon, String title) {
        getStyleClass().add("nav-group");

        // ---- Cabecera ----
        HBox header = new HBox(12);
        header.getStyleClass().add("nav-group-header");

        StackPane iconWrap = new StackPane();
        if (icon != null) {
            icon.getStyleClass().add("nav-icon");
            iconWrap.getChildren().add(icon);
        }
        iconWrap.getStyleClass().add("nav-icon-wrap");

        Label label = new Label(title);
        label.getStyleClass().add("nav-group-title");
        HBox.setHgrow(label, Priority.ALWAYS);
        label.setMaxWidth(Double.MAX_VALUE);

        chevron.getStyleClass().add("nav-chevron");
        StackPane chevWrap = new StackPane(chevron);
        chevWrap.getStyleClass().add("nav-chevron-wrap");

        header.getChildren().addAll(iconWrap, label, chevWrap);

        // ---- Contenido ----
        content.getStyleClass().add("nav-group-content");
        content.setVisible(false);
        content.setManaged(false);

        getChildren().addAll(header, content);

        header.setOnMouseClicked(e -> toggle());
    }

    /** Agrega un subitem al grupo. */
    public void addItem(NavItem item) {
        content.getChildren().add(item);
    }

    public VBox getContent() {
        return content;
    }

    public boolean isExpanded() {
        return expanded;
    }

    public void toggle() {
        if (expanded) {
            collapse();
        } else {
            expand();
        }
    }

    public void expand() {
        if (expanded) return;
        expanded = true;
        content.setVisible(true);
        content.setManaged(true);

        // animacion de flecha
        RotateTransition rt = new RotateTransition(Duration.millis(220), chevron);
        rt.setToAngle(90);
        rt.setInterpolator(Interpolator.EASE_BOTH);
        rt.play();

        // animacion de opacidad de aparicion
        content.setOpacity(0);
        Timeline tl = new Timeline(new KeyFrame(Duration.millis(260),
                new KeyValue(content.opacityProperty(), 1, Interpolator.EASE_OUT)));
        tl.play();
    }

    public void collapse() {
        if (!expanded) return;
        expanded = false;

        RotateTransition rt = new RotateTransition(Duration.millis(220), chevron);
        rt.setToAngle(0);
        rt.setInterpolator(Interpolator.EASE_BOTH);
        rt.play();

        Timeline tl = new Timeline(new KeyFrame(Duration.millis(180),
                new KeyValue(content.opacityProperty(), 0, Interpolator.EASE_IN)));
        tl.setOnFinished(e -> {
            content.setVisible(false);
            content.setManaged(false);
        });
        tl.play();
    }
}
