package com.lossantos.warehouse.view;

import com.lossantos.warehouse.model.Models;
import com.lossantos.warehouse.service.ApiService;
import com.lossantos.warehouse.service.NameResolver;
import com.lossantos.warehouse.util.Icons;
import com.lossantos.warehouse.view.components.PageFactory;
import com.lossantos.warehouse.view.forms.CategoriaFormBuilder;
import com.lossantos.warehouse.view.forms.MovimientoFormBuilder;
import com.lossantos.warehouse.view.forms.ProveedorFormBuilder;
import com.lossantos.warehouse.view.forms.RepuestoFormBuilder;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;

import java.util.function.Consumer;
import java.util.function.Supplier;

/**
 * Router de vistas de la interfaz del Almacen.
 *
 * <p>Mapea un identificador de seccion a la {@code Region} correspondiente.
 * Como jefe de taller / almacenista, el usuario tiene acceso completo de
 * <b>alta, edicion y eliminacion</b> sobre repuestos, categorias, movimientos
 * y proveedores. El historial es de solo lectura por ser una auditoria.</p>
 *
 * @author Los Santos Customs - Equipo de Desarrollo
 * @version 2.0.0
 */
public final class WarehouseViewRegistry {

    private WarehouseViewRegistry() {
        // Clase de utilidad, no instanciable
    }

    /**
     * Devuelve el proveedor de la vista asociada a un identificador.
     *
     * @param viewId identificador de la seccion
     * @return proveedor de la region, o {@code null} si no existe
     */
    public static Supplier<Region> get(String viewId) {
        return switch (viewId) {
            case "dashboard"   -> DashboardView::build;
            case "repuestos"   -> WarehouseViewRegistry::repuestosView;
            case "categorias"  -> WarehouseViewRegistry::categoriasView;
            case "movimientos" -> WarehouseViewRegistry::movimientosView;
            case "historial"   -> WarehouseViewRegistry::historialView;
            case "proveedores" -> WarehouseViewRegistry::proveedoresView;
            case "perfil"      -> ProfileView::build;
            case "ajustes"     -> SettingsView::build;
            default            -> null;
        };
    }

    // ════════════════════════════════════════════════════════════════
    // VISTA: REPUESTOS  (alta / edicion / eliminacion / consulta)
    // ════════════════════════════════════════════════════════════════
    /**
     * Construye la vista del inventario de repuestos.
     *
     * @return region con la tabla de repuestos
     */
    private static Region repuestosView() {
        TableView<Models.Repuesto> tabla =
                PageFactory.tableOf(ApiService.repuestos());
        tabla.getColumns().setAll(
                PageFactory.col("ID",
                        r -> String.valueOf(r.idRepuesto())),
                PageFactory.col("Repuesto", Models.Repuesto::nombre),
                PageFactory.col("Marca", Models.Repuesto::marca),
                PageFactory.col("Categoria",
                        NameResolver::categoriaDe),
                PageFactory.col("Proveedor",
                        NameResolver::proveedorDe),
                PageFactory.col("Codigo fabricante",
                        Models.Repuesto::codigoFabricante),
                PageFactory.col("Precio",
                        r -> formatMoney(r.precioUnitario())),
                PageFactory.col("Stock",
                        r -> String.valueOf(r.stock())),
                PageFactory.col("Disponibilidad",
                        WarehouseViewRegistry::etiquetaStock),
                accionesColumn(
                        RepuestoFormBuilder::showEditDialog,
                        RepuestoFormBuilder::deleteRepuesto));

        return PageFactory.tablePageWithAction(
                "Repuestos",
                "Da de alta, edita y elimina las refacciones del inventario",
                tabla,
                ApiService::repuestos,
                "Registrar repuesto",
                RepuestoFormBuilder::showNewDialog);
    }

    // ════════════════════════════════════════════════════════════════
    // VISTA: CATEGORIAS  (catalogo de tipos de repuesto)
    // ════════════════════════════════════════════════════════════════
    /**
     * Construye la vista del catalogo de categorias.
     *
     * @return region con la tabla de categorias
     */
    private static Region categoriasView() {
        TableView<Models.Categoria> tabla =
                PageFactory.tableOf(ApiService.categorias());
        tabla.getColumns().setAll(
                PageFactory.col("ID",
                        c -> String.valueOf(c.idCategoria())),
                PageFactory.col("Categoria", Models.Categoria::nombre),
                PageFactory.col("Repuestos en categoria",
                        c -> String.valueOf(c.totalRepuestos())),
                accionesColumn(
                        CategoriaFormBuilder::showEditDialog,
                        CategoriaFormBuilder::deleteCategoria));

        return PageFactory.tablePageWithAction(
                "Categorias",
                "Organiza, edita y elimina las categorias de repuestos",
                tabla,
                ApiService::categorias,
                "Registrar categoria",
                CategoriaFormBuilder::showNewDialog);
    }

    // ════════════════════════════════════════════════════════════════
    // VISTA: MOVIMIENTOS  (alta / edicion / eliminacion)
    // ════════════════════════════════════════════════════════════════
    /**
     * Construye la vista de movimientos de inventario.
     *
     * @return region con la tabla de movimientos
     */
    private static Region movimientosView() {
        TableView<Models.MovimientoInventario> tabla =
                PageFactory.tableOf(ApiService.movimientos());
        tabla.getColumns().setAll(
                PageFactory.col("ID",
                        m -> String.valueOf(m.idMovimiento())),
                PageFactory.col("Repuesto",
                        NameResolver::repuestoDe),
                PageFactory.col("Tipo",
                        Models.MovimientoInventario::tipoMovimiento),
                PageFactory.col("Cantidad",
                        m -> (m.cantidad() > 0 ? "+" : "")
                                + m.cantidad()),
                PageFactory.col("Motivo",
                        Models.MovimientoInventario::motivo),
                PageFactory.col("Fecha",
                        Models.MovimientoInventario::fecha),
                accionesColumn(
                        MovimientoFormBuilder::showEditDialog,
                        MovimientoFormBuilder::deleteMovimiento));

        return PageFactory.tablePageWithAction(
                "Movimientos de Inventario",
                "Registra, edita y elimina las entradas y salidas de stock",
                tabla,
                ApiService::movimientos,
                "Registrar movimiento",
                MovimientoFormBuilder::showNewDialog);
    }

    // ════════════════════════════════════════════════════════════════
    // VISTA: HISTORIAL  (auditoria de movimientos - solo lectura)
    // ════════════════════════════════════════════════════════════════
    /**
     * Construye la vista del historial de inventario.
     *
     * @return region con la tabla del historial
     */
    private static Region historialView() {
        TableView<Models.HistorialInventario> tabla =
                PageFactory.tableOf(ApiService.historial());
        tabla.getColumns().setAll(
                PageFactory.col("ID",
                        h -> String.valueOf(h.idHistorial())),
                PageFactory.col("Repuesto",
                        Models.HistorialInventario::repuestoNombre),
                PageFactory.col("Tipo",
                        Models.HistorialInventario::tipoMovimiento),
                PageFactory.col("Cantidad",
                        h -> (h.cantidad() > 0 ? "+" : "")
                                + h.cantidad()),
                PageFactory.col("Stock resultante",
                        h -> String.valueOf(h.stockResultante())),
                PageFactory.col("Fecha y hora",
                        Models.HistorialInventario::fecha));

        return PageFactory.tablePage(
                "Historial de Inventario",
                "Consulta la auditoria de todos los movimientos (solo lectura)",
                tabla,
                ApiService::historial);
    }

    // ════════════════════════════════════════════════════════════════
    // VISTA: PROVEEDORES  (alta / edicion / eliminacion)
    // ════════════════════════════════════════════════════════════════
    /**
     * Construye la vista de gestion de proveedores.
     *
     * @return region con la tabla de proveedores
     */
    private static Region proveedoresView() {
        TableView<Models.Proveedor> tabla =
                PageFactory.tableOf(ApiService.proveedores());
        tabla.getColumns().setAll(
                PageFactory.col("ID",
                        p -> String.valueOf(p.idProveedor())),
                PageFactory.col("Proveedor", Models.Proveedor::nombre),
                PageFactory.col("Contacto", Models.Proveedor::contacto),
                PageFactory.col("Telefono", Models.Proveedor::telefono),
                PageFactory.col("Correo", Models.Proveedor::correo),
                accionesColumn(
                        ProveedorFormBuilder::showEditDialog,
                        ProveedorFormBuilder::deleteProveedor));

        return PageFactory.tablePageWithAction(
                "Proveedores",
                "Da de alta, edita y elimina los proveedores del taller",
                tabla,
                ApiService::proveedores,
                "Registrar proveedor",
                ProveedorFormBuilder::showNewDialog);
    }

    // ════════════════════════════════════════════════════════════════
    // UTILIDADES INTERNAS
    // ════════════════════════════════════════════════════════════════

    /**
     * Crea una columna con dos botones por fila: <b>Editar</b> y
     * <b>Eliminar</b>.
     *
     * @param onEdit   accion al pulsar editar (recibe el objeto de la fila)
     * @param onDelete accion al pulsar eliminar (recibe el objeto de la fila)
     * @param <T>      tipo de objeto de cada fila
     * @return columna con los botones de accion
     */
    private static <T> TableColumn<T, Void> accionesColumn(
            Consumer<T> onEdit, Consumer<T> onDelete) {
        TableColumn<T, Void> column = new TableColumn<>("Acciones");
        column.setReorderable(false);
        column.setSortable(false);
        column.setMinWidth(170);
        column.setCellFactory(col -> new TableCell<>() {
            private final Button editBtn = buildEditButton();
            private final Button deleteBtn = buildDeleteButton();
            private final HBox box = new HBox(8, editBtn, deleteBtn);

            {
                box.setAlignment(Pos.CENTER_LEFT);
                editBtn.setOnAction(e -> {
                    T item = getTableView().getItems().get(getIndex());
                    onEdit.accept(item);
                });
                deleteBtn.setOnAction(e -> {
                    T item = getTableView().getItems().get(getIndex());
                    onDelete.accept(item);
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : box);
            }
        });
        return column;
    }

    /**
     * Construye un boton de edicion compacto para una celda de tabla.
     *
     * @return boton "Editar" estilizado
     */
    private static Button buildEditButton() {
        Button button = new Button("Editar");
        button.setGraphic(Icons.edit());
        button.getStyleClass().addAll("btn", "btn-table-action");
        return button;
    }

    /**
     * Construye un boton de eliminacion compacto para una celda de tabla.
     *
     * @return boton "Eliminar" estilizado
     */
    private static Button buildDeleteButton() {
        Button button = new Button("Eliminar");
        button.getStyleClass().addAll("btn", "btn-table-action",
                "btn-table-danger");
        return button;
    }

    /**
     * Genera una etiqueta de disponibilidad segun el stock del repuesto.
     *
     * @param repuesto repuesto a evaluar
     * @return texto descriptivo del nivel de stock
     */
    private static String etiquetaStock(Models.Repuesto repuesto) {
        if (repuesto.stock() == 0) {
            return "Sin stock";
        }
        if (repuesto.stock() <= repuesto.minStock()) {
            return "Stock bajo";
        }
        return "Disponible";
    }

    /**
     * Formatea un valor numerico como moneda.
     *
     * @param amount cantidad a formatear
     * @return cadena con formato de moneda
     */
    private static String formatMoney(double amount) {
        return String.format("$ %,.2f", amount);
    }
}
