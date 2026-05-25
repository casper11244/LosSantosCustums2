package com.lossantos.workshopmanager.view.forms;

import com.lossantos.workshopmanager.config.ApiResource;
import com.lossantos.workshopmanager.model.Models;
import com.lossantos.workshopmanager.service.ApiService;
import com.lossantos.workshopmanager.view.components.FormDialog;

import java.util.List;

/**
 * Formularios CRUD para Vehiculo -> /api/vehiculo
 *
 * POST/PATCH requieren: idCliente, idVersion, placas, anio, color, kilometraje.
 */
public final class VehiculoFormBuilder {

    private VehiculoFormBuilder() { }

    public static void showNewVehiculoDialog() {
        FormBuilder fb = buildForm(null);
        if (fb == null) {
            return;
        }
        new FormDialog("Registrar nuevo vehiculo", fb.getNode(),
                () -> FormHelper.submit(fb,
                        () -> ApiService.create(ApiResource.VEHICULOS, fb.collect()),
                        "Vehiculo registrado correctamente.")
        ).show();
    }

    public static void showEditVehiculoDialog(Models.Vehiculo v) {
        FormBuilder fb = buildForm(v);
        if (fb == null) {
            return;
        }
        new FormDialog("Editar vehiculo: " + v.placas(), fb.getNode(),
                () -> FormHelper.submit(fb,
                        () -> ApiService.update(ApiResource.VEHICULOS, v.idVehiculo(), fb.collect()),
                        "Vehiculo actualizado correctamente.")
        ).show();
    }

    public static void deleteVehiculo(Models.Vehiculo v) {
        FormHelper.delete("el vehiculo con placas " + v.placas(),
                () -> ApiService.delete(ApiResource.VEHICULOS, v.idVehiculo()));
    }

    private static FormBuilder buildForm(Models.Vehiculo v) {
        List<FormBuilder.FormOption> clientes = FormOptionLoader.clientes();
        List<FormBuilder.FormOption> versiones = FormOptionLoader.versionesModelo();
        if (clientes.isEmpty() || versiones.isEmpty()) {
            return null;
        }
        FormBuilder fb = new FormBuilder();
        fb.choiceOptions("idCliente", "Cliente", clientes,
                FormOptionLoader.selectedId(v == null ? null : v.idCliente())).required();
        fb.choiceOptions("idVersion", "Version del modelo", versiones,
                FormOptionLoader.selectedId(v == null ? null : v.idVersion())).required();
        fb.text("placas", "Placas", v == null ? null : v.placas(), "Ej: ABC1234").required();
        fb.integer("anio", "Anio",
                v == null ? 2024 : v.anio(), "Ej: 2023").required();
        fb.text("color", "Color", v == null ? null : v.color(), "Ej: Rojo").required();
        fb.integer("kilometraje", "Kilometraje",
                v == null ? 0 : v.kilometraje(), "Ej: 15000").required();
        return fb;
    }
}
