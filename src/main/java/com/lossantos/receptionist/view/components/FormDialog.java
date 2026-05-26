package com.lossantos.receptionist.view.components;

import com.lossantos.receptionist.util.Animations;
import com.lossantos.receptionist.util.Icons;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ScrollPane;
import javafx.stage.Screen;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

/**
 * Dialogo modal reutilizable para mostrar formularios de registro/edicion.
 *
 * <p>Encapsula la creacion de una ventana modal con encabezado, contenido
 * de formulario y los botones "Cancelar" / "Guardar". El comportamiento al
 * guardar se delega mediante la interfaz funcional {@link OnSubmit}.</p>
 *
 * @author Los Santos Customs - Equipo de Desarrollo
 * @version 1.0.0
 */
public class FormDialog {

    /**
     * Callback que se ejecuta cuando el usuario confirma el formulario.
     * Devuelve {@code true} si la operacion termino bien y el dialogo debe cerrarse.
     */
    @FunctionalInterface
    public interface OnSubmit {
        /** @return {@code true} si el guardado fue exitoso */
        boolean submit();
    }

    /** Ventana modal del dialogo. */
    private final Stage stage = new Stage();

    private boolean submitted;

    /**
     * Construye un dialogo modal con un formulario.
     *
     * @param title       titulo del dialogo
     * @param formContent contenedor con los campos del formulario
     * @param onSubmit    accion a ejecutar al pulsar "Guardar"
     */
    public FormDialog(String title, VBox formContent, OnSubmit onSubmit) {
        this(title, formContent, onSubmit, "Guardar");
    }

    public FormDialog(String title, VBox formContent, OnSubmit onSubmit, String submitLabel) {
        build(title, formContent, onSubmit, submitLabel);
    }

    /** @return {@code true} si el usuario confirmo y la operacion fue exitosa */
    public boolean wasSubmitted() {
        return submitted;
    }

    /**
     * Ensambla la estructura visual del dialogo.
     *
     * @param title       titulo del dialogo
     * @param formContent contenido del formulario
     * @param onSubmit    accion de guardado
     */
    private void build(String title, VBox formContent, OnSubmit onSubmit, String submitLabel) {
        // --- Encabezado ---
        Text titleText = new Text(title);
        titleText.getStyleClass().add("dialog-title");
        VBox header = new VBox(titleText);
        header.getStyleClass().add("dialog-header");
        header.setPadding(new Insets(20, 24, 12, 24));

        // --- Contenido scrollable del formulario ---
        // Importante: el registro completo de cliente tiene muchos campos.
        // Por eso el formulario va dentro de un ScrollPane para que no se salga
        // de la pantalla en laptops o resoluciones pequenas.
        formContent.getStyleClass().add("dialog-body");

        ScrollPane scrollPane = new ScrollPane(formContent);
        scrollPane.setFitToWidth(true);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        scrollPane.setPannable(true);
        scrollPane.getStyleClass().add("dialog-scroll");
        VBox.setVgrow(scrollPane, Priority.ALWAYS);

        double availableHeight = Screen.getPrimary().getVisualBounds().getHeight();
        scrollPane.setPrefViewportHeight(Math.min(availableHeight * 0.62, 520));
        scrollPane.setMaxHeight(availableHeight * 0.70);

        // --- Botones de accion ---
        Button cancelBtn = PageFactory.iconButton(
                Icons.logout(), "Cancelar", "btn-ghost");
        cancelBtn.setOnAction(e -> close());

        String label = submitLabel == null || submitLabel.isBlank() ? "Guardar" : submitLabel;
        Button saveBtn = PageFactory.iconButton(Icons.check(), label, "btn-primary");
        saveBtn.setOnAction(e -> {
            saveBtn.setDisable(true);
            cancelBtn.setDisable(true);
            try {
                if (onSubmit.submit()) {
                    submitted = true;
                    close();
                }
            } finally {
                saveBtn.setDisable(false);
                cancelBtn.setDisable(false);
            }
        });

        HBox actions = new HBox(12, PageFactory.spacer(), cancelBtn, saveBtn);
        actions.getStyleClass().add("dialog-actions");
        actions.setAlignment(Pos.CENTER_RIGHT);
        actions.setPadding(new Insets(12, 24, 20, 24));

        // --- Contenedor principal ---
        VBox root = new VBox(header, separator(), scrollPane,
                separator(), actions);
        root.getStyleClass().add("dialog-root");
        root.setPrefWidth(460);
        root.setMaxHeight(availableHeight * 0.90);

        javafx.scene.Scene scene = new javafx.scene.Scene(root);
        scene.setFill(javafx.scene.paint.Color.TRANSPARENT);

        // Aplica el tema actual tambien al dialogo
        com.lossantos.receptionist.util.ThemeManager
                .getInstance().register(scene);

        stage.initStyle(StageStyle.TRANSPARENT);
        stage.initModality(Modality.APPLICATION_MODAL);
        stage.setScene(scene);
        stage.setTitle(title);
    }

    /**
     * @return una linea separadora horizontal con estilo
     */
    private Region separator() {
        Region line = new Region();
        line.getStyleClass().add("dialog-separator");
        line.setMinHeight(1);
        line.setPrefHeight(1);
        return line;
    }

    /**
     * Muestra el dialogo con una animacion de aparicion.
     */
    public void show() {
        stage.show();
        Animations.fadeIn(stage.getScene().getRoot(), 220);
    }

    /**
     * Cierra el dialogo.
     */
    public void close() {
        stage.close();
    }
}
