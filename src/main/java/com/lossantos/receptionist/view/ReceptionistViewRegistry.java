package com.lossantos.receptionist.view;

import com.lossantos.receptionist.model.Models;
import com.lossantos.receptionist.service.ApiService;
import com.lossantos.receptionist.service.FacturaPrintService;
import com.lossantos.receptionist.service.RelationService;
import com.lossantos.receptionist.service.RelationService.Relacion360;
import com.lossantos.receptionist.util.Icons;
import com.lossantos.receptionist.view.components.PageFactory;
import com.lossantos.receptionist.view.components.RelationDetailDialog;
import com.lossantos.receptionist.view.forms.CitaFormBuilder;
import com.lossantos.receptionist.view.forms.ClienteFormBuilder;
import com.lossantos.receptionist.view.forms.FacturacionFormBuilder;
import com.lossantos.receptionist.view.forms.PagoFormBuilder;
import com.lossantos.receptionist.view.forms.VehiculoFormBuilder;
import com.lossantos.receptionist.config.ApiResource;
import com.lossantos.receptionist.util.ApiEventBus;
import com.lossantos.receptionist.view.components.Notifier;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;

import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.function.ToIntFunction;

/**
 * Router de vistas de la interfaz del Recepcionista.
 *
 * <p>Mapea un identificador de seccion a la {@code Region} correspondiente.
 * Solo se registran las vistas que el rol Recepcionista necesita.</p>
 *
 * <p><b>Acceso del recepcionista:</b></p>
 * <ul>
 *   <li>{@code dashboard} — resumen de la actividad del dia.</li>
 *   <li>{@code clientes} — alta, edicion y consulta de clientes.</li>
 *   <li>{@code vehiculos} — registro de los vehiculos de los clientes.</li>
 *   <li>{@code citas} — agenda de citas del taller.</li>
 *   <li>{@code servicios} — consulta de los servicios (solo lectura).</li>
 *   <li>{@code pagos} — registro de pagos y abonos.</li>
 *   <li>{@code facturacion} — generacion y consulta de facturas.</li>
 *   <li>{@code perfil} — datos del recepcionista.</li>
 *   <li>{@code ajustes} — configuracion de la aplicacion.</li>
 * </ul>
 *
 * @author Los Santos Customs - Equipo de Desarrollo
 * @version 1.0.0
 */
public final class ReceptionistViewRegistry {

    private ReceptionistViewRegistry() {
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
            case "clientes"    -> ReceptionistViewRegistry::clientesView;
            case "vehiculos"   -> ReceptionistViewRegistry::vehiculosView;
            case "citas"       -> ReceptionistViewRegistry::citasView;
            case "servicios"   -> ReceptionistViewRegistry::serviciosView;
            case "pagos"       -> ReceptionistViewRegistry::pagosView;
            case "facturacion" -> ReceptionistViewRegistry::facturacionView;
            case "mecanicos"   -> ReceptionistViewRegistry::mecanicosView;
            case "inventario"  -> ReceptionistViewRegistry::inventarioView;
            case "talleres"    -> ReceptionistViewRegistry::talleresView;
            case "historial"   -> ReceptionistViewRegistry::historialView;
            case "perfil"      -> ProfileView::build;
            case "ajustes"     -> SettingsView::build;
            default            -> null;
        };
    }

    // ════════════════════════════════════════════════════════════════
    // VISTA: CLIENTES  (alta / edicion / consulta)
    // ════════════════════════════════════════════════════════════════
    /**
     * Construye la vista de gestion de clientes.
     *
     * @return region con la tabla de clientes
     */
    private static Region clientesView() {
        TableView<Models.Cliente> tabla =
                PageFactory.tableOf(ApiService.clientes());
        tabla.getColumns().setAll(
                PageFactory.col("ID",
                        c -> String.valueOf(c.idCliente())),
                PageFactory.col("Nombre completo",
                        Models.Cliente::nombreCompleto),
                PageFactory.col("RFC", Models.Cliente::rfc),
                PageFactory.col("Telefono", Models.Cliente::telefono),
                PageFactory.col("Correo", Models.Cliente::correo),
                PageFactory.col("Direccion", Models.Cliente::direccion),
                verColumn(RelationService::detalleCliente),
                accionColumn("Accion", "Editar",
                        ClienteFormBuilder::showEditDialog),
                borrarColumn("Borrar", ApiResource.CLIENTE, Models.Cliente::idCliente));

        return PageFactory.tablePageWithAction(
                "Clientes",
                "Da de alta y administra a los clientes del taller",
                tabla,
                ApiService::clientes,
                "Registrar cliente",
                ClienteFormBuilder::showNewDialog);
    }

    // ════════════════════════════════════════════════════════════════
    // VISTA: VEHICULOS  (alta / edicion / consulta)
    // ════════════════════════════════════════════════════════════════
    /**
     * Construye la vista de gestion de vehiculos.
     *
     * @return region con la tabla de vehiculos
     */
    private static Region vehiculosView() {
        TableView<Models.Vehiculo> tabla =
                PageFactory.tableOf(ApiService.vehiculos());
        tabla.getColumns().setAll(
                PageFactory.col("ID",
                        v -> String.valueOf(v.idVehiculo())),
                PageFactory.col("Propietario",
                        Models.Vehiculo::clienteNombre),
                PageFactory.col("Vehiculo",
                        Models.Vehiculo::descripcion),
                PageFactory.col("Placas", Models.Vehiculo::placas),
                PageFactory.col("Color", Models.Vehiculo::color),
                PageFactory.col("Kilometraje",
                        v -> String.format("%,d km", v.kilometraje())),
                verColumn(RelationService::detalleVehiculo),
                accionColumn("Accion", "Editar",
                        VehiculoFormBuilder::showEditDialog),
                borrarColumn("Borrar", ApiResource.VEHICULO, Models.Vehiculo::idVehiculo));

        return PageFactory.tablePageWithAction(
                "Vehiculos",
                "Registra los vehiculos que pertenecen a cada cliente",
                tabla,
                ApiService::vehiculos,
                "Registrar vehiculo",
                VehiculoFormBuilder::showNewDialog);
    }

    // ════════════════════════════════════════════════════════════════
    // VISTA: CITAS  (agendar / reprogramar / cancelar)
    // ════════════════════════════════════════════════════════════════
    /**
     * Construye la vista de la agenda de citas.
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
                PageFactory.col("Cliente", Models.Cita::clienteNombre),
                PageFactory.col("Fecha y hora", Models.Cita::fechaHora),
                PageFactory.col("Estado", Models.Cita::estadoCita),
                PageFactory.col("Taller",
                        c -> c.tallerNombre() == null || c.tallerNombre().isBlank()
                                ? "-" : c.tallerNombre()),
                PageFactory.col("Motivo cancelacion",
                        c -> c.motivoCancelacion() == null
                                ? "-" : c.motivoCancelacion()),
                verColumn(RelationService::detalleCita),
                accionColumn("Accion", "Editar",
                        CitaFormBuilder::showEditDialog),
                borrarColumn("Borrar", ApiResource.CITA, Models.Cita::idCita));

        return PageFactory.tablePageWithAction(
                "Citas",
                "Agenda, reprograma y cancela las citas de los clientes",
                tabla,
                ApiService::citas,
                "Agendar cita",
                CitaFormBuilder::showNewDialog);
    }

    // ════════════════════════════════════════════════════════════════
    // VISTA: SERVICIOS  (solo lectura)
    // ════════════════════════════════════════════════════════════════
    /**
     * Construye la vista de consulta de servicios.
     *
     * @return region con la tabla de servicios
     */
    private static Region serviciosView() {
        TableView<Models.Servicio> tabla =
                PageFactory.tableOf(ApiService.servicios());
        tabla.getColumns().setAll(
                PageFactory.col("ID",
                        s -> String.valueOf(s.idServicio())),
                PageFactory.col("Vehiculo",
                        Models.Servicio::vehiculoDescripcion),
                PageFactory.col("Cliente", Models.Servicio::clienteNombre),
                PageFactory.col("Tipo de servicio",
                        Models.Servicio::tipoServicio),
                PageFactory.col("Estado",
                        Models.Servicio::estadoServicio),
                PageFactory.col("Mecanico",
                        s -> s.mecanicoNombre() == null || s.mecanicoNombre().isBlank()
                                ? "-" : s.mecanicoNombre()),
                PageFactory.col("Total",
                        s -> formatMoney(s.total())),
                PageFactory.col("Fecha",
                        Models.Servicio::fechaRegistro),
                verColumn(RelationService::detalleServicio));

        return PageFactory.tablePage(
                "Servicios",
                "Consulta los servicios del taller para informar al cliente "
                + "(solo lectura)",
                tabla,
                ApiService::servicios);
    }

    // ════════════════════════════════════════════════════════════════
    // VISTA: PAGOS  (registro de pagos / abonos)
    // ════════════════════════════════════════════════════════════════
    /**
     * Construye la vista de gestion de pagos.
     *
     * @return region con la tabla de pagos
     */
    private static Region pagosView() {
        TableView<Models.Pago> tabla =
                PageFactory.tableOf(ApiService.pagos());
        tabla.getColumns().setAll(
                PageFactory.col("ID",
                        p -> String.valueOf(p.idPago())),
                PageFactory.col("Cliente", Models.Pago::clienteNombre),
                PageFactory.col("Tipo", Models.Pago::tipoPago),
                PageFactory.col("Metodo", Models.Pago::metodo),
                PageFactory.col("Estado", Models.Pago::estadoPago),
                PageFactory.col("Monto",
                        p -> formatMoney(p.monto())),
                PageFactory.col("Referencia", Models.Pago::referencia),
                verColumn(RelationService::detallePago),
                accionColumn("Accion", "Editar",
                        PagoFormBuilder::showEditDialog));

        return PageFactory.tablePageWithAction(
                "Pagos",
                "Registra los pagos y abonos de los servicios",
                tabla,
                ApiService::pagos,
                "Registrar pago",
                PagoFormBuilder::showNewDialog);
    }

    // ════════════════════════════════════════════════════════════════
    // VISTA: FACTURACION  (generar / consultar facturas)
    // ════════════════════════════════════════════════════════════════
    /**
     * Construye la vista de facturacion.
     *
     * @return region con la tabla de facturas
     */
    private static Region facturacionView() {
        TableView<Models.Facturacion> tabla =
                PageFactory.tableOf(ApiService.facturacion());
        tabla.getColumns().setAll(
                PageFactory.col("ID",
                        f -> String.valueOf(f.idFacturacion())),
                PageFactory.col("Pago",
                        f -> "Pago #" + f.idPago()),
                PageFactory.col("Cliente",
                        Models.Facturacion::clienteNombre),
                PageFactory.col("RFC", Models.Facturacion::rfcCliente),
                PageFactory.col("Monto",
                        f -> formatMoney(f.monto())),
                PageFactory.col("Fecha", Models.Facturacion::fecha),
                PageFactory.col("Taller emisor",
                        Models.Facturacion::taller),
                accionColumn("Imprimir", "Imprimir", FacturaPrintService::imprimir),
                verColumn(RelationService::detalleFactura));

        return PageFactory.tablePageWithAction(
                "Facturacion",
                "Genera y consulta las facturas de los pagos",
                tabla,
                ApiService::facturacion,
                "Generar factura",
                FacturacionFormBuilder::showNewDialog);
    }



    // ════════════════════════════════════════════════════════════════
    // VISTA: MECANICOS  (consulta de disponibilidad)
    // ════════════════════════════════════════════════════════════════
    /**
     * Construye la vista de consulta de mecanicos.
     *
     * @return region con la tabla de mecanicos
     */
    private static Region mecanicosView() {
        TableView<Models.Mecanico> tabla =
                PageFactory.tableOf(ApiService.mecanicos());
        tabla.getColumns().setAll(
                PageFactory.col("ID",
                        m -> String.valueOf(m.idMecanico())),
                PageFactory.col("Nombre",
                        Models.Mecanico::nombreCompleto),
                PageFactory.col("Especialidad",
                        Models.Mecanico::especialidad),
                PageFactory.col("Certificaciones",
                        Models.Mecanico::certificaciones),
                PageFactory.col("Disponibilidad",
                        Models.Mecanico::disponibilidadTexto));

        return PageFactory.tablePage(
                "Mecanicos",
                "Consulta que mecanicos estan disponibles para orientar al cliente",
                tabla,
                ApiService::mecanicos);
    }

    // ════════════════════════════════════════════════════════════════
    // VISTA: INVENTARIO  (consulta de repuestos)
    // ════════════════════════════════════════════════════════════════
    /**
     * Construye la vista de consulta de inventario.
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
                PageFactory.col("Codigo", Models.Repuesto::codigoFabricante),
                PageFactory.col("Stock",
                        r -> String.valueOf(r.stock())),
                PageFactory.col("Estado", Models.Repuesto::estadoStock),
                PageFactory.col("Precio",
                        r -> formatMoney(r.precioUnitario())),
                PageFactory.col("Proveedor", Models.Repuesto::proveedor));

        return PageFactory.tablePage(
                "Inventario",
                "Consulta la disponibilidad de repuestos antes de confirmar servicios",
                tabla,
                ApiService::repuestos);
    }

    // ════════════════════════════════════════════════════════════════
    // VISTA: TALLERES  (sucursales)
    // ════════════════════════════════════════════════════════════════
    /**
     * Construye la vista de talleres o sucursales.
     *
     * @return region con la tabla de talleres
     */
    private static Region talleresView() {
        TableView<Models.Taller> tabla =
                PageFactory.tableOf(ApiService.talleres());
        tabla.getColumns().setAll(
                PageFactory.col("ID",
                        t -> String.valueOf(t.idTaller())),
                PageFactory.col("Taller", Models.Taller::nombre),
                PageFactory.col("RFC", Models.Taller::rfc),
                PageFactory.col("Regimen fiscal",
                        Models.Taller::regimenFiscal),
                PageFactory.col("Direccion", Models.Taller::direccion));

        return PageFactory.tablePage(
                "Talleres",
                "Consulta sucursales, datos fiscales y direcciones del taller",
                tabla,
                ApiService::talleres);
    }

    // ════════════════════════════════════════════════════════════════
    // VISTA: HISTORIAL  (historial de vehiculo)
    // ════════════════════════════════════════════════════════════════
    /**
     * Construye la vista de historial de servicios por vehiculo.
     *
     * @return region con la tabla de historial
     */
    private static Region historialView() {
        TableView<Models.HistorialVehiculo> tabla =
                PageFactory.tableOf(ApiService.historialVehiculo());
        tabla.getColumns().setAll(
                PageFactory.col("ID",
                        h -> String.valueOf(h.idHistorial())),
                PageFactory.col("Vehiculo",
                        Models.HistorialVehiculo::vehiculoDescripcion),
                PageFactory.col("Cliente",
                        Models.HistorialVehiculo::clienteNombre),
                PageFactory.col("Servicio",
                        Models.HistorialVehiculo::tipoServicio),
                PageFactory.col("Estado",
                        Models.HistorialVehiculo::estadoServicio),
                PageFactory.col("Fecha",
                        Models.HistorialVehiculo::fechaServicio),
                PageFactory.col("Observaciones",
                        Models.HistorialVehiculo::observaciones));

        return PageFactory.tablePage(
                "Historial de Vehiculo",
                "Consulta servicios anteriores para dar mejor seguimiento al cliente",
                tabla,
                ApiService::historialVehiculo);
    }


    // ════════════════════════════════════════════════════════════════
    // UTILIDADES INTERNAS
    // ════════════════════════════════════════════════════════════════

    /**
     * Crea una columna con un boton <b>"Ver detalle"</b> por fila.
     *
     * <p>Al pulsarse, el {@code resolver} cruza la entidad de esa fila con el
     * resto de recursos de la API ({@link RelationService}) y el resultado se
     * muestra en un {@link RelationDetailDialog}: todo lo vinculado a esa
     * entidad (cliente, vehiculos, citas, servicios, pagos, facturas...).</p>
     *
     * @param resolver funcion que resuelve las relaciones de la fila
     * @param <T>      tipo de objeto de cada fila
     * @return columna con botones "Ver detalle"
     */
    private static <T> TableColumn<T, Void> verColumn(
            Function<T, Relacion360> resolver) {
        TableColumn<T, Void> column = new TableColumn<>("Detalle");
        column.setReorderable(false);
        column.setSortable(false);
        column.setCellFactory(col -> new TableCell<>() {
            private final Button button = buildDetailButton();

            {
                button.setOnAction(e -> {
                    T item = getTableView().getItems().get(getIndex());
                    try {
                        Relacion360 relacion = resolver.apply(item);
                        RelationDetailDialog.show(relacion);
                    } catch (RuntimeException ex) {
                        Notifier.error("No se pudo cargar el detalle: "
                                + ex.getMessage());
                    }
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
     * Construye el boton compacto "Ver detalle" para una celda de tabla.
     *
     * @return boton estilizado con icono
     */
    private static Button buildDetailButton() {
        Button button = new Button("Ver detalle");
        button.setGraphic(Icons.search());
        button.getStyleClass().addAll("btn", "btn-table-action");
        return button;
    }

    /**
     * Crea una columna con un boton de accion por fila.
     *
     * @param label  texto del boton
     * @param action accion a ejecutar con el objeto de la fila
     * @param <T>    tipo de objeto de cada fila
     * @return columna con botones de accion
     */
    private static <T> TableColumn<T, Void> accionColumn(
            String columnTitle, String label, Consumer<T> action) {
        TableColumn<T, Void> column = new TableColumn<>(columnTitle);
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
     * Crea una columna con boton de borrado y confirmacion por fila.
     *
     * @param label texto del boton
     * @param resource recurso REST a eliminar
     * @param idExtractor funcion que obtiene el id del registro
     * @param <T> tipo de objeto de cada fila
     * @return columna con botones de borrado
     */
    private static <T> TableColumn<T, Void> borrarColumn(
            String label, ApiResource resource, ToIntFunction<T> idExtractor) {
        TableColumn<T, Void> column = new TableColumn<>("Borrar");
        column.setReorderable(false);
        column.setSortable(false);
        column.setCellFactory(col -> new TableCell<>() {
            private final Button button = buildDeleteButton(label);

            {
                button.setOnAction(e -> {
                    T item = getTableView().getItems().get(getIndex());
                    int id = idExtractor.applyAsInt(item);

                    Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
                    confirm.setTitle("Confirmar eliminacion");
                    confirm.setHeaderText("¿Seguro que deseas eliminar este registro?");
                    confirm.setContentText("Esta accion eliminara el registro #" + id
                            + " de " + resource.getDisplayName() + ".");

                    Optional<ButtonType> answer = confirm.showAndWait();
                    if (answer.isPresent() && answer.get() == ButtonType.OK) {
                        try {
                            if (ApiService.delete(resource, id)) {
                                getTableView().getItems().remove(item);
                                Notifier.success("Registro eliminado correctamente.");
                                ApiEventBus.getInstance().notifyChange();
                            } else {
                                Notifier.info("Modo mock",
                                        "La eliminacion se enviara al servidor cuando la API este disponible.");
                            }
                        } catch (RuntimeException ex) {
                            Notifier.error(ex.getMessage());
                        }
                    }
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
     * Construye un boton de borrado compacto para una celda de tabla.
     *
     * @param label texto del boton
     * @return boton estilizado
     */
    private static Button buildDeleteButton(String label) {
        Button button = new Button(label);
        button.getStyleClass().addAll("btn", "btn-table-action");
        return button;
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
