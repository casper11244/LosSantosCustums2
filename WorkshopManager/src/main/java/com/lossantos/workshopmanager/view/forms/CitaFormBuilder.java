package com.lossantos.workshopmanager.view.forms;

import com.lossantos.workshopmanager.config.ApiResource;
import com.lossantos.workshopmanager.model.Models;
import com.lossantos.workshopmanager.service.ApiService;
import com.lossantos.workshopmanager.view.components.FormDialog;

/**
 * Formularios CRUD para Cita -> /api/cita
 *
 * POST requiere: idVehiculo, fechaHora, motivoCancelacion, idEstadoCita, idTaller.
 * PATCH acepta los mismos campos.
 */
public final class CitaFormBuilder {

    private CitaFormBuilder() { }

    public static void showNewCitaDialog() {
        FormBuilder fb = form(null);
        new FormDialog("Agendar nueva cita", fb.getNode(),
                () -> FormHelper.submit(fb,
                        () -> ApiService.create(ApiResource.CITA, fb.collect()),
                        "Cita agendada correctamente.")
        ).show();
    }

    public static void showEditCitaDialog(Models.Cita c) {
        FormBuilder fb = form(c);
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

    private static FormBuilder form(Models.Cita c) {
        FormBuilder fb = new FormBuilder();
        fb.integer("idVehiculo", "ID Vehiculo",
                c == null ? null : c.idVehiculo(), "Ej: 1").required();
        fb.dateTime("fechaHora", "Fecha y hora",
                c == null ? null : c.fechaHora()).required();
        fb.integer("idEstadoCita", "ID Estado de cita",
                c == null ? 1 : FormBuilder.coalesce(c.idEstadoCita(), 1), "Ej: 1").required();
        fb.integer("idTaller", "ID Taller",
                c == null ? 1 : c.idTaller(), "Ej: 1").required();
        fb.multiline("motivoCancelacion", "Motivo de cancelacion (opcional)",
                c == null ? null : c.motivoCancelacion(), "Solo si la cita fue cancelada");
        return fb;
    }
}
