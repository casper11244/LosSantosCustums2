package com.lossantos.workshopmanager.view;

import com.lossantos.workshopmanager.model.Models;
import com.lossantos.workshopmanager.service.ApiService;
import com.lossantos.workshopmanager.util.Animations;
import com.lossantos.workshopmanager.view.forms.EmpleadoFormBuilder;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;

/**
 * Perfil del jefe de taller: datos desde GET /api/empleado (y autenticacion/taller).
 */
public final class ProfileView {

    private ProfileView() { }

    public static Region build() {
        Models.Empleado jefe = ApiService.jefeDeTaller();

        VBox page = new VBox(24);
        page.getStyleClass().add("page");
        page.setPadding(new Insets(28, 32, 32, 32));

        Text titulo = new Text("Mi Perfil");
        titulo.getStyleClass().add("page-title");
        Text subtitulo = new Text("Datos del jefe de taller en el sistema");
        subtitulo.getStyleClass().add("page-subtitle");
        VBox header = new VBox(4, titulo, subtitulo);

        if (jefe == null) {
            VBox aviso = new VBox(6);
            aviso.getStyleClass().add("info-card");
            Text avisoTitle = new Text("Sin datos de empleado");
            avisoTitle.getStyleClass().add("info-card-title");
            Text avisoMsg = new Text(
                    "No se encontro un empleado en GET /api/empleado.\n"
                    + "Registra al jefe de taller en Personal > Empleados "
                    + "o revisa la conexion en Ajustes.");
            avisoMsg.getStyleClass().add("info-card-message");
            aviso.getChildren().addAll(avisoTitle, avisoMsg);
            page.getChildren().addAll(header, aviso);
            Animations.staggerInUp(80, header, aviso);
            return page;
        }

        String correo = com.lossantos.workshopmanager.session.UserSession.isLoaded()
                ? com.lossantos.workshopmanager.session.UserSession.email()
                : ApiService.correoDeEmpleado(jefe);
        if (correo == null || correo.isBlank()) {
            correo = ApiService.correoDeEmpleado(jefe);
        }
        String taller = ApiService.nombreTallerDeEmpleado(jefe);

        VBox infoCard = new VBox(16);
        infoCard.getStyleClass().add("profile-card");
        infoCard.setMaxWidth(640);

        StackPane avatar = new StackPane(new Label(iniciales(jefe.nombreCompleto())));
        avatar.getStyleClass().add("profile-avatar");

        Label nombre = new Label(jefe.nombreCompleto());
        nombre.getStyleClass().add("profile-name");

        String rolTexto = jefe.rol() == null || jefe.rol().isBlank()
                ? "Jefe de Taller" : legibleRol(jefe.rol());
        Label idTag = new Label("Empleado #" + jefe.idEmpleado()
                + (jefe.idAutenticacion() != null
                ? "  -  Cuenta #" + jefe.idAutenticacion() : ""));
        idTag.getStyleClass().add("profile-id");

        VBox nameBox = new VBox(2, nombre, idTag);
        nameBox.setAlignment(Pos.CENTER_LEFT);
        HBox cardHeader = new HBox(18, avatar, nameBox);
        cardHeader.setAlignment(Pos.CENTER_LEFT);

        infoCard.getChildren().addAll(
                cardHeader,
                dataRow("Puesto", jefe.puesto()),
                dataRow("Rol de acceso", rolTexto),
                dataRow("RFC", jefe.rfc()),
                dataRow("CURP", jefe.curp()),
                dataRow("Telefono", jefe.telefono()),
                dataRow("Correo", correo),
                dataRow("Fecha de contratacion", jefe.fechaContratacion()),
                dataRow("Salario mensual", formatSalario(jefe.salarioMensual())),
                dataRow("Taller asignado", taller));

        Button editar = new Button("Editar mis datos");
        editar.getStyleClass().addAll("btn-primary", "btn-small");
        editar.setOnAction(e -> EmpleadoFormBuilder.showEditEmpleadoDialog(jefe));
        Animations.attachPressBounce(editar);

        page.getChildren().addAll(header, infoCard, editar);
        Animations.staggerInUp(80, header, infoCard, editar);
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

    private static String formatSalario(double salario) {
        if (salario <= 0) {
            return "-";
        }
        return String.format("$%,.2f MXN", salario);
    }

    private static String legibleRol(String rol) {
        return switch (rol.toLowerCase().trim()) {
            case "admin", "administrador" -> "Administrador";
            case "gerente", "jefe" -> "Jefe de Taller";
            default -> rol.substring(0, 1).toUpperCase() + rol.substring(1);
        };
    }

    private static String iniciales(String nombreCompleto) {
        if (nombreCompleto == null || nombreCompleto.isBlank()) {
            return "JT";
        }
        String[] partes = nombreCompleto.trim().split("\\s+");
        StringBuilder sb = new StringBuilder();
        sb.append(Character.toUpperCase(partes[0].charAt(0)));
        if (partes.length > 1) {
            sb.append(Character.toUpperCase(partes[1].charAt(0)));
        }
        return sb.toString();
    }
}
