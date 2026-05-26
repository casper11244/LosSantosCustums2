package com.lossantos.receptionist.view.forms;

import com.lossantos.receptionist.config.ApiResource;
import com.lossantos.receptionist.model.Models;
import com.lossantos.receptionist.service.ApiService;
import com.lossantos.receptionist.util.ApiEventBus;
import com.lossantos.receptionist.view.components.FormDialog;
import com.lossantos.receptionist.view.components.FormFields;
import com.lossantos.receptionist.view.components.Notifier;
import javafx.geometry.Insets;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Constructor de formularios para los <b>Clientes</b> del taller.
 *
 * <p>Alta en dos pasos:</p>
 * <ol>
 *   <li>{@code POST /api/autenticacion} — correo, contrasena y rol (siempre cliente).</li>
 *   <li>{@code POST /api/clientes/registro-completo} — datos personales y direccion.</li>
 * </ol>
 */
public final class ClienteFormBuilder {

    private static final String ROL_CLIENTE = "cliente";

    private ClienteFormBuilder() { }

    public static void showNewDialog() {
        List<Models.Rol> roles = ApiService.roles();
        if (roles.isEmpty()) {
            Notifier.error("No se pudieron cargar los roles (GET /api/rol).");
            return;
        }
        Models.Rol rolCliente = roles.stream()
                .filter(r -> ROL_CLIENTE.equalsIgnoreCase(r.idRol()))
                .findFirst()
                .orElse(null);
        if (rolCliente == null) {
            Notifier.error("No existe el rol \"cliente\" en el catalogo.");
            return;
        }

        VBox paso1 = buildAutenticacionForm(roles, rolCliente);
        final String[] email = { null };
        final String[] contrasena = { null };
        final String[] idRol = { rolCliente.idRol() };

        FormDialog dialogo1 = new FormDialog(
                "Paso 1 de 2 — Cuenta de acceso",
                paso1,
                () -> crearAutenticacion(paso1, email, contrasena, idRol),
                "Continuar");
        dialogo1.show();
        if (!dialogo1.wasSubmitted()) {
            return;
        }

        VBox paso2 = buildRegistroForm(null);
        FormDialog dialogo2 = new FormDialog(
                "Paso 2 de 2 — Datos del cliente",
                paso2,
                () -> registrarClienteCompleto(paso2, email[0], contrasena[0], idRol[0]));
        dialogo2.show();
    }

    public static void showEditDialog(Models.Cliente cliente) {
        VBox form = buildRegistroForm(cliente);
        FormDialog dialog = new FormDialog("Editar cliente #" + cliente.idCliente(), form, () -> {
            try {
                ApiService.update(ApiResource.CLIENTE, cliente.idCliente(),
                        collectEdicion(form), Models.Cliente.class);
                Notifier.success("Cliente actualizado.");
                ApiEventBus.getInstance().notifyChange();
                return true;
            } catch (RuntimeException ex) {
                Notifier.error(ex.getMessage());
                return false;
            }
        });
        dialog.show();
    }

    private static boolean crearAutenticacion(
            VBox form, String[] emailOut, String[] contrasenaOut, String[] idRolOut) {
        Object[] f = (Object[]) form.getUserData();
        TextField emailField = (TextField) f[0];
        TextField contrasenaField = (TextField) f[1];
        @SuppressWarnings("unchecked")
        ComboBox<Models.Rol> rolCombo = (ComboBox<Models.Rol>) f[2];

        String email = text(emailField);
        String contrasena = text(contrasenaField);
        Models.Rol rol = rolCombo.getSelectionModel().getSelectedItem();

        if (email.isBlank()) {
            Notifier.error("Indica el correo de acceso.");
            return false;
        }
        if (contrasena.isBlank()) {
            Notifier.error("Indica la contrasena de acceso.");
            return false;
        }
        if (rol == null) {
            Notifier.error("Selecciona el rol de acceso.");
            return false;
        }

        Map<String, Object> body = new HashMap<>();
        body.put("email", email);
        body.put("contrasena", contrasena);
        body.put("idRol", rol.idRol());

        try {
            String response = ApiService.crearAutenticacion(body);
            Integer idAuth = ApiService.resolveIdAutenticacion(response, email);
            if (idAuth == null || idAuth < 1) {
                Notifier.error("Cuenta creada pero no se obtuvo idAutenticacion. "
                        + "Revisa que el correo no exista ya.");
                return false;
            }
            emailOut[0] = email;
            contrasenaOut[0] = contrasena;
            idRolOut[0] = rol.idRol();
            Notifier.success("Cuenta creada (idAutenticacion: " + idAuth + ").");
            return true;
        } catch (RuntimeException ex) {
            Notifier.error(ex.getMessage());
            return false;
        }
    }

    private static boolean registrarClienteCompleto(
            VBox form, String email, String contrasena, String idRol) {
        try {
            Map<String, Object> data = collectRegistroCompleto(form);
            data.put("email", email);
            data.put("contrasena", contrasena);
            data.put("idRol", ApiService.idRolParaRegistro(idRol));
            ApiService.create("clientes/registro-completo", data, Models.Cliente.class);
            Notifier.success("Cliente registrado.");
            ApiEventBus.getInstance().notifyChange();
            return true;
        } catch (RuntimeException ex) {
            Notifier.error(ex.getMessage());
            return false;
        }
    }

    private static VBox buildAutenticacionForm(List<Models.Rol> roles, Models.Rol rolCliente) {
        VBox form = new VBox(14);
        form.setPadding(new Insets(20, 24, 12, 24));

        TextField email = FormFields.textField("Correo", "Ej: maria@email.com", null);
        TextField contrasena = FormFields.textField("Contrasena", "Ej: passwordSeguro123", null);
        ComboBox<Models.Rol> rolCombo = FormFields.comboBox(roles, rolCliente);
        rolCombo.setDisable(true);

        form.setUserData(new Object[]{email, contrasena, rolCombo});

        FormFields.addField(form, "Correo (acceso al sistema):", email);
        FormFields.addField(form, "Contrasena:", contrasena);
        FormFields.addField(form, "Rol de acceso:", rolCombo);
        return form;
    }

    private static VBox buildRegistroForm(Models.Cliente cliente) {
        VBox form = new VBox(14);
        form.setPadding(new Insets(20, 24, 12, 24));

        TextField nombre = FormFields.textField("Nombre", "Ej: Maria",
                cliente != null ? cliente.nombre() : null);
        TextField apellidoP = FormFields.textField("Apellido paterno", "Ej: Lopez",
                cliente != null ? cliente.apellidoP() : null);
        TextField apellidoM = FormFields.textField("Apellido materno", "Ej: Hernandez",
                cliente != null ? cliente.apellidoM() : null);
        TextField rfc = FormFields.textField("RFC", "Ej: LOHM950505DEF",
                cliente != null ? cliente.rfc() : null);
        TextField telefono = FormFields.textField("Telefono", "Ej: 5523456789",
                cliente != null ? cliente.telefono() : null);
        TextField correo = FormFields.textField("Correo facturacion", "Ej: maria@email.com",
                cliente != null ? cliente.correo() : null);

        if (cliente == null) {
            TextField calle = FormFields.textField("Calle", "Ej: Av. Insurgentes", null);
            TextField numeroExt = FormFields.textField("Numero exterior", "Ej: 123", null);
            TextField numeroInt = FormFields.textField("Numero interior", "Ej: 4B", null);
            TextField colonia = FormFields.textField("Colonia", "Ej: Roma Norte", null);
            TextField municipio = FormFields.textField("Municipio", "Ej: Cuauhtemoc", null);
            TextField estado = FormFields.textField("Estado", "Ej: Ciudad de Mexico", null);
            TextField cp = FormFields.textField("Codigo postal", "Ej: 06700", null);

            form.setUserData(new Object[]{nombre, apellidoP, apellidoM, rfc, telefono, correo,
                    calle, numeroExt, numeroInt, colonia, municipio, estado, cp});

            FormFields.addField(form, "Nombre(s):", nombre);
            FormFields.addField(form, "Apellido paterno:", apellidoP);
            FormFields.addField(form, "Apellido materno:", apellidoM);
            FormFields.addField(form, "RFC:", rfc);
            FormFields.addField(form, "Telefono:", telefono);
            FormFields.addField(form, "Correo de facturacion:", correo);
            FormFields.addField(form, "Calle:", calle);
            FormFields.addField(form, "Numero exterior:", numeroExt);
            FormFields.addField(form, "Numero interior:", numeroInt);
            FormFields.addField(form, "Colonia:", colonia);
            FormFields.addField(form, "Municipio:", municipio);
            FormFields.addField(form, "Estado:", estado);
            FormFields.addField(form, "Codigo postal:", cp);
        } else {
            List<Models.CatalogoItem> direcciones = ApiService.catalogoDirecciones();
            ComboBox<Models.CatalogoItem> direccionCombo =
                    FormFields.comboBox(direcciones, null);
            seleccionarCatalogo(direccionCombo, direcciones, cliente.idDireccion());

            TextField idAutenticacion = FormFields.textField("ID autenticacion", "Ej: 1", null);

            form.setUserData(new Object[]{nombre, apellidoP, apellidoM, rfc,
                    telefono, correo, direccionCombo, idAutenticacion});

            FormFields.addField(form, "Nombre(s):", nombre);
            FormFields.addField(form, "Apellido paterno:", apellidoP);
            FormFields.addField(form, "Apellido materno:", apellidoM);
            FormFields.addField(form, "RFC:", rfc);
            FormFields.addField(form, "Telefono:", telefono);
            FormFields.addField(form, "Correo electronico:", correo);
            FormFields.addField(form, "Direccion:", direccionCombo);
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
        TextField calle = (TextField) f[6];
        TextField numeroExt = (TextField) f[7];
        TextField numeroInt = (TextField) f[8];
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
        data.put("calle", text(calle));
        data.put("numeroExt", text(numeroExt));
        String numInt = text(numeroInt);
        if (!numInt.isBlank()) {
            data.put("numeroInt", numInt);
        }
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
        ComboBox<Models.CatalogoItem> direccionCombo =
                (ComboBox<Models.CatalogoItem>) f[6];
        TextField idAutenticacion = (TextField) f[7];

        Models.CatalogoItem direccion = direccionCombo.getSelectionModel().getSelectedItem();
        Map<String, Object> data = new HashMap<>();
        data.put("nombre", text(nombre));
        data.put("apellidoP", text(apellidoP));
        data.put("apellidoM", text(apellidoM).isBlank() ? null : text(apellidoM));
        data.put("rfc", text(rfc));
        data.put("telefono", text(telefono));
        data.put("correo", text(correo));
        data.put("idDireccion", direccion != null ? direccion.id() : null);
        data.put("idAutenticacion", parseInt(idAutenticacion.getText()));
        return data;
    }

    private static void seleccionarCatalogo(
            ComboBox<Models.CatalogoItem> combo,
            List<Models.CatalogoItem> items,
            Integer id) {
        if (id == null || id <= 0) {
            return;
        }
        items.stream()
                .filter(c -> c.id() == id)
                .findFirst()
                .ifPresent(c -> combo.getSelectionModel().select(c));
    }

    private static String text(TextField field) {
        return field.getText() == null ? "" : field.getText().trim();
    }

    private static Integer parseInt(String value) {
        try { return Integer.parseInt(value.trim()); }
        catch (Exception ex) { return null; }
    }
}
