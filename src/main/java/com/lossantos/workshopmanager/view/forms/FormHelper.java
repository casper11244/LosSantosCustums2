package com.lossantos.workshopmanager.view.forms;

import com.lossantos.workshopmanager.service.ApiService.ApiResult;
import com.lossantos.workshopmanager.util.ApiEventBus;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;

import java.util.Optional;
import java.util.function.Supplier;

/**
 * Utilidades compartidas por todos los formularios CRUD.
 *
 * Centraliza las alertas de exito/error y el flujo estandar de envio:
 * validar -> llamar al API -> notificar al EventBus para refrescar tablas.
 */
public final class FormHelper {

    private FormHelper() { }

    // =====================================================================
    //  ALERTAS
    // =====================================================================

    public static void info(String message) {
        Alert a = new Alert(Alert.AlertType.INFORMATION);
        a.setTitle("Listo");
        a.setHeaderText(null);
        a.setContentText(message);
        a.showAndWait();
    }

    public static void error(String message) {
        Alert a = new Alert(Alert.AlertType.ERROR);
        a.setTitle("No se pudo completar");
        a.setHeaderText(null);
        a.setContentText(message);
        a.getDialogPane().setMinHeight(javafx.scene.layout.Region.USE_PREF_SIZE);
        a.showAndWait();
    }

    public static boolean confirm(String header, String content) {
        Alert a = new Alert(Alert.AlertType.CONFIRMATION);
        a.setTitle("Confirmar");
        a.setHeaderText(header);
        a.setContentText(content);
        Optional<ButtonType> r = a.showAndWait();
        return r.isPresent() && r.get() == ButtonType.OK;
    }

    // =====================================================================
    //  FLUJO ESTANDAR DE ENVIO
    // =====================================================================

    /**
     * Ejecuta el flujo completo de guardado de un formulario.
     *
     * @param form          el FormBuilder a validar y recolectar
     * @param apiCall       la operacion del API a ejecutar (POST/PATCH/PUT)
     * @param successMsg    mensaje de exito a mostrar
     * @return true si la operacion fue exitosa (para que el dialogo se cierre)
     */
    public static boolean submit(FormBuilder form, Supplier<ApiResult> apiCall, String successMsg) {
        String validationError = form.validate();
        if (validationError != null) {
            error(validationError);
            return false;
        }
        ApiResult result;
        try {
            result = apiCall.get();
        } catch (Exception ex) {
            error("Error inesperado al contactar el servidor:\n" + ex.getMessage());
            return false;
        }
        if (result != null && result.ok) {
            info(successMsg);
            ApiEventBus.getInstance().notifyChange();
            return true;
        }
        error(result == null
                ? "El servidor no respondio."
                : result.message());
        return false;
    }

    /**
     * Ejecuta una eliminacion con confirmacion y refresco automatico.
     *
     * @param descripcion  texto para la confirmacion (ej. "el cliente Juan Perez")
     * @param apiCall      la operacion DELETE del API
     * @return true si se elimino correctamente
     */
    public static boolean delete(String descripcion, Supplier<ApiResult> apiCall) {
        if (!confirm("Eliminar registro",
                "Se eliminara " + descripcion + " de forma permanente.\n\u00bfContinuar?")) {
            return false;
        }
        ApiResult result;
        try {
            result = apiCall.get();
        } catch (Exception ex) {
            error("Error inesperado al eliminar:\n" + ex.getMessage());
            return false;
        }
        if (result != null && result.ok) {
            ApiEventBus.getInstance().notifyChange();
            return true;
        }
        error(result == null
                ? "El servidor no respondio."
                : result.message());
        return false;
    }
}
