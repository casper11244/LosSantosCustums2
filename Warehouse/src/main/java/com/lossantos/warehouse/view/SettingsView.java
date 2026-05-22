package com.lossantos.warehouse.view;

import com.lossantos.warehouse.config.ApiConfig;
import com.lossantos.warehouse.config.ApiResource;
import com.lossantos.warehouse.config.AppTheme;
import com.lossantos.warehouse.util.Animations;
import com.lossantos.warehouse.util.ApiEventBus;
import com.lossantos.warehouse.util.ThemeManager;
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
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;

/**
 * Vista de Ajustes de la interfaz del Mecanico.
 *
 * <p>Contiene cuatro bloques:</p>
 * <ol>
 *   <li><b>Apariencia</b> — selector de tema (7 variantes) e interruptor de
 *       animaciones.</li>
 *   <li><b>Conexion</b> — IP:PUERTO, esquema y prefijo. El software arma la
 *       URL automaticamente.</li>
 *   <li><b>Seguridad</b> — credenciales de HTTP Basic Auth.</li>
 *   <li><b>Endpoints</b> — override manual de la URL de cada recurso de la
 *       API (avanzado, colapsado por defecto).</li>
 * </ol>
 *
 * <p><b>NOTA:</b> esta entrega es pura interfaz. Los valores se guardan con
 * {@link ApiConfig} (Preferences), pero NO se realizan llamadas HTTP.</p>
 *
 * @author Los Santos Customs - Equipo de Desarrollo
 * @version 2.0.0
 */
public final class SettingsView {

    private SettingsView() {
        // Clase de utilidad, no instanciable
    }

    /**
     * Construye la vista de Ajustes completa.
     *
     * @return region con la vista, dentro de un panel desplazable
     */
    public static Region build() {
        VBox root = new VBox(24);
        root.getStyleClass().add("page");
        root.setPadding(new Insets(28, 32, 32, 32));

        // ---- Encabezado ----
        VBox header = new VBox(4);
        Text title = new Text("Ajustes");
        title.getStyleClass().add("page-title");
        Text subtitle = new Text(
                "Personaliza la apariencia y la conexion a la API");
        subtitle.getStyleClass().add("page-subtitle");
        header.getChildren().addAll(title, subtitle);

        VBox apariencia = buildApariencia();
        VBox conexion   = buildConexion();
        VBox seguridad  = buildSeguridad();
        VBox endpoints  = buildEndpoints();

        root.getChildren().addAll(header, apariencia, conexion,
                seguridad, endpoints);
        Animations.staggerInUp(80, header, apariencia, conexion,
                seguridad, endpoints);

        ScrollPane scroll = new ScrollPane(root);
        scroll.setFitToWidth(true);
        scroll.getStyleClass().add("page-scroll");
        return scroll;
    }

    // =====================================================================
    //  1. APARIENCIA
    // =====================================================================
    /**
     * Construye la seccion de apariencia: selector de tema y animaciones.
     *
     * @return tarjeta de la seccion
     */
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

            // Muestra de colores del tema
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
                for (var node : themes.getChildren()) {
                    node.getStyleClass().remove("theme-card-active");
                }
                card.getStyleClass().add("theme-card-active");
            });
            Animations.attachPressBounce(card);

            themes.getChildren().add(card);
        }
        section.getChildren().add(themes);

        // Interruptor de animaciones
        ApiConfig cfg = ApiConfig.getInstance();
        CheckBox animToggle = new CheckBox(
                "Activar animaciones de la interfaz");
        animToggle.setSelected(cfg.isAnimationsEnabled());
        animToggle.getStyleClass().add("field-label");
        animToggle.selectedProperty().addListener(
                (o, a, b) -> cfg.setAnimationsEnabled(b));
        section.getChildren().add(animToggle);

        return section;
    }

    /**
     * Devuelve los colores de muestra de un tema.
     *
     * @param theme tema a representar
     * @return arreglo de colores hexadecimales
     */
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
    /**
     * Construye la seccion de conexion a la API.
     *
     * @return tarjeta de la seccion
     */
    private static VBox buildConexion() {
        VBox section = sectionCard(
                "Conexion a la API - SOLO INGRESA LA IP",
                "Con solo introducir la IP:PUERTO el sistema construye "
                + "automaticamente todas las URLs como "
                + "http://{IP}:{PUERTO}/api/{recurso}");

        ApiConfig cfg = ApiConfig.getInstance();

        TextField hostField = labeledField(section, "Servidor (IP:PUERTO)",
                cfg.getHost(), "Ej. 192.168.191.15:8080");
        TextField schemeField = labeledField(section, "Esquema",
                cfg.getScheme(), "http o https");
        TextField prefixField = labeledField(section, "Prefijo de la API",
                cfg.getApiPrefix(), "Ej. /api");
        TextField tallerField = labeledField(section,
                "ID del taller (rol Almacen)",
                String.valueOf(cfg.getTallerId()), "Ej. 1");

        // Vista previa de la URL resultante
        Label previewLbl = new Label(
                "Vista previa (URLs generadas automaticamente)");
        previewLbl.getStyleClass().add("field-label");
        Label preview = new Label();
        preview.getStyleClass().add("url-preview");
        preview.setWrapText(true);
        Runnable updatePreview = () -> preview.setText(
                schemeField.getText() + "://" + hostField.getText()
                + prefixField.getText()
                + "/{repuesto|proveedor|categoria|movimiento-inventario|...}");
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
            cfg.setTallerId(parseTallerId(tallerField.getText(),
                    cfg.getTallerId()));
            // Limpia los overrides para forzar el uso de la URL automatica
            for (ApiResource r : ApiResource.values()) {
                cfg.setEndpointOverride(r.getKey(), null);
            }
            ApiEventBus.getInstance().notifyConfigChanged();
            flash(save, "Guardado - URLs generadas");
        });
        Animations.attachPressBounce(save);
        section.getChildren().add(new HBox(save));
        return section;
    }

    // =====================================================================
    //  3. SEGURIDAD (Basic Auth)
    // =====================================================================
    /**
     * Construye la seccion de seguridad (credenciales BasicAuth).
     *
     * @return tarjeta de la seccion
     */
    private static VBox buildSeguridad() {
        VBox section = sectionCard("Seguridad - HTTP Basic Auth",
                "Credenciales que se enviaran en la cabecera Authorization "
                + "de cada peticion a la API.");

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
    //  4. ENDPOINTS MANUALES (avanzado)
    // =====================================================================
    /**
     * Construye la seccion avanzada de endpoints personalizados.
     *
     * @return contenedor con el panel desplegable
     */
    private static VBox buildEndpoints() {
        VBox endpointContent = new VBox(10);
        endpointContent.setPadding(new Insets(16));

        Label note = new Label(
                "OPCIONAL: si los endpoints de la API son personalizados, "
                + "puedes sobreescribir la URL de cada recurso. En la mayoria "
                + "de los casos NO necesitas esto.");
        note.setWrapText(true);
        note.getStyleClass().add("info-card-message");
        endpointContent.getChildren().add(note);

        ApiConfig cfg = ApiConfig.getInstance();

        VBox list = new VBox(8);
        for (ApiResource res : ApiResource.values()) {
            HBox row = new HBox(12);
            row.setAlignment(Pos.CENTER_LEFT);
            row.getStyleClass().add("endpoint-row");

            Label name = new Label(res.getDisplayName());
            name.getStyleClass().add("endpoint-name");
            name.setMinWidth(220);

            TextField urlField = new TextField();
            urlField.getStyleClass().add("settings-field");
            urlField.setText(cfg.getEndpointOverride(res.getKey()));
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

        TitledPane pane = new TitledPane(
                "Configuracion avanzada (endpoints personalizados)",
                endpointContent);
        pane.setCollapsible(true);
        pane.setExpanded(false);

        VBox wrapper = new VBox(pane);
        wrapper.getStyleClass().add("settings-card");
        return wrapper;
    }

    // =====================================================================
    //  HELPERS
    // =====================================================================
    /**
     * Crea una tarjeta de seccion con titulo y subtitulo.
     *
     * @param title    titulo de la seccion
     * @param subtitle descripcion de la seccion
     * @return contenedor de la tarjeta
     */
    private static VBox sectionCard(String title, String subtitle) {
        VBox card = new VBox(14);
        card.getStyleClass().add("settings-card");
        card.setPadding(new Insets(22, 24, 24, 24));

        Text t = new Text(title);
        t.getStyleClass().add("section-title");
        Text s = new Text(subtitle);
        s.getStyleClass().add("section-subtitle");
        card.getChildren().add(new VBox(3, t, s));
        return card;
    }

    /**
     * Crea una etiqueta con su campo de texto y los agrega a un contenedor.
     *
     * @param parent contenedor destino
     * @param label  texto de la etiqueta
     * @param value  valor inicial del campo
     * @param prompt texto de ayuda del campo
     * @return el campo de texto creado
     */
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

    /**
     * Convierte el texto del campo de taller en un entero valido.
     *
     * @param value        texto capturado
     * @param porDefecto   valor a usar si el texto no es un numero
     * @return id de taller valido
     */
    private static int parseTallerId(String value, int porDefecto) {
        try {
            int id = Integer.parseInt(value.trim());
            return id > 0 ? id : porDefecto;
        } catch (NumberFormatException | NullPointerException ex) {
            return porDefecto;
        }
    }

    /**
     * Muestra un mensaje temporal en un boton tras una accion exitosa.
     *
     * @param btn     boton a modificar
     * @param message mensaje temporal
     */
    private static void flash(Button btn, String message) {
        String original = btn.getText();
        btn.setText(message);
        btn.setDisable(true);
        javafx.animation.PauseTransition pause =
                new javafx.animation.PauseTransition(
                        javafx.util.Duration.seconds(1.4));
        pause.setOnFinished(e -> {
            btn.setText(original);
            btn.setDisable(false);
        });
        pause.play();
    }
}
