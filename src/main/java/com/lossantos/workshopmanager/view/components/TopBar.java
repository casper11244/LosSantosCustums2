package com.lossantos.workshopmanager.view.components;

import com.lossantos.workshopmanager.config.ApiConfig;
import com.lossantos.workshopmanager.util.Animations;
import com.lossantos.workshopmanager.util.Icons;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;

/**
 * Barra superior de la aplicacion.
 *
 * Muestra el titulo de la seccion actual, un indicador del servidor
 * configurado y accesos rapidos (notificaciones).
 */
public class TopBar extends HBox {

    private final Label sectionTitle = new Label("Panel de Control");

    public TopBar() {
        getStyleClass().add("topbar");
        setAlignment(Pos.CENTER_LEFT);
        setPadding(new Insets(0, 24, 0, 24));
        setMinHeight(64);
        setPrefHeight(64);

        // ---- Titulo de seccion ----
        sectionTitle.getStyleClass().add("topbar-title");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        // ---- Indicador de servidor ----
        StackPane statusDot = new StackPane();
        statusDot.getStyleClass().add("status-dot");
        Animations.pulseGlow(statusDot, Color.web("#10b981"));

        Label serverLbl = new Label("Servidor: " + ApiConfig.getInstance().getHost());
        serverLbl.getStyleClass().add("server-label");

        HBox serverChip = new HBox(8, statusDot, serverLbl);
        serverChip.getStyleClass().add("server-chip");
        serverChip.setAlignment(Pos.CENTER_LEFT);

        // ---- Boton de notificaciones ----
        var bellIcon = Icons.bell();
        bellIcon.getStyleClass().add("topbar-icon");
        StackPane bell = new StackPane(bellIcon);
        bell.getStyleClass().add("topbar-icon-btn");

        StackPane badge = new StackPane(new Label("3"));
        badge.getStyleClass().add("notif-badge");

        StackPane bellWrap = new StackPane(bell, badge);
        StackPane.setAlignment(badge, Pos.TOP_RIGHT);
        Animations.attachPressBounce(bellWrap);

        getChildren().addAll(sectionTitle, spacer, serverChip, bellWrap);
    }

    /** Actualiza el titulo mostrado en la barra superior. */
    public void setSectionTitle(String title) {
        sectionTitle.setText(title);
        Animations.fadeIn(sectionTitle, 280);
    }
}
