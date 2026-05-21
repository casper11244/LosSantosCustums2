package com.lossantos.warehouse.view.forms;

import com.lossantos.warehouse.config.ApiResource;
import com.lossantos.warehouse.model.Models;
import com.lossantos.warehouse.service.ApiService;
import com.lossantos.warehouse.util.ApiEventBus;
import com.lossantos.warehouse.view.components.FormDialog;
import com.lossantos.warehouse.view.components.FormFields;
import com.lossantos.warehouse.view.components.Notifier;
import javafx.geometry.Insets;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

import java.util.HashMap;
import java.util.Map;

/**
 * Constructor de formularios para los <b>Proveedores</b> del taller.
 *
 * <p>Permite al almacenista dar de alta o editar un proveedor de refacciones:
 * nombre, persona de contacto, telefono, correo y direccion.</p>
 *
 * <p><b>Nota:</b> mientras la API no este conectada, el guardado solo muestra
 * una confirmacion y notifica al bus de eventos.</p>
 *
 * @author Los Santos Customs - Equipo de Desarrollo
 * @version 1.0.0
 */
public final class ProveedorFormBuilder {

    private ProveedorFormBuilder() {
        // Clase de utilidad, no instanciable
    }

    /**
     * Muestra el dialogo para registrar un proveedor nuevo.
     */
    public static void showNewDialog() {
        VBox form = buildForm(null);

        FormDialog dialog = new FormDialog(
                "Registrar proveedor",
                form,
                () -> {
                    Map<String, Object> data = collectData(form);
                    Models.Proveedor result = ApiService.create(
                            ApiResource.PROVEEDOR,
                            data,
                            Models.Proveedor.class);
                    if (result != null) {
                        Notifier.success("Proveedor registrado.");
                    } else {
                        Notifier.info("Modo solo interfaz",
                                "El proveedor se capturo correctamente. "
                                + "Se enviara al servidor cuando la API "
                                + "este conectada.");
                    }
                    ApiEventBus.getInstance().notifyChange();
                });
        dialog.show();
    }

    /**
     * Muestra el dialogo para editar un proveedor existente.
     *
     * @param proveedor proveedor a editar
     */
    public static void showEditDialog(Models.Proveedor proveedor) {
        VBox form = buildForm(proveedor);

        FormDialog dialog = new FormDialog(
                "Editar proveedor #" + proveedor.idProveedor(),
                form,
                () -> {
                    Map<String, Object> data = collectData(form);
                    ApiService.update(
                            ApiResource.PROVEEDOR,
                            proveedor.idProveedor(),
                            data,
                            Models.Proveedor.class);
                    Notifier.info("Modo solo interfaz",
                            "Los cambios se guardaran cuando la API "
                            + "este conectada.");
                    ApiEventBus.getInstance().notifyChange();
                });
        dialog.show();
    }

    /**
     * Construye el formulario de captura de un proveedor.
     *
     * @param proveedor proveedor existente para precargar, o null si es nuevo
     * @return contenedor con los campos del formulario
     */
    private static VBox buildForm(Models.Proveedor proveedor) {
        VBox form = new VBox(14);
        form.setPadding(new Insets(20, 24, 12, 24));

        TextField nombre = FormFields.textField(
                "Nombre", "Ej: Autopartes Garcia S.A. de C.V.",
                proveedor != null ? proveedor.nombre() : null);

        TextField contacto = FormFields.textField(
                "Contacto", "Ej: Lic. Garcia",
                proveedor != null ? proveedor.contacto() : null);

        TextField telefono = FormFields.textField(
                "Telefono", "Ej: 5587654321",
                proveedor != null ? proveedor.telefono() : null);

        TextField correo = FormFields.textField(
                "Correo", "Ej: ventas@autopartesgarcia.com",
                proveedor != null ? proveedor.correo() : null);

        TextField direccion = FormFields.textField(
                "Direccion", "Ej: Av. Insurgentes 1200, CDMX",
                proveedor != null ? proveedor.direccion() : null);

        form.setUserData(new Object[]{
                nombre, contacto, telefono, correo, direccion});

        FormFields.addField(form, "Nombre del proveedor:", nombre);
        FormFields.addField(form, "Persona de contacto:", contacto);
        FormFields.addField(form, "Telefono:", telefono);
        FormFields.addField(form, "Correo electronico:", correo);
        FormFields.addField(form, "Direccion:", direccion);

        return form;
    }

    /**
     * Recopila los datos capturados en el formulario.
     *
     * @param form formulario del cual extraer los datos
     * @return mapa de datos listo para enviar a la API
     */
    private static Map<String, Object> collectData(VBox form) {
        Object[] f = (Object[]) form.getUserData();
        TextField nombre = (TextField) f[0];
        TextField contacto = (TextField) f[1];
        TextField telefono = (TextField) f[2];
        TextField correo = (TextField) f[3];
        TextField direccion = (TextField) f[4];

        Map<String, Object> data = new HashMap<>();
        data.put("nombre", nombre.getText());
        data.put("contacto", contacto.getText());
        data.put("telefono", telefono.getText());
        data.put("correo", correo.getText());
        data.put("direccion", direccion.getText());
        return data;
    }
}
