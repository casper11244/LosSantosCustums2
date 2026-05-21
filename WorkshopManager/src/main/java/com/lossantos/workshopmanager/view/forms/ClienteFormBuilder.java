package com.lossantos.workshopmanager.view.forms;

import com.lossantos.workshopmanager.config.ApiConfig;
import com.lossantos.workshopmanager.config.ApiResource;
import com.lossantos.workshopmanager.model.Models;
import com.lossantos.workshopmanager.service.ApiService;
import com.lossantos.workshopmanager.view.components.FormDialog;
import com.fasterxml.jackson.databind.ObjectMapper;
import javafx.collections.FXCollections;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.geometry.Insets;

import java.util.HashMap;
import java.util.Map;

/**
 * Constructor de formularios para la entidad Cliente.
 *
 * Proporciona métodos para crear nuevos clientes y editar existentes.
 */
public final class ClienteFormBuilder {

    private ClienteFormBuilder() { }

    /**
     * Abre el diálogo para crear un nuevo cliente.
     */
    public static void showNewClienteDialog() {
        VBox formContent = buildClienteForm(null);

        FormDialog dialog = new FormDialog("Crear nuevo cliente", formContent, () -> {
            // Recopilar datos del formulario
            Map<String, Object> data = collectClienteData(formContent);

            // Hacer POST a la API
            try {
                Models.Cliente result = ApiService.create(
                        ApiResource.CLIENTES,
                        data,
                        Models.Cliente.class
                );
                if (result != null) {
                    showSuccess("Cliente creado exitosamente (#" + result.idCliente() + ")");
                    // Notificar al event bus para refrescar las vistas
                    com.lossantos.workshopmanager.util.ApiEventBus.getInstance().notifyChange();
                } else {
                    showError("Error al crear el cliente");
                }
            } catch (Exception ex) {
                showError("Error: " + ex.getMessage());
            }
        });

        dialog.show();
    }

    /**
     * Abre el diálogo para editar un cliente existente.
     */
    public static void showEditClienteDialog(Models.Cliente cliente) {
        VBox formContent = buildClienteForm(cliente);

        FormDialog dialog = new FormDialog("Editar cliente: " + cliente.nombreCompleto(), formContent, () -> {
            // Recopilar datos del formulario
            Map<String, Object> data = collectClienteData(formContent);

            // Hacer PATCH a la API
            try {
                Models.Cliente result = ApiService.update(
                        ApiResource.CLIENTES,
                        cliente.idCliente(),
                        data,
                        Models.Cliente.class
                );
                if (result != null) {
                    showSuccess("Cliente actualizado exitosamente");
                    // Notificar al event bus para refrescar las vistas
                    com.lossantos.workshopmanager.util.ApiEventBus.getInstance().notifyChange();
                } else {
                    showError("Error al actualizar el cliente");
                }
            } catch (Exception ex) {
                showError("Error: " + ex.getMessage());
            }
        });

        dialog.show();
    }

    /**
     * Construye el formulario de cliente.
     */
    private static VBox buildClienteForm(Models.Cliente cliente) {
        VBox form = new VBox(16);
        form.setPadding(new Insets(12));

        TextField nombre = new TextField();
        nombre.setPromptText("Ej: Juan");
        nombre.getStyleClass().add("form-input");
        if (cliente != null) nombre.setText(cliente.nombre());

        TextField apellidoP = new TextField();
        apellidoP.setPromptText("Ej: Pérez");
        apellidoP.getStyleClass().add("form-input");
        if (cliente != null) apellidoP.setText(cliente.apellidoP());

        TextField apellidoM = new TextField();
        apellidoM.setPromptText("Ej: López");
        apellidoM.getStyleClass().add("form-input");
        if (cliente != null) apellidoM.setText(cliente.apellidoM());

        TextField rfc = new TextField();
        rfc.setPromptText("Ej: PELJ900101ABC");
        rfc.getStyleClass().add("form-input");
        if (cliente != null) rfc.setText(cliente.rfc());

        TextField telefono = new TextField();
        telefono.setPromptText("Ej: 5512345678");
        telefono.getStyleClass().add("form-input");
        if (cliente != null) telefono.setText(cliente.telefono());

        TextField correo = new TextField();
        correo.setPromptText("Ej: cliente@email.com");
        correo.getStyleClass().add("form-input");
        if (cliente != null) correo.setText(cliente.correo());

        // Almacenar referencias en el VBox para recuperarlas después
        form.setUserData(new Object[]{nombre, apellidoP, apellidoM, rfc, telefono, correo});

        addFieldLabel(form, "Nombre:", nombre);
        addFieldLabel(form, "Apellido Paterno:", apellidoP);
        addFieldLabel(form, "Apellido Materno:", apellidoM);
        addFieldLabel(form, "RFC:", rfc);
        addFieldLabel(form, "Teléfono:", telefono);
        addFieldLabel(form, "Correo:", correo);

        return form;
    }

    /**
     * Agrega un label y un campo al formulario.
     */
    private static void addFieldLabel(VBox form, String label, TextField field) {
        javafx.scene.control.Label lbl = new javafx.scene.control.Label(label);
        lbl.getStyleClass().add("form-label");
        form.getChildren().addAll(lbl, field);
    }

    /**
     * Recopila los datos del formulario en un Map.
     */
    private static Map<String, Object> collectClienteData(VBox form) {
        Object[] fields = (Object[]) form.getUserData();
        TextField nombre = (TextField) fields[0];
        TextField apellidoP = (TextField) fields[1];
        TextField apellidoM = (TextField) fields[2];
        TextField rfc = (TextField) fields[3];
        TextField telefono = (TextField) fields[4];
        TextField correo = (TextField) fields[5];

        Map<String, Object> data = new HashMap<>();
        data.put("nombre", nombre.getText());
        data.put("apellidoP", apellidoP.getText());
        data.put("apellidoM", apellidoM.getText());
        data.put("rfc", rfc.getText());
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

