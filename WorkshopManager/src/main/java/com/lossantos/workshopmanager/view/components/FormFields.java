package com.lossantos.workshopmanager.view.components;

import javafx.geometry.Insets;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

/**
 * Utilidad para crear campos de formulario consistentes.
 */
public final class FormFields {

    private FormFields() { }

    /**
     * Crea un campo de texto con etiqueta.
     */
    public static VBox textField(String label, TextField field) {
        VBox box = new VBox(6);
        Label lbl = new Label(label);
        lbl.getStyleClass().add("form-label");
        field.getStyleClass().add("form-input");
        box.getChildren().addAll(lbl, field);
        return box;
    }

    /**
     * Crea un combobox con etiqueta.
     */
    public static VBox comboField(String label, ComboBox<?> combo) {
        VBox box = new VBox(6);
        Label lbl = new Label(label);
        lbl.getStyleClass().add("form-label");
        combo.getStyleClass().add("form-input");
        box.getChildren().addAll(lbl, combo);
        return box;
    }

    /**
     * Crea un checkbox.
     */
    public static HBox checkboxField(String label, CheckBox checkbox) {
        javafx.scene.layout.HBox box = new javafx.scene.layout.HBox(12);
        checkbox.getStyleClass().add("form-checkbox");
        checkbox.setText(label);
        box.getChildren().add(checkbox);
        return box;
    }

    /**
     * Crea un grupo de campos con espaçiamento consistente.
     */
    public static VBox fieldGroup(javafx.scene.layout.Region... fields) {
        VBox group = new VBox(16);
        group.setPadding(new Insets(12));
        for (var field : fields) {
            group.getChildren().add(field);
        }
        return group;
    }
}

