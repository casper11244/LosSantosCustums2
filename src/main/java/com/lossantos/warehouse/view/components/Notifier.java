package com.lossantos.warehouse.view.components;

import javafx.scene.control.Alert;

/**
 * Utilidad centralizada para mostrar mensajes al usuario.
 *
 * <p>Evita repetir la creacion manual de {@link Alert} en cada formulario y
 * mantiene un estilo de mensajes uniforme en toda la aplicacion.</p>
 *
 * @author Los Santos Customs - Equipo de Desarrollo
 * @version 1.0.0
 */
public final class Notifier {

    private Notifier() {
        // Clase de utilidad, no instanciable
    }

    /**
     * Muestra un mensaje de exito.
     *
     * @param message texto del mensaje
     */
    public static void success(String message) {
        show(Alert.AlertType.INFORMATION, "Operacion exitosa", message);
    }

    /**
     * Muestra un mensaje de error.
     *
     * @param message texto del mensaje
     */
    public static void error(String message) {
        show(Alert.AlertType.ERROR, "Error", message);
    }

    /**
     * Muestra un mensaje informativo.
     *
     * @param title   titulo del mensaje
     * @param message texto del mensaje
     */
    public static void info(String title, String message) {
        show(Alert.AlertType.INFORMATION, title, message);
    }

    /**
     * Muestra un mensaje de advertencia.
     *
     * @param message texto del mensaje
     */
    public static void warn(String message) {
        show(Alert.AlertType.WARNING, "Atencion", message);
    }

    /**
     * Muestra un dialogo de confirmacion (Aceptar / Cancelar).
     *
     * @param title   titulo del dialogo
     * @param message pregunta a confirmar
     * @return {@code true} si el usuario pulso Aceptar
     */
    public static boolean confirm(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        return alert.showAndWait()
                .filter(b -> b == javafx.scene.control.ButtonType.OK)
                .isPresent();
    }

    /**
     * Construye y muestra un alert generico.
     *
     * @param type    tipo de alert
     * @param title   titulo de la ventana
     * @param message contenido del mensaje
     */
    private static void show(Alert.AlertType type,
                             String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
