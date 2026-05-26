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
 * Constructor de formularios para el <b>Detalle de Servicio</b> (mano de obra).
 *
 * <p>Permite al mecanico registrar, editar o eliminar el trabajo realizado en
 * un servicio. El cuerpo JSON enviado a {@code POST/PATCH
 * /api/detalle-servicio} sigue la coleccion Postman: {@code idServicio},
 * {@code concepto}, {@code descripcion}, {@code cantidad} y
 * {@code precioUnitario}. El campo {@code cantidad} representa el tiempo en
 * horas de la mano de obra.</p>
 *
 * @author Los Santos Customs - Equipo de Desarrollo
 * @version 2.0.0
 */
public final class DetalleServicioFormBuilder {

    private DetalleServicioFormBuilder() {
        // Clase de utilidad, no instanciable
    }

    /**
     * Muestra el dialogo para registrar una nueva linea de mano de obra.
     */
    public static void showNewDialog() {
        VBox form = buildForm(null);

        FormDialog dialog = new FormDialog(
                "Registrar mano de obra",
                form,
                () -> {
                    Map<String, Object> data = collectData(form);
                    try {
                        ApiService.create(ApiResource.DETALLE_SERVICIO, data);
                        Notifier.success(
                                "Mano de obra registrada correctamente.");
                        ApiEventBus.getInstance().notifyChange();
                    } catch (Exception ex) {
                        Notifier.error("No se pudo registrar la mano de "
                                + "obra:\n" + ex.getMessage());
                    }
                });
        dialog.show();
    }

    /**
     * Muestra el dialogo para editar una linea de mano de obra existente.
     *
     * @param detalle detalle de servicio a editar
     */
    public static void showEditDialog(Models.DetalleServicio detalle) {
        VBox form = buildForm(detalle);

        FormDialog dialog = new FormDialog(
                "Editar mano de obra #" + detalle.idDetalleServicio(),
                form,
                () -> {
                    Map<String, Object> data = collectData(form);
                    try {
                        ApiService.update(ApiResource.DETALLE_SERVICIO,
                                detalle.idDetalleServicio(), data);
                        Notifier.success(
                                "Mano de obra actualizada correctamente.");
                        ApiEventBus.getInstance().notifyChange();
                    } catch (Exception ex) {
                        Notifier.error("No se pudo actualizar la mano de "
                                + "obra:\n" + ex.getMessage());
                    }
                });
        dialog.show();
    }

    /**
     * Elimina una linea de mano de obra tras confirmar con el usuario.
     *
     * @param detalle detalle de servicio a eliminar
     */
    public static void deleteDetalle(Models.DetalleServicio detalle) {
        boolean confirmado = Notifier.confirm(
                "Eliminar mano de obra",
                "¿Seguro que deseas eliminar la mano de obra #"
                        + detalle.idDetalleServicio() + " (\""
                        + detalle.concepto() + "\")?\n"
                        + "Esta accion no se puede deshacer.");
        if (!confirmado) {
            return;
        }
        try {
            ApiService.delete(ApiResource.DETALLE_SERVICIO,
                    detalle.idDetalleServicio());
            Notifier.success("Mano de obra eliminada correctamente.");
            ApiEventBus.getInstance().notifyChange();
        } catch (Exception ex) {
            Notifier.error("No se pudo eliminar la mano de obra:\n"
                    + ex.getMessage());
        }
    }

    /**
     * Construye el formulario de captura de mano de obra.
     *
     * @param detalle detalle existente para precargar, o null si es nuevo
     * @return contenedor VBox con los campos del formulario
     */
    private static VBox buildForm(Models.DetalleServicio detalle) {
        VBox form = new VBox(14);
        form.setPadding(new Insets(20, 24, 12, 24));

        // Servicio asociado (de los servicios del mecanico)
        List<Models.Servicio> servicios = ApiService.misServicios();
        ComboBox<Models.Servicio> servicioCombo =
                FormFields.comboBox(servicios, null);
        servicioCombo.setConverter(servicioConverter());
        if (detalle != null) {
            servicios.stream()
                    .filter(s -> s.idServicio() == detalle.idServicio())
                    .findFirst()
                    .ifPresent(s ->
                            servicioCombo.getSelectionModel().select(s));
        }

        TextField concepto = FormFields.textField(
                "Concepto", "Ej: Cambio de aceite sintetico",
                detalle != null ? detalle.concepto() : null);

        TextField descripcion = FormFields.textField(
                "Descripcion", "Ej: Aceite sintetico 5W-30, mano de obra",
                null);

        TextField precioUnitario = FormFields.textField(
                "Precio por hora", "Ej: 850.00",
                detalle != null
                        ? String.valueOf(detalle.precioUnitario()) : null);

        TextField tiempoHoras = FormFields.textField(
                "Tiempo (horas)", "Ej: 1.5",
                detalle != null
                        ? String.valueOf(detalle.tiempoHoras()) : null);

        form.setUserData(new Object[]{
                servicioCombo, concepto, descripcion,
                precioUnitario, tiempoHoras});

        FormFields.addField(form, "Servicio asociado:", servicioCombo);
        FormFields.addField(form, "Concepto del trabajo:", concepto);
        FormFields.addField(form, "Descripcion (detalle):", descripcion);
        FormFields.addField(form, "Precio por hora ($):", precioUnitario);
        FormFields.addField(form, "Tiempo invertido (horas):", tiempoHoras);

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
        TextField concepto = (TextField) fields[1];
        TextField descripcion = (TextField) fields[2];
        TextField precioUnitario = (TextField) fields[3];
        TextField tiempoHoras = (TextField) fields[4];

        Map<String, Object> data = new HashMap<>();
        Models.Servicio servicio =
                servicioCombo.getSelectionModel().getSelectedItem();
        data.put("idServicio",
                servicio != null ? servicio.idServicio() : null);
        data.put("concepto", emptyToNull(concepto.getText()));
        data.put("descripcion", emptyToNull(descripcion.getText()));
        // La API guarda el tiempo de mano de obra en el campo "cantidad"
        data.put("cantidad", parseDouble(tiempoHoras.getText()));
        data.put("precioUnitario", parseDouble(precioUnitario.getText()));
        return data;
    }

    /**
     * Convierte una cadena vacia en {@code null}.
     *
     * @param value texto a evaluar
     * @return {@code null} si esta vacio, el texto recortado en otro caso
     */
    private static String emptyToNull(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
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

    /**
     * @return convertidor que muestra una descripcion legible del servicio
     */
    private static javafx.util.StringConverter<Models.Servicio>
            servicioConverter() {
        return new javafx.util.StringConverter<>() {
            @Override
            public String toString(Models.Servicio s) {
                return s == null ? ""
                        : "#" + s.idServicio() + " - "
                        + com.lossantos.mechanic.service.NameResolver
                                .tipoDe(s) + " ("
                        + com.lossantos.mechanic.service.NameResolver
                                .vehiculoDe(s) + ")";
            }

            @Override
            public Models.Servicio fromString(String string) {
                return null;
            }
        };
    }
}
