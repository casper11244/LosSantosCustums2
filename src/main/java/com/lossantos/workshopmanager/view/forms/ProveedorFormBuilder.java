package com.lossantos.workshopmanager.view.forms;

import com.lossantos.workshopmanager.config.ApiResource;
import com.lossantos.workshopmanager.model.Models;
import com.lossantos.workshopmanager.service.ApiService;
import com.lossantos.workshopmanager.view.components.FormDialog;

import java.util.List;

/**
 * Formularios CRUD para Proveedor -> /api/proveedor
 *
 * POST/PATCH requieren: nombreEmpresa, contacto, telefono, email, idTaller.
 */
public final class ProveedorFormBuilder {

    private ProveedorFormBuilder() { }

    public static void showNewProveedorDialog() {
        FormBuilder fb = buildForm(null);
        if (fb == null) {
            return;
        }
        new FormDialog("Registrar nuevo proveedor", fb.getNode(),
                () -> FormHelper.submit(fb,
                        () -> ApiService.create(ApiResource.PROVEEDOR, fb.collect()),
                        "Proveedor registrado correctamente.")
        ).show();
    }

    public static void showEditProveedorDialog(Models.Proveedor p) {
        FormBuilder fb = buildForm(p);
        if (fb == null) {
            return;
        }
        new FormDialog("Editar proveedor: " + p.nombre(), fb.getNode(),
                () -> FormHelper.submit(fb,
                        () -> ApiService.update(ApiResource.PROVEEDOR, p.idProveedor(), fb.collect()),
                        "Proveedor actualizado correctamente.")
        ).show();
    }

    public static void deleteProveedor(Models.Proveedor p) {
        FormHelper.delete("el proveedor " + p.nombre(),
                () -> ApiService.delete(ApiResource.PROVEEDOR, p.idProveedor()));
    }

    private static FormBuilder buildForm(Models.Proveedor p) {
        List<FormBuilder.FormOption> talleres = FormOptionLoader.talleres();
        if (talleres.isEmpty()) {
            return null;
        }
        FormBuilder fb = new FormBuilder();
        fb.text("nombreEmpresa", "Nombre de la empresa",
                p == null ? null : p.nombre(), "Ej: Refacciones Automotrices S.A.").required();
        fb.text("contacto", "Persona de contacto",
                p == null ? null : p.contacto(), "Ej: Pedro Martinez").required();
        fb.text("telefono", "Telefono",
                p == null ? null : p.telefono(), "Ej: 5555667788").required();
        fb.text("email", "Email",
                p == null ? null : p.correo(), "Ej: ventas@proveedor.com").required();
        fb.choiceOptions("idTaller", "Taller", talleres,
                FormOptionLoader.selectedId(p == null ? 1 : FormBuilder.coalesce(p.idTaller(), 1)))
                .required();
        return fb;
    }
}
