package com.lossantos.workshopmanager.view;

import com.lossantos.workshopmanager.config.AppTheme;
import com.lossantos.workshopmanager.config.ApiConfig;
import com.lossantos.workshopmanager.config.ApiResource;
import com.lossantos.workshopmanager.util.Animations;
import com.lossantos.workshopmanager.util.ThemeManager;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.control.TitledPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;

/**
 * Vista de Ajustes de WorkshopManager.
 *
 * Contiene cuatro bloques:
 *   1. APARIENCIA  - selector de tema (7 variantes: nocturno, blanco, etc.)
 *   2. CONEXION    - IP:PUERTO + esquema + prefijo. El software arma la URL.
 *   3. SEGURIDAD   - credenciales BasicAuth (usuario / contrasena).
 *   4. ENDPOINTS   - override manual de la URL de cada recurso de la API.
 *
 * NOTA: Esta entrega es PURA INTERFAZ. Aqui se guardan los valores con
 * Preferences pero NO se realizan llamadas HTTP.
 */
public class SettingsView {

    public static Region build() {
        VBox root = new VBox(24);
        root.getStyleClass().add("page");
        root.setPadding(new Insets(28, 32, 32, 32));

        // ---- Encabezado ----
        VBox header = new VBox(4);
        Text title = new Text("Ajustes");
        title.getStyleClass().add("page-title");
        Text subtitle = new Text("Personaliza la apariencia y la conexion a la API");
        subtitle.getStyleClass().add("page-subtitle");
        header.getChildren().addAll(title, subtitle);

        VBox apariencia = buildApariencia();
        VBox conexion   = buildConexion();
        VBox seguridad  = buildSeguridad();
        VBox endpoints  = buildEndpoints();

        root.getChildren().addAll(header, apariencia, conexion, seguridad, endpoints);
        Animations.staggerInUp(80, header, apariencia, conexion, seguridad, endpoints);

        ScrollPane scroll = new ScrollPane(root);
        scroll.setFitToWidth(true);
        scroll.getStyleClass().add("page-scroll");
        return scroll;
    }

    // =====================================================================
    //  1. APARIENCIA
    // =====================================================================
    private static VBox buildApariencia() {
        VBox section = sectionCard("Apariencia",
                "Elige el tema visual de la interfaz");

        FlowPane themes = new FlowPane(14, 14);

        ThemeManager tm = ThemeManager.getInstance();
        for (AppTheme theme : AppTheme.values()) {
            VBox card = new VBox(8);
            card.getStyleClass().add("theme-card");
            if (tm.getCurrentTheme() == theme) {
                card.getStyleClass().add("theme-card-active");
            }
            card.setAlignment(Pos.CENTER_LEFT);

            // muestra de colores del tema
            HBox swatch = new HBox(4);
            for (String color : swatchColors(theme)) {
                Region dot = new Region();
                dot.getStyleClass().add("theme-swatch");
                dot.setStyle("-fx-background-color: " + color + ";");
                swatch.getChildren().add(dot);
            }

            Label name = new Label(theme.getDisplayName());
            name.getStyleClass().add("theme-name");
            Label desc = new Label(theme.getDescription());
            desc.getStyleClass().add("theme-desc");
            desc.setWrapText(true);

            card.getChildren().addAll(swatch, name, desc);

            card.setOnMouseClicked(e -> {
                tm.setTheme(theme);
                // refresca seleccion visual
                for (var node : themes.getChildren()) {
                    node.getStyleClass().remove("theme-card-active");
                }
                card.getStyleClass().add("theme-card-active");
            });
            Animations.attachPressBounce(card);

            themes.getChildren().add(card);
        }

        section.getChildren().add(themes);
        return section;
    }

    private static String[] swatchColors(AppTheme theme) {
        return switch (theme) {
            case NOCTURNO        -> new String[]{"#15101f", "#8a5cf6", "#c9c4d6"};
            case BLANCO          -> new String[]{"#ffffff", "#6d28d9", "#1f2430"};
            case MIDNIGHT_PURPLE -> new String[]{"#0d0820", "#a855f7", "#e0d4ff"};
            case CHROME_GRAY     -> new String[]{"#e6e8ec", "#5b6472", "#1a1d24"};
            case SUNSET_LS       -> new String[]{"#1a1206", "#f59e0b", "#ffd9a0"};
            case EMERALD         -> new String[]{"#06120d", "#10b981", "#a7f3d0"};
            case BLOOD_RED       -> new String[]{"#160808", "#ef4444", "#ffc9c9"};
        };
    }

    // =====================================================================
    //  2. CONEXION
    // =====================================================================
    private static VBox buildConexion() {
        VBox section = sectionCard("Conexion a la API - SOLO INGRESA LA IP",
                "Con solo introducir la IP:PUERTO el sistema construye AUTOMATICAMENTE todas las URLs. "
                + "No necesitas rellenar nada mas en esta seccion. Los endpoints se generan como: "
                + "http://{IP}:{PUERTO}/api/{recurso}");

        ApiConfig cfg = ApiConfig.getInstance();

        TextField hostField = labeledField(section, "Servidor (IP:PUERTO)",
                cfg.getHost(), "Ej. 192.168.191.15:8080");
        TextField schemeField = labeledField(section, "Esquema",
                cfg.getScheme(), "http o https");
        TextField prefixField = labeledField(section, "Prefijo de la API",
                cfg.getApiPrefix(), "Ej. /api");

        // vista previa de la URL resultante
        Label previewLbl = new Label("Vista previa (URLs que se generan automaticamente)");
        previewLbl.getStyleClass().add("field-label");
        Label preview = new Label();
        preview.getStyleClass().add("url-preview");
        Runnable updatePreview = () -> preview.setText(
                schemeField.getText() + "://" + hostField.getText()
                        + prefixField.getText() + "/{autenticacion|clientes|vehiculos|citas|...}");
        updatePreview.run();
        hostField.textProperty().addListener((o, a, b) -> updatePreview.run());
        schemeField.textProperty().addListener((o, a, b) -> updatePreview.run());
        prefixField.textProperty().addListener((o, a, b) -> updatePreview.run());

        section.getChildren().addAll(previewLbl, preview);

        Button save = new Button("Guardar conexion");
        save.getStyleClass().addAll("btn", "btn-primary");
        save.setOnAction(e -> {
            cfg.setHost(hostField.getText());
            cfg.setScheme(schemeField.getText());
            cfg.setApiPrefix(prefixField.getText());
            // Al guardar la conexion restablecemos los overrides de endpoints para
            // forzar que la aplicacion use la URL automatica construida desde
            // host/scheme/prefix. Esto evita tener que rellenar manualmente cada
            // endpoint tras cambiar la IP.
            for (ApiResource r : ApiResource.values()) {
                cfg.setEndpointOverride(r.getKey(), null);
            }
            // Notificar a las vistas que la configuracion de la API ha cambiado
            com.lossantos.workshopmanager.util.ApiEventBus.getInstance().notifyConfigChanged();
            flash(save, "Guardado - URLs generadas automaticamente");
        });
        Animations.attachPressBounce(save);

        HBox actions = new HBox(10, save);
        section.getChildren().add(actions);
        return section;
    }

    // =====================================================================
    //  3. SEGURIDAD (Basic Auth)
    // =====================================================================
    private static VBox buildSeguridad() {
        VBox section = sectionCard("Seguridad - HTTP Basic Auth",
                "Credenciales que se enviaran en la cabecera Authorization de cada peticion.");

        ApiConfig cfg = ApiConfig.getInstance();

        TextField userField = labeledField(section, "Usuario",
                cfg.getBasicUser(), "Ej. admin");

        Label passLbl = new Label("Contrasena");
        passLbl.getStyleClass().add("field-label");
        PasswordField passField = new PasswordField();
        passField.setText(cfg.getBasicPassword());
        passField.setPromptText("Ej. tese2026");
        passField.getStyleClass().add("settings-field");
        section.getChildren().addAll(passLbl, passField);

        Button save = new Button("Guardar credenciales");
        save.getStyleClass().addAll("btn", "btn-primary");
        save.setOnAction(e -> {
            cfg.setBasicUser(userField.getText());
            cfg.setBasicPassword(passField.getText());
            flash(save, "Guardado");
        });
        Animations.attachPressBounce(save);
        section.getChildren().add(new HBox(save));
        return section;
    }

    // =====================================================================
    //  4. ENDPOINTS MANUALES (OPCIONAL - AVANZADO)
    // =====================================================================
    private static VBox buildEndpoints() {
        VBox section = new VBox();
        section.setStyle("-fx-border-color: #444; -fx-border-width: 1; -fx-padding: 0;");

        // Crear TitledPane collapsible
        VBox endpointContent = new VBox(8);
        endpointContent.setPadding(new Insets(16));

        Label advancedNote = new Label(
                "OPCIONAL: Si los endpoints de la API son personalizados o diferentes, "
                + "puedes sobreescribir la URL de cada recurso aqui. "
                + "En la mayoria de casos NO necesitas esto — las URLs se generan automaticamente.");
        advancedNote.setWrapText(true);
        advancedNote.setStyle("-fx-text-fill: #fbbf24; -fx-font-size: 11;");
        endpointContent.getChildren().add(advancedNote);

        ApiConfig cfg = ApiConfig.getInstance();

        VBox list = new VBox(8);
        for (ApiResource res : ApiResource.values()) {
            HBox row = new HBox(12);
            row.setAlignment(Pos.CENTER_LEFT);
            row.getStyleClass().add("endpoint-row");

            Label name = new Label(res.getDisplayName());
            name.getStyleClass().add("endpoint-name");
            name.setMinWidth(170);

            TextField urlField = new TextField();
            urlField.getStyleClass().add("settings-field");
            String override = cfg.getEndpointOverride(res.getKey());
            urlField.setText(override);
            urlField.setPromptText(cfg.resolveEndpoint(res.getKey()));
            HBox.setHgrow(urlField, Priority.ALWAYS);

            urlField.focusedProperty().addListener((o, was, isNow) -> {
                if (!isNow) {
                    cfg.setEndpointOverride(res.getKey(), urlField.getText());
                }
            });

            row.getChildren().addAll(name, urlField);
            list.getChildren().add(row);
        }
        endpointContent.getChildren().add(list);

        Button reset = new Button("Restablecer todo a valores por defecto");
        reset.getStyleClass().addAll("btn", "btn-danger");
        reset.setOnAction(e -> {
            cfg.resetToDefaults();
            flash(reset, "Restablecido - reabre Ajustes");
        });
        Animations.attachPressBounce(reset);
        endpointContent.getChildren().add(new HBox(reset));

        TitledPane advancedPane = new TitledPane("⚙️ Configuracion avanzada (Endpoints personalizados)", endpointContent);
        advancedPane.setCollapsible(true);
        advancedPane.setExpanded(false);  // Colapsada por defecto
        advancedPane.setStyle("-fx-text-fill: #888; -fx-font-size: 13;");

        section.getChildren().add(advancedPane);
        return section;
    }

    // =====================================================================
    //  HELPERS
    // =====================================================================
    private static VBox sectionCard(String title, String subtitle) {
        VBox card = new VBox(14);
        card.getStyleClass().add("settings-card");
        card.setPadding(new Insets(22, 24, 24, 24));

        Text t = new Text(title);
        t.getStyleClass().add("section-title");
        Text s = new Text(subtitle);
        s.getStyleClass().add("section-subtitle");
        VBox head = new VBox(3, t, s);
        card.getChildren().add(head);
        return card;
    }

    private static TextField labeledField(VBox parent, String label,
                                          String value, String prompt) {
        Label lbl = new Label(label);
        lbl.getStyleClass().add("field-label");
        TextField field = new TextField(value);
        field.setPromptText(prompt);
        field.getStyleClass().add("settings-field");
        parent.getChildren().addAll(lbl, field);
        return field;
    }

    /** Muestra un texto temporal en un boton tras guardarlo. */
    private static void flash(Button btn, String message) {
        String original = btn.getText();
        btn.setText(message);
        btn.setDisable(true);
        javafx.animation.PauseTransition pause =
                new javafx.animation.PauseTransition(javafx.util.Duration.seconds(1.4));
        pause.setOnFinished(e -> {
            btn.setText(original);
            btn.setDisable(false);
        });
        pause.play();
    }
}
