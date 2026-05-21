package com.lossantos.mechanic.view;

import com.lossantos.mechanic.model.Models;
import com.lossantos.mechanic.service.ApiService;
import com.lossantos.mechanic.util.Animations;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;

import java.util.List;

/**
 * Vista de panel (dashboard) del mecanico.
 *
 * <p>Muestra un resumen rapido de la carga de trabajo del mecanico mediante
 * tarjetas de estadisticas: total de servicios asignados, cuantos estan en
 * progreso, pendientes y completados.</p>
 *
 * @author Los Santos Customs - Equipo de Desarrollo
 * @version 1.0.0
 */
public final class DashboardView {

    private DashboardView() {
        // Clase de utilidad, no instanciable
    }

    /**
     * Construye la vista del panel de resumen.
     *
     * @return region con el panel completo
     */
    public static Region build() {
        VBox page = new VBox(24);
        page.getStyleClass().add("page");
        page.setPadding(new Insets(28, 32, 32, 32));

        // --- Encabezado de bienvenida ---
        Models.Mecanico mecanico = ApiService.mecanicoActual();
        Text titulo = new Text("Hola, "
                + mecanico.nombreCompleto().split(" ")[0]);
        titulo.getStyleClass().add("page-title");
        Text subtitulo = new Text(
                "Este es el resumen de tu carga de trabajo de hoy");
        subtitulo.getStyleClass().add("page-subtitle");
        VBox header = new VBox(4, titulo, subtitulo);

        // --- Calculo de estadisticas ---
        List<Models.Servicio> misServicios = ApiService.misServicios();
        long total = misServicios.size();
        long enProgreso = contarPorEstado(misServicios, "En Progreso");
        long pendientes = contarPorEstado(misServicios, "Pendiente");
        long completados = contarPorEstado(misServicios, "Completado");

        // --- Tarjetas de estadisticas ---
        FlowPane stats = new FlowPane(20, 20);
        stats.getChildren().addAll(
                statCard("Servicios asignados", String.valueOf(total),
                        "stat-blue"),
                statCard("En progreso", String.valueOf(enProgreso),
                        "stat-amber"),
                statCard("Pendientes", String.valueOf(pendientes),
                        "stat-purple"),
                statCard("Completados", String.valueOf(completados),
                        "stat-green"));

        // --- Tarjeta de disponibilidad ---
        VBox disponibilidad = infoCard(
                "Tu disponibilidad",
                mecanico.disponible()
                        ? "Disponible para nuevos trabajos"
                        : "Ocupado - sin capacidad para nuevos trabajos",
                mecanico.disponible() ? "stat-green" : "stat-amber");

        page.getChildren().addAll(header, stats, disponibilidad);
        Animations.staggerInUp(80, header, stats, disponibilidad);
        return page;
    }

    /**
     * Crea una tarjeta de estadistica con un valor destacado.
     *
     * @param label      etiqueta descriptiva
     * @param value      valor numerico a destacar
     * @param accentClass clase de color de acento
     * @return tarjeta de estadistica
     */
    private static VBox statCard(String label, String value,
                                 String accentClass) {
        Text valueText = new Text(value);
        valueText.getStyleClass().add("stat-value");

        Label labelText = new Label(label);
        labelText.getStyleClass().add("stat-label");

        VBox card = new VBox(8, valueText, labelText);
        card.getStyleClass().addAll("stat-card", accentClass);
        card.setPadding(new Insets(20, 24, 20, 24));
        card.setPrefWidth(220);
        card.setAlignment(Pos.CENTER_LEFT);
        return card;
    }

    /**
     * Crea una tarjeta informativa de ancho completo.
     *
     * @param title       titulo de la tarjeta
     * @param message     mensaje a mostrar
     * @param accentClass clase de color de acento
     * @return tarjeta informativa
     */
    private static VBox infoCard(String title, String message,
                                 String accentClass) {
        Label titleLabel = new Label(title);
        titleLabel.getStyleClass().add("info-card-title");

        Label messageLabel = new Label(message);
        messageLabel.getStyleClass().add("info-card-message");

        VBox card = new VBox(6, titleLabel, messageLabel);
        card.getStyleClass().addAll("info-card", accentClass);
        card.setPadding(new Insets(20, 24, 20, 24));
        return card;
    }

    /**
     * Cuenta cuantos servicios estan en un estado concreto.
     *
     * @param servicios lista de servicios
     * @param estado    estado a contar
     * @return cantidad de servicios en ese estado
     */
    private static long contarPorEstado(List<Models.Servicio> servicios,
                                         String estado) {
        return servicios.stream()
                .filter(s -> estado.equalsIgnoreCase(s.estadoServicio()))
                .count();
    }
}
