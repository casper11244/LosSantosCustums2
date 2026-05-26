package com.lossantos.mechanic.view.forms;

import com.lossantos.mechanic.config.ApiResource;
import com.lossantos.mechanic.model.Models;
import com.lossantos.mechanic.service.ApiService;
import com.lossantos.mechanic.util.ApiEventBus;
import com.lossantos.mechanic.view.components.FormDialog;
import com.lossantos.mechanic.view.components.FormFields;
import com.lossantos.mechanic.view.components.Notifier;
import javafx.geometry.Insets;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Constructor de formularios para el <b>Detalle de Repuesto</b> (refacciones
 * usadas en un servicio).
 *
 * <p>Permite al mecanico registrar, editar o eliminar que repuestos del
 * inventario aplico a un servicio. El cuerpo JSON enviado a {@code POST/PATCH
 * /api/detalle-repuesto} sigue la coleccion Postman: {@code idServicio},
 * {@code idRepuesto}, {@code cantidad} y {@code precioUnitario}.</p>
 *
 * @author Los Santos Customs - Equipo de Desarrollo
 * @version 2.0.0
 */
public final class DetalleRepuestoFormBuilder {

    private DetalleRepuestoFormBuilder() {
        // Clase de utilidad, no instanciable
    }

    /**
     * Muestra el dialogo para registrar un repuesto usado en un servicio.
     */
    public static void showNewDialog() {
        VBox form = buildForm(null);

        FormDialog dialog = new FormDialog(
                "Registrar repuesto usado",
                form,
                () -> {
                    Map<String, Object> data = collectData(form);
                    try {
                        ApiService.create(ApiResource.DETALLE_REPUESTO, data);
                        Notifier.success(
                                "Repuesto usado registrado correctamente.");
                        ApiEventBus.getInstance().notifyChange();
                    } catch (Exception ex) {
                        Notifier.error("No se pudo registrar el repuesto "
                                + "usado:\n" + ex.getMessage());
                    }
                });
        dialog.show();
    }

    /**
     * Muestra el dialogo para editar un repuesto usado existente.
     *
     * @param detalle detalle de repuesto a editar
     */
    public static void showEditDialog(Models.DetalleRepuesto detalle) {
        VBox form = buildForm(detalle);

        FormDialog dialog = new FormDialog(
                "Editar repuesto usado #" + detalle.idDetalleRepuesto(),
                form,
                () -> {
                    Map<String, Object> data = collectData(form);
                    try {
                        ApiService.update(ApiResource.DETALLE_REPUESTO,
                                detalle.idDetalleRepuesto(), data);
                        Notifier.success(
                                "Repuesto usado actualizado correctamente.");
                        ApiEventBus.getInstance().notifyChange();
                    } catch (Exception ex) {
                        Notifier.error("No se pudo actualizar el repuesto "
                                + "usado:\n" + ex.getMessage());
                    }
                });
        dialog.show();
    }

    /**
     * Elimina un repuesto usado tras confirmar con el usuario.
     *
     * @param detalle detalle de repuesto a eliminar
     */
    public static void deleteDetalle(Models.DetalleRepuesto detalle) {
        boolean confirmado = Notifier.confirm(
                "Eliminar repuesto usado",
                "¿Seguro que deseas eliminar el repuesto usado #"
                        + detalle.idDetalleRepuesto() + " (\""
                        + detalle.repuestoNombre() + "\")?\n"
                        + "Esta accion no se puede deshacer.");
        if (!confirmado) {
            return;
        }
        try {
            ApiService.delete(ApiResource.DETALLE_REPUESTO,
                    detalle.idDetalleRepuesto());
            Notifier.success("Repuesto usado eliminado correctamente.");
            ApiEventBus.getInstance().notifyChange();
        } catch (Exception ex) {
            Notifier.error("No se pudo eliminar el repuesto usado:\n"
                    + ex.getMessage());
        }
    }

    /**
     * Construye el formulario de captura de repuesto usado.
     *
     * @param detalle detalle existente para precargar, o null si es nuevo
     * @return contenedor VBox con los campos del formulario
     */
    private static VBox buildForm(Models.DetalleRepuesto detalle) {
        VBox form = new VBox(14);
        form.setPadding(new Insets(20, 24, 12, 24));

        // Servicio asociado
        List<Models.Servicio> servicios = ApiService.misServicios();
        ComboBox<Models.Servicio> servicioCombo =
                FormFields.comboBox(servicios, null);
        servicioCombo.setConverter(new javafx.util.StringConverter<>() {
            @Override
            public String toString(Models.Servicio s) {
                return s == null ? ""
                        : "#" + s.idServicio() + " - "
                        + com.lossantos.mechanic.service.NameResolver
                                .tipoDe(s);
            }

            @Override
            public Models.Servicio fromString(String s) {
                return null;
            }
        });

        // Repuesto del inventario
        List<Models.Repuesto> repuestos = ApiService.repuestos();
        ComboBox<Models.Repuesto> repuestoCombo =
                FormFields.comboBox(repuestos, null);
        repuestoCombo.setConverter(new javafx.util.StringConverter<>() {
            @Override
            public String toString(Models.Repuesto r) {
                return r == null ? ""
                        : r.nombre() + " (" + r.marca()
                        + ") - stock: " + r.stock();
            }

            @Override
            public Models.Repuesto fromString(String s) {
                return null;
            }
        });

        TextField cantidad = FormFields.textField(
                "Cantidad", "Ej: 4",
                detalle != null
                        ? String.valueOf(detalle.cantidad()) : null);

        TextField precioUnitario = FormFields.textField(
                "Precio unitario", "Ej: 350.00",
                detalle != null
                        ? String.valueOf(detalle.precioUnitario()) : null);

        // Precarga de selecciones en modo edicion
        if (detalle != null) {
            servicios.stream()
                    .filter(s -> s.idServicio() == detalle.idServicio())
                    .findFirst()
                    .ifPresent(s ->
                            servicioCombo.getSelectionModel().select(s));
            repuestos.stream()
                    .filter(r -> r.idRepuesto() == detalle.idRepuesto())
                    .findFirst()
                    .ifPresent(r ->
                            repuestoCombo.getSelectionModel().select(r));
        }

        form.setUserData(new Object[]{
                servicioCombo, repuestoCombo, cantidad, precioUnitario});

        FormFields.addField(form, "Servicio asociado:", servicioCombo);
        FormFields.addField(form, "Repuesto del inventario:", repuestoCombo);
        FormFields.addField(form, "Cantidad utilizada:", cantidad);
        FormFields.addField(form, "Precio unitario ($):", precioUnitario);

        return form;
    }

    /**
     * Recopila los datos capturados y arma el cuerpo JSON para la API.
     *
     * @param form formulario del cual extraer los datos
     * @return mapa de datos con los nombres de campo de la API
     */
    @SuppressWarnings("unchecked")
    private static Map<String, Object> collectData(VBox form) {
        Object[] fields = (Object[]) form.getUserData();
        ComboBox<Models.Servicio> servicioCombo =
                (ComboBox<Models.Servicio>) fields[0];
        ComboBox<Models.Repuesto> repuestoCombo =
                (ComboBox<Models.Repuesto>) fields[1];
        TextField cantidad = (TextField) fields[2];
        TextField precioUnitario = (TextField) fields[3];

        Map<String, Object> data = new HashMap<>();
        Models.Servicio servicio =
                servicioCombo.getSelectionModel().getSelectedItem();
        Models.Repuesto repuesto =
                repuestoCombo.getSelectionModel().getSelectedItem();
        data.put("idServicio",
                servicio != null ? servicio.idServicio() : null);
        data.put("idRepuesto",
                repuesto != null ? repuesto.idRepuesto() : null);
        data.put("cantidad", parseInt(cantidad.getText()));
        data.put("precioUnitario", parseDouble(precioUnitario.getText()));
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
     * Convierte texto a double de forma segura.
     *
     * @param value texto a convertir
     * @return valor numerico, o 0 si el texto no es valido
     */
    private static double parseDouble(String value) {
        try {
            return Double.parseDouble(value.trim());
        } catch (NumberFormatException | NullPointerException ex) {
            return 0.0;
        }
    }
}
