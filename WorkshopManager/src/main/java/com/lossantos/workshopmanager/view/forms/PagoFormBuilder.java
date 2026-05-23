package com.lossantos.workshopmanager.view.forms;

import com.lossantos.workshopmanager.config.ApiResource;
import com.lossantos.workshopmanager.model.Models;
import com.lossantos.workshopmanager.service.ApiService;
import com.lossantos.workshopmanager.view.components.FormDialog;

/**
 * Formularios CRUD para Pago -> /api/pago
 *
 * POST/PATCH requieren: idServicio, idTipoPago, idEstadoPago, idMetodo,
 * monto, fecha, referencia.
 */
public final class PagoFormBuilder {

    private PagoFormBuilder() { }

    public static void showNewPagoDialog() {
        FormBuilder fb = form(null);
        new FormDialog("Registrar nuevo pago", fb.getNode(),
                () -> FormHelper.submit(fb,
                        () -> ApiService.create(ApiResource.PAGO, fb.collect()),
                        "Pago registrado correctamente.")
        ).show();
    }

    public static void showEditPagoDialog(Models.Pago p) {
        FormBuilder fb = form(p);
        new FormDialog("Editar pago #" + p.idPago(), fb.getNode(),
                () -> FormHelper.submit(fb,
                        () -> ApiService.update(ApiResource.PAGO, p.idPago(), fb.collect()),
                        "Pago actualizado correctamente.")
        ).show();
    }

    public static void deletePago(Models.Pago p) {
        FormHelper.delete("el pago #" + p.idPago(),
                () -> ApiService.delete(ApiResource.PAGO, p.idPago()));
    }

    private static FormBuilder form(Models.Pago p) {
        FormBuilder fb = new FormBuilder();
        fb.integer("idServicio", "ID Servicio",
                p == null ? null : p.idServicio(), "Ej: 1").required();
        fb.integer("idTipoPago", "ID Tipo de pago",
                p == null ? null : p.idTipoPago(), "Ej: 1").required();
        fb.integer("idEstadoPago", "ID Estado del pago",
                p == null ? 1 : FormBuilder.coalesce(p.idEstadoPago(), 1), "Ej: 1").required();
        fb.integer("idMetodo", "ID Metodo de pago",
                p == null ? null : p.idMetodo(), "Ej: 2").required();
        fb.decimal("monto", "Monto",
                p == null ? null : p.monto(), "Ej: 1500.00").required();
        fb.dateTime("fecha", "Fecha del pago",
                p == null ? null : p.fecha());
        fb.text("referencia", "Referencia",
                p == null ? null : p.referencia(), "Ej: PAGO-001").required();
        return fb;
    }
}
