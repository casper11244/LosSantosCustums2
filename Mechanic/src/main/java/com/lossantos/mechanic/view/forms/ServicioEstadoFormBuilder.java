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
 * <p>El mecanico es responsable de avanzar el estado de su trabajo
 * (Pendiente -> En Progreso -> Completado) y de registrar la fecha de
 * entrega y observaciones tecnicas. Esta es una de las pocas operaciones de
 * escritura que el rol Mecanico realiza sobre el recurso Servicio.</p>
 *
 * @author Los Santos Customs - Equipo de Desarrollo
 * @version 1.0.0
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

        // Estado del servicio
        ComboBox<String> estadoCombo =
                FormFields.comboBox(ESTADOS, servicio.estadoServicio());

        // Fecha de entrega
        TextField fechaEntrega = FormFields.textField(
                "Fecha de entrega",
                "Ej: 2025-06-22T14:00:00",
                servicio.fechaEntrega());

        // Observaciones tecnicas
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
                    ApiService.update(
                            ApiResource.SERVICIO,
                            servicio.idServicio(),
                            data,
                            Models.Servicio.class);
                    Notifier.info("Modo solo interfaz",
                            "El estado del servicio se actualizara cuando "
                            + "la API este conectada.");
                    ApiEventBus.getInstance().notifyChange();
                });
        dialog.show();
    }

    /**
     * Recopila los datos capturados en el formulario.
     *
     * @param form formulario del cual extraer los datos
     * @return mapa de datos listo para enviar a la API
     */
    private static Map<String, Object> collectData(VBox form) {
        Object[] fields = (Object[]) form.getUserData();
        @SuppressWarnings("unchecked")
        ComboBox<String> estadoCombo = (ComboBox<String>) fields[0];
        TextField fechaEntrega = (TextField) fields[1];
        TextArea observaciones = (TextArea) fields[2];

        Map<String, Object> data = new HashMap<>();
        data.put("estadoServicio",
                estadoCombo.getSelectionModel().getSelectedItem());
        data.put("fechaEntrega", emptyToNull(fechaEntrega.getText()));
        data.put("observaciones", observaciones.getText());
        return data;
    }

    /**
     * Convierte una cadena vacia en null.
     *
     * @param value texto a evaluar
     * @return null si el texto esta vacio, el texto en caso contrario
     */
    private static String emptyToNull(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }
}
