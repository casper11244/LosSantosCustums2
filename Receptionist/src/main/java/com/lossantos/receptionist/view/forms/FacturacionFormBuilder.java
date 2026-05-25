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

        List<Models.Cliente> clientes = ApiService.clientes();
        ComboBox<Models.Cliente> clienteCombo = FormFields.comboBox(clientes, null);
        clienteCombo.setConverter(clienteConverter());

        List<Models.CatalogoItem> talleres = ApiService.catalogoTalleres();
        ComboBox<Models.CatalogoItem> tallerCombo = FormFields.comboBox(talleres, null);
        seleccionarCatalogo(tallerCombo, talleres, 1);

        form.setUserData(new Object[]{pagoCombo, clienteCombo, tallerCombo});

        FormFields.addField(form, "Pago a facturar:", pagoCombo);
        FormFields.addField(form, "Cliente:", clienteCombo);
        FormFields.addField(form, "Taller:", tallerCombo);
        return form;
    }

    @SuppressWarnings("unchecked")
    private static Map<String, Object> collectData(VBox form) {
        Object[] f = (Object[]) form.getUserData();
        ComboBox<Models.Pago> pagoCombo = (ComboBox<Models.Pago>) f[0];
        ComboBox<Models.Cliente> clienteCombo = (ComboBox<Models.Cliente>) f[1];
        ComboBox<Models.CatalogoItem> tallerCombo = (ComboBox<Models.CatalogoItem>) f[2];

        Models.Pago pago = pagoCombo.getSelectionModel().getSelectedItem();
        Models.Cliente cliente = clienteCombo.getSelectionModel().getSelectedItem();
        Models.CatalogoItem taller = tallerCombo.getSelectionModel().getSelectedItem();
        Map<String, Object> data = new HashMap<>();
        data.put("idPago", pago != null ? pago.idPago() : null);
        data.put("idCliente", cliente != null ? cliente.idCliente() : null);
        data.put("idTaller", taller != null ? taller.id() : null);
        return data;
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

    private static javafx.util.StringConverter<Models.Cliente> clienteConverter() {
        return new javafx.util.StringConverter<>() {
            @Override public String toString(Models.Cliente c) {
                if (c == null) {
                    return "";
                }
                String nombre = c.nombreCompleto();
                return c.rfc() == null || c.rfc().isBlank()
                        ? nombre
                        : nombre + " — RFC " + c.rfc();
            }
            @Override public Models.Cliente fromString(String string) { return null; }
        };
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
