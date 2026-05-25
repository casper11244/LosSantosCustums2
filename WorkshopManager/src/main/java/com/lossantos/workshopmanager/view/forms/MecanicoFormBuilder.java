package com.lossantos.workshopmanager.view.forms;

import com.lossantos.workshopmanager.config.ApiResource;
import com.lossantos.workshopmanager.model.Models;
import com.lossantos.workshopmanager.service.ApiService;
import com.lossantos.workshopmanager.view.components.FormDialog;

import java.util.List;

/**
 * Formularios CRUD para Mecanico -> /api/mecanico
 *
 * POST/PATCH requieren: especialidad, idEmpleado.
 */
public final class MecanicoFormBuilder {

    private MecanicoFormBuilder() { }

    public static void showNewMecanicoDialog() {
        FormBuilder fb = buildForm(null);
        if (fb == null) {
            return;
        }
        new FormDialog("Registrar mecanico", fb.getNode(),
                () -> FormHelper.submit(fb,
                        () -> ApiService.create(ApiResource.MECANICO, fb.collect()),
                        "Mecanico registrado correctamente.")
        ).show();
    }

    public static void showEditMecanicoDialog(Models.Mecanico m) {
        FormBuilder fb = buildForm(m);
        if (fb == null) {
            return;
        }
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

    private static FormBuilder buildForm(Models.Mecanico m) {
        List<FormBuilder.FormOption> empleados = FormOptionLoader.empleados();
        if (empleados.isEmpty()) {
            return null;
        }
        FormBuilder fb = new FormBuilder();
        fb.choiceOptions("idEmpleado", "Empleado", empleados,
                FormOptionLoader.selectedId(m == null ? null : m.idEmpleado())).required();
        fb.text("especialidad", "Especialidad",
                m == null ? null : m.especialidad(), "Ej: Sistemas electricos").required();
        return fb;
    }
}
