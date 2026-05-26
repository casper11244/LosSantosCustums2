package com.lossantos.receptionist.view.components;

import javafx.geometry.Insets;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

import java.util.List;

/**
 * Utilidades para construir campos de formulario consistentes.
 *
 * <p>Cada metodo crea un bloque "etiqueta + control" con el estilo unificado
 * de la aplicacion, listo para agregarse a un {@link VBox} de formulario.</p>
 *
 * @author Los Santos Customs - Equipo de Desarrollo
 * @version 1.0.0
 */
public final class FormFields {

    private FormFields() {
        // Clase de utilidad, no instanciable
    }

    /**
     * Crea un campo de texto de una linea con su etiqueta.
     *
     * @param label   texto de la etiqueta
     * @param prompt  texto guia dentro del campo
     * @param initial valor inicial (puede ser null)
     * @return campo de texto configurado
     */
    public static TextField textField(String label, String prompt,
                                      String initial) {
        TextField field = new TextField();
        field.setPromptText(prompt);
        field.getStyleClass().add("form-input");
        if (initial != null) {
            field.setText(initial);
        }
        return field;
    }

    /**
     * Crea un area de texto multilinea con su etiqueta.
     *
     * @param prompt  texto guia dentro del area
     * @param initial valor inicial (puede ser null)
     * @return area de texto configurada
     */
    public static TextArea textArea(String prompt, String initial) {
        TextArea area = new TextArea();
        area.setPromptText(prompt);
        area.getStyleClass().add("form-textarea");
        area.setWrapText(true);
        area.setPrefRowCount(3);
        if (initial != null) {
            area.setText(initial);
        }
        return area;
    }

    /**
     * Crea un desplegable (ComboBox) con su etiqueta.
     *
     * @param options  opciones disponibles
     * @param selected opcion preseleccionada (puede ser null)
     * @param <T>      tipo de las opciones
     * @return ComboBox configurado
     */
    public static <T> ComboBox<T> comboBox(List<T> options, T selected) {
        ComboBox<T> combo = new ComboBox<>();
        combo.getItems().setAll(options);
        combo.getStyleClass().add("form-combo");
        combo.setMaxWidth(Double.MAX_VALUE);
        if (selected != null) {
            combo.getSelectionModel().select(selected);
        }
        return combo;
    }

    /**
     * Agrega al formulario un bloque "etiqueta + control".
     *
     * @param form    contenedor del formulario
     * @param label   texto de la etiqueta
     * @param control control de entrada a agregar
     */
    public static void addField(VBox form, String label,
                                 javafx.scene.Node control) {
        Label fieldLabel = new Label(label);
        fieldLabel.getStyleClass().add("form-label");
        VBox block = new VBox(6, fieldLabel, control);
        block.setPadding(new Insets(0, 0, 4, 0));
        form.getChildren().add(block);
    }
}
