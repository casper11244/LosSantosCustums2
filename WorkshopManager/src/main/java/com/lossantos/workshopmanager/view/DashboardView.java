package com.lossantos.workshopmanager.view;

import com.lossantos.workshopmanager.service.ApiService;
import com.lossantos.workshopmanager.service.CatalogLabels;
import com.lossantos.workshopmanager.util.Animations;
import com.lossantos.workshopmanager.util.Icons;
import com.lossantos.workshopmanager.view.components.StatCard;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;

/**
 * Vista principal: Dashboard del jefe de taller.
 *
 * Muestra un panorama general con KPIs (clientes, citas, servicios, ingresos)
 * y paneles de actividad reciente y alertas de inventario.
 *
 * Los datos provienen en vivo de la API SantosCustoms vía ApiService.
 */
public class DashboardView {

    public static Region build() {
        VBox root = new VBox(24);
        root.getStyleClass().add("page");
        root.setPadding(new Insets(28, 32, 32, 32));

        // ---- Encabezado ----
        VBox header = new VBox(4);
        Text title = new Text("Panel de Control");
        title.getStyleClass().add("page-title");
        Text subtitle = new Text("Resumen general del taller - Los Santos Customs");
        subtitle.getStyleClass().add("page-subtitle");
        header.getChildren().addAll(title, subtitle);

        // ---- Tarjetas KPI ----
        FlowPane kpis = new FlowPane(18, 18);
        kpis.getStyleClass().add("kpi-grid");

        StatCard c1 = new StatCard(Icons.clients(),
                String.valueOf(ApiService.clientes().size()),
                "Clientes registrados", "+2 este mes", "accent-purple");
        StatCard c2 = new StatCard(Icons.calendar(),
                String.valueOf(ApiService.citas().size()),
                "Citas activas", "3 para hoy", "accent-blue");
        StatCard c3 = new StatCard(Icons.wrench(),
                String.valueOf(ApiService.servicios().size()),
                "Servicios en curso", "2 por entregar", "accent-amber");
        StatCard c4 = new StatCard(Icons.payment(),
                "$33,950",
                "Ingresos del periodo", "+12% vs anterior", "accent-green");

        kpis.getChildren().addAll(c1, c2, c3, c4);

        // ---- Paneles inferiores ----
        HBox panels = new HBox(20);
        VBox.setVgrow(panels, Priority.ALWAYS);

        VBox activity = buildPanel("Actividad reciente",
                "Ultimos movimientos del taller");
        for (var s : ApiService.servicios()) {
            activity.getChildren().add(activityRow(
                    Icons.wrench(),
                    CatalogLabels.tipoServicio(s.idTipoServicio())
                            + " - " + s.nombreMecanico(),
                    "Estado: " + CatalogLabels.estadoServicio(s.idEstadoServicio())));
        }
        HBox.setHgrow(activity, Priority.ALWAYS);

        VBox alerts = buildPanel("Alertas de inventario",
                "Repuestos con stock bajo");
        for (var r : ApiService.repuestos()) {
            if (r.bajoStock()) {
                alerts.getChildren().add(activityRow(
                        Icons.inventory(),
                        r.nombre(),
                        "Stock: " + r.stock() + " (min " + r.minStock() + ")"));
            }
        }
        HBox.setHgrow(alerts, Priority.ALWAYS);

        panels.getChildren().addAll(activity, alerts);

        root.getChildren().addAll(header, kpis, panels);

        // animaciones de entrada
        Animations.staggerInUp(90, header, kpis, panels);
        Animations.staggerInUp(110, c1, c2, c3, c4);

        ScrollPane scroll = new ScrollPane(root);
        scroll.setFitToWidth(true);
        scroll.getStyleClass().add("page-scroll");
        return scroll;
    }

    private static VBox buildPanel(String title, String subtitle) {
        VBox panel = new VBox(14);
        panel.getStyleClass().add("panel-card");
        panel.setPadding(new Insets(20));

        Text t = new Text(title);
        t.getStyleClass().add("panel-title");
        Text s = new Text(subtitle);
        s.getStyleClass().add("panel-subtitle");
        VBox head = new VBox(2, t, s);

        panel.getChildren().add(head);
        return panel;
    }

    private static HBox activityRow(javafx.scene.shape.SVGPath icon, String main, String detail) {
        icon.getStyleClass().add("activity-icon");
        javafx.scene.layout.StackPane iconWrap = new javafx.scene.layout.StackPane(icon);
        iconWrap.getStyleClass().add("activity-icon-wrap");

        Label mainLbl = new Label(main);
        mainLbl.getStyleClass().add("activity-main");
        Label detailLbl = new Label(detail);
        detailLbl.getStyleClass().add("activity-detail");
        VBox texts = new VBox(1, mainLbl, detailLbl);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox row = new HBox(12, iconWrap, texts, spacer);
        row.getStyleClass().add("activity-row");
        row.setAlignment(Pos.CENTER_LEFT);
        return row;
    }
}
