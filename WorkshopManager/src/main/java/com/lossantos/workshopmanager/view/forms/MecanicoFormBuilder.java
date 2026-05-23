package com.lossantos.workshopmanager.view.forms;

import com.lossantos.workshopmanager.config.ApiResource;
import com.lossantos.workshopmanager.model.Models;
import com.lossantos.workshopmanager.service.ApiService;
import com.lossantos.workshopmanager.view.components.FormDialog;

/**
 * Formularios CRUD para Mecanico -> /api/mecanico
 *
 * POST/PATCH requieren: especialidad, idEmpleado.
 */
public final class MecanicoFormBuilder {

    private MecanicoFormBuilder() { }

    public static void showNewMecanicoDialog() {
        FormBuilder fb = form(null);
        new FormDialog("Registrar mecanico", fb.getNode(),
                () -> FormHelper.submit(fb,
                        () -> ApiService.create(ApiResource.MECANICO, fb.collect()),
                        "Mecanico registrado correctamente.")
        ).show();
    }

    public static void showEditMecanicoDialog(Models.Mecanico m) {
        FormBuilder fb = form(m);
        new FormDialog("Editar mecanico #" + m.idMecanico(), fb.getNode(),
                () -> FormHelper.submit(fb,
                        () -> ApiService.update(ApiResource.MECANICO, m.idMecanico(), fb.collect()),
                        "Mecanico actualizado correctamente.")
        ).show();
    }

    public static void deleteMecanico(Models.Mecanico m) {
        FormHelper.delete("el mecanico #" + m.idMecanico(),
                () -> ApiService.delete(ApiResource.MECANICO, m.idMecanico()));
    }

    private static FormBuilder form(Models.Mecanico m) {
        FormBuilder fb = new FormBuilder();
        fb.integer("idEmpleado", "ID Empleado",
                m == null ? null : m.idEmpleado(), "Ej: 3").required();
        fb.text("especialidad", "Especialidad",
                m == null ? null : m.especialidad(), "Ej: Sistemas electricos").required();
        return fb;
    }
}
