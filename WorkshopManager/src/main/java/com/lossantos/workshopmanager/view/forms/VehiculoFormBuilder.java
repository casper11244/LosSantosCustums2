package com.lossantos.workshopmanager.view.forms;

import com.lossantos.workshopmanager.config.ApiResource;
import com.lossantos.workshopmanager.model.Models;
import com.lossantos.workshopmanager.service.ApiService;
import com.lossantos.workshopmanager.view.components.FormDialog;
import javafx.geometry.Insets;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Spinner;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

import java.util.HashMap;
import java.util.Map;

/**
 * Constructor de formularios para la entidad Vehiculo.
 */
public final class VehiculoFormBuilder {

    private VehiculoFormBuilder() { }

    public static void showNewVehiculoDialog() {
        VBox formContent = buildVehiculoForm(null);

        FormDialog dialog = new FormDialog("Crear nuevo vehículo", formContent, () -> {
            Map<String, Object> data = collectVehiculoData(formContent);

            try {
                Models.Vehiculo result = ApiService.create(
                        ApiResource.VEHICULOS,
                        data,
                        Models.Vehiculo.class
                );
                if (result != null) {
                    showSuccess("Vehículo creado exitosamente (#" + result.idVehiculo() + ")");
                    com.lossantos.workshopmanager.util.ApiEventBus.getInstance().notifyChange();
                } else {
                    showError("Error al crear el vehículo");
                }
            } catch (Exception ex) {
                showError("Error: " + ex.getMessage());
            }
        });

        dialog.show();
    }

    public static void showEditVehiculoDialog(Models.Vehiculo vehiculo) {
        VBox formContent = buildVehiculoForm(vehiculo);

        FormDialog dialog = new FormDialog("Editar vehículo: " + vehiculo.placas(), formContent, () -> {
            Map<String, Object> data = collectVehiculoData(formContent);

            try {
                Models.Vehiculo result = ApiService.update(
                        ApiResource.VEHICULOS,
                        vehiculo.idVehiculo(),
                        data,
                        Models.Vehiculo.class
                );
                if (result != null) {
                    showSuccess("Vehículo actualizado exitosamente");
                    com.lossantos.workshopmanager.util.ApiEventBus.getInstance().notifyChange();
                } else {
                    showError("Error al actualizar el vehículo");
                }
            } catch (Exception ex) {
                showError("Error: " + ex.getMessage());
            }
        });

        dialog.show();
    }

    private static VBox buildVehiculoForm(Models.Vehiculo vehiculo) {
        VBox form = new VBox(16);
        form.setPadding(new Insets(12));

        Spinner<Integer> idCliente = new Spinner<>(1, 9999, 1);
        idCliente.getStyleClass().add("form-input");
        if (vehiculo != null) idCliente.getValueFactory().setValue(vehiculo.idCliente());

        TextField placas = new TextField();
        placas.setPromptText("Ej: ABC-1234");
        placas.getStyleClass().add("form-input");
        if (vehiculo != null) placas.setText(vehiculo.placas());

        Spinner<Integer> anio = new Spinner<>(1900, 2100, 2024);
        anio.getStyleClass().add("form-input");
        if (vehiculo != null) anio.getValueFactory().setValue(vehiculo.anio());

        TextField color = new TextField();
        color.setPromptText("Ej: Rojo");
        color.getStyleClass().add("form-input");
        if (vehiculo != null) color.setText(vehiculo.color());

        Spinner<Integer> kilometraje = new Spinner<>(0, 999999, 0);
        kilometraje.getStyleClass().add("form-input");
        if (vehiculo != null) kilometraje.getValueFactory().setValue(vehiculo.kilometraje());

        form.setUserData(new Object[]{idCliente, placas, anio, color, kilometraje});

        addFieldLabel(form, "ID Cliente:", idCliente);
        addFieldLabel(form, "Placas:", placas);
        addFieldLabel(form, "Año:", anio);
        addFieldLabel(form, "Color:", color);
        addFieldLabel(form, "Kilometraje:", kilometraje);

        return form;
    }

    private static void addFieldLabel(VBox form, String label, javafx.scene.layout.Region field) {
        javafx.scene.control.Label lbl = new javafx.scene.control.Label(label);
        lbl.getStyleClass().add("form-label");
        form.getChildren().addAll(lbl, field);
    }

    private static Map<String, Object> collectVehiculoData(VBox form) {
        Object[] fields = (Object[]) form.getUserData();
        Spinner<Integer> idCliente = (Spinner<Integer>) fields[0];
        TextField placas = (TextField) fields[1];
        Spinner<Integer> anio = (Spinner<Integer>) fields[2];
        TextField color = (TextField) fields[3];
        Spinner<Integer> kilometraje = (Spinner<Integer>) fields[4];

        Map<String, Object> data = new HashMap<>();
        data.put("idCliente", idCliente.getValue());
        data.put("placas", placas.getText());
        data.put("anio", anio.getValue());
        data.put("color", color.getText());
        data.put("kilometraje", kilometraje.getValue());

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


