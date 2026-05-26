package com.lossantos.receptionist.view;

import com.lossantos.receptionist.util.Animations;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;

/**
 * Vista del perfil del recepcionista.
 *
 * <p>Muestra los datos del recepcionista que ha iniciado sesion: nombre,
 * puesto, turno y taller asignado. En esta entrega es solo informativa.</p>
 *
 * @author Los Santos Customs - Equipo de Desarrollo
 * @version 1.0.0
 */
public final class ProfileView {

    private ProfileView() {
        // Clase de utilidad, no instanciable
    }

    /**
     * Construye la vista del perfil del recepcionista.
     *
     * @return region con la vista de perfil
     */
    public static Region build() {
        VBox page = new VBox(24);
        page.getStyleClass().add("page");
        page.setPadding(new Insets(28, 32, 32, 32));

        // --- Encabezado ---
        Text titulo = new Text("Mi Perfil");
        titulo.getStyleClass().add("page-title");
        Text subtitulo = new Text("Consulta los datos de tu cuenta");
        subtitulo.getStyleClass().add("page-subtitle");
        VBox header = new VBox(4, titulo, subtitulo);

        // --- Tarjeta de datos del recepcionista ---
        VBox infoCard = new VBox(16);
        infoCard.getStyleClass().add("profile-card");
        infoCard.setMaxWidth(620);

        StackPane avatar = new StackPane(new Label("DN"));
        avatar.getStyleClass().add("profile-avatar");

        Label nombre = new Label("Diana Nunez Robles");
        nombre.getStyleClass().add("profile-name");

        Label idTag = new Label("Recepcionista #2  -  Empleado #11");
        idTag.getStyleClass().add("profile-id");

        VBox nameBox = new VBox(2, nombre, idTag);
        nameBox.setAlignment(Pos.CENTER_LEFT);
        HBox cardHeader = new HBox(18, avatar, nameBox);
        cardHeader.setAlignment(Pos.CENTER_LEFT);

        infoCard.getChildren().addAll(
                cardHeader,
                dataRow("Puesto", "Recepcionista de Atencion al Cliente"),
                dataRow("Turno", "Matutino (08:00 - 16:00)"),
                dataRow("Taller asignado", "Los Santos Customs - Matriz"),
                dataRow("Correo", "diana.nunez@santoscustoms.com"));

        // --- Tarjeta informativa ---
        VBox aviso = new VBox(6);
        aviso.getStyleClass().add("info-card");
        Text avisoTitle = new Text("Datos de la cuenta");
        avisoTitle.getStyleClass().add("info-card-title");
        Text avisoMsg = new Text(
                "La edicion de tus datos personales estara disponible cuando "
                + "la API de empleados este conectada.");
        avisoMsg.getStyleClass().add("info-card-message");
        aviso.getChildren().addAll(avisoTitle, avisoMsg);

        page.getChildren().addAll(header, infoCard, aviso);
        Animations.staggerInUp(80, header, infoCard, aviso);
        return page;
    }

    /**
     * Crea una fila "etiqueta : valor" para la tarjeta de datos.
     *
     * @param label etiqueta del dato
     * @param value valor del dato
     * @return contenedor con la fila
     */
    private static VBox dataRow(String label, String value) {
        Label labelText = new Label(label.toUpperCase());
        labelText.getStyleClass().add("profile-data-label");

        Label valueText = new Label(
                value == null || value.isBlank() ? "-" : value);
        valueText.getStyleClass().add("profile-data-value");
        valueText.setWrapText(true);

        return new VBox(4, labelText, valueText);
    }
}
