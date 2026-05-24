package com.lossantos.receptionist.view.components;

/**
 * Excepcion usada para evitar cerrar un formulario cuando hay datos invalidos.
 */
public class FormValidationException extends RuntimeException {

    public FormValidationException(String message) {
        super(message);
    }
}
