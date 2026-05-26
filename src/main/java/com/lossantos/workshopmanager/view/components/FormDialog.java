package com.lossantos.workshopmanager.view.components;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;
import javafx.stage.Modality;
import javafx.stage.Stage;

/**
 * Dialogo generico para formularios CRUD.
 *
 * El callback OnSubmit devuelve true si la operacion fue exitosa: solo en
 * ese caso el dialogo se cierra. Si devuelve false (error de validacion o
 * de red) el dialogo permanece abierto para que el usuario corrija.
 */
public class FormDialog {

    /** Devuelve true si la operacion termino bien (y el dialogo debe cerrarse). */
    public interface OnSubmit {
        boolean handle();
    }

    private final Stage stage;
    private boolean submitted = false;

    public FormDialog(String title, Region formContent, OnSubmit onSubmit) {
        this(title, formContent, onSubmit, "Guardar");
    }

    public FormDialog(String title, Region formContent, OnSubmit onSubmit, String submitLabel) {
        this.stage = new Stage();
        stage.initModality(Modality.APPLICATION_MODAL);
        stage.setTitle(title);
        stage.setWidth(620);
        stage.setHeight(620);
        stage.setMinWidth(520);
        stage.setMinHeight(420);

        VBox root = new VBox(18);
        root.getStyleClass().add("form-dialog");
        root.setPadding(new Insets(26));

        Text titleText = new Text(title);
        titleText.getStyleClass().add("form-title");

        // El formulario va dentro de un ScrollPane por si tiene muchos campos
        ScrollPane scroll = new ScrollPane(formContent);
        scroll.setFitToWidth(true);
        scroll.getStyleClass().add("form-scroll");
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        VBox.setVgrow(scroll, Priority.ALWAYS);

        HBox buttons = new HBox(12);
        buttons.setAlignment(Pos.CENTER_RIGHT);

        Button cancelBtn = new Button("Cancelar");
        cancelBtn.getStyleClass().addAll("btn", "btn-ghost");
        cancelBtn.setOnAction(e -> stage.close());

        Button submitBtn = new Button(submitLabel == null || submitLabel.isBlank() ? "Guardar" : submitLabel);
        submitBtn.getStyleClass().addAll("btn", "btn-primary");
        submitBtn.setDefaultButton(true);
        submitBtn.setOnAction(e -> {
            submitBtn.setDisable(true);
            cancelBtn.setDisable(true);
            try {
                boolean ok = onSubmit.handle();
                if (ok) {
                    submitted = true;
                    stage.close();
                }
            } catch (Exception ex) {
                System.err.println("FormDialog: error en submit -> " + ex.getMessage());
            } finally {
                submitBtn.setDisable(false);
                cancelBtn.setDisable(false);
            }
        });

        buttons.getChildren().addAll(cancelBtn, submitBtn);
        root.getChildren().addAll(titleText, scroll, buttons);

        Scene scene = new Scene(root);
        // Registra la escena en el ThemeManager: asi carga base.css + el
        // archivo del tema actual (donde se definen las variables -c-*).
        // Sin el tema, base.css no resuelve los colores y se ve roto.
        com.lossantos.workshopmanager.util.ThemeManager.getInstance().register(scene);

        stage.setScene(scene);
    }

    public void show() {
        stage.showAndWait();
        // al cerrar, liberar la escena del ThemeManager
        com.lossantos.workshopmanager.util.ThemeManager.getInstance()
                .unregister(stage.getScene());
    }

    public boolean wasSubmitted() {
        return submitted;
    }
}
