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
 * Constructor de formularios para las <b>Citas</b> del taller.
 *
 * <p>Permite al recepcionista agendar una cita nueva o reprogramar/editar una
 * existente: vehiculo, fecha y hora, y estado de la cita.</p>
 *
 * <p><b>Nota:</b> mientras la API no este conectada, el guardado solo muestra
 * una confirmacion y notifica al bus de eventos.</p>
 *
 * @author Los Santos Customs - Equipo de Desarrollo
 * @version 1.0.0
 */
public final class CitaFormBuilder {

    /** Estados posibles de una cita (catalogo estado-cita). */
    private static final List<String> ESTADOS = List.of(
            "Programada", "Confirmada", "En Curso",
            "Completada", "Cancelada", "No Asistio");

    private CitaFormBuilder() {
        // Clase de utilidad, no instanciable
    }

    /**
     * Muestra el dialogo para agendar una cita nueva.
     */
    public static void showNewDialog() {
        VBox form = buildForm(null);

        FormDialog dialog = new FormDialog(
                "Agendar cita",
                form,
                () -> {
                    Map<String, Object> data = collectData(form);
                    Models.Cita result = ApiService.create(
                            ApiResource.CITA,
                            data,
                            Models.Cita.class);
                    if (result != null) {
                        Notifier.success("Cita agendada.");
                    } else {
                        Notifier.info("Modo solo interfaz",
                                "La cita se capturo correctamente. "
                                + "Se enviara al servidor cuando la API "
                                + "este conectada.");
                    }
                    ApiEventBus.getInstance().notifyChange();
                });
        dialog.show();
    }

    /**
     * Muestra el dialogo para editar o reprogramar una cita existente.
     *
     * @param cita cita a editar
     */
    public static void showEditDialog(Models.Cita cita) {
        VBox form = buildForm(cita);

        FormDialog dialog = new FormDialog(
                "Editar cita #" + cita.idCita(),
                form,
                () -> {
                    Map<String, Object> data = collectData(form);
                    ApiService.update(
                            ApiResource.CITA,
                            cita.idCita(),
                            data,
                            Models.Cita.class);
                    Notifier.info("Modo solo interfaz",
                            "Los cambios se guardaran cuando la API "
                            + "este conectada.");
                    ApiEventBus.getInstance().notifyChange();
                });
        dialog.show();
    }

    /**
     * Construye el formulario de captura de una cita.
     *
     * @param cita cita existente para precargar, o null si es nueva
     * @return contenedor con los campos del formulario
     */
    private static VBox buildForm(Models.Cita cita) {
        VBox form = new VBox(14);
        form.setPadding(new Insets(20, 24, 12, 24));

        // Vehiculo de la cita
        List<Models.Vehiculo> vehiculos = ApiService.vehiculos();
        ComboBox<Models.Vehiculo> vehiculoCombo =
                FormFields.comboBox(vehiculos, null);
        vehiculoCombo.setConverter(vehiculoConverter());
        if (cita != null) {
            vehiculos.stream()
                    .filter(v -> v.idVehiculo() == cita.idVehiculo())
                    .findFirst()
                    .ifPresent(v ->
                            vehiculoCombo.getSelectionModel().select(v));
        }

        TextField fechaHora = FormFields.textField(
                "Fecha y hora", "Ej: 2026-06-20 09:00",
                cita != null ? cita.fechaHora() : null);

        // Estado de la cita
        ComboBox<String> estadoCombo = FormFields.comboBox(
                ESTADOS, cita != null ? cita.estadoCita() : "Programada");

        TextField motivo = FormFields.textField(
                "Motivo de cancelacion", "Solo si se cancela la cita",
                cita != null ? cita.motivoCancelacion() : null);

        form.setUserData(new Object[]{
                vehiculoCombo, fechaHora, estadoCombo, motivo});

        FormFields.addField(form, "Vehiculo:", vehiculoCombo);
        FormFields.addField(form, "Fecha y hora:", fechaHora);
        FormFields.addField(form, "Estado de la cita:", estadoCombo);
        FormFields.addField(form, "Motivo de cancelacion:", motivo);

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
        ComboBox<Models.Vehiculo> vehiculoCombo =
                (ComboBox<Models.Vehiculo>) f[0];
        TextField fechaHora = (TextField) f[1];
        ComboBox<String> estadoCombo = (ComboBox<String>) f[2];
        TextField motivo = (TextField) f[3];

        Map<String, Object> data = new HashMap<>();
        Models.Vehiculo vehiculo =
                vehiculoCombo.getSelectionModel().getSelectedItem();
        data.put("idVehiculo",
                vehiculo != null ? vehiculo.idVehiculo() : null);
        data.put("fechaHora", fechaHora.getText());
        data.put("estadoCita",
                estadoCombo.getSelectionModel().getSelectedItem());
        data.put("motivoCancelacion",
                motivo.getText() == null || motivo.getText().isBlank()
                        ? null : motivo.getText());
        return data;
    }

    /**
     * @return convertidor que muestra una descripcion legible del vehiculo
     */
    private static javafx.util.StringConverter<Models.Vehiculo>
            vehiculoConverter() {
        return new javafx.util.StringConverter<>() {
            @Override
            public String toString(Models.Vehiculo v) {
                return v == null ? ""
                        : v.descripcion() + " - " + v.placas()
                        + " (" + v.clienteNombre() + ")";
            }

            @Override
            public Models.Vehiculo fromString(String string) {
                return null;
            }
        };
    }
}
