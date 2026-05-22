package com.lossantos.workshopmanager.view.forms;

import com.lossantos.workshopmanager.config.ApiResource;
import com.lossantos.workshopmanager.model.Models;
import com.lossantos.workshopmanager.service.ApiService;
import com.lossantos.workshopmanager.view.components.FormDialog;

/**
 * Formularios CRUD para Cliente -> /api/clientes
 *
 * POST/PATCH requieren: nombre, apellidoP, apellidoM, rfc, telefono,
 * correo, idDireccion, idAutenticacion.
 */
public final class ClienteFormBuilder {

    private ClienteFormBuilder() { }

    public static void showNewClienteDialog() {
        FormBuilder fb = form(null);
        new FormDialog("Crear nuevo cliente", fb.getNode(),
                () -> FormHelper.submit(fb,
                        () -> ApiService.create(ApiResource.CLIENTES, fb.collect()),
                        "Cliente creado correctamente.")
        ).show();
    }

    public static void showEditClienteDialog(Models.Cliente c) {
        FormBuilder fb = form(c);
        new FormDialog("Editar cliente: " + c.nombreCompleto(), fb.getNode(),
                () -> FormHelper.submit(fb,
                        () -> ApiService.update(ApiResource.CLIENTES, c.idCliente(), fb.collect()),
                        "Cliente actualizado correctamente.")
        ).show();
    }

    public static void deleteCliente(Models.Cliente c) {
        FormHelper.delete("el cliente " + c.nombreCompleto(),
                () -> ApiService.delete(ApiResource.CLIENTES, c.idCliente()));
    }

    private static FormBuilder form(Models.Cliente c) {
        FormBuilder fb = new FormBuilder();
        fb.text("nombre", "Nombre", c == null ? null : c.nombre(), "Ej: Juan").required();
        fb.text("apellidoP", "Apellido paterno", c == null ? null : c.apellidoP(), "Ej: Perez").required();
        fb.text("apellidoM", "Apellido materno", c == null ? null : c.apellidoM(), "Ej: Garcia");
        fb.text("rfc", "RFC", c == null ? null : c.rfc(), "Ej: PEGJ900101ABC").required();
        fb.text("telefono", "Telefono", c == null ? null : c.telefono(), "Ej: 5512345678").required();
        fb.text("correo", "Correo", c == null ? null : c.correo(), "Ej: cliente@email.com").required();
        fb.integer("idDireccion", "ID Direccion",
                c == null ? null : c.idDireccion(), "Ej: 1");
        fb.integer("idAutenticacion", "ID Autenticacion",
                c == null ? null : c.idAutenticacion(), "Ej: 1");
        return fb;
    }
}
