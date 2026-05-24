package com.lossantos.receptionist.view;

import com.lossantos.receptionist.model.Models;
import com.lossantos.receptionist.service.ApiService;
import com.lossantos.receptionist.util.Animations;
import com.lossantos.receptionist.util.Icons;
import com.lossantos.receptionist.view.components.StatCard;
import javafx.geometry.Insets;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;

import java.util.List;

/**
 * Vista de panel (dashboard) del recepcionista.
 *
 * <p>Muestra un resumen rapido de la actividad de la recepcion mediante
 * tarjetas de estadisticas (KPI): clientes registrados, vehiculos, citas
 * activas y pagos pendientes; ademas de una tarjeta con las citas del dia.</p>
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

        // --- Encabezado ---
        Text titulo = new Text("Panel de Recepcion");
        titulo.getStyleClass().add("page-title");
        Text subtitulo = new Text(
                "Resumen de la actividad de atencion al cliente");
        subtitulo.getStyleClass().add("page-subtitle");
        VBox header = new VBox(4, titulo, subtitulo);

        // --- Calculo de estadisticas ---
        List<Models.Cliente> clientes = ApiService.clientes();
        List<Models.Vehiculo> vehiculos = ApiService.vehiculos();
        List<Models.Cita> citas = ApiService.citas();
        List<Models.Pago> pagos = ApiService.pagos();
        List<Models.Mecanico> mecanicos = ApiService.mecanicos();
        List<Models.Repuesto> repuestos = ApiService.repuestos();

        long citasActivas = citas.stream()
                .filter(c -> !"Cancelada".equalsIgnoreCase(c.estadoCita())
                        && !"Completada".equalsIgnoreCase(c.estadoCita()))
                .count();
        long pagosPendientes = pagos.stream()
                .filter(p -> "Pendiente".equalsIgnoreCase(p.estadoPago()))
                .count();
        long mecanicosDisponibles = mecanicos.stream()
                .filter(Models.Mecanico::disponible)
                .count();
        long repuestosBajos = repuestos.stream()
                .filter(r -> r.stock() <= r.minStock())
                .count();

        // --- Tarjetas de estadisticas (KPI) ---
        FlowPane stats = new FlowPane(20, 20);
        stats.getChildren().addAll(
                new StatCard(Icons.clients(),
                        String.valueOf(clientes.size()),
                        "Clientes", "Registrados en el taller",
                        "accent-purple"),
                new StatCard(Icons.car(),
                        String.valueOf(vehiculos.size()),
                        "Vehiculos", "Autos de los clientes",
                        "accent-blue"),
                new StatCard(Icons.calendar(),
                        String.valueOf(citasActivas),
                        "Citas activas", "Programadas o confirmadas",
                        "accent-amber"),
                new StatCard(Icons.payment(),
                        String.valueOf(pagosPendientes),
                        "Pagos pendientes", "Esperan ser liquidados",
                        "accent-green"),
                new StatCard(Icons.mechanic(),
                        String.valueOf(mecanicosDisponibles),
                        "Mecanicos libres", "Disponibles para atencion",
                        "accent-blue"),
                new StatCard(Icons.inventory(),
                        String.valueOf(repuestosBajos),
                        "Stock bajo", "Repuestos por revisar",
                        "accent-amber"));

        // --- Tarjeta de citas proximas ---
        StringBuilder agenda = new StringBuilder();
        citas.stream()
                .filter(c -> "Programada".equalsIgnoreCase(c.estadoCita())
                        || "Confirmada".equalsIgnoreCase(c.estadoCita()))
                .forEach(c -> agenda.append("- ")
                        .append(c.fechaHora()).append("  ")
                        .append(c.clienteNombre()).append("  (")
                        .append(c.vehiculoDescripcion()).append(")\n"));

        VBox aviso = infoCard(
                "Proximas citas",
                agenda.length() == 0
                        ? "No hay citas activas en la agenda."
                        : agenda.toString().trim());

        page.getChildren().addAll(header, stats, aviso);
        Animations.staggerInUp(80, header, stats, aviso);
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
}
