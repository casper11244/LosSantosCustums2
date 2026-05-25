package com.lossantos.workshopmanager.view.forms;

import com.lossantos.workshopmanager.config.ApiResource;
import com.lossantos.workshopmanager.model.Models;
import com.lossantos.workshopmanager.service.ApiService;
import com.lossantos.workshopmanager.view.components.FormDialog;

import java.util.List;

/**
 * Formularios CRUD para Taller -> /api/taller
 *
 * POST/PATCH requieren: nombre, rfc, regimenFiscal, idDireccion.
 */
public final class TallerFormBuilder {

    private TallerFormBuilder() { }

    public static void showNewTallerDialog() {
        FormBuilder fb = buildForm(null);
        if (fb == null) {
            return;
        }
        new FormDialog("Registrar nueva sucursal / taller", fb.getNode(),
                () -> FormHelper.submit(fb,
                        () -> ApiService.create(ApiResource.TALLER, fb.collect()),
                        "Taller registrado correctamente.")
        ).show();
    }

    public static void showEditTallerDialog(Models.Taller t) {
        FormBuilder fb = buildForm(t);
        if (fb == null) {
            return;
        }
        new FormDialog("Editar taller: " + t.nombre(), fb.getNode(),
                () -> FormHelper.submit(fb,
                        () -> ApiService.update(ApiResource.TALLER, t.idTaller(), fb.collect()),
                        "Taller actualizado correctamente.")
        ).show();
    }

    public static void deleteTaller(Models.Taller t) {
        FormHelper.delete("el taller " + t.nombre(),
                () -> ApiService.delete(ApiResource.TALLER, t.idTaller()));
    }

    private static FormBuilder buildForm(Models.Taller t) {
        List<FormBuilder.FormOption> direcciones = FormOptionLoader.direcciones();
        if (direcciones.isEmpty()) {
            return null;
        }
        FormBuilder fb = new FormBuilder();
        fb.text("nombre", "Nombre",
                t == null ? null : t.nombre(), "Ej: Santos Customs").required();
        fb.text("rfc", "RFC",
                t == null ? null : t.rfc(), "Ej: LSC123456ABC").required();
        fb.text("regimenFiscal", "Regimen fiscal",
                t == null ? null : t.regimenFiscal(), "Ej: Persona Moral").required();
        fb.choiceOptions("idDireccion", "Direccion", direcciones,
                FormOptionLoader.selectedId(t == null ? null : t.idDireccion())).required();
        return fb;
    }
}
