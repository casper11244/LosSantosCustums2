package com.lossantos.workshopmanager.view.components;

import com.lossantos.workshopmanager.util.Animations;
import com.lossantos.workshopmanager.util.ApiEventBus;
import com.lossantos.workshopmanager.util.Icons;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.SVGPath;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * Fabrica de paginas con tabla CRUD.
 *
 * Construye de forma consistente cada modulo: titulo + barra de herramientas
 * (buscador en vivo + boton Nuevo + Actualizar) + tabla con columna de
 * acciones (Editar / Eliminar).
 *
 * El refresco de datos:
 *   - El boton "Actualizar" vuelve a pedir la lista al API.
 *   - Tambien se suscribe al ApiEventBus, de modo que cuando un formulario
 *     crea/edita/elimina un registro, la tabla se actualiza sola.
 *   - El listener se libera cuando la pagina sale de escena (evita fugas).
 */
public final class PageFactory {

    private PageFactory() { }

    /** Pagina de solo lectura (sin acciones CRUD). */
    public static <T> VBox tablePage(String title, String subtitle,
                                     TableView<T> table,
                                     Supplier<List<T>> dataSupplier) {
        return tablePageWithActions(title, subtitle, table, dataSupplier,
                null, null, null, null);
    }

    /**
     * Pagina de solo lectura con boton "Ver detalle" por fila.
     *
     * <p>Pensada para vistas sin CRUD (como Facturacion) que aun asi deben
     * permitir explorar las relaciones 360&deg; de cada registro.</p>
     *
     * @param onDetail accion "Ver detalle" por fila
     */
    public static <T> VBox tablePageWithDetail(String title, String subtitle,
                                               TableView<T> table,
                                               Supplier<List<T>> dataSupplier,
                                               Consumer<T> onDetail) {
        return tablePageWithActions(title, subtitle, table, dataSupplier,
                null, null, null, onDetail);
    }

    /**
     * Pagina con tabla y acciones CRUD completas (sin "Ver detalle").
     *
     * @param onNew    accion del boton "Nuevo" (null para ocultarlo)
     * @param onEdit   accion "Editar" por fila (null para ocultarla)
     * @param onDelete accion "Eliminar" por fila (null para ocultarla)
     */
    public static <T> VBox tablePageWithActions(String title, String subtitle,
                                                TableView<T> table,
                                                Supplier<List<T>> dataSupplier,
                                                Runnable onNew,
                                                Consumer<T> onEdit,
                                                Consumer<T> onDelete) {
        return tablePageWithActions(title, subtitle, table, dataSupplier,
                onNew, onEdit, onDelete, null);
    }

    /**
     * Pagina con tabla, acciones CRUD y boton "Ver detalle" por fila.
     *
     * <p>El boton "Ver detalle" abre el panel de relaciones 360&deg; de la
     * fila. Aparece en la columna "Acciones" junto a Editar / Eliminar.</p>
     *
     * @param onNew    accion del boton "Nuevo" (null para ocultarlo)
     * @param onEdit   accion "Editar" por fila (null para ocultarla)
     * @param onDelete accion "Eliminar" por fila (null para ocultarla)
     * @param onDetail accion "Ver detalle" por fila (null para ocultarla)
     */
    public static <T> VBox tablePageWithActions(String title, String subtitle,
                                                TableView<T> table,
                                                Supplier<List<T>> dataSupplier,
                                                Runnable onNew,
                                                Consumer<T> onEdit,
                                                Consumer<T> onDelete,
                                                Consumer<T> onDetail) {
        VBox root = new VBox(20);
        root.getStyleClass().add("page");
        root.setPadding(new Insets(28, 32, 32, 32));

        // ---- Encabezado ----
        VBox titleBox = new VBox(4);
        Label t = new Label(title);
        t.getStyleClass().add("page-title");
        Label s = new Label(subtitle);
        s.getStyleClass().add("page-subtitle");
        titleBox.getChildren().addAll(t, s);

        // ---- Tabla preparada con buscador en vivo ----
        table.getStyleClass().add("data-table");
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);
        table.setPlaceholder(new Label("Sin registros para mostrar"));
        VBox.setVgrow(table, Priority.ALWAYS);

        if (onEdit != null || onDelete != null || onDetail != null) {
            addActionsColumn(table, onEdit, onDelete, onDetail);
        }

        // Lista observable base + filtro de busqueda
        javafx.collections.ObservableList<T> baseList =
                FXCollections.observableArrayList(table.getItems());
        FilteredList<T> filtered = new FilteredList<>(baseList, p -> true);
        SortedList<T> sorted = new SortedList<>(filtered);
        sorted.comparatorProperty().bind(table.comparatorProperty());
        table.setItems(sorted);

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

        // filtro en vivo: busca el texto en cualquier columna
        search.textProperty().addListener((obs, oldV, newV) -> {
            String q = newV == null ? "" : newV.toLowerCase().trim();
            filtered.setPredicate(item -> q.isEmpty() || rowMatches(table, item, q));
        });

        Button refreshBtn = iconButton(Icons.refresh(), "Actualizar", "btn-ghost");
        Button newBtn = null;

        // accion de recarga compartida
        Runnable reload = () -> {
            try {
                List<T> fresh = dataSupplier.get();
                baseList.setAll(fresh);
            } catch (Exception ex) {
                System.err.println("PageFactory: recarga fallo -> " + ex.getMessage());
            }
        };
        refreshBtn.setOnAction(e -> reload.run());

        if (onNew != null) {
            newBtn = iconButton(Icons.check(), "Nuevo registro", "btn-primary");
            newBtn.setOnAction(e -> onNew.run());
        }

        toolbar.getChildren().add(searchBox);
        toolbar.getChildren().add(refreshBtn);
        if (newBtn != null) {
            toolbar.getChildren().add(newBtn);
        }

        // ---- Tarjeta contenedora de la tabla ----
        VBox card = new VBox(0, table);
        card.getStyleClass().add("table-card");
        VBox.setVgrow(card, Priority.ALWAYS);

        root.getChildren().addAll(titleBox, toolbar, card);

        // ---- Auto-refresco via ApiEventBus ----
        Runnable busListener = () -> Platform.runLater(reload);
        ApiEventBus.getInstance().addListener(busListener);
        // liberar el listener cuando la pagina abandona la escena (evita fugas)
        root.sceneProperty().addListener((obs, oldScene, newScene) -> {
            if (newScene == null) {
                ApiEventBus.getInstance().removeListener(busListener);
            }
        });

        Animations.staggerInUp(70, titleBox, toolbar, card);
        return root;
    }

    /**
     * Comprueba si alguna columna de texto de la fila contiene el texto buscado.
     * Evalua el cellValueFactory de cada columna directamente sobre el item.
     */
    private static <T> boolean rowMatches(TableView<T> table, T item, String query) {
        for (TableColumn<T, ?> col : table.getColumns()) {
            if (columnMatches(table, col, item, query)) {
                return true;
            }
        }
        return false;
    }

    /** Evalua una sola columna (con su tipo de celda capturado en C). */
    private static <T, C> boolean columnMatches(TableView<T> table,
                                                TableColumn<T, C> col,
                                                T item, String query) {
        var factory = col.getCellValueFactory();
        if (factory == null) {
            return false;   // columna sin extractor (ej. la de Acciones)
        }
        try {
            var feature = new TableColumn.CellDataFeatures<>(table, col, item);
            var obs = factory.call(feature);
            return obs != null && obs.getValue() != null
                    && obs.getValue().toString().toLowerCase().contains(query);
        } catch (Exception ex) {
            return false;
        }
    }

    /** Agrega la columna "Acciones" con botones Ver detalle / Editar / Eliminar. */
    private static <T> void addActionsColumn(TableView<T> table,
                                             Consumer<T> onEdit,
                                             Consumer<T> onDelete,
                                             Consumer<T> onDetail) {
        TableColumn<T, Void> actionsCol = new TableColumn<>("Acciones");
        actionsCol.setMinWidth(250);
        actionsCol.setPrefWidth(270);
        actionsCol.setSortable(false);
        actionsCol.setCellFactory(col -> new TableCell<>() {
            private final HBox container = new HBox(8);
            {
                container.setAlignment(Pos.CENTER_LEFT);
                container.setPadding(new Insets(4));
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || getTableRow() == null || getIndex() >= getTableView().getItems().size()) {
                    setGraphic(null);
                    return;
                }
                container.getChildren().clear();
                T data = getTableView().getItems().get(getIndex());

                if (onDetail != null) {
                    Button detailBtn = new Button("Ver detalle");
                    detailBtn.getStyleClass().addAll("btn", "btn-small", "btn-ghost");
                    detailBtn.setOnAction(e -> onDetail.accept(data));
                    container.getChildren().add(detailBtn);
                }
                if (onEdit != null) {
                    Button editBtn = new Button("Editar");
                    editBtn.getStyleClass().addAll("btn", "btn-small", "btn-info");
                    editBtn.setOnAction(e -> onEdit.accept(data));
                    container.getChildren().add(editBtn);
                }
                if (onDelete != null) {
                    Button delBtn = new Button("Eliminar");
                    delBtn.getStyleClass().addAll("btn", "btn-small", "btn-danger");
                    delBtn.setOnAction(e -> onDelete.accept(data));
                    container.getChildren().add(delBtn);
                }
                setGraphic(container);
            }
        });
        table.getColumns().add(actionsCol);
    }

    /** Crea una columna sencilla con extractor de texto. */
    public static <T> TableColumn<T, String> col(String header, Function<T, String> extractor) {
        TableColumn<T, String> c = new TableColumn<>(header);
        c.setCellValueFactory(data -> {
            String v;
            try {
                v = extractor.apply(data.getValue());
            } catch (Exception ex) {
                v = "";
            }
            return new javafx.beans.property.SimpleStringProperty(v == null ? "" : v);
        });
        return c;
    }

    /** Crea una TableView con datos iniciales. */
    public static <T> TableView<T> tableOf(List<T> data) {
        TableView<T> tv = new TableView<>(FXCollections.observableArrayList(data));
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
