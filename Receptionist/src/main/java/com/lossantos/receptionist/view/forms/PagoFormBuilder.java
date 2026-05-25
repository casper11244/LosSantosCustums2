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

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Constructor de formularios para los <b>Pagos</b> de los servicios. */
public final class PagoFormBuilder {

    private PagoFormBuilder() { }

    public static void showNewDialog() {
        VBox form = buildForm(null);
        FormDialog dialog = new FormDialog("Registrar pago", form, () -> {
            try {
                ApiService.create(ApiResource.PAGO,
                        collectData(form), Models.Pago.class);
                Notifier.success("Pago registrado.");
                ApiEventBus.getInstance().notifyChange();
                return true;
            } catch (RuntimeException ex) {
                Notifier.error(ex.getMessage());
                return false;
            }
        });
        dialog.show();
    }

    public static void showEditDialog(Models.Pago pago) {
        VBox form = buildForm(pago);
        FormDialog dialog = new FormDialog("Editar pago #" + pago.idPago(), form, () -> {
            try {
                ApiService.update(ApiResource.PAGO, pago.idPago(),
                        collectData(form), Models.Pago.class);
                Notifier.success("Pago actualizado.");
                ApiEventBus.getInstance().notifyChange();
                return true;
            } catch (RuntimeException ex) {
                Notifier.error(ex.getMessage());
                return false;
            }
        });
        dialog.show();
    }

    private static VBox buildForm(Models.Pago pago) {
        VBox form = new VBox(14);
        form.setPadding(new Insets(20, 24, 12, 24));

        List<Models.Servicio> servicios = ApiService.servicios();
        ComboBox<Models.Servicio> servicioCombo = FormFields.comboBox(servicios, null);
        servicioCombo.setConverter(servicioConverter());
        if (pago != null) {
            servicios.stream().filter(s -> s.idServicio() == pago.idServicio())
                    .findFirst().ifPresent(s -> servicioCombo.getSelectionModel().select(s));
        }

        TextField idTipoPago = FormFields.textField("ID tipo pago", "Ej: 1", "1");
        TextField idEstadoPago = FormFields.textField("ID estado pago", "Ej: 1", "1");
        TextField idMetodo = FormFields.textField("ID metodo", "Ej: 2", "2");
        TextField monto = FormFields.textField("Monto", "Ej: 1500.00",
                pago != null ? String.valueOf(pago.monto()) : null);
        TextField fecha = FormFields.textField("Fecha", "Ej: 2025-06-15T11:00:00",
                LocalDateTime.now().withNano(0).toString());
        TextField referencia = FormFields.textField("Referencia", "Ej: PAGO-001",
                pago != null ? pago.referencia() : null);

        form.setUserData(new Object[]{servicioCombo, idTipoPago, idEstadoPago, idMetodo,
                monto, fecha, referencia});

        FormFields.addField(form, "Servicio:", servicioCombo);
        FormFields.addField(form, "ID tipo pago:", idTipoPago);
        FormFields.addField(form, "ID estado pago:", idEstadoPago);
        FormFields.addField(form, "ID metodo:", idMetodo);
        FormFields.addField(form, "Monto ($):", monto);
        FormFields.addField(form, "Fecha:", fecha);
        FormFields.addField(form, "Referencia:", referencia);
        return form;
    }

    @SuppressWarnings("unchecked")
    private static Map<String, Object> collectData(VBox form) {
        Object[] f = (Object[]) form.getUserData();
        ComboBox<Models.Servicio> servicioCombo = (ComboBox<Models.Servicio>) f[0];
        TextField idTipoPago = (TextField) f[1];
        TextField idEstadoPago = (TextField) f[2];
        TextField idMetodo = (TextField) f[3];
        TextField monto = (TextField) f[4];
        TextField fecha = (TextField) f[5];
        TextField referencia = (TextField) f[6];

        Models.Servicio servicio = servicioCombo.getSelectionModel().getSelectedItem();
        Map<String, Object> data = new HashMap<>();
        data.put("idServicio", servicio != null ? servicio.idServicio() : null);
        data.put("idTipoPago", parseInt(idTipoPago.getText()));
        data.put("idEstadoPago", parseInt(idEstadoPago.getText()));
        data.put("idMetodo", parseInt(idMetodo.getText()));
        data.put("monto", parseDouble(monto.getText()));
        data.put("fecha", text(fecha));
        data.put("referencia", text(referencia));
        return data;
    }

    private static String text(TextField field) {
        return field.getText() == null ? "" : field.getText().trim();
    }

    private static Integer parseInt(String value) {
        try { return Integer.parseInt(value.trim()); }
        catch (Exception ex) { return null; }
    }

    private static Double parseDouble(String value) {
        try { return Double.parseDouble(value.trim()); }
        catch (Exception ex) { return 0.0; }
    }

    private static javafx.util.StringConverter<Models.Servicio> servicioConverter() {
        return new javafx.util.StringConverter<>() {
            @Override public String toString(Models.Servicio s) {
                return s == null ? "" : "#" + s.idServicio() + " - " + s.tipoServicio()
                        + " (" + s.clienteNombre() + ")";
            }
            @Override public Models.Servicio fromString(String string) { return null; }
        };
    }
}
