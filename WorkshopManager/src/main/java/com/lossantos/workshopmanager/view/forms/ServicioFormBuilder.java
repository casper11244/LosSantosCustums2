package com.lossantos.workshopmanager.view.forms;

import com.lossantos.workshopmanager.config.ApiResource;
import com.lossantos.workshopmanager.model.Models;
import com.lossantos.workshopmanager.service.ApiService;
import com.lossantos.workshopmanager.view.components.FormDialog;

/**
 * Formularios CRUD para Servicio -> /api/servicio
 *
 * POST requiere: idCita, idTipoServicio, idMecanico, idEstadoServicio,
 * precioAplicado, fechaRegistro, fechaEntrega, observaciones, idTaller.
 */
public final class ServicioFormBuilder {

    private ServicioFormBuilder() { }

    public static void showNewServicioDialog() {
        FormBuilder fb = form(null);
        new FormDialog("Crear orden de servicio", fb.getNode(),
                () -> FormHelper.submit(fb,
                        () -> ApiService.create(ApiResource.SERVICIO, fb.collect()),
                        "Servicio creado correctamente.")
        ).show();
    }

    public static void showEditServicioDialog(Models.Servicio s) {
        FormBuilder fb = form(s);
        new FormDialog("Editar servicio #" + s.idServicio(), fb.getNode(),
                () -> FormHelper.submit(fb,
                        () -> ApiService.update(ApiResource.SERVICIO, s.idServicio(), fb.collect()),
                        "Servicio actualizado correctamente.")
        ).show();
    }

    public static void deleteServicio(Models.Servicio s) {
        FormHelper.delete("el servicio #" + s.idServicio(),
                () -> ApiService.delete(ApiResource.SERVICIO, s.idServicio()));
    }

    private static FormBuilder form(Models.Servicio s) {
        FormBuilder fb = new FormBuilder();
        fb.integer("idCita", "ID Cita",
                s == null ? null : s.idCita(), "Ej: 1").required();
        fb.integer("idTipoServicio", "ID Tipo de servicio",
                s == null ? null : s.idTipoServicio(), "Ej: 2").required();
        fb.integer("idMecanico", "ID Mecanico",
                s == null ? null : s.idMecanico(), "Ej: 1").required();
        fb.integer("idEstadoServicio", "ID Estado del servicio",
                s == null ? 1 : FormBuilder.coalesce(s.idEstadoServicio(), 1), "Ej: 1").required();
        fb.decimal("precioAplicado", "Precio aplicado",
                s == null ? null : s.precioAplicado(), "Ej: 1500.00").required();
        fb.dateTime("fechaRegistro", "Fecha de registro",
                s == null ? null : s.fechaRegistro());
        fb.dateTime("fechaEntrega", "Fecha de entrega (opcional)",
                s == null ? null : s.fechaEntrega());
        fb.integer("idTaller", "ID Taller",
                s == null ? 1 : FormBuilder.coalesce(s.idTaller(), 1), "Ej: 1").required();
        fb.multiline("observaciones", "Observaciones",
                s == null ? null : s.observaciones(), "Detalles del trabajo realizado");
        return fb;
    }
}
