package com.lossantos.warehouse.view;

import com.lossantos.warehouse.model.Models;
import com.lossantos.warehouse.service.ApiService;
import com.lossantos.warehouse.util.Animations;
import com.lossantos.warehouse.util.Icons;
import com.lossantos.warehouse.view.components.StatCard;
import javafx.geometry.Insets;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;

import java.util.List;

/**
 * Vista de panel (dashboard) del almacen.
 *
 * <p>Muestra un resumen rapido del estado del inventario mediante tarjetas de
 * estadisticas (KPI): total de repuestos, unidades en stock, repuestos con
 * stock bajo y repuestos agotados; ademas de una tarjeta de aviso cuando hay
 * existencias por debajo del minimo.</p>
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
        Text titulo = new Text("Panel de Almacen");
        titulo.getStyleClass().add("page-title");
        Text subtitulo = new Text(
                "Resumen del estado actual del inventario");
        subtitulo.getStyleClass().add("page-subtitle");
        VBox header = new VBox(4, titulo, subtitulo);

        // --- Calculo de estadisticas ---
        List<Models.Repuesto> repuestos = ApiService.repuestos();
        long totalRepuestos = repuestos.size();
        int unidadesEnStock = repuestos.stream()
                .mapToInt(Models.Repuesto::stock).sum();
        long stockBajo = repuestos.stream()
                .filter(r -> r.stock() > 0 && r.stock() <= r.minStock())
                .count();
        long agotados = repuestos.stream()
                .filter(r -> r.stock() == 0)
                .count();
        long proveedores = ApiService.proveedores().size();

        // --- Tarjetas de estadisticas (KPI) ---
        FlowPane stats = new FlowPane(20, 20);
        stats.getChildren().addAll(
                new StatCard(Icons.box(), String.valueOf(totalRepuestos),
                        "Repuestos distintos", "Catalogo del inventario",
                        "accent-purple"),
                new StatCard(Icons.inventory(),
                        String.valueOf(unidadesEnStock),
                        "Unidades en stock", "Suma total de existencias",
                        "accent-blue"),
                new StatCard(Icons.alert(), String.valueOf(stockBajo),
                        "Con stock bajo", "Por debajo del minimo",
                        "accent-amber"),
                new StatCard(Icons.alert(), String.valueOf(agotados),
                        "Agotados", "Sin existencias",
                        "accent-green"),
                new StatCard(Icons.supplier(),
                        String.valueOf(proveedores),
                        "Proveedores", "Surten el taller",
                        "accent-purple"));

        // --- Tarjeta de aviso de inventario ---
        VBox aviso = infoCard(
                "Estado del inventario",
                (stockBajo + agotados) == 0
                        ? "Todo el inventario esta por encima del stock minimo."
                        : "Hay " + (stockBajo + agotados) + " repuesto(s) que "
                          + "necesitan reabastecimiento. Revisa la seccion de "
                          + "Repuestos y registra un movimiento de entrada.");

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
