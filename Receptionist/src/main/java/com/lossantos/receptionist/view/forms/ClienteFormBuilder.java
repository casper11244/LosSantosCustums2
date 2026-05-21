package com.lossantos.receptionist.view.forms;

import com.lossantos.receptionist.config.ApiResource;
import com.lossantos.receptionist.model.Models;
import com.lossantos.receptionist.service.ApiService;
import com.lossantos.receptionist.util.ApiEventBus;
import com.lossantos.receptionist.view.components.FormDialog;
import com.lossantos.receptionist.view.components.FormFields;
import com.lossantos.receptionist.view.components.Notifier;
import javafx.geometry.Insets;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

import java.util.HashMap;
import java.util.Map;

/**
 * Constructor de formularios para los <b>Clientes</b> del taller.
 *
 * <p>Permite al recepcionista dar de alta o editar un cliente: nombre,
 * apellidos, RFC, telefono, correo y direccion. El alta corresponde al
 * endpoint {@code /api/clientes/registro-completo}.</p>
 *
 * <p><b>Nota:</b> mientras la API no este conectada, el guardado solo muestra
 * una confirmacion y notifica al bus de eventos.</p>
 *
 * @author Los Santos Customs - Equipo de Desarrollo
 * @version 1.0.0
 */
public final class ClienteFormBuilder {

    private ClienteFormBuilder() {
        // Clase de utilidad, no instanciable
    }

    /**
     * Muestra el dialogo para registrar un cliente nuevo.
     */
    public static void showNewDialog() {
        VBox form = buildForm(null);

        FormDialog dialog = new FormDialog(
                "Registrar cliente",
                form,
                () -> {
                    Map<String, Object> data = collectData(form);
                    Models.Cliente result = ApiService.create(
                            ApiResource.CLIENTE,
                            data,
                            Models.Cliente.class);
                    if (result != null) {
                        Notifier.success("Cliente registrado.");
                    } else {
                        Notifier.info("Modo solo interfaz",
                                "El cliente se capturo correctamente. "
                                + "Se enviara al servidor cuando la API "
                                + "este conectada.");
                    }
                    ApiEventBus.getInstance().notifyChange();
                });
        dialog.show();
    }

    /**
     * Muestra el dialogo para editar un cliente existente.
     *
     * @param cliente cliente a editar
     */
    public static void showEditDialog(Models.Cliente cliente) {
        VBox form = buildForm(cliente);

        FormDialog dialog = new FormDialog(
                "Editar cliente #" + cliente.idCliente(),
                form,
                () -> {
                    Map<String, Object> data = collectData(form);
                    ApiService.update(
                            ApiResource.CLIENTE,
                            cliente.idCliente(),
                            data,
                            Models.Cliente.class);
                    Notifier.info("Modo solo interfaz",
                            "Los cambios se guardaran cuando la API "
                            + "este conectada.");
                    ApiEventBus.getInstance().notifyChange();
                });
        dialog.show();
    }

    /**
     * Construye el formulario de captura de un cliente.
     *
     * @param cliente cliente existente para precargar, o null si es nuevo
     * @return contenedor con los campos del formulario
     */
    private static VBox buildForm(Models.Cliente cliente) {
        VBox form = new VBox(14);
        form.setPadding(new Insets(20, 24, 12, 24));

        TextField nombre = FormFields.textField(
                "Nombre", "Ej: Juan",
                cliente != null ? cliente.nombre() : null);

        TextField apellidoP = FormFields.textField(
                "Apellido paterno", "Ej: Perez",
                cliente != null ? cliente.apellidoP() : null);

        TextField apellidoM = FormFields.textField(
                "Apellido materno", "Ej: Lopez",
                cliente != null ? cliente.apellidoM() : null);

        TextField rfc = FormFields.textField(
                "RFC", "Ej: PELJ900101ABC",
                cliente != null ? cliente.rfc() : null);

        TextField telefono = FormFields.textField(
                "Telefono", "Ej: 5512345678",
                cliente != null ? cliente.telefono() : null);

        TextField correo = FormFields.textField(
                "Correo", "Ej: juan@email.com",
                cliente != null ? cliente.correo() : null);

        TextField direccion = FormFields.textField(
                "Direccion", "Ej: Calle Principal 200, Del Valle, CDMX",
                cliente != null ? cliente.direccion() : null);

        form.setUserData(new Object[]{
                nombre, apellidoP, apellidoM, rfc,
                telefono, correo, direccion});

        FormFields.addField(form, "Nombre(s):", nombre);
        FormFields.addField(form, "Apellido paterno:", apellidoP);
        FormFields.addField(form, "Apellido materno:", apellidoM);
        FormFields.addField(form, "RFC:", rfc);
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
        TextField apellidoP = (TextField) f[1];
        TextField apellidoM = (TextField) f[2];
        TextField rfc = (TextField) f[3];
        TextField telefono = (TextField) f[4];
        TextField correo = (TextField) f[5];
        TextField direccion = (TextField) f[6];

        Map<String, Object> data = new HashMap<>();
        data.put("nombre", nombre.getText());
        data.put("apellidoP", apellidoP.getText());
        data.put("apellidoM", apellidoM.getText());
        data.put("rfc", rfc.getText());
        data.put("telefono", telefono.getText());
        data.put("correo", correo.getText());
        data.put("direccion", direccion.getText());
        return data;
    }
}
