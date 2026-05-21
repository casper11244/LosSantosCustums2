package com.lossantos.mechanic.view.forms;

import com.lossantos.mechanic.config.ApiResource;
import com.lossantos.mechanic.model.Models;
import com.lossantos.mechanic.service.ApiService;
import com.lossantos.mechanic.util.ApiEventBus;
import com.lossantos.mechanic.view.components.FormDialog;
import com.lossantos.mechanic.view.components.FormFields;
import com.lossantos.mechanic.view.components.Notifier;
import javafx.geometry.Insets;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Constructor de formularios para el <b>Detalle de Servicio</b> (mano de obra).
 *
 * <p>Permite al mecanico registrar el trabajo realizado: concepto, precio por
 * hora, tiempo invertido y el subtotal. Sigue el patron FormBuilder descrito
 * en la guia de arquitectura.</p>
 *
 * <p><b>Nota:</b> mientras la API no este conectada, el guardado solo muestra
 * una confirmacion y notifica al bus de eventos.</p>
 *
 * @author Los Santos Customs - Equipo de Desarrollo
 * @version 1.0.0
 */
public final class DetalleServicioFormBuilder {

    private DetalleServicioFormBuilder() {
        // Clase de utilidad, no instanciable
    }

    /**
     * Muestra el dialogo para registrar una nueva linea de mano de obra.
     */
    public static void showNewDialog() {
        VBox form = buildForm(null);

        FormDialog dialog = new FormDialog(
                "Registrar mano de obra",
                form,
                () -> {
                    Map<String, Object> data = collectData(form);
                    Models.DetalleServicio result = ApiService.create(
                            ApiResource.DETALLE_SERVICIO,
                            data,
                            Models.DetalleServicio.class);
                    // La API aun no esta conectada: result sera null.
                    if (result != null) {
                        Notifier.success("Mano de obra registrada.");
                    } else {
                        Notifier.info("Modo solo interfaz",
                                "El registro se capturo correctamente. "
                                + "Se enviara al servidor cuando la API "
                                + "este conectada.");
                    }
                    ApiEventBus.getInstance().notifyChange();
                });
        dialog.show();
    }

    /**
     * Muestra el dialogo para editar una linea de mano de obra existente.
     *
     * @param detalle detalle de servicio a editar
     */
    public static void showEditDialog(Models.DetalleServicio detalle) {
        VBox form = buildForm(detalle);

        FormDialog dialog = new FormDialog(
                "Editar mano de obra #" + detalle.idDetalleServicio(),
                form,
                () -> {
                    Map<String, Object> data = collectData(form);
                    ApiService.update(
                            ApiResource.DETALLE_SERVICIO,
                            detalle.idDetalleServicio(),
                            data,
                            Models.DetalleServicio.class);
                    Notifier.info("Modo solo interfaz",
                            "Los cambios se guardaran cuando la API "
                            + "este conectada.");
                    ApiEventBus.getInstance().notifyChange();
                });
        dialog.show();
    }

    /**
     * Construye el formulario de captura de mano de obra.
     *
     * @param detalle detalle existente para precargar, o null si es nuevo
     * @return contenedor VBox con los campos del formulario
     */
    private static VBox buildForm(Models.DetalleServicio detalle) {
        VBox form = new VBox(14);
        form.setPadding(new Insets(20, 24, 12, 24));

        // Servicio asociado (de los servicios del mecanico)
        List<Models.Servicio> servicios = ApiService.misServicios();
        ComboBox<Models.Servicio> servicioCombo =
                FormFields.comboBox(servicios, null);
        servicioCombo.setConverter(servicioConverter());
        if (detalle != null) {
            servicios.stream()
                    .filter(s -> s.idServicio() == detalle.idServicio())
                    .findFirst()
                    .ifPresent(s ->
                            servicioCombo.getSelectionModel().select(s));
        }

        TextField concepto = FormFields.textField(
                "Concepto", "Ej: Cambio de aceite sintetico",
                detalle != null ? detalle.concepto() : null);

        TextField precioUnitario = FormFields.textField(
                "Precio por hora", "Ej: 850.00",
                detalle != null
                        ? String.valueOf(detalle.precioUnitario()) : null);

        TextField tiempoHoras = FormFields.textField(
                "Tiempo (horas)", "Ej: 1.5",
                detalle != null
                        ? String.valueOf(detalle.tiempoHoras()) : null);

        TextField subtotal = FormFields.textField(
                "Subtotal", "Ej: 1275.00",
                detalle != null
                        ? String.valueOf(detalle.subtotal()) : null);

        // Guarda referencias para recuperarlas al confirmar
        form.setUserData(new Object[]{
                servicioCombo, concepto, precioUnitario,
                tiempoHoras, subtotal});

        FormFields.addField(form, "Servicio asociado:", servicioCombo);
        FormFields.addField(form, "Concepto del trabajo:", concepto);
        FormFields.addField(form, "Precio por hora ($):", precioUnitario);
        FormFields.addField(form, "Tiempo invertido (horas):", tiempoHoras);
        FormFields.addField(form, "Subtotal ($):", subtotal);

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
        Object[] fields = (Object[]) form.getUserData();
        ComboBox<Models.Servicio> servicioCombo =
                (ComboBox<Models.Servicio>) fields[0];
        TextField concepto = (TextField) fields[1];
        TextField precioUnitario = (TextField) fields[2];
        TextField tiempoHoras = (TextField) fields[3];
        TextField subtotal = (TextField) fields[4];

        Map<String, Object> data = new HashMap<>();
        Models.Servicio servicio =
                servicioCombo.getSelectionModel().getSelectedItem();
        data.put("idServicio",
                servicio != null ? servicio.idServicio() : null);
        data.put("concepto", concepto.getText());
        data.put("precioUnitario", parseDouble(precioUnitario.getText()));
        data.put("tiempoHoras", parseDouble(tiempoHoras.getText()));
        data.put("subtotal", parseDouble(subtotal.getText()));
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
                        : "#" + s.idServicio() + " - "
                        + s.tipoServicio() + " ("
                        + s.vehiculoDescripcion() + ")";
            }

            @Override
            public Models.Servicio fromString(String string) {
                return null;
            }
        };
    }
}
