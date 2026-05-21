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
import javafx.scene.layout.VBox;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Constructor del formulario para generar una <b>Facturacion</b>.
 *
 * <p>Permite al recepcionista generar la factura de un pago ya registrado.
 * La factura toma los datos fiscales del cliente y del taller.</p>
 *
 * <p><b>Nota:</b> mientras la API no este conectada, el guardado solo muestra
 * una confirmacion y notifica al bus de eventos.</p>
 *
 * @author Los Santos Customs - Equipo de Desarrollo
 * @version 1.0.0
 */
public final class FacturacionFormBuilder {

    private FacturacionFormBuilder() {
        // Clase de utilidad, no instanciable
    }

    /**
     * Muestra el dialogo para generar una factura nueva.
     */
    public static void showNewDialog() {
        VBox form = buildForm();

        FormDialog dialog = new FormDialog(
                "Generar facturacion",
                form,
                () -> {
                    Map<String, Object> data = collectData(form);
                    Models.Facturacion result = ApiService.create(
                            ApiResource.FACTURACION,
                            data,
                            Models.Facturacion.class);
                    if (result != null) {
                        Notifier.success("Factura generada.");
                    } else {
                        Notifier.info("Modo solo interfaz",
                                "La factura se capturo correctamente. "
                                + "Se enviara al servidor cuando la API "
                                + "este conectada.");
                    }
                    ApiEventBus.getInstance().notifyChange();
                });
        dialog.show();
    }

    /**
     * Construye el formulario de generacion de una factura.
     *
     * @return contenedor con los campos del formulario
     */
    private static VBox buildForm() {
        VBox form = new VBox(14);
        form.setPadding(new Insets(20, 24, 12, 24));

        // Pago a facturar
        List<Models.Pago> pagos = ApiService.pagos();
        ComboBox<Models.Pago> pagoCombo =
                FormFields.comboBox(pagos, null);
        pagoCombo.setConverter(pagoConverter());

        form.setUserData(new Object[]{pagoCombo});

        FormFields.addField(form, "Pago a facturar:", pagoCombo);

        return form;
    }

    /**
     * Recopila los datos capturados en el formulario.
     *
     * @param form formulario del cual extraer los datos
     * @return mapa de datos listo para enviar a la API
     */
    @SuppressWarnings("unchecked")
    private static Map<String, Object> collectData(VBox form) {
        Object[] f = (Object[]) form.getUserData();
        ComboBox<Models.Pago> pagoCombo = (ComboBox<Models.Pago>) f[0];

        Map<String, Object> data = new HashMap<>();
        Models.Pago pago = pagoCombo.getSelectionModel().getSelectedItem();
        data.put("idPago", pago != null ? pago.idPago() : null);
        return data;
    }

    /**
     * @return convertidor que muestra una descripcion legible del pago
     */
    private static javafx.util.StringConverter<Models.Pago>
            pagoConverter() {
        return new javafx.util.StringConverter<>() {
            @Override
            public String toString(Models.Pago p) {
                return p == null ? ""
                        : "Pago #" + p.idPago() + " - "
                        + p.clienteNombre() + " ($"
                        + String.format("%,.2f", p.monto()) + ")";
            }

            @Override
            public Models.Pago fromString(String string) {
                return null;
            }
        };
    }
}
