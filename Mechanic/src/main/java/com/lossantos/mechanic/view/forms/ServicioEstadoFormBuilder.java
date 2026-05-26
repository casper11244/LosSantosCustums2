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
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Constructor de formularios para actualizar el <b>estado de un servicio</b>.
 *
 * <p>El mecanico avanza el estado de su trabajo (Pendiente -> En Progreso ->
 * Completado) y registra la fecha de entrega y observaciones tecnicas. Esta
 * es la principal operacion de escritura que el rol Mecanico realiza sobre el
 * recurso Servicio mediante {@code PATCH /api/servicio/{id}}.</p>
 *
 * <p>El endpoint espera el campo {@code idEstadoServicio} como numero; la
 * interfaz traduce el nombre del estado a su id consultando el catalogo
 * {@code /api/estado-servicio}.</p>
 *
 * @author Los Santos Customs - Equipo de Desarrollo
 * @version 2.0.0
 */
public final class ServicioEstadoFormBuilder {

    /** Estados validos que el mecanico puede asignar a un servicio. */
    private static final List<String> ESTADOS = List.of(
            "Pendiente", "En Progreso", "Requiere Aprobacion",
            "Completado", "Entregado");

    private ServicioEstadoFormBuilder() {
        // Clase de utilidad, no instanciable
    }

    /**
     * Muestra el dialogo para actualizar el estado de un servicio.
     *
     * @param servicio servicio a actualizar
     */
    public static void showUpdateDialog(Models.Servicio servicio) {
        VBox form = new VBox(14);
        form.setPadding(new Insets(20, 24, 12, 24));

        ComboBox<String> estadoCombo =
                FormFields.comboBox(ESTADOS,
                        com.lossantos.mechanic.service.NameResolver
                                .estadoDe(servicio));

        TextField fechaEntrega = FormFields.textField(
                "Fecha de entrega",
                "Ej: 2025-06-22T14:00:00",
                servicio.fechaEntrega());

        TextArea observaciones = FormFields.textArea(
                "Notas tecnicas del trabajo realizado",
                servicio.observaciones());

        form.setUserData(new Object[]{
                estadoCombo, fechaEntrega, observaciones});

        FormFields.addField(form, "Estado del servicio:", estadoCombo);
        FormFields.addField(form, "Fecha de entrega (ISO 8601):",
                fechaEntrega);
        FormFields.addField(form, "Observaciones:", observaciones);

        FormDialog dialog = new FormDialog(
                "Actualizar servicio #" + servicio.idServicio(),
                form,
                () -> {
                    Map<String, Object> data = collectData(form);
                    try {
                        ApiService.update(ApiResource.SERVICIO,
                                servicio.idServicio(), data);
                        Notifier.success(
                                "Servicio actualizado correctamente.");
                        ApiEventBus.getInstance().notifyChange();
                    } catch (Exception ex) {
                        Notifier.error("No se pudo actualizar el servicio:\n"
                                + ex.getMessage());
                    }
                });
        dialog.show();
    }

    /**
     * Recopila los datos capturados y arma el cuerpo JSON para la API.
     *
     * <p>Se traduce el nombre del estado a {@code idEstadoServicio}. Si la
     * traduccion falla (catalogo no disponible), se envia el nombre como
     * respaldo en {@code estadoServicio}.</p>
     *
     * @param form formulario del cual extraer los datos
     * @return mapa de datos con los nombres de campo de la API
     */
    private static Map<String, Object> collectData(VBox form) {
        Object[] fields = (Object[]) form.getUserData();
        @SuppressWarnings("unchecked")
        ComboBox<String> estadoCombo = (ComboBox<String>) fields[0];
        TextField fechaEntrega = (TextField) fields[1];
        TextArea observaciones = (TextArea) fields[2];

        String nombreEstado =
                estadoCombo.getSelectionModel().getSelectedItem();

        Map<String, Object> data = new HashMap<>();
        int idEstado = ApiService.resolverIdEstadoServicio(nombreEstado);
        if (idEstado > 0) {
            data.put("idEstadoServicio", idEstado);
        } else {
            // Respaldo si el catalogo de estados no esta disponible
            data.put("estadoServicio", nombreEstado);
        }
        data.put("fechaEntrega", emptyToNull(fechaEntrega.getText()));
        data.put("observaciones", emptyToNull(observaciones.getText()));
        return data;
    }

    /**
     * Convierte una cadena vacia en {@code null}.
     *
     * @param value texto a evaluar
     * @return {@code null} si esta vacio, el texto recortado en caso
     *         contrario
     */
    private static String emptyToNull(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }
}
