package com.lossantos.receptionist.view.components;

import com.lossantos.receptionist.util.Animations;
import com.lossantos.receptionist.util.Icons;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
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

import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * Fabrica de paginas con tabla para la interfaz del Mecanico.
 *
 * <p>Construye de forma consistente cada modulo: encabezado (titulo +
 * subtitulo), barra de herramientas (buscador + boton actualizar + boton de
 * accion opcional) y la tabla dentro de una tarjeta. Aplica animaciones de
 * entrada en cascada.</p>
 *
 * @author Los Santos Customs - Equipo de Desarrollo
 * @version 2.0.0
 */
public final class PageFactory {

    private PageFactory() {
        // Clase de utilidad, no instanciable
    }

    // ════════════════════════════════════════════════════════════════
    // COLUMNAS Y TABLAS
    // ════════════════════════════════════════════════════════════════

    /**
     * Crea una columna de tabla con un extractor de texto.
     *
     * @param header    titulo de la columna
     * @param extractor funcion que obtiene el texto de cada fila
     * @param <T>       tipo de objeto de cada fila
     * @return columna configurada
     */
    public static <T> TableColumn<T, String> col(
            String header, Function<T, String> extractor) {
        TableColumn<T, String> column = new TableColumn<>(header);
        column.setCellValueFactory(data ->
                new SimpleStringProperty(extractor.apply(data.getValue())));
        return column;
    }

    /**
     * Crea una {@code TableView} con los datos cargados.
     *
     * @param data datos iniciales
     * @param <T>  tipo de objeto de cada fila
     * @return tabla con los datos
     */
    public static <T> TableView<T> tableOf(List<T> data) {
        TableView<T> table = new TableView<>(
                FXCollections.observableArrayList(data));
        table.setPlaceholder(new Label("Sin registros para mostrar"));
        return table;
    }

    // ════════════════════════════════════════════════════════════════
    // PAGINA ESTANDAR (solo consulta)
    // ════════════════════════════════════════════════════════════════

    /**
     * Crea una pagina estandar con tabla (sin boton de accion).
     *
     * @param title        titulo de la pagina
     * @param subtitle     descripcion corta
     * @param table        tabla ya configurada con columnas
     * @param dataSupplier proveedor de datos para refrescar
     * @param <T>          tipo de objeto de cada fila
     * @return contenedor con la pagina completa
     */
    public static <T> VBox tablePage(String title,
                                     String subtitle,
                                     TableView<T> table,
                                     Supplier<List<T>> dataSupplier) {
        return buildPage(title, subtitle, table, dataSupplier, null);
    }

    // ════════════════════════════════════════════════════════════════
    // PAGINA CON ACCION (registrar / editar)
    // ════════════════════════════════════════════════════════════════

    /**
     * Crea una pagina con tabla y un boton de accion principal.
     *
     * <p>Pensada para vistas donde el mecanico SI registra informacion,
     * como la mano de obra o los repuestos usados.</p>
     *
     * @param title        titulo de la pagina
     * @param subtitle     descripcion corta
     * @param table        tabla ya configurada con columnas
     * @param dataSupplier proveedor de datos para refrescar
     * @param actionLabel  texto del boton de accion principal
     * @param onAction     accion a ejecutar al pulsar el boton
     * @param <T>          tipo de objeto de cada fila
     * @return contenedor con la pagina completa
     */
    public static <T> VBox tablePageWithAction(String title,
                                               String subtitle,
                                               TableView<T> table,
                                               Supplier<List<T>> dataSupplier,
                                               String actionLabel,
                                               Runnable onAction) {
        Button actionBtn = iconButton(Icons.plus(), actionLabel, "btn-primary");
        actionBtn.setOnAction(e -> onAction.run());
        return buildPage(title, subtitle, table, dataSupplier, actionBtn);
    }

    // ════════════════════════════════════════════════════════════════
    // CONSTRUCCION INTERNA
    // ════════════════════════════════════════════════════════════════

    /**
     * Ensambla la estructura comun de una pagina con tabla.
     *
     * @param title        titulo de la pagina
     * @param subtitle     descripcion corta
     * @param table        tabla a mostrar
     * @param dataSupplier proveedor de datos para refrescar
     * @param actionBtn    boton de accion opcional (puede ser {@code null})
     * @param <T>          tipo de objeto de cada fila
     * @return contenedor con la pagina completa
     */
    private static <T> VBox buildPage(String title,
                                      String subtitle,
                                      TableView<T> table,
                                      Supplier<List<T>> dataSupplier,
                                      Button actionBtn) {
        VBox root = new VBox(20);
        root.getStyleClass().add("page");
        root.setPadding(new Insets(28, 32, 32, 32));

        // ---- Encabezado ----
        VBox header = new VBox(4);
        Text titleText = new Text(title);
        titleText.getStyleClass().add("page-title");
        Text subtitleText = new Text(subtitle);
        subtitleText.getStyleClass().add("page-subtitle");
        header.getChildren().addAll(titleText, subtitleText);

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
        refreshBtn.setOnAction(e -> refresh(table, dataSupplier));

        // Refresco automatico cuando cambia la configuracion de la API
        com.lossantos.receptionist.util.ApiEventBus.getInstance()
                .addListener(() -> refresh(table, dataSupplier));

        toolbar.getChildren().addAll(searchBox, refreshBtn);
        if (actionBtn != null) {
            toolbar.getChildren().add(actionBtn);
        }

        // ---- Tabla dentro de una tarjeta ----
        table.getStyleClass().add("data-table");
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        VBox.setVgrow(table, Priority.ALWAYS);

        VBox card = new VBox(table);
        card.getStyleClass().add("table-card");
        VBox.setVgrow(card, Priority.ALWAYS);

        root.getChildren().addAll(header, toolbar, card);
        Animations.staggerInUp(70, header, toolbar, card);
        return root;
    }

    /**
     * Refresca los datos de una tabla desde su proveedor.
     *
     * @param table        tabla a refrescar
     * @param dataSupplier proveedor de datos
     * @param <T>          tipo de objeto de cada fila
     */
    private static <T> void refresh(TableView<T> table,
                                    Supplier<List<T>> dataSupplier) {
        try {
            table.setItems(FXCollections.observableArrayList(
                    dataSupplier.get()));
        } catch (Exception ex) {
            System.err.println("[PageFactory] No se pudo refrescar: "
                    + ex.getMessage());
        }
    }

    // ════════════════════════════════════════════════════════════════
    // UTILIDADES
    // ════════════════════════════════════════════════════════════════

    /**
     * Crea un boton con icono y texto.
     *
     * @param icon       icono del boton
     * @param text       texto del boton
     * @param styleClass clase de estilo (ej. {@code btn-primary})
     * @return boton configurado con animacion de pulsacion
     */
    public static Button iconButton(SVGPath icon, String text,
                                    String styleClass) {
        icon.getStyleClass().add("btn-icon");
        Button button = new Button(text, icon);
        button.getStyleClass().addAll("btn", styleClass);
        Animations.attachPressBounce(button);
        return button;
    }

    /**
     * Crea una pagina vacia de marcador de posicion.
     *
     * @return contenedor vacio estilizado
     */
    public static VBox emptyPage() {
        VBox box = new VBox();
        box.getStyleClass().add("page");
        box.setPadding(new Insets(28, 32, 32, 32));
        return box;
    }

    /**
     * Crea una region flexible que empuja el contenido (espaciador).
     *
     * @return region con crecimiento horizontal
     */
    public static Region spacer() {
        Region region = new Region();
        HBox.setHgrow(region, Priority.ALWAYS);
        return region;
    }
}
