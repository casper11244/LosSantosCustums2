package com.lossantos.workshopmanager.view.components;

import com.lossantos.workshopmanager.util.Animations;
import com.lossantos.workshopmanager.util.Icons;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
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

import java.util.function.Consumer;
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
        return tablePageWithActions(title, subtitle, table, dataSupplier, null, null, null);
    }

    /**
     * Construye una pagina con tabla y acciones CRUD (crear, editar, eliminar).
     *
     * @param title         titulo de la pagina
     * @param subtitle      descripcion corta
     * @param table         TableView ya configurada con sus columnas
     * @param dataSupplier  proveedor de datos para refrescar
     * @param onNew         callback al hacer click en "Nuevo" (puede ser null)
     * @param onEdit        callback al hacer click en "Editar" - recibe el objeto seleccionado (puede ser null)
     * @param onDelete      callback al hacer click en "Eliminar" - recibe el objeto seleccionado (puede ser null)
     * @param <T>           tipo del modelo
     */
    public static <T> VBox tablePageWithActions(String title, String subtitle, TableView<T> table,
                                                 Supplier<java.util.List<T>> dataSupplier,
                                                 Runnable onNew,
                                                 Consumer<T> onEdit,
                                                 Consumer<T> onDelete) {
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
        if (onNew != null) {
            newBtn.setOnAction(e -> onNew.run());
        }

        toolbar.getChildren().addAll(searchBox, refreshBtn, newBtn);

        // ---- Tabla ----
        table.getStyleClass().add("data-table");
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        VBox.setVgrow(table, Priority.ALWAYS);

        // Agregar columna de acciones si hay callbacks
        if (onEdit != null || onDelete != null) {
            addActionsColumn(table, onEdit, onDelete, dataSupplier);
        }

        VBox card = new VBox(0, table);
        card.getStyleClass().add("table-card");
        VBox.setVgrow(card, Priority.ALWAYS);

        root.getChildren().addAll(titleBox, toolbar, card);

        // animacion de entrada en cascada
        Animations.staggerInUp(70, titleBox, toolbar, card);

        return root;
    }

    /**
     * Agrega una columna de acciones (Editar | Eliminar) a la tabla.
     */
    private static <T> void addActionsColumn(TableView<T> table, Consumer<T> onEdit, Consumer<T> onDelete,
                                             Supplier<java.util.List<T>> dataSupplier) {
        TableColumn<T, Void> actionsCol = new TableColumn<>("Acciones");
        actionsCol.setMinWidth(150);
        actionsCol.setCellFactory(col -> new TableCell<T, Void>() {
            private final HBox container = new HBox(8);
            {
                container.setAlignment(Pos.CENTER_LEFT);
                container.setPadding(new Insets(4));
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || getTableRow() == null) {
                    setGraphic(null);
                } else {
                    container.getChildren().clear();
                    T data = getTableView().getItems().get(getIndex());

                    if (onEdit != null) {
                        Button editBtn = new Button("Editar");
                        editBtn.getStyleClass().addAll("btn", "btn-small", "btn-info");
                        editBtn.setOnAction(e -> onEdit.accept(data));
                        container.getChildren().add(editBtn);
                    }

                    if (onDelete != null) {
                        Button deleteBtn = new Button("Eliminar");
                        deleteBtn.getStyleClass().addAll("btn", "btn-small", "btn-danger");
                        deleteBtn.setOnAction(e -> {
                            // Confirmar eliminacion
                            if (confirmDelete()) {
                                onDelete.accept(data);
                                // Refrescar tabla
                                try {
                                    java.util.List<T> fresh = dataSupplier.get();
                                    getTableView().setItems(FXCollections.observableArrayList(fresh));
                                } catch (Exception ex) {
                                    System.err.println("PageFactory: delete refresh failed -> " + ex.getMessage());
                                }
                            }
                        });
                        container.getChildren().add(deleteBtn);
                    }

                    setGraphic(container);
                }
            }
        });

        table.getColumns().add(actionsCol);
    }

    private static boolean confirmDelete() {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirmar eliminación");
        alert.setHeaderText("¿Estás seguro?");
        alert.setContentText("Este registro será eliminado permanentemente.");
        java.util.Optional<ButtonType> result = alert.showAndWait();
        return result.isPresent() && result.get() == ButtonType.OK;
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
