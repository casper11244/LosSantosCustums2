package com.lossantos.mechanic.view.components;

import com.lossantos.mechanic.config.AppTheme;
import com.lossantos.mechanic.service.ApiService;
import com.lossantos.mechanic.util.Icons;
import com.lossantos.mechanic.util.ThemeManager;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Circle;
import javafx.scene.text.Text;

/**
 * Barra superior de la aplicacion del Mecanico.
 *
 * <p>Muestra el titulo de la seccion activa, un boton para alternar el tema
 * y la tarjeta de identidad del mecanico que ha iniciado sesion (nombre y
 * especialidad).</p>
 *
 * @author Los Santos Customs - Equipo de Desarrollo
 * @version 1.0.0
 */
public class TopBar extends HBox {

    /** Etiqueta con el titulo de la seccion actual. */
    private final Text sectionTitle = new Text("Panel");

    /**
     * Construye la barra superior.
     */
    public TopBar() {
        build();
    }

    /**
     * Ensambla el contenido de la barra superior.
     */
    private void build() {
        getStyleClass().add("topbar");
        setAlignment(Pos.CENTER_LEFT);
        setPadding(new Insets(16, 24, 16, 24));
        setSpacing(16);

        // --- Titulo de seccion ---
        sectionTitle.getStyleClass().add("topbar-title");

        // --- Espaciador flexible ---
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        // --- Boton de cambio de tema ---
        Button themeBtn = new Button();
        themeBtn.setGraphic(Icons.dashboard());
        themeBtn.getStyleClass().addAll("btn", "btn-ghost", "btn-icon-only");
        themeBtn.setOnAction(e -> {
            ThemeManager.getInstance().toggleTheme();
            updateThemeTooltip(themeBtn);
        });
        updateThemeTooltip(themeBtn);

        // --- Tarjeta de usuario (mecanico) ---
        HBox userCard = buildUserCard();

        getChildren().addAll(sectionTitle, spacer, themeBtn, userCard);
    }

    /**
     * Construye la tarjeta con la identidad del mecanico activo.
     *
     * @return contenedor con avatar, nombre y especialidad
     */
    private HBox buildUserCard() {
        var mecanico = ApiService.mecanicoActual();

        // Avatar: circulo con la inicial del mecanico
        Circle avatar = new Circle(20);
        avatar.getStyleClass().add("user-avatar");

        String inicial = mecanico.nombreCompleto().isBlank()
                ? "M"
                : mecanico.nombreCompleto().substring(0, 1).toUpperCase();
        Label initialLabel = new Label(inicial);
        initialLabel.getStyleClass().add("user-avatar-initial");

        javafx.scene.layout.StackPane avatarPane =
                new javafx.scene.layout.StackPane(avatar, initialLabel);

        // Nombre y rol
        Label name = new Label(mecanico.nombreCompleto());
        name.getStyleClass().add("user-name");
        Label role = new Label("Mecanico - " + mecanico.especialidad());
        role.getStyleClass().add("user-role");
        VBox userInfo = new VBox(2, name, role);

        HBox card = new HBox(12, avatarPane, userInfo);
        card.getStyleClass().add("user-card");
        card.setAlignment(Pos.CENTER_LEFT);
        card.setPadding(new Insets(6, 14, 6, 6));
        return card;
    }

    /**
     * Actualiza el tooltip del boton de tema segun el tema activo.
     *
     * @param themeBtn boton de cambio de tema
     */
    private void updateThemeTooltip(Button themeBtn) {
        AppTheme current = ThemeManager.getInstance().getCurrentTheme();
        String next = current == AppTheme.NIGHT ? "diurno" : "nocturno";
        themeBtn.setTooltip(new javafx.scene.control.Tooltip(
                "Cambiar a tema " + next));
    }

    /**
     * Actualiza el titulo de la seccion mostrada en la barra.
     *
     * @param title nuevo titulo a mostrar
     */
    public void setSectionTitle(String title) {
        sectionTitle.setText(title);
    }
}
