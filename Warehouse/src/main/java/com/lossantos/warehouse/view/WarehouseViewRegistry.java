package com.lossantos.warehouse.view;

import com.lossantos.warehouse.model.Models;
import com.lossantos.warehouse.service.ApiService;
import com.lossantos.warehouse.util.Icons;
import com.lossantos.warehouse.view.components.PageFactory;
import com.lossantos.warehouse.view.forms.CategoriaFormBuilder;
import com.lossantos.warehouse.view.forms.MovimientoFormBuilder;
import com.lossantos.warehouse.view.forms.ProveedorFormBuilder;
import com.lossantos.warehouse.view.forms.RepuestoFormBuilder;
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
 * Solo se registran las vistas que el rol Almacen necesita.</p>
 *
 * <p><b>Acceso del almacen:</b></p>
 * <ul>
 *   <li>{@code dashboard} — resumen del estado del inventario.</li>
 *   <li>{@code repuestos} — alta, edicion y consulta de refacciones.</li>
 *   <li>{@code categorias} — catalogo de categorias de repuestos.</li>
 *   <li>{@code movimientos} — registro de entradas y salidas de stock.</li>
 *   <li>{@code historial} — consulta de auditoria de movimientos.</li>
 *   <li>{@code proveedores} — gestion de los proveedores del taller.</li>
 *   <li>{@code perfil} — datos del almacenista.</li>
 *   <li>{@code ajustes} — configuracion de la aplicacion.</li>
 * </ul>
 *
 * @author Los Santos Customs - Equipo de Desarrollo
 * @version 1.0.0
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
    // VISTA: REPUESTOS  (alta / edicion / consulta del inventario)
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
                        Models.Repuesto::categoriaNombre),
                PageFactory.col("Codigo fabricante",
                        Models.Repuesto::codigoFabricante),
                PageFactory.col("Precio",
                        r -> formatMoney(r.precioUnitario())),
                PageFactory.col("Stock",
                        r -> String.valueOf(r.stock())),
                PageFactory.col("Disponibilidad",
                        WarehouseViewRegistry::etiquetaStock),
                accionColumn("Editar",
                        RepuestoFormBuilder::showEditDialog));

        return PageFactory.tablePageWithAction(
                "Repuestos",
                "Da de alta y administra las refacciones del inventario",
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
                accionColumn("Editar",
                        CategoriaFormBuilder::showEditDialog));

        return PageFactory.tablePageWithAction(
                "Categorias",
                "Organiza los repuestos por tipo o familia",
                tabla,
                ApiService::categorias,
                "Registrar categoria",
                CategoriaFormBuilder::showNewDialog);
    }

    // ════════════════════════════════════════════════════════════════
    // VISTA: MOVIMIENTOS  (registro de entradas y salidas)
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
                        Models.MovimientoInventario::repuestoNombre),
                PageFactory.col("Tipo",
                        Models.MovimientoInventario::tipoMovimiento),
                PageFactory.col("Cantidad",
                        m -> (m.cantidad() > 0 ? "+" : "")
                                + m.cantidad()),
                PageFactory.col("Fecha",
                        Models.MovimientoInventario::fecha));

        return PageFactory.tablePageWithAction(
                "Movimientos de Inventario",
                "Registra las entradas y salidas de stock del almacen",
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
    // VISTA: PROVEEDORES  (gestion de proveedores)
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
                PageFactory.col("Direccion", Models.Proveedor::direccion),
                accionColumn("Editar",
                        ProveedorFormBuilder::showEditDialog));

        return PageFactory.tablePageWithAction(
                "Proveedores",
                "Administra los proveedores que surten las refacciones",
                tabla,
                ApiService::proveedores,
                "Registrar proveedor",
                ProveedorFormBuilder::showNewDialog);
    }

    // ════════════════════════════════════════════════════════════════
    // UTILIDADES INTERNAS
    // ════════════════════════════════════════════════════════════════

    /**
     * Crea una columna con un boton de accion por fila.
     *
     * @param label  texto del boton
     * @param action accion a ejecutar con el objeto de la fila
     * @param <T>    tipo de objeto de cada fila
     * @return columna con botones de accion
     */
    private static <T> TableColumn<T, Void> accionColumn(
            String label, Consumer<T> action) {
        TableColumn<T, Void> column = new TableColumn<>("Accion");
        column.setReorderable(false);
        column.setSortable(false);
        column.setCellFactory(col -> new TableCell<>() {
            private final Button button = buildActionButton(label);

            {
                button.setOnAction(e -> {
                    T item = getTableView().getItems().get(getIndex());
                    action.accept(item);
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    setGraphic(new HBox(button));
                }
            }
        });
        return column;
    }

    /**
     * Construye un boton de accion compacto para una celda de tabla.
     *
     * @param label texto del boton
     * @return boton estilizado
     */
    private static Button buildActionButton(String label) {
        Button button = new Button(label);
        button.setGraphic(Icons.edit());
        button.getStyleClass().addAll("btn", "btn-table-action");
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
