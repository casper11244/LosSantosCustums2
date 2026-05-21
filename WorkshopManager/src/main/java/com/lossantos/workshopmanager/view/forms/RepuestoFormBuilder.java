package com.lossantos.workshopmanager.view.forms;

import com.lossantos.workshopmanager.config.ApiResource;
import com.lossantos.workshopmanager.model.Models;
import com.lossantos.workshopmanager.service.ApiService;
import com.lossantos.workshopmanager.view.components.FormDialog;
import com.lossantos.workshopmanager.util.ApiEventBus;
import javafx.geometry.Insets;
import javafx.scene.control.Spinner;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

import java.util.HashMap;
import java.util.Map;

/**
 * Constructor de formularios para la entidad Repuesto.
 */
public final class RepuestoFormBuilder {

    private RepuestoFormBuilder() { }

    public static void showNewRepuestoDialog() {
        VBox formContent = buildRepuestoForm(null);

        FormDialog dialog = new FormDialog("Crear nuevo repuesto", formContent, () -> {
            Map<String, Object> data = collectRepuestoData(formContent);

            try {
                Models.Repuesto result = ApiService.create(
                        ApiResource.REPUESTO,
                        data,
                        Models.Repuesto.class
                );
                if (result != null) {
                    showSuccess("Repuesto creado exitosamente (#" + result.idRepuesto() + ")");
                    ApiEventBus.getInstance().notifyChange();
                } else {
                    showError("Error al crear el repuesto");
                }
            } catch (Exception ex) {
                showError("Error: " + ex.getMessage());
            }
        });

        dialog.show();
    }

    public static void showEditRepuestoDialog(Models.Repuesto repuesto) {
        VBox formContent = buildRepuestoForm(repuesto);

        FormDialog dialog = new FormDialog("Editar repuesto: " + repuesto.nombre(), formContent, () -> {
            Map<String, Object> data = collectRepuestoData(formContent);

            try {
                Models.Repuesto result = ApiService.update(
                        ApiResource.REPUESTO,
                        repuesto.idRepuesto(),
                        data,
                        Models.Repuesto.class
                );
                if (result != null) {
                    showSuccess("Repuesto actualizado exitosamente");
                    ApiEventBus.getInstance().notifyChange();
                } else {
                    showError("Error al actualizar el repuesto");
                }
            } catch (Exception ex) {
                showError("Error: " + ex.getMessage());
            }
        });

        dialog.show();
    }

    private static VBox buildRepuestoForm(Models.Repuesto repuesto) {
        VBox form = new VBox(16);
        form.setPadding(new Insets(12));

        TextField nombre = new TextField();
        nombre.setPromptText("Ej: Aceite de motor 5W30");
        nombre.getStyleClass().add("form-input");
        if (repuesto != null) nombre.setText(repuesto.nombre());

        TextField marca = new TextField();
        marca.setPromptText("Ej: Mobil");
        marca.getStyleClass().add("form-input");
        if (repuesto != null) marca.setText(repuesto.marca());

        Spinner<Double> precio = new Spinner<>(0, 999999, 0, 100);
        precio.getStyleClass().add("form-input");
        if (repuesto != null) precio.getValueFactory().setValue(repuesto.precioUnitario());

        Spinner<Integer> stock = new Spinner<>(0, 9999, 0);
        stock.getStyleClass().add("form-input");
        if (repuesto != null) stock.getValueFactory().setValue(repuesto.stock());

        Spinner<Integer> minStock = new Spinner<>(0, 9999, 0);
        minStock.getStyleClass().add("form-input");
        if (repuesto != null) minStock.getValueFactory().setValue(repuesto.minStock());

        TextField codigo = new TextField();
        codigo.setPromptText("Ej: MOB-5W30-4L");
        codigo.getStyleClass().add("form-input");
        if (repuesto != null) codigo.setText(repuesto.codigoFabricante());

        form.setUserData(new Object[]{nombre, marca, precio, stock, minStock, codigo});

        addFieldLabel(form, "Nombre:", nombre);
        addFieldLabel(form, "Marca:", marca);
        addFieldLabel(form, "Precio Unitario:", precio);
        addFieldLabel(form, "Stock:", stock);
        addFieldLabel(form, "Stock Mínimo:", minStock);
        addFieldLabel(form, "Código Fabricante:", codigo);

        return form;
    }

    private static void addFieldLabel(VBox form, String label, javafx.scene.layout.Region field) {
        javafx.scene.control.Label lbl = new javafx.scene.control.Label(label);
        lbl.getStyleClass().add("form-label");
        form.getChildren().addAll(lbl, field);
    }

    private static Map<String, Object> collectRepuestoData(VBox form) {
        Object[] fields = (Object[]) form.getUserData();
        TextField nombre = (TextField) fields[0];
        TextField marca = (TextField) fields[1];
        Spinner<Double> precio = (Spinner<Double>) fields[2];
        Spinner<Integer> stock = (Spinner<Integer>) fields[3];
        Spinner<Integer> minStock = (Spinner<Integer>) fields[4];
        TextField codigo = (TextField) fields[5];

        Map<String, Object> data = new HashMap<>();
        data.put("nombre", nombre.getText());
        data.put("marca", marca.getText());
        data.put("precioUnitario", precio.getValue());
        data.put("stock", stock.getValue());
        data.put("minStock", minStock.getValue());
        data.put("codigoFabricante", codigo.getText());

        return data;
    }

    private static void showSuccess(String message) {
        javafx.scene.control.Alert alert = new javafx.scene.control.Alert(javafx.scene.control.Alert.AlertType.INFORMATION);
        alert.setTitle("Éxito");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private static void showError(String message) {
        javafx.scene.control.Alert alert = new javafx.scene.control.Alert(javafx.scene.control.Alert.AlertType.ERROR);
        alert.setTitle("Error");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}

