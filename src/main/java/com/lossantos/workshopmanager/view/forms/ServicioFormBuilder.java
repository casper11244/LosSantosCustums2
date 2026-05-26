package com.lossantos.workshopmanager.view.forms;

import com.lossantos.workshopmanager.config.ApiResource;
import com.lossantos.workshopmanager.model.Models;
import com.lossantos.workshopmanager.service.ApiService;
import com.lossantos.workshopmanager.view.components.FormDialog;

import java.util.List;

/**
 * Formularios CRUD para Servicio -> /api/servicio
 *
 * POST requiere: idCita, idTipoServicio, idMecanico, idEstadoServicio,
 * precioAplicado, fechaRegistro, fechaEntrega, observaciones, idTaller.
 */
public final class ServicioFormBuilder {

    private ServicioFormBuilder() { }

    public static void showNewServicioDialog() {
        FormBuilder fb = buildForm(null);
        if (fb == null) {
            return;
        }
        new FormDialog("Crear orden de servicio", fb.getNode(),
                () -> FormHelper.submit(fb,
                        () -> ApiService.create(ApiResource.SERVICIO, fb.collect()),
                        "Servicio creado correctamente.")
        ).show();
    }

    public static void showEditServicioDialog(Models.Servicio s) {
        FormBuilder fb = buildForm(s);
        if (fb == null) {
            return;
        }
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

    private static FormBuilder buildForm(Models.Servicio s) {
        List<FormBuilder.FormOption> citas = FormOptionLoader.citas();
        List<FormBuilder.FormOption> tipos = FormOptionLoader.tiposServicio();
        List<FormBuilder.FormOption> mecanicos = FormOptionLoader.mecanicos();
        List<FormBuilder.FormOption> estados = FormOptionLoader.estadosServicio();
        List<FormBuilder.FormOption> talleres = FormOptionLoader.talleres();
        if (citas.isEmpty() || tipos.isEmpty() || mecanicos.isEmpty()
                || estados.isEmpty() || talleres.isEmpty()) {
            return null;
        }
        FormBuilder fb = new FormBuilder();
        fb.choiceOptions("idCita", "Cita", citas,
                FormOptionLoader.selectedId(s == null ? null : s.idCita())).required();
        fb.choiceOptions("idTipoServicio", "Tipo de servicio", tipos,
                FormOptionLoader.selectedId(s == null ? null : s.idTipoServicio())).required();
        fb.choiceOptions("idMecanico", "Mecanico", mecanicos,
                FormOptionLoader.selectedId(s == null ? null : s.idMecanico())).required();
        fb.choiceOptions("idEstadoServicio", "Estado del servicio", estados,
                FormOptionLoader.selectedId(s == null ? 1 : FormBuilder.coalesce(s.idEstadoServicio(), 1)))
                .required();
        fb.decimal("precioAplicado", "Precio aplicado",
                s == null ? null : s.precioAplicado(), "Ej: 1500.00").required();
        fb.dateTime("fechaRegistro", "Fecha de registro",
                s == null ? null : s.fechaRegistro());
        fb.dateTime("fechaEntrega", "Fecha de entrega (opcional)",
                s == null ? null : s.fechaEntrega());
        fb.choiceOptions("idTaller", "Taller", talleres,
                FormOptionLoader.selectedId(s == null ? 1 : FormBuilder.coalesce(s.idTaller(), 1)))
                .required();
        fb.multiline("observaciones", "Observaciones",
                s == null ? null : s.observaciones(), "Detalles del trabajo realizado");
        return fb;
    }
}
