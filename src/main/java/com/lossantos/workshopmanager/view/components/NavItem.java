package com.lossantos.workshopmanager.view.components;

import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.shape.SVGPath;

/**
 * Item individual del menu lateral.
 *
 * Soporta:
 *  - icono SVG
 *  - texto
 *  - estado "seleccionado" (clase CSS .nav-item-active)
 *  - indentacion para subitems de un grupo desplegable
 */
public class NavItem extends HBox {

    private final String viewId;
    private boolean selected;

    public NavItem(String viewId, SVGPath icon, String text, boolean subItem) {
        this.viewId = viewId;
        getStyleClass().add(subItem ? "nav-subitem" : "nav-item");
        setSpacing(12);

        // Barra indicadora de seleccion (lado izquierdo)
        Region indicator = new Region();
        indicator.getStyleClass().add("nav-indicator");

        StackPane iconWrap = new StackPane();
        if (icon != null) {
            icon.getStyleClass().add("nav-icon");
            iconWrap.getChildren().add(icon);
        }
        iconWrap.getStyleClass().add("nav-icon-wrap");

        Label label = new Label(text);
        label.getStyleClass().add("nav-label");
        HBox.setHgrow(label, Priority.ALWAYS);
        label.setMaxWidth(Double.MAX_VALUE);

        getChildren().addAll(indicator, iconWrap, label);
    }

    public String getViewId() {
        return viewId;
    }

    public void setSelected(boolean selected) {
        this.selected = selected;
        if (selected) {
            if (!getStyleClass().contains("nav-item-active")) {
                getStyleClass().add("nav-item-active");
            }
        } else {
            getStyleClass().remove("nav-item-active");
        }
    }

    public boolean isSelected() {
        return selected;
    }
}
