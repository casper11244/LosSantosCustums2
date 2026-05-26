package com.lossantos.mechanic.view;

import com.lossantos.mechanic.model.Models;
import com.lossantos.mechanic.service.ApiService;
import com.lossantos.mechanic.session.UserSession;
import com.lossantos.mechanic.util.Animations;
import com.lossantos.mechanic.view.components.Notifier;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.ToggleButton;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;

/**
 * Vista del perfil del mecanico.
 *
 * <p>Muestra los datos del mecanico que ha iniciado sesion: nombre,
 * especialidad y certificaciones. Incluye un interruptor para que el
 * mecanico marque su disponibilidad (disponible / ocupado), que es la unica
 * propiedad de su perfil que puede modificar.</p>
 *
 * @author Los Santos Customs - Equipo de Desarrollo
 * @version 1.0.0
 */
public final class ProfileView {

    private ProfileView() {
        // Clase de utilidad, no instanciable
    }

    /**
     * Construye la vista del perfil del mecanico.
     *
     * @return region con la vista de perfil
     */
    public static Region build() {
        Models.Mecanico mecanico = ApiService.mecanicoActual();
        var empleadoOpt = UserSession.empleado();

        VBox page = new VBox(24);
        page.getStyleClass().add("page");
        page.setPadding(new Insets(28, 32, 32, 32));

        // --- Encabezado ---
        Text titulo = new Text("Mi Perfil");
        titulo.getStyleClass().add("page-title");
        Text subtitulo = new Text(
                "Consulta tus datos y administra tu disponibilidad");
        subtitulo.getStyleClass().add("page-subtitle");
        VBox header = new VBox(4, titulo, subtitulo);

        // --- Tarjeta de datos del mecanico ---
        VBox infoCard = new VBox(16);
        infoCard.getStyleClass().add("profile-card");
        infoCard.setMaxWidth(620);

        // Cabecera de la tarjeta: avatar + nombre + id
        String nombreMostrar = empleadoOpt.map(Models.Empleado::nombreCompleto)
                .filter(s -> !s.isBlank())
                .orElse(mecanico.nombreCompleto());
        int idEmp = empleadoOpt.map(Models.Empleado::idEmpleado)
                .orElse(mecanico.idEmpleado());

        javafx.scene.layout.StackPane avatar =
                new javafx.scene.layout.StackPane(
                        new Label(iniciales(nombreMostrar)));
        avatar.getStyleClass().add("profile-avatar");

        Label nombre = new Label(nombreMostrar);
        nombre.getStyleClass().add("profile-name");

        Label idTag = new Label("Mecanico #" + mecanico.idMecanico()
                + "  -  Empleado #" + idEmp
                + (UserSession.idAutenticacion() > 0
                ? "  -  Cuenta #" + UserSession.idAutenticacion() : ""));
        idTag.getStyleClass().add("profile-id");

        VBox nameBox = new VBox(2, nombre, idTag);
        nameBox.setAlignment(Pos.CENTER_LEFT);
        HBox cardHeader = new HBox(18, avatar, nameBox);
        cardHeader.setAlignment(Pos.CENTER_LEFT);

        infoCard.getChildren().add(cardHeader);
        empleadoOpt.ifPresent(emp -> infoCard.getChildren().addAll(
                dataRow("RFC", emp.rfc()),
                dataRow("CURP", emp.curp()),
                dataRow("Telefono", emp.telefono()),
                dataRow("Correo", UserSession.email()),
                dataRow("Fecha de contratacion", emp.fechaContratacion()),
                dataRow("Salario mensual", formatSalario(emp.salarioMensual())),
                dataRow("Rol", emp.rol()),
                dataRow("Taller", emp.idTaller() != null
                        ? "Taller #" + emp.idTaller() : "-")));
        infoCard.getChildren().addAll(
                dataRow("Especialidad", mecanico.especialidad()),
                dataRow("Certificaciones", mecanico.certificaciones()));

        // --- Tarjeta de disponibilidad ---
        VBox dispCard = new VBox(12);
        dispCard.getStyleClass().add("profile-card");
        dispCard.setMaxWidth(620);

        Label dispTitle = new Label("Disponibilidad");
        dispTitle.getStyleClass().add("profile-section-title");

        Label dispDesc = new Label(
                "Indica si estas disponible para recibir nuevos servicios.");
        dispDesc.getStyleClass().add("profile-section-desc");
        dispDesc.setWrapText(true);

        ToggleButton dispToggle = new ToggleButton();
        dispToggle.getStyleClass().add("toggle-switch");
        dispToggle.setSelected(mecanico.disponible());
        actualizarToggle(dispToggle);
        dispToggle.setOnAction(e -> {
            actualizarToggle(dispToggle);
            boolean disponible = dispToggle.isSelected();
            try {
                java.util.Map<String, Object> data =
                        new java.util.HashMap<>();
                data.put("disponible", disponible);
                // Se reenvian los campos que el endpoint espera para no
                // perderlos en la actualizacion parcial.
                data.put("especialidad", mecanico.especialidad());
                data.put("idEmpleado", mecanico.idEmpleado());
                com.lossantos.mechanic.service.ApiService.update(
                        com.lossantos.mechanic.config.ApiResource.MECANICO,
                        mecanico.idMecanico(), data);
                Notifier.success(disponible
                        ? "Ahora estas disponible para nuevos servicios."
                        : "Te marcaste como ocupado.");
            } catch (Exception ex) {
                // Revertir el toggle si la API rechazo el cambio
                dispToggle.setSelected(!disponible);
                actualizarToggle(dispToggle);
                Notifier.error("No se pudo actualizar tu disponibilidad:\n"
                        + ex.getMessage());
            }
        });

        HBox dispRow = new HBox(16, dispToggle);
        dispRow.setAlignment(Pos.CENTER_LEFT);

        dispCard.getChildren().addAll(dispTitle, dispDesc, dispRow);

        page.getChildren().addAll(header, infoCard, dispCard);
        Animations.staggerInUp(80, header, infoCard, dispCard);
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

    /**
     * Actualiza el texto y el estilo del interruptor segun su estado.
     *
     * @param toggle interruptor de disponibilidad
     */
    private static void actualizarToggle(ToggleButton toggle) {
        if (toggle.isSelected()) {
            toggle.setText("Disponible");
            toggle.getStyleClass().remove("toggle-off");
            if (!toggle.getStyleClass().contains("toggle-on")) {
                toggle.getStyleClass().add("toggle-on");
            }
        } else {
            toggle.setText("Ocupado");
            toggle.getStyleClass().remove("toggle-on");
            if (!toggle.getStyleClass().contains("toggle-off")) {
                toggle.getStyleClass().add("toggle-off");
            }
        }
    }

    /**
     * Obtiene las iniciales (hasta dos) de un nombre completo.
     *
     * @param nombreCompleto nombre del que extraer las iniciales
     * @return iniciales en mayuscula
     */
    private static String formatSalario(double salario) {
        if (salario <= 0) {
            return "-";
        }
        return String.format("$%,.2f MXN", salario);
    }

    private static String iniciales(String nombreCompleto) {
        if (nombreCompleto == null || nombreCompleto.isBlank()) {
            return "M";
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
