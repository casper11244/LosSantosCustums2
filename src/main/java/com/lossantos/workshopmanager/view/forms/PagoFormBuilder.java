package com.lossantos.workshopmanager.view.forms;

import com.lossantos.workshopmanager.config.ApiResource;
import com.lossantos.workshopmanager.model.Models;
import com.lossantos.workshopmanager.service.ApiService;
import com.lossantos.workshopmanager.view.components.FormDialog;

import java.util.List;

/**
 * Formularios CRUD para Pago -> /api/pago
 *
 * POST/PATCH requieren: idServicio, idTipoPago, idEstadoPago, idMetodo,
 * monto, fecha, referencia.
 */
public final class PagoFormBuilder {

    private PagoFormBuilder() { }

    public static void showNewPagoDialog() {
        FormBuilder fb = buildForm(null);
        if (fb == null) {
            return;
        }
        new FormDialog("Registrar nuevo pago", fb.getNode(),
                () -> FormHelper.submit(fb,
                        () -> ApiService.create(ApiResource.PAGO, fb.collect()),
                        "Pago registrado correctamente.")
        ).show();
    }

    public static void showEditPagoDialog(Models.Pago p) {
        FormBuilder fb = buildForm(p);
        if (fb == null) {
            return;
        }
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

    private static FormBuilder buildForm(Models.Pago p) {
        List<FormBuilder.FormOption> servicios = FormOptionLoader.servicios();
        List<FormBuilder.FormOption> tipos = FormOptionLoader.tiposPago();
        List<FormBuilder.FormOption> estados = FormOptionLoader.estadosPago();
        List<FormBuilder.FormOption> metodos = FormOptionLoader.metodosPago();
        if (servicios.isEmpty() || tipos.isEmpty() || estados.isEmpty() || metodos.isEmpty()) {
            return null;
        }
        FormBuilder fb = new FormBuilder();
        fb.choiceOptions("idServicio", "Servicio", servicios,
                FormOptionLoader.selectedId(p == null ? null : p.idServicio())).required();
        fb.choiceOptions("idTipoPago", "Tipo de pago", tipos,
                FormOptionLoader.selectedId(p == null ? null : p.idTipoPago())).required();
        fb.choiceOptions("idEstadoPago", "Estado del pago", estados,
                FormOptionLoader.selectedId(p == null ? 1 : FormBuilder.coalesce(p.idEstadoPago(), 1)))
                .required();
        fb.choiceOptions("idMetodo", "Metodo de pago", metodos,
                FormOptionLoader.selectedId(p == null ? null : p.idMetodo())).required();
        fb.decimal("monto", "Monto",
                p == null ? null : p.monto(), "Ej: 1500.00").required();
        fb.dateTime("fecha", "Fecha del pago",
                p == null ? null : p.fecha());
        fb.text("referencia", "Referencia",
                p == null ? null : p.referencia(), "Ej: PAGO-001").required();
        return fb;
    }
}
