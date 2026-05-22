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
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Constructor del formulario para los <b>Movimientos de Inventario</b>.
 *
 * <p>Permite al almacenista registrar, editar o eliminar una entrada o salida
 * de stock. El cuerpo JSON enviado a {@code POST/PATCH
 * /api/movimiento-inventario} sigue la coleccion Postman: {@code fecha},
 * {@code tipo} ({@code entrada}/{@code salida}), {@code cantidad},
 * {@code motivo}, {@code idRepuesto} e {@code idTaller}.</p>
 *
 * @author Los Santos Customs - Equipo de Desarrollo
 * @version 2.0.0
 */
public final class MovimientoFormBuilder {

    private MovimientoFormBuilder() {
        // Clase de utilidad, no instanciable
    }

    /**
     * Muestra el dialogo para registrar un movimiento de inventario nuevo.
     */
    public static void showNewDialog() {
        VBox form = buildForm(null);

        FormDialog dialog = new FormDialog(
                "Registrar movimiento de inventario",
                form,
                () -> {
                    Map<String, Object> data = collectData(form);
                    try {
                        ApiService.create(ApiResource.MOVIMIENTO_INVENTARIO,
                                data);
                        Notifier.success("Movimiento registrado correctamente.");
                        ApiEventBus.getInstance().notifyChange();
                    } catch (Exception ex) {
                        Notifier.error("No se pudo registrar el movimiento:\n"
                                + ex.getMessage());
                    }
                });
        dialog.show();
    }

    /**
     * Muestra el dialogo para editar un movimiento de inventario existente.
     *
     * @param movimiento movimiento a editar
     */
    public static void showEditDialog(Models.MovimientoInventario movimiento) {
        VBox form = buildForm(movimiento);

        FormDialog dialog = new FormDialog(
                "Editar movimiento #" + movimiento.idMovimiento(),
                form,
                () -> {
                    Map<String, Object> data = collectData(form);
                    try {
                        ApiService.update(ApiResource.MOVIMIENTO_INVENTARIO,
                                movimiento.idMovimiento(), data);
                        Notifier.success("Movimiento actualizado correctamente.");
                        ApiEventBus.getInstance().notifyChange();
                    } catch (Exception ex) {
                        Notifier.error("No se pudo actualizar el movimiento:\n"
                                + ex.getMessage());
                    }
                });
        dialog.show();
    }

    /**
     * Elimina un movimiento de inventario tras confirmar con el usuario.
     *
     * @param movimiento movimiento a eliminar
     */
    public static void deleteMovimiento(Models.MovimientoInventario movimiento) {
        boolean confirmado = Notifier.confirm(
                "Eliminar movimiento",
                "¿Seguro que deseas eliminar el movimiento #"
                        + movimiento.idMovimiento() + " ("
                        + movimiento.tipoMovimiento() + " de "
                        + movimiento.repuestoNombre() + ")?\n"
                        + "Esta accion no se puede deshacer.");
        if (!confirmado) {
            return;
        }
        try {
            ApiService.delete(ApiResource.MOVIMIENTO_INVENTARIO,
                    movimiento.idMovimiento());
            Notifier.success("Movimiento eliminado correctamente.");
            ApiEventBus.getInstance().notifyChange();
        } catch (Exception ex) {
            Notifier.error("No se pudo eliminar el movimiento:\n"
                    + ex.getMessage());
        }
    }

    /**
     * Construye el formulario de captura de un movimiento de inventario.
     *
     * @param movimiento movimiento existente para precargar, o null si es
     *                   nuevo
     * @return contenedor con los campos del formulario
     */
    private static VBox buildForm(Models.MovimientoInventario movimiento) {
        VBox form = new VBox(14);
        form.setPadding(new Insets(20, 24, 12, 24));

        // Repuesto afectado
        List<Models.Repuesto> repuestos = ApiService.repuestos();
        ComboBox<Models.Repuesto> repuestoCombo =
                FormFields.comboBox(repuestos, null);
        repuestoCombo.setConverter(repuestoConverter());
        if (movimiento != null) {
            repuestos.stream()
                    .filter(r -> r.idRepuesto() == movimiento.idRepuesto())
                    .findFirst()
                    .ifPresent(r ->
                            repuestoCombo.getSelectionModel().select(r));
        }

        // Tipo de movimiento
        ComboBox<String> tipoCombo =
                FormFields.comboBox(List.of("entrada", "salida"),
                        movimiento != null
                                ? movimiento.tipoMovimiento() : "entrada");

        TextField cantidad = FormFields.textField(
                "Cantidad", "Ej: 10",
                movimiento != null
                        ? String.valueOf(Math.abs(movimiento.cantidad()))
                        : null);

        TextField motivo = FormFields.textField(
                "Motivo", "Ej: Reabastecimiento semanal",
                movimiento != null ? movimiento.motivo() : null);

        form.setUserData(new Object[]{
                repuestoCombo, tipoCombo, cantidad, motivo});

        FormFields.addField(form, "Repuesto:", repuestoCombo);
        FormFields.addField(form, "Tipo de movimiento:", tipoCombo);
        FormFields.addField(form, "Cantidad:", cantidad);
        FormFields.addField(form, "Motivo:", motivo);

        return form;
    }

    /**
     * Recopila los datos capturados y arma el cuerpo JSON para la API.
     *
     * <p>La cantidad se envia siempre positiva; el campo {@code tipo}
     * indica si es {@code entrada} o {@code salida}, tal como espera el
     * endpoint {@code /api/movimiento-inventario}.</p>
     *
     * @param form formulario del cual extraer los datos
     * @return mapa de datos con los nombres de campo de la API
     */
    @SuppressWarnings("unchecked")
    private static Map<String, Object> collectData(VBox form) {
        Object[] f = (Object[]) form.getUserData();
        ComboBox<Models.Repuesto> repuestoCombo =
                (ComboBox<Models.Repuesto>) f[0];
        ComboBox<String> tipoCombo = (ComboBox<String>) f[1];
        TextField cantidad = (TextField) f[2];
        TextField motivo = (TextField) f[3];

        String tipo = tipoCombo.getSelectionModel().getSelectedItem();
        int valor = Math.abs(parseInt(cantidad.getText()));

        Map<String, Object> data = new HashMap<>();
        Models.Repuesto repuesto =
                repuestoCombo.getSelectionModel().getSelectedItem();
        data.put("idRepuesto",
                repuesto != null ? repuesto.idRepuesto() : null);
        data.put("tipo", tipo);
        data.put("cantidad", valor);
        String textoMotivo = motivo.getText();
        data.put("motivo",
                (textoMotivo == null || textoMotivo.isBlank())
                        ? null : textoMotivo.trim());
        // La fecha la asigna el servidor cuando llega null
        data.put("fecha", null);
        data.put("idTaller", ApiConfig.getInstance().getTallerId());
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
     * @return convertidor que muestra una descripcion legible del repuesto
     */
    private static javafx.util.StringConverter<Models.Repuesto>
            repuestoConverter() {
        return new javafx.util.StringConverter<>() {
            @Override
            public String toString(Models.Repuesto r) {
                return r == null ? ""
                        : r.nombre() + " (" + r.marca() + ")";
            }

            @Override
            public Models.Repuesto fromString(String string) {
                return null;
            }
        };
    }
}
