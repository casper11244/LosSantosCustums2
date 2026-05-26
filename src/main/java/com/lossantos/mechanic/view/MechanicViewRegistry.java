package com.lossantos.mechanic.view;

import com.lossantos.mechanic.model.Models;
import com.lossantos.mechanic.service.ApiService;
import com.lossantos.mechanic.service.NameResolver;
import com.lossantos.mechanic.util.Icons;
import com.lossantos.mechanic.view.components.PageFactory;
import com.lossantos.mechanic.view.forms.DetalleRepuestoFormBuilder;
import com.lossantos.mechanic.view.forms.DetalleServicioFormBuilder;
import com.lossantos.mechanic.view.forms.ServicioEstadoFormBuilder;
import com.lossantos.mechanic.view.forms.ServicioFormBuilder;
import javafx.scene.control.Button;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;

import java.util.function.Supplier;

/**
 * Router de vistas de la interfaz del Mecanico.
 *
 * <p>Mapea un identificador de seccion a la {@code Region} correspondiente.
 * Solo se registran las vistas que el rol Mecanico necesita.</p>
 *
 * <p><b>Acceso del mecanico:</b></p>
 * <ul>
 *   <li>{@code dashboard} — resumen de su carga de trabajo.</li>
 *   <li>{@code servicios} — sus servicios asignados (con accion de actualizar estado).</li>
 *   <li>{@code vehiculos} — consulta de los carros y su propietario (solo lectura).</li>
 *   <li>{@code citas} — consulta de citas (solo lectura).</li>
 *   <li>{@code manoObra} — registro de detalle de servicio.</li>
 *   <li>{@code repuestosUsados} — registro de refacciones aplicadas.</li>
 *   <li>{@code inventario} — consulta del stock de repuestos (solo lectura).</li>
 *   <li>{@code perfil} — datos del mecanico.</li>
 * </ul>
 *
 * @author Los Santos Customs - Equipo de Desarrollo
 * @version 1.0.0
 */
public final class MechanicViewRegistry {

    private MechanicViewRegistry() {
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
            case "dashboard"       -> DashboardView::build;
            case "servicios"       -> MechanicViewRegistry::serviciosView;
            case "vehiculos"       -> MechanicViewRegistry::vehiculosView;
            case "citas"           -> MechanicViewRegistry::citasView;
            case "manoObra"        -> MechanicViewRegistry::manoObraView;
            case "repuestosUsados" -> MechanicViewRegistry::repuestosUsadosView;
            case "inventario"      -> MechanicViewRegistry::inventarioView;
            case "perfil"          -> ProfileView::build;
            case "ajustes"         -> SettingsView::build;
            default                -> null;
        };
    }

    // ════════════════════════════════════════════════════════════════
    // VISTA: MIS SERVICIOS  (con accion de actualizar estado)
    // ════════════════════════════════════════════════════════════════
    /**
     * Construye la vista de los servicios asignados al mecanico.
     *
     * @return region con la tabla de servicios
     */
    private static Region serviciosView() {
        TableView<Models.Servicio> tabla =
                PageFactory.tableOf(ApiService.misServicios());
        tabla.getColumns().setAll(
                PageFactory.col("ID",
                        s -> String.valueOf(s.idServicio())),
                PageFactory.col("Vehiculo",
                        NameResolver::vehiculoDe),
                PageFactory.col("Tipo de servicio",
                        NameResolver::tipoDe),
                PageFactory.col("Estado",
                        NameResolver::estadoDe),
                PageFactory.col("Mecanico",
                        Models.Servicio::mecanicoNombre),
                PageFactory.col("Registro",
                        s -> s.fechaRegistro() == null
                                ? "-" : s.fechaRegistro()),
                PageFactory.col("Entrega",
                        s -> s.fechaEntrega() == null
                                ? "-" : s.fechaEntrega()),
                PageFactory.col("Precio",
                        s -> formatMoney(s.precioAplicado())),
                accionesServicioColumn());

        return PageFactory.tablePageWithAction(
                "Mis Servicios",
                "Trabajos asignados a ti - registra, edita, actualiza y "
                        + "elimina cada uno",
                tabla,
                ApiService::misServicios,
                "Registrar servicio",
                ServicioFormBuilder::showNewDialog);
    }

    // ════════════════════════════════════════════════════════════════
    // VISTA: VEHICULOS  (solo lectura - de quien es el carro)
    // ════════════════════════════════════════════════════════════════
    /**
     * Construye la vista de consulta de vehiculos.
     *
     * @return region con la tabla de vehiculos
     */
    private static Region vehiculosView() {
        TableView<Models.Vehiculo> tabla =
                PageFactory.tableOf(ApiService.misVehiculos());
        tabla.getColumns().setAll(
                PageFactory.col("Placas", Models.Vehiculo::placas),
                PageFactory.col("Propietario",
                        Models.Vehiculo::clienteNombre),
                PageFactory.col("Marca", Models.Vehiculo::marca),
                PageFactory.col("Modelo", Models.Vehiculo::modelo),
                PageFactory.col("Version", Models.Vehiculo::version),
                PageFactory.col("Anio",
                        v -> String.valueOf(v.anio())),
                PageFactory.col("Color", Models.Vehiculo::color),
                PageFactory.col("Kilometraje",
                        v -> v.kilometraje() + " km"));

        return PageFactory.tablePage(
                "Vehiculos",
                "Los carros de tus servicios asignados y de quien son "
                        + "(solo lectura)",
                tabla,
                ApiService::misVehiculos);
    }

    // ════════════════════════════════════════════════════════════════
    // VISTA: CITAS  (solo lectura - cuando entra el vehiculo)
    // ════════════════════════════════════════════════════════════════
    /**
     * Construye la vista de consulta de citas.
     *
     * @return region con la tabla de citas
     */
    private static Region citasView() {
        TableView<Models.Cita> tabla =
                PageFactory.tableOf(ApiService.citas());
        tabla.getColumns().setAll(
                PageFactory.col("ID",
                        c -> String.valueOf(c.idCita())),
                PageFactory.col("Vehiculo",
                        Models.Cita::vehiculoDescripcion),
                PageFactory.col("Fecha / Hora",
                        Models.Cita::fechaHora),
                PageFactory.col("Estado",
                        Models.Cita::estadoCita),
                PageFactory.col("Motivo cancelacion",
                        c -> c.motivoCancelacion() == null
                                ? "-" : c.motivoCancelacion()));

        return PageFactory.tablePage(
                "Citas",
                "Consulta cuando entran los vehiculos al taller (solo lectura)",
                tabla,
                ApiService::citas);
    }

    // ════════════════════════════════════════════════════════════════
    // VISTA: MANO DE OBRA  (registro de detalle de servicio)
    // ════════════════════════════════════════════════════════════════
    /**
     * Construye la vista de registro de mano de obra.
     *
     * @return region con la tabla de detalles de servicio
     */
    private static Region manoObraView() {
        TableView<Models.DetalleServicio> tabla =
                PageFactory.tableOf(ApiService.detallesServicio());
        tabla.getColumns().setAll(
                PageFactory.col("ID",
                        d -> String.valueOf(d.idDetalleServicio())),
                PageFactory.col("Servicio",
                        d -> "#" + d.idServicio()),
                PageFactory.col("Concepto",
                        Models.DetalleServicio::concepto),
                PageFactory.col("Precio / hora",
                        d -> formatMoney(d.precioUnitario())),
                PageFactory.col("Horas",
                        d -> String.valueOf(d.tiempoHoras())),
                PageFactory.col("Subtotal",
                        d -> formatMoney(d.subtotal())),
                accionesColumn(
                        DetalleServicioFormBuilder::showEditDialog,
                        DetalleServicioFormBuilder::deleteDetalle));

        return PageFactory.tablePageWithAction(
                "Mano de Obra",
                "Registra, edita y elimina el trabajo realizado en cada servicio",
                tabla,
                ApiService::detallesServicio,
                "Registrar mano de obra",
                DetalleServicioFormBuilder::showNewDialog);
    }

    // ════════════════════════════════════════════════════════════════
    // VISTA: REPUESTOS USADOS  (registro de detalle de repuesto)
    // ════════════════════════════════════════════════════════════════
    /**
     * Construye la vista de registro de repuestos usados.
     *
     * @return region con la tabla de detalles de repuesto
     */
    private static Region repuestosUsadosView() {
        TableView<Models.DetalleRepuesto> tabla =
                PageFactory.tableOf(ApiService.detallesRepuesto());
        tabla.getColumns().setAll(
                PageFactory.col("ID",
                        d -> String.valueOf(d.idDetalleRepuesto())),
                PageFactory.col("Servicio",
                        d -> "#" + d.idServicio()),
                PageFactory.col("Repuesto",
                        Models.DetalleRepuesto::repuestoNombre),
                PageFactory.col("Cantidad",
                        d -> String.valueOf(d.cantidad())),
                PageFactory.col("Precio unitario",
                        d -> formatMoney(d.precioUnitario())),
                PageFactory.col("Subtotal",
                        d -> formatMoney(d.subtotal())),
                accionesColumn(
                        DetalleRepuestoFormBuilder::showEditDialog,
                        DetalleRepuestoFormBuilder::deleteDetalle));

        return PageFactory.tablePageWithAction(
                "Repuestos Usados",
                "Registra, edita y elimina las refacciones aplicadas en cada servicio",
                tabla,
                ApiService::detallesRepuesto,
                "Registrar repuesto usado",
                DetalleRepuestoFormBuilder::showNewDialog);
    }

    // ════════════════════════════════════════════════════════════════
    // VISTA: INVENTARIO  (solo lectura - consulta de stock)
    // ════════════════════════════════════════════════════════════════
    /**
     * Construye la vista de consulta del inventario de repuestos.
     *
     * @return region con la tabla de repuestos
     */
    private static Region inventarioView() {
        TableView<Models.Repuesto> tabla =
                PageFactory.tableOf(ApiService.repuestos());
        tabla.getColumns().setAll(
                PageFactory.col("ID",
                        r -> String.valueOf(r.idRepuesto())),
                PageFactory.col("Repuesto", Models.Repuesto::nombre),
                PageFactory.col("Marca", Models.Repuesto::marca),
                PageFactory.col("Codigo fabricante",
                        Models.Repuesto::codigoFabricante),
                PageFactory.col("Precio unitario",
                        r -> formatMoney(r.precioUnitario())),
                PageFactory.col("Stock",
                        r -> String.valueOf(r.stock())),
                PageFactory.col("Disponibilidad",
                        MechanicViewRegistry::etiquetaStock));

        return PageFactory.tablePage(
                "Inventario de Repuestos",
                "Consulta el stock disponible antes de aplicar refacciones",
                tabla,
                ApiService::repuestos);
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
            java.util.function.Consumer<T> onEdit,
            java.util.function.Consumer<T> onDelete) {
        TableColumn<T, Void> column = new TableColumn<>("Acciones");
        column.setReorderable(false);
        column.setSortable(false);
        column.setMinWidth(170);
        column.setCellFactory(col -> new TableCell<>() {
            private final Button editBtn = buildActionButton("Editar");
            private final Button deleteBtn = buildDeleteButton();
            private final HBox box = new HBox(8, editBtn, deleteBtn);

            {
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
     * Crea la columna de acciones de la tabla de servicios, con tres
     * botones por fila: <b>Estado</b> (actualizar avance), <b>Editar</b>
     * (modificar el servicio completo) y <b>Eliminar</b>.
     *
     * @return columna con los tres botones de accion del servicio
     */
    private static TableColumn<Models.Servicio, Void>
            accionesServicioColumn() {
        TableColumn<Models.Servicio, Void> column =
                new TableColumn<>("Acciones");
        column.setReorderable(false);
        column.setSortable(false);
        column.setMinWidth(260);
        column.setCellFactory(col -> new TableCell<>() {
            private final Button estadoBtn = buildActionButton("Estado");
            private final Button editBtn = buildActionButton("Editar");
            private final Button deleteBtn = buildDeleteButton();
            private final HBox box =
                    new HBox(8, estadoBtn, editBtn, deleteBtn);

            {
                estadoBtn.setOnAction(e -> {
                    Models.Servicio item =
                            getTableView().getItems().get(getIndex());
                    ServicioEstadoFormBuilder.showUpdateDialog(item);
                });
                editBtn.setOnAction(e -> {
                    Models.Servicio item =
                            getTableView().getItems().get(getIndex());
                    ServicioFormBuilder.showEditDialog(item);
                });
                deleteBtn.setOnAction(e -> {
                    Models.Servicio item =
                            getTableView().getItems().get(getIndex());
                    ServicioFormBuilder.deleteServicio(item);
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
     * Construye un boton de eliminacion compacto para una celda de tabla.
     *
     * @return boton "Eliminar" estilizado en rojo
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
