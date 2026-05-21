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
 * Constructor de formularios para los <b>Vehiculos</b> de los clientes.
 *
 * <p>Permite al recepcionista registrar o editar el vehiculo de un cliente:
 * propietario, placas, marca, modelo, anio, color y kilometraje.</p>
 *
 * <p><b>Nota:</b> mientras la API no este conectada, el guardado solo muestra
 * una confirmacion y notifica al bus de eventos.</p>
 *
 * @author Los Santos Customs - Equipo de Desarrollo
 * @version 1.0.0
 */
public final class VehiculoFormBuilder {

    private VehiculoFormBuilder() {
        // Clase de utilidad, no instanciable
    }

    /**
     * Muestra el dialogo para registrar un vehiculo nuevo.
     */
    public static void showNewDialog() {
        VBox form = buildForm(null);

        FormDialog dialog = new FormDialog(
                "Registrar vehiculo",
                form,
                () -> {
                    Map<String, Object> data = collectData(form);
                    Models.Vehiculo result = ApiService.create(
                            ApiResource.VEHICULO,
                            data,
                            Models.Vehiculo.class);
                    if (result != null) {
                        Notifier.success("Vehiculo registrado.");
                    } else {
                        Notifier.info("Modo solo interfaz",
                                "El vehiculo se capturo correctamente. "
                                + "Se enviara al servidor cuando la API "
                                + "este conectada.");
                    }
                    ApiEventBus.getInstance().notifyChange();
                });
        dialog.show();
    }

    /**
     * Muestra el dialogo para editar un vehiculo existente.
     *
     * @param vehiculo vehiculo a editar
     */
    public static void showEditDialog(Models.Vehiculo vehiculo) {
        VBox form = buildForm(vehiculo);

        FormDialog dialog = new FormDialog(
                "Editar vehiculo #" + vehiculo.idVehiculo(),
                form,
                () -> {
                    Map<String, Object> data = collectData(form);
                    ApiService.update(
                            ApiResource.VEHICULO,
                            vehiculo.idVehiculo(),
                            data,
                            Models.Vehiculo.class);
                    Notifier.info("Modo solo interfaz",
                            "Los cambios se guardaran cuando la API "
                            + "este conectada.");
                    ApiEventBus.getInstance().notifyChange();
                });
        dialog.show();
    }

    /**
     * Construye el formulario de captura de un vehiculo.
     *
     * @param vehiculo vehiculo existente para precargar, o null si es nuevo
     * @return contenedor con los campos del formulario
     */
    private static VBox buildForm(Models.Vehiculo vehiculo) {
        VBox form = new VBox(14);
        form.setPadding(new Insets(20, 24, 12, 24));

        // Cliente propietario
        List<Models.Cliente> clientes = ApiService.clientes();
        ComboBox<Models.Cliente> clienteCombo =
                FormFields.comboBox(clientes, null);
        clienteCombo.setConverter(clienteConverter());
        if (vehiculo != null) {
            clientes.stream()
                    .filter(c -> c.idCliente() == vehiculo.idCliente())
                    .findFirst()
                    .ifPresent(c ->
                            clienteCombo.getSelectionModel().select(c));
        }

        TextField placas = FormFields.textField(
                "Placas", "Ej: ABC-1234",
                vehiculo != null ? vehiculo.placas() : null);

        TextField marca = FormFields.textField(
                "Marca", "Ej: Toyota",
                vehiculo != null ? vehiculo.marca() : null);

        TextField modelo = FormFields.textField(
                "Modelo", "Ej: Corolla",
                vehiculo != null ? vehiculo.modelo() : null);

        TextField anio = FormFields.textField(
                "Anio", "Ej: 2022",
                vehiculo != null
                        ? String.valueOf(vehiculo.anio()) : null);

        TextField color = FormFields.textField(
                "Color", "Ej: Rojo",
                vehiculo != null ? vehiculo.color() : null);

        TextField kilometraje = FormFields.textField(
                "Kilometraje", "Ej: 15000",
                vehiculo != null
                        ? String.valueOf(vehiculo.kilometraje()) : null);

        form.setUserData(new Object[]{
                clienteCombo, placas, marca, modelo,
                anio, color, kilometraje});

        FormFields.addField(form, "Cliente propietario:", clienteCombo);
        FormFields.addField(form, "Placas:", placas);
        FormFields.addField(form, "Marca:", marca);
        FormFields.addField(form, "Modelo:", modelo);
        FormFields.addField(form, "Anio:", anio);
        FormFields.addField(form, "Color:", color);
        FormFields.addField(form, "Kilometraje:", kilometraje);

        return form;
    }

    /**
     * Recopila los datos capturados en el formulario.
     *
     * @param form formulario del cual extraer los datos
     * @return mapa de datos listo para enviar a la API
     */
    @SuppressWarnings("unchecked")
    private static Map<String, Object> collectData(VBox form) {
        Object[] f = (Object[]) form.getUserData();
        ComboBox<Models.Cliente> clienteCombo =
                (ComboBox<Models.Cliente>) f[0];
        TextField placas = (TextField) f[1];
        TextField marca = (TextField) f[2];
        TextField modelo = (TextField) f[3];
        TextField anio = (TextField) f[4];
        TextField color = (TextField) f[5];
        TextField kilometraje = (TextField) f[6];

        Map<String, Object> data = new HashMap<>();
        Models.Cliente cliente =
                clienteCombo.getSelectionModel().getSelectedItem();
        data.put("idCliente",
                cliente != null ? cliente.idCliente() : null);
        data.put("placas", placas.getText());
        data.put("marca", marca.getText());
        data.put("modelo", modelo.getText());
        data.put("anio", parseInt(anio.getText()));
        data.put("color", color.getText());
        data.put("kilometraje", parseInt(kilometraje.getText()));
        return data;
    }

    /**
     * Convierte texto a entero de forma segura.
     *
     * @param value texto a convertir
     * @return valor entero, o 0 si el texto no es valido
     */
    private static int parseInt(String value) {
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException | NullPointerException ex) {
            return 0;
        }
    }

    /**
     * @return convertidor que muestra el nombre completo del cliente
     */
    private static javafx.util.StringConverter<Models.Cliente>
            clienteConverter() {
        return new javafx.util.StringConverter<>() {
            @Override
            public String toString(Models.Cliente c) {
                return c == null ? "" : c.nombreCompleto();
            }

            @Override
            public Models.Cliente fromString(String string) {
                return null;
            }
        };
    }
}
