package com.lossantos.workshopmanager.view.forms;

import com.lossantos.workshopmanager.config.ApiResource;
import com.lossantos.workshopmanager.model.Models;
import com.lossantos.workshopmanager.service.ApiService;
import com.lossantos.workshopmanager.view.components.FormDialog;

import java.util.Map;

/**
 * Formularios CRUD para Cliente -> /api/clientes
 *
 * CREAR: usa POST /api/clientes/registro-completo, que da de alta de una vez
 *        los datos personales, la cuenta de acceso y la direccion del cliente.
 * EDITAR: usa PATCH /api/clientes/{id} con los datos personales y direccion.
 *         No se toca la autenticacion al editar.
 */
public final class ClienteFormBuilder {

    private ClienteFormBuilder() { }

    // =====================================================================
    //  CREAR  (registro completo)
    // =====================================================================
    public static void showNewClienteDialog() {
        FormBuilder fb = registroCompletoForm();
        new FormDialog("Registrar nuevo cliente", fb.getNode(),
                () -> FormHelper.submit(fb, () -> {
                    Map<String, Object> data = fb.collect();
                    // idRol fijo: 2 = cliente
                    data.put("idRol", 2);
                    return ApiService.createAt(
                            ApiResource.CLIENTES, "registro-completo", data);
                }, "Cliente registrado correctamente.")
        ).show();
    }

    /**
     * Formulario de registro completo. Campos segun
     * POST /api/clientes/registro-completo.
     */
    private static FormBuilder registroCompletoForm() {
        FormBuilder fb = new FormBuilder();

        // --- Datos personales ---
        fb.text("nombre", "Nombre", null, "Ej: Maria").required();
        fb.text("apellidoP", "Apellido paterno", null, "Ej: Lopez").required();
        fb.text("apellidoM", "Apellido materno", null, "Ej: Hernandez");
        fb.text("rfc", "RFC", null, "Ej: LOHM950505DEF").required();
        fb.text("telefono", "Telefono", null, "Ej: 5523456789").required();
        fb.text("correoFacturacion", "Correo de facturacion", null,
                "Ej: cliente@email.com").required();

        // --- Cuenta de acceso ---
        fb.text("email", "Email (acceso al sistema)", null,
                "Ej: cliente@email.com").required();
        fb.text("contrasena", "Contrasena", null,
                "Contrasena de acceso").required();

        // --- Direccion ---
        fb.text("calle", "Calle", null, "Ej: Av. Insurgentes").required();
        fb.text("numeroExt", "Numero exterior", null, "Ej: 123").required();
        fb.text("numeroInt", "Numero interior", null, "Ej: 4B");
        fb.text("colonia", "Colonia", null, "Ej: Roma Norte").required();
        fb.text("municipio", "Municipio", null, "Ej: Cuauhtemoc").required();
        fb.text("estado", "Estado", null, "Ej: Ciudad de Mexico").required();
        fb.text("cp", "Codigo postal", null, "Ej: 06700").required();

        return fb;
    }

    // =====================================================================
    //  EDITAR
    // =====================================================================
    public static void showEditClienteDialog(Models.Cliente c) {
        FormBuilder fb = editForm(c);
        if (fb == null) {
            return;
        }
        new FormDialog("Editar cliente: " + c.nombreCompleto(), fb.getNode(),
                () -> FormHelper.submit(fb,
                        () -> ApiService.update(ApiResource.CLIENTES, c.idCliente(), fb.collect()),
                        "Cliente actualizado correctamente.")
        ).show();
    }

    /** Formulario de edicion: datos personales y referencia de direccion. */
    private static FormBuilder editForm(Models.Cliente c) {
        var direcciones = FormOptionLoader.direcciones();
        if (direcciones.isEmpty()) {
            return null;
        }
        FormBuilder fb = new FormBuilder();
        fb.text("nombre", "Nombre", c.nombre(), "Ej: Juan").required();
        fb.text("apellidoP", "Apellido paterno", c.apellidoP(), "Ej: Perez").required();
        fb.text("apellidoM", "Apellido materno", c.apellidoM(), "Ej: Garcia");
        fb.text("rfc", "RFC", c.rfc(), "Ej: PEGJ900101ABC").required();
        fb.text("telefono", "Telefono", c.telefono(), "Ej: 5512345678").required();
        fb.text("correo", "Correo", c.correo(), "Ej: cliente@email.com").required();
        fb.choiceOptions("idDireccion", "Direccion", direcciones,
                FormOptionLoader.selectedId(c.idDireccion()));
        return fb;
    }

    // =====================================================================
    //  ELIMINAR
    // =====================================================================
    public static void deleteCliente(Models.Cliente c) {
        FormHelper.delete("el cliente " + c.nombreCompleto(),
                () -> ApiService.delete(ApiResource.CLIENTES, c.idCliente()));
    }
}
