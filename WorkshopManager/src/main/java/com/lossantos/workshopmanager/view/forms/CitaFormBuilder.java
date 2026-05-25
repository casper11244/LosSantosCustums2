package com.lossantos.workshopmanager.view.forms;

import com.lossantos.workshopmanager.config.ApiResource;
import com.lossantos.workshopmanager.model.Models;
import com.lossantos.workshopmanager.service.ApiService;
import com.lossantos.workshopmanager.view.components.FormDialog;

import java.util.List;

/**
 * Formularios CRUD para Cita -> /api/cita
 *
 * POST requiere: idVehiculo, fechaHora, motivoCancelacion, idEstadoCita, idTaller.
 * PATCH acepta los mismos campos.
 */
public final class CitaFormBuilder {

    private CitaFormBuilder() { }

    public static void showNewCitaDialog() {
        FormBuilder fb = buildForm(null);
        if (fb == null) {
            return;
        }
        new FormDialog("Agendar nueva cita", fb.getNode(),
                () -> FormHelper.submit(fb,
                        () -> ApiService.create(ApiResource.CITA, fb.collect()),
                        "Cita agendada correctamente.")
        ).show();
    }

    public static void showEditCitaDialog(Models.Cita c) {
        FormBuilder fb = buildForm(c);
        if (fb == null) {
            return;
        }
        new FormDialog("Editar cita #" + c.idCita(), fb.getNode(),
                () -> FormHelper.submit(fb,
                        () -> ApiService.update(ApiResource.CITA, c.idCita(), fb.collect()),
                        "Cita actualizada correctamente.")
        ).show();
    }

    public static void deleteCita(Models.Cita c) {
        FormHelper.delete("la cita #" + c.idCita(),
                () -> ApiService.delete(ApiResource.CITA, c.idCita()));
    }

    private static FormBuilder buildForm(Models.Cita c) {
        List<FormBuilder.FormOption> vehiculos = FormOptionLoader.vehiculos();
        List<FormBuilder.FormOption> estados = FormOptionLoader.estadosCita();
        List<FormBuilder.FormOption> talleres = FormOptionLoader.talleres();
        if (vehiculos.isEmpty() || estados.isEmpty() || talleres.isEmpty()) {
            return null;
        }
        FormBuilder fb = new FormBuilder();
        fb.choiceOptions("idVehiculo", "Vehiculo", vehiculos,
                FormOptionLoader.selectedId(c == null ? null : c.idVehiculo())).required();
        fb.dateTime("fechaHora", "Fecha y hora",
                c == null ? null : c.fechaHora()).required();
        fb.choiceOptions("idEstadoCita", "Estado de cita", estados,
                FormOptionLoader.selectedId(c == null ? 1 : FormBuilder.coalesce(c.idEstadoCita(), 1)))
                .required();
        fb.choiceOptions("idTaller", "Taller", talleres,
                FormOptionLoader.selectedId(c == null ? 1 : c.idTaller())).required();
        fb.multiline("motivoCancelacion", "Motivo de cancelacion (opcional)",
                c == null ? null : c.motivoCancelacion(), "Solo si la cita fue cancelada");
        return fb;
    }
}
