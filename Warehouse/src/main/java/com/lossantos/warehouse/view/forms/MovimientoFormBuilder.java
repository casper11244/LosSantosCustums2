package com.lossantos.warehouse.view.forms;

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
 * Constructor del formulario para registrar <b>Movimientos de Inventario</b>.
 *
 * <p>Permite al almacenista registrar una entrada o una salida de stock de un
 * repuesto concreto. El tipo de movimiento determina el signo de la cantidad
 * que se enviara a la API.</p>
 *
 * <p><b>Nota:</b> mientras la API no este conectada, el guardado solo muestra
 * una confirmacion y notifica al bus de eventos.</p>
 *
 * @author Los Santos Customs - Equipo de Desarrollo
 * @version 1.0.0
 */
public final class MovimientoFormBuilder {

    private MovimientoFormBuilder() {
        // Clase de utilidad, no instanciable
    }

    /**
     * Muestra el dialogo para registrar un movimiento de inventario nuevo.
     */
    public static void showNewDialog() {
        VBox form = buildForm();

        FormDialog dialog = new FormDialog(
                "Registrar movimiento de inventario",
                form,
                () -> {
                    Map<String, Object> data = collectData(form);
                    Models.MovimientoInventario result = ApiService.create(
                            ApiResource.MOVIMIENTO_INVENTARIO,
                            data,
                            Models.MovimientoInventario.class);
                    if (result != null) {
                        Notifier.success("Movimiento registrado.");
                    } else {
                        Notifier.info("Modo solo interfaz",
                                "El movimiento se capturo correctamente. "
                                + "Se enviara al servidor cuando la API "
                                + "este conectada.");
                    }
                    ApiEventBus.getInstance().notifyChange();
                });
        dialog.show();
    }

    /**
     * Construye el formulario de captura de un movimiento de inventario.
     *
     * @return contenedor con los campos del formulario
     */
    private static VBox buildForm() {
        VBox form = new VBox(14);
        form.setPadding(new Insets(20, 24, 12, 24));

        // Repuesto afectado
        List<Models.Repuesto> repuestos = ApiService.repuestos();
        ComboBox<Models.Repuesto> repuestoCombo =
                FormFields.comboBox(repuestos, null);
        repuestoCombo.setConverter(repuestoConverter());

        // Tipo de movimiento
        ComboBox<String> tipoCombo =
                FormFields.comboBox(List.of("entrada", "salida"), "entrada");

        TextField cantidad = FormFields.textField(
                "Cantidad", "Ej: 10", null);

        form.setUserData(new Object[]{repuestoCombo, tipoCombo, cantidad});

        FormFields.addField(form, "Repuesto:", repuestoCombo);
        FormFields.addField(form, "Tipo de movimiento:", tipoCombo);
        FormFields.addField(form, "Cantidad:", cantidad);

        return form;
    }

    /**
     * Recopila los datos capturados en el formulario.
     *
     * <p>Para una salida, la cantidad se envia en negativo, tal como espera
     * el endpoint {@code /api/movimiento-inventario}.</p>
     *
     * @param form formulario del cual extraer los datos
     * @return mapa de datos listo para enviar a la API
     */
    @SuppressWarnings("unchecked")
    private static Map<String, Object> collectData(VBox form) {
        Object[] f = (Object[]) form.getUserData();
        ComboBox<Models.Repuesto> repuestoCombo =
                (ComboBox<Models.Repuesto>) f[0];
        ComboBox<String> tipoCombo = (ComboBox<String>) f[1];
        TextField cantidad = (TextField) f[2];

        String tipo = tipoCombo.getSelectionModel().getSelectedItem();
        int valor = Math.abs(parseInt(cantidad.getText()));
        // Una salida resta stock: la cantidad va en negativo
        if ("salida".equals(tipo)) {
            valor = -valor;
        }

        Map<String, Object> data = new HashMap<>();
        Models.Repuesto repuesto =
                repuestoCombo.getSelectionModel().getSelectedItem();
        data.put("idRepuesto",
                repuesto != null ? repuesto.idRepuesto() : null);
        data.put("cantidad", valor);
        data.put("tipoMovimiento", tipo);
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
