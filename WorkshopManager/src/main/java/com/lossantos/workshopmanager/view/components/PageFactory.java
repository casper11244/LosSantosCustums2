package com.lossantos.workshopmanager.view.components;

import com.lossantos.workshopmanager.util.Animations;
import com.lossantos.workshopmanager.util.Icons;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.SVGPath;
import javafx.scene.text.Text;

import java.util.function.Function;
import java.util.function.Supplier;

/**
 * Fabrica de paginas con tabla.
 *
 * Construye de forma consistente cada modulo CRUD: titulo + subtitulo,
 * barra de herramientas (buscador + boton Nuevo + Actualizar) y la TableView.
 *
 * Se usa generica para soportar cualquier tipo de modelo.
 */
public final class PageFactory {

    private PageFactory() { }

    /**
     * Construye una pagina estandar con tabla.
     *
     * @param title       titulo de la pagina
     * @param subtitle    descripcion corta
     * @param table       TableView ya configurada con sus columnas
     * @param <T>         tipo del modelo
     */
    public static <T> VBox tablePage(String title, String subtitle, TableView<T> table, Supplier<java.util.List<T>> dataSupplier) {
        VBox root = new VBox(20);
        root.getStyleClass().add("page");
        root.setPadding(new Insets(28, 32, 32, 32));

        // ---- Encabezado ----
        VBox titleBox = new VBox(4);
        Text t = new Text(title);
        t.getStyleClass().add("page-title");
        Text s = new Text(subtitle);
        s.getStyleClass().add("page-subtitle");
        titleBox.getChildren().addAll(t, s);

        // ---- Barra de herramientas ----
        HBox toolbar = new HBox(12);
        toolbar.getStyleClass().add("toolbar");
        toolbar.setAlignment(Pos.CENTER_LEFT);

        TextField search = new TextField();
        search.setPromptText("Buscar...");
        search.getStyleClass().add("search-field");
        StackPane searchIcon = new StackPane(Icons.search());
        searchIcon.getStyleClass().add("search-icon");
        HBox searchBox = new HBox(searchIcon, search);
        searchBox.getStyleClass().add("search-box");
        searchBox.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(search, Priority.ALWAYS);
        HBox.setHgrow(searchBox, Priority.ALWAYS);

        Button refreshBtn = iconButton(Icons.refresh(), "Actualizar", "btn-ghost");
        // refrescar tabla con nueva peticion al API
        refreshBtn.setOnAction(e -> {
            try {
                java.util.List<T> fresh = dataSupplier.get();
                table.setItems(FXCollections.observableArrayList(fresh));
            } catch (Exception ex) {
                System.err.println("PageFactory: refresh failed -> " + ex.getMessage());
            }
        });
        // tambien suscribimos la misma accion al ApiEventBus para que al cambiar
        // la configuracion de API (host/credenciales) las vistas se refresquen
        // automaticamente sin necesidad de pulsar el boton.
        com.lossantos.workshopmanager.util.ApiEventBus.getInstance().addListener(() -> {
            try {
                java.util.List<T> fresh = dataSupplier.get();
                table.setItems(FXCollections.observableArrayList(fresh));
            } catch (Exception ex) {
                System.err.println("PageFactory: auto-refresh failed -> " + ex.getMessage());
            }
        });
        Button newBtn = iconButton(Icons.check(), "Nuevo registro", "btn-primary");

        toolbar.getChildren().addAll(searchBox, refreshBtn, newBtn);

        // ---- Tabla ----
        table.getStyleClass().add("data-table");
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        VBox.setVgrow(table, Priority.ALWAYS);

        VBox card = new VBox(0, table);
        card.getStyleClass().add("table-card");
        VBox.setVgrow(card, Priority.ALWAYS);

        root.getChildren().addAll(titleBox, toolbar, card);

        // animacion de entrada en cascada
        Animations.staggerInUp(70, titleBox, toolbar, card);

        return root;
    }

    /** Crea una columna sencilla de tabla con extractor de valor. */
    public static <T> TableColumn<T, String> col(String header, Function<T, String> extractor) {
        TableColumn<T, String> c = new TableColumn<>(header);
        c.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(extractor.apply(data.getValue())));
        return c;
    }

    /** Crea una TableView con datos cargados. */
    public static <T> TableView<T> tableOf(java.util.List<T> data) {
        ObservableList<T> obs = FXCollections.observableArrayList(data);
        TableView<T> tv = new TableView<>(obs);
        tv.setPlaceholder(new Label("Sin registros para mostrar"));
        return tv;
    }

    /** Boton con icono + texto. */
    public static Button iconButton(SVGPath icon, String text, String styleClass) {
        icon.getStyleClass().add("btn-icon");
        Button btn = new Button(text, icon);
        btn.getStyleClass().addAll("btn", styleClass);
        Animations.attachPressBounce(btn);
        return btn;
    }
}
