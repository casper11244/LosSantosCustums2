package com.lossantos.workshopmanager.view.forms;

import com.lossantos.workshopmanager.config.ApiResource;
import com.lossantos.workshopmanager.model.Models;
import com.lossantos.workshopmanager.service.ApiService;
import com.lossantos.workshopmanager.view.components.FormDialog;

import java.util.List;

/**
 * Formularios CRUD para Repuesto -> /api/repuesto
 *
 * POST/PATCH requieren: nombre, marca, precioUnitario, stock,
 * codigoFabricante, idProveedor, minStock, idTaller.
 */
public final class RepuestoFormBuilder {

    private RepuestoFormBuilder() { }

    public static void showNewRepuestoDialog() {
        FormBuilder fb = buildForm(null);
        if (fb == null) {
            return;
        }
        new FormDialog("Registrar nuevo repuesto", fb.getNode(),
                () -> FormHelper.submit(fb,
                        () -> ApiService.create(ApiResource.REPUESTO, fb.collect()),
                        "Repuesto registrado correctamente.")
        ).show();
    }

    public static void showEditRepuestoDialog(Models.Repuesto r) {
        FormBuilder fb = buildForm(r);
        if (fb == null) {
            return;
        }
        new FormDialog("Editar repuesto: " + r.nombre(), fb.getNode(),
                () -> FormHelper.submit(fb,
                        () -> ApiService.update(ApiResource.REPUESTO, r.idRepuesto(), fb.collect()),
                        "Repuesto actualizado correctamente.")
        ).show();
    }

    public static void deleteRepuesto(Models.Repuesto r) {
        FormHelper.delete("el repuesto " + r.nombre(),
                () -> ApiService.delete(ApiResource.REPUESTO, r.idRepuesto()));
    }

    private static FormBuilder buildForm(Models.Repuesto r) {
        List<FormBuilder.FormOption> proveedores = FormOptionLoader.proveedores();
        List<FormBuilder.FormOption> talleres = FormOptionLoader.talleres();
        if (proveedores.isEmpty() || talleres.isEmpty()) {
            return null;
        }
        FormBuilder fb = new FormBuilder();
        fb.text("nombre", "Nombre", r == null ? null : r.nombre(), "Ej: Filtro de aceite").required();
        fb.text("marca", "Marca", r == null ? null : r.marca(), "Ej: Fram").required();
        fb.decimal("precioUnitario", "Precio unitario",
                r == null ? null : r.precioUnitario(), "Ej: 120.50").required();
        fb.integer("stock", "Stock actual",
                r == null ? 0 : r.stock(), "Ej: 50").required();
        fb.integer("minStock", "Stock minimo",
                r == null ? 5 : r.minStock(), "Ej: 5").required();
        fb.text("codigoFabricante", "Codigo de fabricante",
                r == null ? null : r.codigoFabricante(), "Ej: FR-PH7317");
        fb.choiceOptions("idProveedor", "Proveedor", proveedores,
                FormOptionLoader.selectedId(r == null ? null : r.idProveedor())).required();
        fb.choiceOptions("idTaller", "Taller", talleres,
                FormOptionLoader.selectedId(r == null ? 1 : FormBuilder.coalesce(r.idTaller(), 1)))
                .required();
        return fb;
    }
}
