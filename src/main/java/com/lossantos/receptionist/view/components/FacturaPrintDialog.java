package com.lossantos.receptionist.view.components;

import com.lossantos.receptionist.model.Models;
import com.lossantos.receptionist.service.FacturaHtmlBuilder;
import com.lossantos.receptionist.service.FacturaPrintSupport;
import com.lossantos.receptionist.util.WindowSizing;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.web.WebView;
import javafx.stage.Modality;
import javafx.stage.Stage;

/**
 * Vista previa de factura en HTML y dialogo de impresion del sistema.
 */
public final class FacturaPrintDialog {

    private FacturaPrintDialog() { }

    public static void show(Models.DetalleFacturaCompleta detalle) {
        String html = FacturaHtmlBuilder.build(detalle);

        WebView webView = new WebView();
        webView.setMinSize(400, 400);
        BorderPane.setAlignment(webView, Pos.CENTER);
        VBox.setVgrow(webView, Priority.ALWAYS);

        Button imprimir = new Button("Imprimir");
        imprimir.getStyleClass().addAll("btn", "btn-primary");
        imprimir.setDisable(true);

        Button guardarPdf = new Button("Guardar PDF");
        guardarPdf.getStyleClass().addAll("btn", "btn-ghost");
        guardarPdf.setDisable(true);

        Button cerrar = new Button("Cerrar");
        cerrar.getStyleClass().addAll("btn", "btn-ghost");

        Runnable habilitarBotones = () -> {
            imprimir.setDisable(false);
            guardarPdf.setDisable(false);
        };

        Runnable accionImprimir = () -> {
            imprimir.setDisable(true);
            guardarPdf.setDisable(true);
            FacturaPrintSupport.imprimir(webView, imprimir.getScene().getWindow(), html, () -> {
                imprimir.setDisable(false);
                guardarPdf.setDisable(false);
            });
        };
        Runnable accionPdf = () ->
                FacturaPrintSupport.guardarPdf(html, guardarPdf.getScene().getWindow(),
                        detalle.idFacturacion());

        imprimir.setOnAction(e -> accionImprimir.run());
        guardarPdf.setOnAction(e -> accionPdf.run());
        cerrar.setOnAction(e -> ((Stage) cerrar.getScene().getWindow()).close());

        FacturaPrintSupport.bindPrintBridge(
                webView, accionImprimir, accionPdf, habilitarBotones);

        webView.getEngine().loadContent(html);

        HBox actions = new HBox(12, imprimir, guardarPdf, cerrar);
        actions.setAlignment(Pos.CENTER_RIGHT);
        actions.setPadding(new Insets(12, 16, 12, 16));

        BorderPane root = new BorderPane();
        root.setCenter(webView);
        root.setBottom(actions);

        Stage stage = new Stage();
        stage.setTitle("Factura #" + detalle.idFacturacion());
        stage.initModality(Modality.APPLICATION_MODAL);
        stage.setScene(new Scene(root));
        WindowSizing.applyFacturaPreview(stage);
        stage.show();
    }
}
