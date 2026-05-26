package com.lossantos.receptionist.view.components;

import com.lossantos.receptionist.config.ApiConfig;
import com.lossantos.receptionist.util.Animations;
import com.lossantos.receptionist.util.Icons;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.SVGPath;

/**
 * Barra superior de la interfaz del Mecanico.
 *
 * <p>Muestra el titulo de la seccion actual, un indicador del servidor
 * configurado (con punto de estado animado) y un acceso rapido de
 * notificaciones.</p>
 *
 * @author Los Santos Customs - Equipo de Desarrollo
 * @version 2.0.0
 */
public class TopBar extends HBox {

    /** Etiqueta con el titulo de la seccion activa. */
    private final Label sectionTitle = new Label("Panel de Resumen");

    /** Etiqueta con la direccion del servidor. */
    private final Label serverLbl = new Label();

    /**
     * Construye la barra superior.
     */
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

        serverLbl.setText("Servidor: " + ApiConfig.getInstance().getHost());
        serverLbl.getStyleClass().add("server-label");

        HBox serverChip = new HBox(8, statusDot, serverLbl);
        serverChip.getStyleClass().add("server-chip");
        serverChip.setAlignment(Pos.CENTER_LEFT);

        // ---- Boton de notificaciones ----
        SVGPath bellIcon = Icons.bell();
        bellIcon.getStyleClass().add("topbar-icon");
        StackPane bell = new StackPane(bellIcon);
        bell.getStyleClass().add("topbar-icon-btn");

        StackPane badge = new StackPane(new Label("3"));
        badge.getStyleClass().add("notif-badge");

        StackPane bellWrap = new StackPane(bell, badge);
        StackPane.setAlignment(badge, Pos.TOP_RIGHT);
        Animations.attachPressBounce(bellWrap);

        getChildren().addAll(sectionTitle, spacer, serverChip, bellWrap);

        // Refresca la etiqueta del servidor si cambia la configuracion
        com.lossantos.receptionist.util.ApiEventBus.getInstance()
                .addListener(this::refreshServerLabel);
    }

    /**
     * Actualiza el titulo mostrado en la barra superior.
     *
     * @param title nuevo titulo de seccion
     */
    public void setSectionTitle(String title) {
        sectionTitle.setText(title);
        Animations.fadeIn(sectionTitle, 280);
    }

    /**
     * Refresca la etiqueta del servidor (util tras cambiar la configuracion
     * de la API en Ajustes).
     */
    public void refreshServerLabel() {
        serverLbl.setText("Servidor: " + ApiConfig.getInstance().getHost());
    }
}
