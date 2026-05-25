package com.lossantos.receptionist.view.forms;

import com.lossantos.receptionist.config.ApiResource;
import com.lossantos.receptionist.model.Models;
import com.lossantos.receptionist.service.ApiService;
import com.lossantos.receptionist.util.ApiEventBus;
import com.lossantos.receptionist.view.components.FormDialog;
import com.lossantos.receptionist.view.components.FormFields;
import com.lossantos.receptionist.view.components.Notifier;
import javafx.geometry.Insets;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Constructor de formularios para los <b>Vehiculos</b> de los clientes. */
public final class VehiculoFormBuilder {

    private VehiculoFormBuilder() { }

    public static void showNewDialog() {
        VBox form = buildForm(null);
        FormDialog dialog = new FormDialog("Registrar vehiculo", form, () -> {
            try {
                ApiService.create(
                        ApiResource.VEHICULO, collectData(form), Models.Vehiculo.class);
                Notifier.success("Vehiculo registrado.");
                ApiEventBus.getInstance().notifyChange();
                return true;
            } catch (RuntimeException ex) {
                Notifier.error(ex.getMessage());
                return false;
            }
        });
        dialog.show();
    }

    public static void showEditDialog(Models.Vehiculo vehiculo) {
        VBox form = buildForm(vehiculo);
        FormDialog dialog = new FormDialog("Editar vehiculo #" + vehiculo.idVehiculo(), form, () -> {
            try {
                ApiService.update(ApiResource.VEHICULO, vehiculo.idVehiculo(),
                        collectData(form), Models.Vehiculo.class);
                Notifier.success("Vehiculo actualizado.");
                ApiEventBus.getInstance().notifyChange();
                return true;
            } catch (RuntimeException ex) {
                Notifier.error(ex.getMessage());
                return false;
            }
        });
        dialog.show();
    }

    private static VBox buildForm(Models.Vehiculo vehiculo) {
        VBox form = new VBox(14);
        form.setPadding(new Insets(20, 24, 12, 24));

        List<Models.Cliente> clientes = ApiService.clientes();
        ComboBox<Models.Cliente> clienteCombo = FormFields.comboBox(clientes, null);
        clienteCombo.setConverter(clienteConverter());
        if (vehiculo != null) {
            clientes.stream().filter(c -> c.idCliente() == vehiculo.idCliente())
                    .findFirst().ifPresent(c -> clienteCombo.getSelectionModel().select(c));
        }

        List<Models.Modelo> modelos = ApiService.modelos();
        ComboBox<Models.Modelo> modeloCombo = FormFields.comboBox(modelos, null);
        modeloCombo.setConverter(modeloConverter());

        TextField idVersionManual = FormFields.textField("ID version modelo", "Ej: 3", null);
        TextField placas = FormFields.textField("Placas", "Ej: ABC1234",
                vehiculo != null ? vehiculo.placas() : null);
        TextField anio = FormFields.textField("Anio", "Ej: 2023",
                vehiculo != null ? String.valueOf(vehiculo.anio()) : null);
        TextField color = FormFields.textField("Color", "Ej: Rojo",
                vehiculo != null ? vehiculo.color() : null);
        TextField kilometraje = FormFields.textField("Kilometraje", "Ej: 15000",
                vehiculo != null ? String.valueOf(vehiculo.kilometraje()) : null);

        form.setUserData(new Object[]{clienteCombo, modeloCombo, idVersionManual, placas, anio, color, kilometraje});

        FormFields.addField(form, "Cliente propietario:", clienteCombo);
        FormFields.addField(form, "Modelo / version del catalogo:", modeloCombo);
        FormFields.addField(form, "ID version modelo manual:", idVersionManual);
        FormFields.addField(form, "Placas:", placas);
        FormFields.addField(form, "Anio:", anio);
        FormFields.addField(form, "Color:", color);
        FormFields.addField(form, "Kilometraje:", kilometraje);
        return form;
    }

    @SuppressWarnings("unchecked")
    private static Map<String, Object> collectData(VBox form) {
        Object[] f = (Object[]) form.getUserData();
        ComboBox<Models.Cliente> clienteCombo = (ComboBox<Models.Cliente>) f[0];
        ComboBox<Models.Modelo> modeloCombo = (ComboBox<Models.Modelo>) f[1];
        TextField idVersionManual = (TextField) f[2];
        TextField placas = (TextField) f[3];
        TextField anio = (TextField) f[4];
        TextField color = (TextField) f[5];
        TextField kilometraje = (TextField) f[6];

        Models.Cliente cliente = clienteCombo.getSelectionModel().getSelectedItem();
        Models.Modelo modelo = modeloCombo.getSelectionModel().getSelectedItem();
        Integer idVersion = modelo != null ? modelo.idModelo() : parseInt(idVersionManual.getText());

        Map<String, Object> data = new HashMap<>();
        data.put("idCliente", cliente != null ? cliente.idCliente() : null);
        data.put("idVersion", idVersion);
        data.put("placas", text(placas));
        data.put("anio", parseInt(anio.getText()));
        data.put("color", text(color));
        data.put("kilometraje", parseInt(kilometraje.getText()));
        return data;
    }

    private static String text(TextField field) {
        return field.getText() == null ? "" : field.getText().trim();
    }

    private static Integer parseInt(String value) {
        try { return Integer.parseInt(value.trim()); }
        catch (Exception ex) { return null; }
    }

    private static javafx.util.StringConverter<Models.Cliente> clienteConverter() {
        return new javafx.util.StringConverter<>() {
            @Override public String toString(Models.Cliente c) {
                return c == null ? "" : c.nombreCompleto();
            }
            @Override public Models.Cliente fromString(String string) { return null; }
        };
    }

    private static javafx.util.StringConverter<Models.Modelo> modeloConverter() {
        return new javafx.util.StringConverter<>() {
            @Override public String toString(Models.Modelo m) {
                return m == null ? "" : "#" + m.idModelo() + " - " + m.descripcion();
            }
            @Override public Models.Modelo fromString(String string) { return null; }
        };
    }
}
