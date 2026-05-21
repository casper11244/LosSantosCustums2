package com.lossantos.mechanic.view.components;

import com.lossantos.mechanic.util.Animations;
import com.lossantos.mechanic.util.ApiEventBus;
import com.lossantos.mechanic.util.Icons;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.shape.SVGPath;
import javafx.scene.text.Text;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * Fabrica de paginas con tabla, de forma consistente para toda la app.
 *
 * <p>Replica el patron descrito en la guia de arquitectura: cada vista de
 * tabla se construye con un titulo, un subtitulo, una tabla y una barra de
 * herramientas (busqueda + refrescar, y opcionalmente acciones CRUD).</p>
 *
 * @author Los Santos Customs - Equipo de Desarrollo
 * @version 1.0.0
 */
public final class PageFactory {

    private PageFactory() {
        // Clase de utilidad, no instanciable
    }

    // ════════════════════════════════════════════════════════════════
    // CONSTRUCCION DE COLUMNAS Y TABLAS
    // ════════════════════════════════════════════════════════════════

    /**
     * Crea una columna de tabla que extrae un texto de cada fila.
     *
     * @param header    nombre del encabezado de la columna
     * @param extractor funcion que obtiene el texto a mostrar
     * @param <T>       tipo de objeto de cada fila
     * @return columna lista para agregar a una tabla
     */
    public static <T> TableColumn<T, String> col(
            String header, Function<T, String> extractor) {
        TableColumn<T, String> column = new TableColumn<>(header);
        column.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(
                        extractor.apply(data.getValue())));
        column.setReorderable(false);
        return column;
    }

    /**
     * Crea una tabla ya poblada con una lista de datos.
     *
     * @param data lista de elementos a mostrar
     * @param <T>  tipo de objeto de cada fila
     * @return tabla configurada con los datos
     */
    public static <T> TableView<T> tableOf(List<T> data) {
        TableView<T> table = new TableView<>();
        table.getItems().setAll(data);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.getStyleClass().add("data-table");
        table.setPlaceholder(new Label("Sin registros para mostrar"));
        return table;
    }

    // ════════════════════════════════════════════════════════════════
    // PAGINA SOLO LECTURA (sin CRUD)
    // ════════════════════════════════════════════════════════════════

    /**
     * Crea una pagina de solo lectura: encabezado, barra de busqueda y tabla.
     *
     * @param title        titulo de la pagina
     * @param subtitle     descripcion corta de la pagina
     * @param table        tabla ya configurada con columnas
     * @param dataSupplier proveedor de datos para refrescar la tabla
     * @param <T>          tipo de objeto de cada fila
     * @return contenedor VBox con la pagina completa
     */
    public static <T> VBox tablePage(String title,
                                     String subtitle,
                                     TableView<T> table,
                                     Supplier<List<T>> dataSupplier) {
        return buildPage(title, subtitle, table, dataSupplier, null);
    }

    // ════════════════════════════════════════════════════════════════
    // PAGINA CON ACCIONES (registrar / editar)
    // ════════════════════════════════════════════════════════════════

    /**
     * Crea una pagina con tabla y un boton de accion principal.
     *
     * <p>Pensada para vistas donde el mecanico SI registra informacion,
     * como la mano de obra o los repuestos usados.</p>
     *
     * @param title        titulo de la pagina
     * @param subtitle     descripcion corta de la pagina
     * @param table        tabla ya configurada con columnas
     * @param dataSupplier proveedor de datos para refrescar la tabla
     * @param actionLabel  texto del boton de accion principal
     * @param onAction     accion a ejecutar al pulsar el boton
     * @param <T>          tipo de objeto de cada fila
     * @return contenedor VBox con la pagina completa
     */
    public static <T> VBox tablePageWithAction(String title,
                                               String subtitle,
                                               TableView<T> table,
                                               Supplier<List<T>> dataSupplier,
                                               String actionLabel,
                                               Runnable onAction) {
        Button actionBtn = iconButton(Icons.plus(), actionLabel,
                "btn-primary");
        actionBtn.setOnAction(e -> onAction.run());
        return buildPage(title, subtitle, table, dataSupplier, actionBtn);
    }

    // ════════════════════════════════════════════════════════════════
    // CONSTRUCCION INTERNA DE LA PAGINA
    // ════════════════════════════════════════════════════════════════

    /**
     * Ensambla la estructura comun de cualquier pagina con tabla.
     *
     * @param title        titulo de la pagina
     * @param subtitle     subtitulo de la pagina
     * @param table        tabla a mostrar
     * @param dataSupplier proveedor de datos
     * @param actionBtn    boton de accion opcional (puede ser null)
     * @param <T>          tipo de objeto de cada fila
     * @return contenedor VBox de la pagina
     */
    private static <T> VBox buildPage(String title,
                                      String subtitle,
                                      TableView<T> table,
                                      Supplier<List<T>> dataSupplier,
                                      Button actionBtn) {
        // --- Encabezado ---
        Text titleText = new Text(title);
        titleText.getStyleClass().add("page-title");
        Text subtitleText = new Text(subtitle);
        subtitleText.getStyleClass().add("page-subtitle");
        VBox header = new VBox(4, titleText, subtitleText);

        // --- Barra de herramientas ---
        TextField searchField = new TextField();
        searchField.setPromptText("Buscar...");
        searchField.getStyleClass().add("search-field");
        HBox.setHgrow(searchField, Priority.ALWAYS);

        Button refreshBtn = iconButton(Icons.refresh(), "Actualizar",
                "btn-ghost");
        refreshBtn.setOnAction(e -> {
            table.getItems().setAll(dataSupplier.get());
            Animations.fadeIn(table, 220);
        });

        HBox toolbar = new HBox(12);
        toolbar.getStyleClass().add("toolbar");
        toolbar.setAlignment(Pos.CENTER_LEFT);
        toolbar.getChildren().addAll(searchField, refreshBtn);
        if (actionBtn != null) {
            toolbar.getChildren().add(actionBtn);
        }

        // --- Filtro de busqueda en vivo ---
        configureSearch(searchField, table, dataSupplier);

        // --- Refresco automatico via bus de eventos ---
        ApiEventBus.getInstance().addListener(() ->
                table.getItems().setAll(dataSupplier.get()));

        // --- Ensamblado ---
        VBox.setVgrow(table, Priority.ALWAYS);
        VBox page = new VBox(20, header, toolbar, table);
        page.getStyleClass().add("page");
        page.setPadding(new Insets(28, 32, 32, 32));

        Animations.staggerInUp(70, header, toolbar, table);
        return page;
    }

    /**
     * Configura el filtrado en vivo de la tabla segun el texto de busqueda.
     *
     * @param field        campo de texto de busqueda
     * @param table        tabla a filtrar
     * @param dataSupplier proveedor de la lista completa de datos
     * @param <T>          tipo de objeto de cada fila
     */
    private static <T> void configureSearch(TextField field,
                                             TableView<T> table,
                                             Supplier<List<T>> dataSupplier) {
        field.textProperty().addListener((obs, oldVal, newVal) -> {
            String filter = newVal == null
                    ? "" : newVal.trim().toLowerCase();
            if (filter.isEmpty()) {
                table.getItems().setAll(dataSupplier.get());
                return;
            }
            List<T> filtered = dataSupplier.get().stream()
                    .filter(item -> item.toString()
                            .toLowerCase().contains(filter))
                    .toList();
            table.getItems().setAll(filtered);
        });
    }

    // ════════════════════════════════════════════════════════════════
    // BOTONES
    // ════════════════════════════════════════════════════════════════

    /**
     * Crea un boton con icono SVG y texto, aplicando las clases de estilo.
     *
     * @param icon       icono SVG del boton
     * @param text       texto del boton
     * @param styleClass clase de estilo adicional (ej. "btn-primary")
     * @return boton configurado
     */
    public static Button iconButton(SVGPath icon, String text,
                                     String styleClass) {
        Button button = new Button(text);
        icon.getStyleClass().add("btn-icon");
        button.setGraphic(icon);
        button.getStyleClass().addAll("btn", styleClass);
        Animations.attachPressBounce(button);
        return button;
    }

    /**
     * Crea un contenedor de pagina vacio con el estilo base, util para
     * vistas personalizadas que no usan tabla.
     *
     * @return VBox con estilo de pagina
     */
    public static VBox emptyPage() {
        VBox page = new VBox(20);
        page.getStyleClass().add("page");
        page.setPadding(new Insets(28, 32, 32, 32));
        return page;
    }

    /**
     * @return un espaciador flexible que empuja el resto de elementos
     */
    public static Region spacer() {
        Region region = new Region();
        HBox.setHgrow(region, Priority.ALWAYS);
        return region;
    }
}
