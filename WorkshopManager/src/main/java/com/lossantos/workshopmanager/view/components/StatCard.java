package com.lossantos.workshopmanager.view.components;

import com.lossantos.workshopmanager.util.Animations;
import javafx.geometry.Pos;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.SVGPath;
import javafx.scene.text.Text;

/**
 * Tarjeta de estadistica (KPI) usada en el Dashboard.
 *
 * Muestra un icono, un valor grande, un titulo y una variacion.
 * Incluye animacion de hover con glow.
 */
public class StatCard extends HBox {

    public StatCard(SVGPath icon, String value, String title, String delta, String accentClass) {
        getStyleClass().addAll("stat-card", accentClass);
        setSpacing(16);
        setAlignment(Pos.CENTER_LEFT);

        // ---- Icono dentro de un contenedor circular ----
        StackPane iconWrap = new StackPane(icon);
        iconWrap.getStyleClass().add("stat-icon-wrap");
        icon.getStyleClass().add("stat-icon");

        // ---- Bloque de textos ----
        Text valueText = new Text(value);
        valueText.getStyleClass().add("stat-value");

        Text titleText = new Text(title);
        titleText.getStyleClass().add("stat-title");

        Text deltaText = new Text(delta);
        deltaText.getStyleClass().add("stat-delta");

        VBox texts = new VBox(2, valueText, titleText, deltaText);
        texts.setAlignment(Pos.CENTER_LEFT);

        getChildren().addAll(iconWrap, texts);

        Animations.attachHoverGlow(this, Color.web("#8a5cf6", 0.55));
    }
}
