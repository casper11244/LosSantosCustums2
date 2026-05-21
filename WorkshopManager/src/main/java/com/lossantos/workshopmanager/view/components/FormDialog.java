package com.lossantos.workshopmanager.view.components;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;
import javafx.stage.Stage;

/**
 * Diálogo genérico para formularios CRUD.
 *
 * Se usa para crear y editar registros de cualquier tipo.
 * El usuario proporciona el contenido del formulario (VBox con campos).
 */
public class FormDialog {

    public interface OnSubmit {
        void handle();
    }

    private final Stage stage;
    private final VBox root;
    private final OnSubmit onSubmit;
    private boolean submitted = false;

    public FormDialog(String title, VBox formContent, OnSubmit onSubmit) {
        this.stage = new Stage();
        this.onSubmit = onSubmit;

        stage.setTitle(title);
        stage.setWidth(600);
        stage.setHeight(500);
        stage.setResizable(false);

        root = new VBox(20);
        root.getStyleClass().add("form-dialog");
        root.setPadding(new Insets(28));

        // Encabezado
        Text titleText = new Text(title);
        titleText.getStyleClass().add("form-title");

        // Contenido del formulario
        VBox.setVgrow(formContent, Priority.ALWAYS);

        // Botones
        HBox buttons = new HBox(12);
        buttons.setAlignment(Pos.CENTER_RIGHT);

        Button cancelBtn = new Button("Cancelar");
        cancelBtn.getStyleClass().addAll("btn", "btn-ghost");
        cancelBtn.setOnAction(e -> stage.close());

        Button submitBtn = new Button("Guardar");
        submitBtn.getStyleClass().addAll("btn", "btn-primary");
        submitBtn.setOnAction(e -> {
            submitted = true;
            try {
                onSubmit.handle();
                stage.close();
            } catch (Exception ex) {
                System.err.println("FormDialog: submit error -> " + ex.getMessage());
            }
        });

        buttons.getChildren().addAll(cancelBtn, submitBtn);

        root.getChildren().addAll(titleText, formContent, buttons);

        Scene scene = new Scene(root);
        scene.getStylesheets().addAll(
                getClass().getResource("/com/lossantos/workshopmanager/styles/base.css").toExternalForm()
        );

        stage.setScene(scene);
    }

    public void show() {
        stage.showAndWait();
    }

    public boolean wasSubmitted() {
        return submitted;
    }
}

