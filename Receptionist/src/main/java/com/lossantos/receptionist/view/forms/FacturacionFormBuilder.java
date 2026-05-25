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

/** Constructor del formulario para generar una <b>Facturacion</b>. */
public final class FacturacionFormBuilder {

    private FacturacionFormBuilder() { }

    public static void showNewDialog() {
        VBox form = buildForm();
        FormDialog dialog = new FormDialog("Generar facturacion", form, () -> {
            try {
                ApiService.create(ApiResource.FACTURACION,
                        collectData(form), Models.Facturacion.class);
                Notifier.success("Factura generada.");
                ApiEventBus.getInstance().notifyChange();
                return true;
            } catch (RuntimeException ex) {
                Notifier.error(ex.getMessage());
                return false;
            }
        });
        dialog.show();
    }

    private static VBox buildForm() {
        VBox form = new VBox(14);
        form.setPadding(new Insets(20, 24, 12, 24));

        List<Models.Pago> pagos = ApiService.pagos();
        ComboBox<Models.Pago> pagoCombo = FormFields.comboBox(pagos, null);
        pagoCombo.setConverter(pagoConverter());
        TextField idCliente = FormFields.textField("ID cliente", "Ej: 1", null);
        TextField idTaller = FormFields.textField("ID taller", "Ej: 1", "1");

        form.setUserData(new Object[]{pagoCombo, idCliente, idTaller});

        FormFields.addField(form, "Pago a facturar:", pagoCombo);
        FormFields.addField(form, "ID cliente:", idCliente);
        FormFields.addField(form, "ID taller:", idTaller);
        return form;
    }

    @SuppressWarnings("unchecked")
    private static Map<String, Object> collectData(VBox form) {
        Object[] f = (Object[]) form.getUserData();
        ComboBox<Models.Pago> pagoCombo = (ComboBox<Models.Pago>) f[0];
        TextField idCliente = (TextField) f[1];
        TextField idTaller = (TextField) f[2];

        Models.Pago pago = pagoCombo.getSelectionModel().getSelectedItem();
        Map<String, Object> data = new HashMap<>();
        data.put("idPago", pago != null ? pago.idPago() : null);
        data.put("idCliente", parseInt(idCliente.getText()));
        data.put("idTaller", parseInt(idTaller.getText()));
        return data;
    }

    private static Integer parseInt(String value) {
        try { return Integer.parseInt(value.trim()); }
        catch (Exception ex) { return null; }
    }

    private static javafx.util.StringConverter<Models.Pago> pagoConverter() {
        return new javafx.util.StringConverter<>() {
            @Override public String toString(Models.Pago p) {
                return p == null ? "" : "Pago #" + p.idPago() + " - "
                        + p.clienteNombre() + " ($" + String.format("%,.2f", p.monto()) + ")";
            }
            @Override public Models.Pago fromString(String string) { return null; }
        };
    }
}
