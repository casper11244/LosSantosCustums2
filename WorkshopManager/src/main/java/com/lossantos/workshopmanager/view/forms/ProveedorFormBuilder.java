package com.lossantos.workshopmanager.view.forms;

import com.lossantos.workshopmanager.config.ApiResource;
import com.lossantos.workshopmanager.model.Models;
import com.lossantos.workshopmanager.service.ApiService;
import com.lossantos.workshopmanager.view.components.FormDialog;
import com.lossantos.workshopmanager.util.ApiEventBus;
import javafx.geometry.Insets;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

import java.util.HashMap;
import java.util.Map;

/**
 * Constructor de formularios para la entidad Proveedor.
 */
public final class ProveedorFormBuilder {

    private ProveedorFormBuilder() { }

    public static void showNewProveedorDialog() {
        VBox formContent = buildProveedorForm(null);

        FormDialog dialog = new FormDialog("Crear nuevo proveedor", formContent, () -> {
            Map<String, Object> data = collectProveedorData(formContent);

            try {
                Models.Proveedor result = ApiService.create(
                        ApiResource.PROVEEDOR,
                        data,
                        Models.Proveedor.class
                );
                if (result != null) {
                    showSuccess("Proveedor creado exitosamente (#" + result.idProveedor() + ")");
                    ApiEventBus.getInstance().notifyChange();
                } else {
                    showError("Error al crear el proveedor");
                }
            } catch (Exception ex) {
                showError("Error: " + ex.getMessage());
            }
        });

        dialog.show();
    }

    public static void showEditProveedorDialog(Models.Proveedor proveedor) {
        VBox formContent = buildProveedorForm(proveedor);

        FormDialog dialog = new FormDialog("Editar proveedor: " + proveedor.nombre(), formContent, () -> {
            Map<String, Object> data = collectProveedorData(formContent);

            try {
                Models.Proveedor result = ApiService.update(
                        ApiResource.PROVEEDOR,
                        proveedor.idProveedor(),
                        data,
                        Models.Proveedor.class
                );
                if (result != null) {
                    showSuccess("Proveedor actualizado exitosamente");
                    ApiEventBus.getInstance().notifyChange();
                } else {
                    showError("Error al actualizar el proveedor");
                }
            } catch (Exception ex) {
                showError("Error: " + ex.getMessage());
            }
        });

        dialog.show();
    }

    private static VBox buildProveedorForm(Models.Proveedor proveedor) {
        VBox form = new VBox(16);
        form.setPadding(new Insets(12));

        TextField nombre = new TextField();
        nombre.setPromptText("Ej: Autopartes García S.A. de C.V.");
        nombre.getStyleClass().add("form-input");
        if (proveedor != null) nombre.setText(proveedor.nombre());

        TextField contacto = new TextField();
        contacto.setPromptText("Ej: Lic. García");
        contacto.getStyleClass().add("form-input");
        if (proveedor != null) contacto.setText(proveedor.contacto());

        TextField telefono = new TextField();
        telefono.setPromptText("Ej: 5587654321");
        telefono.getStyleClass().add("form-input");
        if (proveedor != null) telefono.setText(proveedor.telefono());

        TextField correo = new TextField();
        correo.setPromptText("Ej: ventas@autoparts.com");
        correo.getStyleClass().add("form-input");
        if (proveedor != null) correo.setText(proveedor.correo());

        form.setUserData(new Object[]{nombre, contacto, telefono, correo});

        addFieldLabel(form, "Nombre:", nombre);
        addFieldLabel(form, "Contacto:", contacto);
        addFieldLabel(form, "Teléfono:", telefono);
        addFieldLabel(form, "Correo:", correo);

        return form;
    }

    private static void addFieldLabel(VBox form, String label, TextField field) {
        javafx.scene.control.Label lbl = new javafx.scene.control.Label(label);
        lbl.getStyleClass().add("form-label");
        form.getChildren().addAll(lbl, field);
    }

    private static Map<String, Object> collectProveedorData(VBox form) {
        Object[] fields = (Object[]) form.getUserData();
        TextField nombre = (TextField) fields[0];
        TextField contacto = (TextField) fields[1];
        TextField telefono = (TextField) fields[2];
        TextField correo = (TextField) fields[3];

        Map<String, Object> data = new HashMap<>();
        data.put("nombre", nombre.getText());
        data.put("contacto", contacto.getText());
        data.put("telefono", telefono.getText());
        data.put("correo", correo.getText());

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
