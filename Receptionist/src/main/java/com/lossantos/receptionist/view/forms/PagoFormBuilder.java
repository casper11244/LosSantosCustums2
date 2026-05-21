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

/**
 * Constructor de formularios para los <b>Pagos</b> de los servicios.
 *
 * <p>Permite al recepcionista registrar un pago o abono a un servicio:
 * servicio, tipo de pago, metodo, monto y referencia.</p>
 *
 * <p><b>Nota:</b> mientras la API no este conectada, el guardado solo muestra
 * una confirmacion y notifica al bus de eventos.</p>
 *
 * @author Los Santos Customs - Equipo de Desarrollo
 * @version 1.0.0
 */
public final class PagoFormBuilder {

    /** Tipos de pago (catalogo tipo-pago). */
    private static final List<String> TIPOS = List.of(
            "Contado", "Abono", "Credito", "Meses Sin Intereses");

    /** Metodos de pago (catalogo metodo). */
    private static final List<String> METODOS = List.of(
            "Efectivo", "Tarjeta Debito", "Tarjeta Credito",
            "Transferencia", "Cheque");

    /** Estados de pago (catalogo estado-pago). */
    private static final List<String> ESTADOS = List.of(
            "Pendiente", "Pagado", "Vencido", "Cancelado", "Reembolsado");

    private PagoFormBuilder() {
        // Clase de utilidad, no instanciable
    }

    /**
     * Muestra el dialogo para registrar un pago nuevo.
     */
    public static void showNewDialog() {
        VBox form = buildForm(null);

        FormDialog dialog = new FormDialog(
                "Registrar pago",
                form,
                () -> {
                    Map<String, Object> data = collectData(form);
                    Models.Pago result = ApiService.create(
                            ApiResource.PAGO,
                            data,
                            Models.Pago.class);
                    if (result != null) {
                        Notifier.success("Pago registrado.");
                    } else {
                        Notifier.info("Modo solo interfaz",
                                "El pago se capturo correctamente. "
                                + "Se enviara al servidor cuando la API "
                                + "este conectada.");
                    }
                    ApiEventBus.getInstance().notifyChange();
                });
        dialog.show();
    }

    /**
     * Muestra el dialogo para editar un pago existente.
     *
     * @param pago pago a editar
     */
    public static void showEditDialog(Models.Pago pago) {
        VBox form = buildForm(pago);

        FormDialog dialog = new FormDialog(
                "Editar pago #" + pago.idPago(),
                form,
                () -> {
                    Map<String, Object> data = collectData(form);
                    ApiService.update(
                            ApiResource.PAGO,
                            pago.idPago(),
                            data,
                            Models.Pago.class);
                    Notifier.info("Modo solo interfaz",
                            "Los cambios se guardaran cuando la API "
                            + "este conectada.");
                    ApiEventBus.getInstance().notifyChange();
                });
        dialog.show();
    }

    /**
     * Construye el formulario de captura de un pago.
     *
     * @param pago pago existente para precargar, o null si es nuevo
     * @return contenedor con los campos del formulario
     */
    private static VBox buildForm(Models.Pago pago) {
        VBox form = new VBox(14);
        form.setPadding(new Insets(20, 24, 12, 24));

        // Servicio al que se abona
        List<Models.Servicio> servicios = ApiService.servicios();
        ComboBox<Models.Servicio> servicioCombo =
                FormFields.comboBox(servicios, null);
        servicioCombo.setConverter(servicioConverter());
        if (pago != null) {
            servicios.stream()
                    .filter(s -> s.idServicio() == pago.idServicio())
                    .findFirst()
                    .ifPresent(s ->
                            servicioCombo.getSelectionModel().select(s));
        }

        ComboBox<String> tipoCombo = FormFields.comboBox(
                TIPOS, pago != null ? pago.tipoPago() : "Contado");

        ComboBox<String> metodoCombo = FormFields.comboBox(
                METODOS, pago != null ? pago.metodo() : "Efectivo");

        ComboBox<String> estadoCombo = FormFields.comboBox(
                ESTADOS, pago != null ? pago.estadoPago() : "Pendiente");

        TextField monto = FormFields.textField(
                "Monto", "Ej: 3500.00",
                pago != null ? String.valueOf(pago.monto()) : null);

        TextField referencia = FormFields.textField(
                "Referencia", "Ej: PAGO-COMPLETO-001",
                pago != null ? pago.referencia() : null);

        form.setUserData(new Object[]{
                servicioCombo, tipoCombo, metodoCombo,
                estadoCombo, monto, referencia});

        FormFields.addField(form, "Servicio:", servicioCombo);
        FormFields.addField(form, "Tipo de pago:", tipoCombo);
        FormFields.addField(form, "Metodo de pago:", metodoCombo);
        FormFields.addField(form, "Estado del pago:", estadoCombo);
        FormFields.addField(form, "Monto ($):", monto);
        FormFields.addField(form, "Referencia:", referencia);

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
        ComboBox<Models.Servicio> servicioCombo =
                (ComboBox<Models.Servicio>) f[0];
        ComboBox<String> tipoCombo = (ComboBox<String>) f[1];
        ComboBox<String> metodoCombo = (ComboBox<String>) f[2];
        ComboBox<String> estadoCombo = (ComboBox<String>) f[3];
        TextField monto = (TextField) f[4];
        TextField referencia = (TextField) f[5];

        Map<String, Object> data = new HashMap<>();
        Models.Servicio servicio =
                servicioCombo.getSelectionModel().getSelectedItem();
        data.put("idServicio",
                servicio != null ? servicio.idServicio() : null);
        data.put("tipoPago",
                tipoCombo.getSelectionModel().getSelectedItem());
        data.put("metodo",
                metodoCombo.getSelectionModel().getSelectedItem());
        data.put("estadoPago",
                estadoCombo.getSelectionModel().getSelectedItem());
        data.put("monto", parseDouble(monto.getText()));
        data.put("referencia", referencia.getText());
        return data;
    }

    /**
     * Convierte texto a double de forma segura.
     *
     * @param value texto a convertir
     * @return valor numerico, o 0 si el texto no es valido
     */
    private static double parseDouble(String value) {
        try {
            return Double.parseDouble(value.trim());
        } catch (NumberFormatException | NullPointerException ex) {
            return 0.0;
        }
    }

    /**
     * @return convertidor que muestra una descripcion legible del servicio
     */
    private static javafx.util.StringConverter<Models.Servicio>
            servicioConverter() {
        return new javafx.util.StringConverter<>() {
            @Override
            public String toString(Models.Servicio s) {
                return s == null ? ""
                        : "#" + s.idServicio() + " - " + s.tipoServicio()
                        + " (" + s.clienteNombre() + ")";
            }

            @Override
            public Models.Servicio fromString(String string) {
                return null;
            }
        };
    }
}
