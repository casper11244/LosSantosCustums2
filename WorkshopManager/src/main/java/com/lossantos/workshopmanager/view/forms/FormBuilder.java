package com.lossantos.workshopmanager.view.forms;

import javafx.geometry.Insets;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Constructor de formularios generico y declarativo.
 *
 * En vez de tener un FormBuilder por entidad con cientos de lineas
 * duplicadas, aqui se define un formulario campo por campo de forma fluida:
 *
 *   FormBuilder fb = new FormBuilder();
 *   fb.text("nombre", "Nombre", "Juan").required();
 *   fb.number("telefono", "Telefono", "5512345678");
 *   ...
 *   Map<String,Object> data = fb.collect();   // listo para enviar al API
 *
 * Soporta validacion (campos requeridos) y precarga de valores para edicion.
 */
public final class FormBuilder {

    /** Opcion de un desplegable: id para el API, etiqueta visible para el usuario. */
    public record FormOption(String id, String label) { }

    /** Tipos de campo soportados. */
    private enum Type { TEXT, MULTILINE, INT, DECIMAL, DATE, DATETIME, BOOL, CHOICE, CHOICE_OPTION }

    /** Definicion interna de un campo. */
    private static final class Field {
        String key;
        String label;
        Type type;
        Region control;
        boolean required;
    }

    private final VBox root = new VBox(14);
    private final List<Field> fields = new ArrayList<>();

    public FormBuilder() {
        root.setPadding(new Insets(8, 12, 8, 12));
    }

    /**
     * Valor seguro para campos {@link Integer} del API (pueden venir null al editar).
     * Evita NPE al usar {@code entidad == null ? 1 : entidad.idCampo()} con literal int.
     */
    public static Integer coalesce(Integer value, int fallback) {
        return value != null ? value : fallback;
    }

    /** Devuelve el contenedor visual para meterlo en el FormDialog. */
    public Region getNode() {
        return root;
    }

    // =====================================================================
    //  CONSTRUCCION FLUIDA DE CAMPOS
    // =====================================================================

    /** Campo de texto de una linea. */
    public FormBuilder text(String key, String label, String value, String prompt) {
        TextField tf = new TextField(value == null ? "" : value);
        tf.setPromptText(prompt);
        tf.getStyleClass().add("form-input");
        addField(key, label, Type.TEXT, tf);
        return this;
    }

    /** Campo de texto multilinea (observaciones, descripciones). */
    public FormBuilder multiline(String key, String label, String value, String prompt) {
        TextArea ta = new TextArea(value == null ? "" : value);
        ta.setPromptText(prompt);
        ta.getStyleClass().add("form-input");
        ta.setPrefRowCount(3);
        ta.setWrapText(true);
        addField(key, label, Type.MULTILINE, ta);
        return this;
    }

    /** Campo numerico entero. */
    public FormBuilder integer(String key, String label, Integer value, String prompt) {
        TextField tf = new TextField(value == null ? "" : String.valueOf(value));
        tf.setPromptText(prompt);
        tf.getStyleClass().add("form-input");
        addField(key, label, Type.INT, tf);
        return this;
    }

    /** Campo numerico decimal (montos, precios, salarios). */
    public FormBuilder decimal(String key, String label, Double value, String prompt) {
        TextField tf = new TextField(value == null ? "" : trimDecimal(value));
        tf.setPromptText(prompt);
        tf.getStyleClass().add("form-input");
        addField(key, label, Type.DECIMAL, tf);
        return this;
    }

    /** Campo de fecha (YYYY-MM-DD). */
    public FormBuilder date(String key, String label, String isoValue) {
        DatePicker dp = new DatePicker();
        dp.getStyleClass().add("form-input");
        dp.setPromptText("Elegir fecha");
        if (isoValue != null && !isoValue.isBlank()) {
            try {
                dp.setValue(LocalDate.parse(isoValue.substring(0, Math.min(10, isoValue.length()))));
            } catch (Exception ignored) { }
        }
        addField(key, label, Type.DATE, dp);
        return this;
    }

    /**
     * Campo de fecha y hora: calendario + desplegables de hora y minuto.
     * Se envia al API como {@code YYYY-MM-DDTHH:mm:ss}.
     */
    public FormBuilder dateTime(String key, String label, String isoValue) {
        DateTimePickerControl picker = new DateTimePickerControl(isoValue);
        addField(key, label, Type.DATETIME, picker);
        return this;
    }

    /** Campo booleano (checkbox). */
    public FormBuilder bool(String key, String label, Boolean value) {
        CheckBox cb = new CheckBox();
        cb.setSelected(value != null && value);
        cb.getStyleClass().add("form-checkbox");
        addField(key, label, Type.BOOL, cb);
        return this;
    }

    /** Campo de seleccion (ComboBox) con opciones de texto. */
    public FormBuilder choice(String key, String label, List<String> options, String value) {
        ComboBox<String> cb = new ComboBox<>();
        configureComboBox(cb);
        if (options != null) {
            cb.getItems().addAll(options);
        }
        if (value != null) {
            cb.setValue(value);
        }
        cb.setButtonCell(textChoiceCell());
        cb.setCellFactory(lv -> textChoiceCell());
        addField(key, label, Type.CHOICE, cb);
        return this;
    }

    /**
     * Desplegable con id + etiqueta (ej. roles del GET /api/rol).
     * En {@link #collect()} se guarda el id.
     */
    public FormBuilder choiceOptions(String key, String label,
            List<FormOption> options, String selectedId) {
        ComboBox<FormOption> cb = new ComboBox<>();
        configureComboBox(cb);
        if (options != null) {
            cb.getItems().addAll(options);
        }
        selectOption(cb, options, selectedId);
        cb.setButtonCell(optionChoiceCell());
        cb.setCellFactory(lv -> optionChoiceCell());
        addField(key, label, Type.CHOICE_OPTION, cb);
        return this;
    }

    /** Marca el ultimo campo agregado como obligatorio. */
    public FormBuilder required() {
        if (!fields.isEmpty()) {
            Field f = fields.get(fields.size() - 1);
            f.required = true;
            if (f.type == Type.DATETIME && f.control instanceof DateTimePickerControl picker) {
                picker.applyDefaultIfEmpty();
            }
            // anade un asterisco a la etiqueta del campo
            if (f.control.getParent() instanceof VBox box
                    && !box.getChildren().isEmpty()
                    && box.getChildren().get(0) instanceof Label lbl
                    && !lbl.getText().contains("*")) {
                String base = lbl.getText().replace(":", "").trim();
                lbl.setText(base + " *:");
            }
        }
        return this;
    }

    // =====================================================================
    //  VALIDACION Y RECOLECCION
    // =====================================================================

    /**
     * Valida los campos requeridos.
     * @return null si todo bien, o un mensaje de error con los faltantes.
     */
    public String validate() {
        List<String> faltantes = new ArrayList<>();
        for (Field f : fields) {
            if (!f.required) {
                continue;
            }
            String raw = rawValue(f);
            if (raw == null || raw.isBlank()) {
                faltantes.add(f.label);
            } else if (f.type == Type.INT || f.type == Type.DECIMAL) {
                try {
                    if (f.type == Type.INT) Integer.parseInt(raw.trim());
                    else Double.parseDouble(raw.trim());
                } catch (NumberFormatException ex) {
                    return "El campo \"" + f.label + "\" debe ser un numero valido.";
                }
            }
        }
        if (!faltantes.isEmpty()) {
            return "Completa los campos obligatorios:\n- " + String.join("\n- ", faltantes);
        }
        // valida tipos numericos en campos no requeridos pero con contenido
        for (Field f : fields) {
            String raw = rawValue(f);
            if (raw == null || raw.isBlank()) {
                continue;
            }
            try {
                if (f.type == Type.INT) Integer.parseInt(raw.trim());
                else if (f.type == Type.DECIMAL) Double.parseDouble(raw.trim());
            } catch (NumberFormatException ex) {
                return "El campo \"" + f.label + "\" debe ser un numero valido.";
            }
        }
        return null;
    }

    /**
     * Recolecta los valores del formulario en un Map listo para enviar al API.
     * Las claves son exactamente las definidas (camelCase del POSTMAN-JSON).
     */
    public Map<String, Object> collect() {
        Map<String, Object> data = new LinkedHashMap<>();
        for (Field f : fields) {
            String raw = rawValue(f);
            switch (f.type) {
                case INT -> {
                    if (raw == null || raw.isBlank()) {
                        data.put(f.key, null);
                    } else {
                        data.put(f.key, Integer.valueOf(raw.trim()));
                    }
                }
                case DECIMAL -> {
                    if (raw == null || raw.isBlank()) {
                        data.put(f.key, null);
                    } else {
                        data.put(f.key, Double.valueOf(raw.trim()));
                    }
                }
                case BOOL -> data.put(f.key, ((CheckBox) f.control).isSelected());
                case CHOICE_OPTION -> {
                    FormOption v = ((ComboBox<FormOption>) f.control).getValue();
                    if (v == null || v.id() == null || v.id().isBlank()) {
                        data.put(f.key, null);
                    } else {
                        String id = v.id().trim();
                        try {
                            data.put(f.key, Integer.parseInt(id));
                        } catch (NumberFormatException ex) {
                            data.put(f.key, id);
                        }
                    }
                }
                case DATE -> {
                    LocalDate d = ((DatePicker) f.control).getValue();
                    data.put(f.key, d == null ? null : d.toString());
                }
                default -> {
                    // TEXT, MULTILINE, DATETIME, CHOICE -> String.
                    // Un campo de texto vacio se envia como null (asi lo
                    // espera la API para los campos opcionales del POSTMAN-JSON).
                    if (raw == null || raw.isBlank()) {
                        data.put(f.key, null);
                    } else {
                        data.put(f.key, raw.trim());
                    }
                }
            }
        }
        return data;
    }

    // =====================================================================
    //  INTERNOS
    // =====================================================================

    private void addField(String key, String label, Type type, Region control) {
        Field f = new Field();
        f.key = key;
        f.label = label;
        f.type = type;
        f.control = control;
        fields.add(f);

        VBox box = new VBox(6);
        Label lbl = new Label(label + ":");
        lbl.getStyleClass().add("form-label");
        control.setMaxWidth(Double.MAX_VALUE);
        box.getChildren().addAll(lbl, control);
        root.getChildren().add(box);
    }

    /** Devuelve el valor crudo en texto del control de un campo. */
    private String rawValue(Field f) {
        return switch (f.type) {
            case DATETIME -> ((DateTimePickerControl) f.control).getIsoDateTime();
            case TEXT, INT, DECIMAL -> ((TextField) f.control).getText();
            case MULTILINE -> ((TextArea) f.control).getText();
            case CHOICE -> {
                Object v = ((ComboBox<?>) f.control).getValue();
                yield v == null ? null : v.toString();
            }
            case CHOICE_OPTION -> {
                FormOption v = ((ComboBox<FormOption>) f.control).getValue();
                yield v == null ? null : v.id();
            }
            case DATE -> {
                LocalDate d = ((DatePicker) f.control).getValue();
                yield d == null ? null : d.toString();
            }
            case BOOL -> String.valueOf(((CheckBox) f.control).isSelected());
        };
    }

    private static void configureComboBox(ComboBox<?> cb) {
        cb.getStyleClass().addAll("form-input", "form-combo");
        cb.setMaxWidth(Double.MAX_VALUE);
    }

    private static void selectOption(ComboBox<FormOption> cb,
            List<FormOption> options, String selectedId) {
        if (options == null || options.isEmpty() || selectedId == null) {
            return;
        }
        for (FormOption option : options) {
            if (selectedId.equals(option.id())) {
                cb.setValue(option);
                return;
            }
        }
    }

    private static ListCell<String> textChoiceCell() {
        return new ListCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item);
            }
        };
    }

    private static ListCell<FormOption> optionChoiceCell() {
        return new ListCell<>() {
            @Override
            protected void updateItem(FormOption item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item.label());
            }
        };
    }

    private static String trimDecimal(double d) {
        if (d == Math.floor(d) && !Double.isInfinite(d)) {
            return String.valueOf((long) d);
        }
        return String.valueOf(d);
    }
}
