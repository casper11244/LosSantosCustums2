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

        List<Models.CatalogoItem> tipos = ApiService.catalogoTiposPago();
        List<Models.CatalogoItem> estados = ApiService.catalogoEstadosPago();
        List<Models.CatalogoItem> metodos = ApiService.catalogoMetodosPago();

        ComboBox<Models.CatalogoItem> tipoCombo = FormFields.comboBox(tipos, null);
        ComboBox<Models.CatalogoItem> estadoCombo = FormFields.comboBox(estados, null);
        ComboBox<Models.CatalogoItem> metodoCombo = FormFields.comboBox(metodos, null);

        seleccionarCatalogo(tipoCombo, tipos, pago != null ? pago.idTipoPago() : null);
        seleccionarCatalogo(estadoCombo, estados, pago != null ? pago.idEstadoPago() : null);
        seleccionarCatalogo(metodoCombo, metodos, pago != null ? pago.idMetodo() : null);

        TextField monto = FormFields.textField("Monto", "Ej: 1500.00",
                pago != null ? String.valueOf(pago.monto()) : null);
        TextField fecha = FormFields.textField("Fecha", "Ej: 2025-06-15T11:00:00",
                LocalDateTime.now().withNano(0).toString());
        TextField referencia = FormFields.textField("Referencia", "Ej: PAGO-001",
                pago != null ? pago.referencia() : null);

        form.setUserData(new Object[]{
                servicioCombo, tipoCombo, estadoCombo, metodoCombo, monto, fecha, referencia});

        FormFields.addField(form, "Servicio:", servicioCombo);
        FormFields.addField(form, "Tipo de pago:", tipoCombo);
        FormFields.addField(form, "Estado del pago:", estadoCombo);
        FormFields.addField(form, "Metodo de pago:", metodoCombo);
        FormFields.addField(form, "Monto ($):", monto);
        FormFields.addField(form, "Fecha:", fecha);
        FormFields.addField(form, "Referencia:", referencia);
        return form;
    }

    private static void seleccionarCatalogo(
            ComboBox<Models.CatalogoItem> combo,
            List<Models.CatalogoItem> items,
            Integer id) {
        if (id == null || id <= 0) {
            return;
        }
        items.stream()
                .filter(c -> c.id() == id)
                .findFirst()
                .ifPresent(c -> combo.getSelectionModel().select(c));
    }

    @SuppressWarnings("unchecked")
    private static Map<String, Object> collectData(VBox form) {
        Object[] f = (Object[]) form.getUserData();
        ComboBox<Models.Servicio> servicioCombo = (ComboBox<Models.Servicio>) f[0];
        ComboBox<Models.CatalogoItem> tipoCombo = (ComboBox<Models.CatalogoItem>) f[1];
        ComboBox<Models.CatalogoItem> estadoCombo = (ComboBox<Models.CatalogoItem>) f[2];
        ComboBox<Models.CatalogoItem> metodoCombo = (ComboBox<Models.CatalogoItem>) f[3];
        TextField monto = (TextField) f[4];
        TextField fecha = (TextField) f[5];
        TextField referencia = (TextField) f[6];

        Models.Servicio servicio = servicioCombo.getSelectionModel().getSelectedItem();
        Models.CatalogoItem tipo = tipoCombo.getSelectionModel().getSelectedItem();
        Models.CatalogoItem estado = estadoCombo.getSelectionModel().getSelectedItem();
        Models.CatalogoItem metodo = metodoCombo.getSelectionModel().getSelectedItem();

        Map<String, Object> data = new HashMap<>();
        data.put("idServicio", servicio != null ? servicio.idServicio() : null);
        data.put("idTipoPago", tipo != null ? tipo.id() : null);
        data.put("idEstadoPago", estado != null ? estado.id() : null);
        data.put("idMetodo", metodo != null ? metodo.id() : null);
        data.put("monto", parseDouble(monto.getText()));
        data.put("fecha", text(fecha));
        data.put("referencia", text(referencia));
        return data;
    }

    private static String text(TextField field) {
        return field.getText() == null ? "" : field.getText().trim();
    }

    private static Double parseDouble(String value) {
        try {
            return Double.parseDouble(value.trim());
        } catch (Exception ex) {
            return 0.0;
        }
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
