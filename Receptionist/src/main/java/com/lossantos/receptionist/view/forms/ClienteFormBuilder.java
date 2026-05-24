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

/** Constructor de formularios para los <b>Clientes</b> del taller. */
public final class ClienteFormBuilder {

    private ClienteFormBuilder() { }

    public static void showNewDialog() {
        VBox form = buildForm(null);
        FormDialog dialog = new FormDialog("Registrar cliente", form, () -> {
            try {
                ApiService.create("clientes/registro-completo", collectRegistroCompleto(form), Models.Cliente.class);
                Notifier.success("Cliente registrado.");
                ApiEventBus.getInstance().notifyChange();
            } catch (RuntimeException ex) {
                Notifier.error(ex.getMessage());
            }
        });
        dialog.show();
    }

    public static void showEditDialog(Models.Cliente cliente) {
        VBox form = buildForm(cliente);
        FormDialog dialog = new FormDialog("Editar cliente #" + cliente.idCliente(), form, () -> {
            try {
                ApiService.update(ApiResource.CLIENTE, cliente.idCliente(),
                        collectEdicion(form), Models.Cliente.class);
                Notifier.success("Cliente actualizado.");
                ApiEventBus.getInstance().notifyChange();
            } catch (RuntimeException ex) {
                Notifier.error(ex.getMessage());
            }
        });
        dialog.show();
    }

    private static VBox buildForm(Models.Cliente cliente) {
        VBox form = new VBox(14);
        form.setPadding(new Insets(20, 24, 12, 24));

        TextField nombre = FormFields.textField("Nombre", "Ej: Claudia",
                cliente != null ? cliente.nombre() : null);
        TextField apellidoP = FormFields.textField("Apellido paterno", "Ej: Gomez",
                cliente != null ? cliente.apellidoP() : null);
        TextField apellidoM = FormFields.textField("Apellido materno", "Ej: Salazar",
                cliente != null ? cliente.apellidoM() : null);
        TextField rfc = FormFields.textField("RFC", "Ej: GOSC910324T34",
                cliente != null ? cliente.rfc() : null);
        TextField telefono = FormFields.textField("Telefono", "Ej: 5598765432",
                cliente != null ? cliente.telefono() : null);
        TextField correo = FormFields.textField("Correo", "Ej: clau.gomez@email.com",
                cliente != null ? cliente.correo() : null);

        if (cliente == null) {
            TextField contrasena = FormFields.textField("Contrasena", "Ej: ClauClient2026", null);
            TextField calle = FormFields.textField("Calle", "Ej: Circuito Interior", null);
            TextField numeroExt = FormFields.textField("Numero exterior", "Ej: 450", null);
            TextField colonia = FormFields.textField("Colonia", "Ej: Condesa", null);
            TextField municipio = FormFields.textField("Municipio", "Ej: Cuauhtemoc", null);
            TextField estado = FormFields.textField("Estado", "Ej: Ciudad de Mexico", null);
            TextField cp = FormFields.textField("Codigo postal", "Ej: 06140", null);

            form.setUserData(new Object[]{nombre, apellidoP, apellidoM, rfc, telefono, correo,
                    contrasena, calle, numeroExt, colonia, municipio, estado, cp});

            FormFields.addField(form, "Nombre(s):", nombre);
            FormFields.addField(form, "Apellido paterno:", apellidoP);
            FormFields.addField(form, "Apellido materno:", apellidoM);
            FormFields.addField(form, "RFC:", rfc);
            FormFields.addField(form, "Telefono:", telefono);
            FormFields.addField(form, "Correo / email:", correo);
            FormFields.addField(form, "Contrasena:", contrasena);
            FormFields.addField(form, "Calle:", calle);
            FormFields.addField(form, "Numero exterior:", numeroExt);
            FormFields.addField(form, "Colonia:", colonia);
            FormFields.addField(form, "Municipio:", municipio);
            FormFields.addField(form, "Estado:", estado);
            FormFields.addField(form, "Codigo postal:", cp);
        } else {
            TextField idDireccion = FormFields.textField("ID direccion", "Ej: 1", null);
            TextField idAutenticacion = FormFields.textField("ID autenticacion", "Ej: 1", null);

            form.setUserData(new Object[]{nombre, apellidoP, apellidoM, rfc,
                    telefono, correo, idDireccion, idAutenticacion});

            FormFields.addField(form, "Nombre(s):", nombre);
            FormFields.addField(form, "Apellido paterno:", apellidoP);
            FormFields.addField(form, "Apellido materno:", apellidoM);
            FormFields.addField(form, "RFC:", rfc);
            FormFields.addField(form, "Telefono:", telefono);
            FormFields.addField(form, "Correo electronico:", correo);
            FormFields.addField(form, "ID direccion:", idDireccion);
            FormFields.addField(form, "ID autenticacion:", idAutenticacion);
        }
        return form;
    }

    private static Map<String, Object> collectRegistroCompleto(VBox form) {
        Object[] f = (Object[]) form.getUserData();
        TextField nombre = (TextField) f[0];
        TextField apellidoP = (TextField) f[1];
        TextField apellidoM = (TextField) f[2];
        TextField rfc = (TextField) f[3];
        TextField telefono = (TextField) f[4];
        TextField correo = (TextField) f[5];
        TextField contrasena = (TextField) f[6];
        TextField calle = (TextField) f[7];
        TextField numeroExt = (TextField) f[8];
        TextField colonia = (TextField) f[9];
        TextField municipio = (TextField) f[10];
        TextField estado = (TextField) f[11];
        TextField cp = (TextField) f[12];

        Map<String, Object> data = new HashMap<>();
        data.put("nombre", text(nombre));
        data.put("apellidoP", text(apellidoP));
        data.put("apellidoM", text(apellidoM));
        data.put("rfc", text(rfc));
        data.put("telefono", text(telefono));
        data.put("correoFacturacion", text(correo));
        data.put("email", text(correo));
        data.put("contrasena", text(contrasena));
        data.put("calle", text(calle));
        data.put("numeroExt", text(numeroExt));
        data.put("colonia", text(colonia));
        data.put("municipio", text(municipio));
        data.put("estado", text(estado));
        data.put("cp", text(cp));
        return data;
    }

    private static Map<String, Object> collectEdicion(VBox form) {
        Object[] f = (Object[]) form.getUserData();
        TextField nombre = (TextField) f[0];
        TextField apellidoP = (TextField) f[1];
        TextField apellidoM = (TextField) f[2];
        TextField rfc = (TextField) f[3];
        TextField telefono = (TextField) f[4];
        TextField correo = (TextField) f[5];
        TextField idDireccion = (TextField) f[6];
        TextField idAutenticacion = (TextField) f[7];

        Map<String, Object> data = new HashMap<>();
        data.put("nombre", text(nombre));
        data.put("apellidoP", text(apellidoP));
        data.put("apellidoM", text(apellidoM).isBlank() ? null : text(apellidoM));
        data.put("rfc", text(rfc));
        data.put("telefono", text(telefono));
        data.put("correo", text(correo));
        data.put("idDireccion", parseInt(idDireccion.getText()));
        data.put("idAutenticacion", parseInt(idAutenticacion.getText()));
        return data;
    }

    private static String text(TextField field) {
        return field.getText() == null ? "" : field.getText().trim();
    }

    private static Integer parseInt(String value) {
        try { return Integer.parseInt(value.trim()); }
        catch (Exception ex) { return null; }
    }
}
