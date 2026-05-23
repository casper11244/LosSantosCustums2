package com.lossantos.receptionist.view;

import com.lossantos.receptionist.session.UserSession;
import com.lossantos.receptionist.util.Animations;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;

public final class ProfileView {

    private ProfileView() { }

    public static Region build() {
        VBox page = new VBox(24);
        page.getStyleClass().add("page");
        page.setPadding(new Insets(28, 32, 32, 32));

        Text titulo = new Text("Mi Perfil");
        titulo.getStyleClass().add("page-title");
        Text subtitulo = new Text("Datos de tu cuenta desde el inicio de sesion");
        subtitulo.getStyleClass().add("page-subtitle");
        VBox header = new VBox(4, titulo, subtitulo);

        if (!UserSession.tieneEmpleado()) {
            VBox aviso = new VBox(6);
            aviso.getStyleClass().add("info-card");
            Text avisoTitle = new Text("Sin datos de empleado");
            avisoTitle.getStyleClass().add("info-card-title");
            Text avisoMsg = new Text(
                    "Inicia sesion desde la app de login para cargar tu perfil "
                    + "desde GET /api/empleado.");
            avisoMsg.getStyleClass().add("info-card-message");
            aviso.getChildren().addAll(avisoTitle, avisoMsg);
            page.getChildren().addAll(header, aviso);
            Animations.staggerInUp(80, header, aviso);
            return page;
        }

        VBox infoCard = new VBox(16);
        infoCard.getStyleClass().add("profile-card");
        infoCard.setMaxWidth(640);

        StackPane avatar = new StackPane(new Label(UserSession.iniciales()));
        avatar.getStyleClass().add("profile-avatar");

        Label nombre = new Label(UserSession.nombreCompleto());
        nombre.getStyleClass().add("profile-name");

        Label idTag = new Label("Empleado #" + UserSession.idEmpleado()
                + "  -  Cuenta #" + UserSession.idAutenticacion());
        idTag.getStyleClass().add("profile-id");

        VBox nameBox = new VBox(2, nombre, idTag);
        nameBox.setAlignment(Pos.CENTER_LEFT);
        HBox cardHeader = new HBox(18, avatar, nameBox);
        cardHeader.setAlignment(Pos.CENTER_LEFT);

        infoCard.getChildren().addAll(
                cardHeader,
                dataRow("Rol de acceso", UserSession.rol()),
                dataRow("RFC", UserSession.rfc()),
                dataRow("CURP", UserSession.curp()),
                dataRow("Telefono", UserSession.telefono()),
                dataRow("Correo", UserSession.email()),
                dataRow("Fecha de contratacion", UserSession.fechaContratacion()),
                dataRow("Salario mensual", UserSession.formatSalario()),
                dataRow("Taller asignado", UserSession.tallerTexto()));

        page.getChildren().addAll(header, infoCard);
        Animations.staggerInUp(80, header, infoCard);
        return page;
    }

    private static VBox dataRow(String label, String value) {
        Label labelText = new Label(label.toUpperCase());
        labelText.getStyleClass().add("profile-data-label");

        Label valueText = new Label(value == null || value.isBlank() ? "-" : value);
        valueText.getStyleClass().add("profile-data-value");
        valueText.setWrapText(true);

        return new VBox(4, labelText, valueText);
    }
}
