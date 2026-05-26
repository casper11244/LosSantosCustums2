package com.lossantos.mechanic.view;

import com.lossantos.mechanic.model.Models;
import com.lossantos.mechanic.service.ApiService;
import com.lossantos.mechanic.util.Animations;
import com.lossantos.mechanic.util.Icons;
import com.lossantos.mechanic.view.components.StatCard;
import javafx.geometry.Insets;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;

import java.util.List;

/**
 * Vista de panel (dashboard) del mecanico.
 *
 * <p>Muestra un resumen rapido de la carga de trabajo del mecanico mediante
 * tarjetas de estadisticas (KPI): total de servicios asignados, cuantos
 * estan en progreso, pendientes y completados; ademas de una tarjeta con su
 * disponibilidad actual.</p>
 *
 * @author Los Santos Customs - Equipo de Desarrollo
 * @version 2.0.0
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

        // --- Tarjetas de estadisticas (KPI) ---
        FlowPane stats = new FlowPane(20, 20);
        stats.getChildren().addAll(
                new StatCard(Icons.wrench(), String.valueOf(total),
                        "Servicios asignados", "Trabajos a tu nombre",
                        "accent-purple"),
                new StatCard(Icons.checklist(), String.valueOf(enProgreso),
                        "En progreso", "Actualmente en taller",
                        "accent-amber"),
                new StatCard(Icons.calendar(), String.valueOf(pendientes),
                        "Pendientes", "Esperan ser iniciados",
                        "accent-blue"),
                new StatCard(Icons.check(), String.valueOf(completados),
                        "Completados", "Trabajos finalizados",
                        "accent-green"));

        // --- Tarjeta de disponibilidad ---
        VBox disponibilidad = infoCard(
                "Tu disponibilidad",
                mecanico.disponible()
                        ? "Estas DISPONIBLE para recibir nuevos trabajos."
                        : "Estas OCUPADO - sin capacidad para nuevos trabajos. "
                          + "Puedes cambiarlo desde Mi Perfil.");

        page.getChildren().addAll(header, stats, disponibilidad);
        Animations.staggerInUp(80, header, stats, disponibilidad);
        return page;
    }

    /**
     * Crea una tarjeta informativa de ancho completo.
     *
     * @param title   titulo de la tarjeta
     * @param message mensaje a mostrar
     * @return tarjeta informativa
     */
    private static VBox infoCard(String title, String message) {
        Text titleText = new Text(title);
        titleText.getStyleClass().add("info-card-title");

        Text messageText = new Text(message);
        messageText.getStyleClass().add("info-card-message");

        VBox card = new VBox(6, titleText, messageText);
        card.getStyleClass().add("info-card");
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
                .filter(s -> estado.equalsIgnoreCase(
                        com.lossantos.mechanic.service.NameResolver
                                .estadoDe(s)))
                .count();
    }
}
