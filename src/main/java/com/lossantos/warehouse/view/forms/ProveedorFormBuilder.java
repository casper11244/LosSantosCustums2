package com.lossantos.warehouse.view.forms;

import com.lossantos.warehouse.config.ApiConfig;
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
 * <p>Permite al almacenista dar de alta, editar o eliminar un proveedor de
 * refacciones. El cuerpo JSON enviado a {@code POST/PATCH /api/proveedor}
 * sigue la coleccion Postman: {@code nombreEmpresa}, {@code contacto},
 * {@code telefono}, {@code email} e {@code idTaller}.</p>
 *
 * @author Los Santos Customs - Equipo de Desarrollo
 * @version 2.0.0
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
                    try {
                        ApiService.create(ApiResource.PROVEEDOR, data);
                        Notifier.success("Proveedor registrado correctamente.");
                        ApiEventBus.getInstance().notifyChange();
                    } catch (Exception ex) {
                        Notifier.error("No se pudo registrar el proveedor:\n"
                                + ex.getMessage());
                    }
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
                    try {
                        ApiService.update(ApiResource.PROVEEDOR,
                                proveedor.idProveedor(), data);
                        Notifier.success("Proveedor actualizado correctamente.");
                        ApiEventBus.getInstance().notifyChange();
                    } catch (Exception ex) {
                        Notifier.error("No se pudo actualizar el proveedor:\n"
                                + ex.getMessage());
                    }
                });
        dialog.show();
    }

    /**
     * Elimina un proveedor tras confirmar con el usuario.
     *
     * @param proveedor proveedor a eliminar
     */
    public static void deleteProveedor(Models.Proveedor proveedor) {
        boolean confirmado = Notifier.confirm(
                "Eliminar proveedor",
                "¿Seguro que deseas eliminar al proveedor \""
                        + proveedor.nombre() + "\" (#"
                        + proveedor.idProveedor() + ")?\n"
                        + "Esta accion no se puede deshacer.");
        if (!confirmado) {
            return;
        }
        try {
            ApiService.delete(ApiResource.PROVEEDOR, proveedor.idProveedor());
            Notifier.success("Proveedor eliminado correctamente.");
            ApiEventBus.getInstance().notifyChange();
        } catch (Exception ex) {
            Notifier.error("No se pudo eliminar el proveedor:\n"
                    + ex.getMessage());
        }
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

        form.setUserData(new Object[]{
                nombre, contacto, telefono, correo});

        FormFields.addField(form, "Nombre de la empresa:", nombre);
        FormFields.addField(form, "Persona de contacto:", contacto);
        FormFields.addField(form, "Telefono:", telefono);
        FormFields.addField(form, "Correo electronico:", correo);

        return form;
    }

    /**
     * Recopila los datos capturados y arma el cuerpo JSON para la API.
     *
     * @param form formulario del cual extraer los datos
     * @return mapa de datos con los nombres de campo de la API
     */
    private static Map<String, Object> collectData(VBox form) {
        Object[] f = (Object[]) form.getUserData();
        TextField nombre = (TextField) f[0];
        TextField contacto = (TextField) f[1];
        TextField telefono = (TextField) f[2];
        TextField correo = (TextField) f[3];

        Map<String, Object> data = new HashMap<>();
        // La API usa "nombreEmpresa" y "email" (ver coleccion Postman)
        data.put("nombreEmpresa", textoONulo(nombre.getText()));
        data.put("contacto", textoONulo(contacto.getText()));
        data.put("telefono", textoONulo(telefono.getText()));
        data.put("email", textoONulo(correo.getText()));
        data.put("idTaller", ApiConfig.getInstance().getTallerId());
        return data;
    }

    /**
     * Devuelve {@code null} si el texto esta vacio, o el texto recortado.
     *
     * @param value texto a evaluar
     * @return texto limpio o {@code null}
     */
    private static String textoONulo(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }
}
