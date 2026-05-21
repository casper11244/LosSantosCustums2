package com.lossantos.receptionist.view;

import com.lossantos.receptionist.model.Models;
import com.lossantos.receptionist.service.ApiService;
import com.lossantos.receptionist.util.Icons;
import com.lossantos.receptionist.view.components.PageFactory;
import com.lossantos.receptionist.view.forms.CitaFormBuilder;
import com.lossantos.receptionist.view.forms.ClienteFormBuilder;
import com.lossantos.receptionist.view.forms.FacturacionFormBuilder;
import com.lossantos.receptionist.view.forms.PagoFormBuilder;
import com.lossantos.receptionist.view.forms.VehiculoFormBuilder;
import javafx.scene.control.Button;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;

import java.util.function.Consumer;
import java.util.function.Supplier;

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
                accionColumn("Editar",
                        ClienteFormBuilder::showEditDialog));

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
                accionColumn("Editar",
                        VehiculoFormBuilder::showEditDialog));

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
                PageFactory.col("Motivo cancelacion",
                        c -> c.motivoCancelacion() == null
                                ? "-" : c.motivoCancelacion()),
                accionColumn("Editar",
                        CitaFormBuilder::showEditDialog));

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
                PageFactory.col("Total",
                        s -> formatMoney(s.total())),
                PageFactory.col("Fecha",
                        Models.Servicio::fechaRegistro));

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
                accionColumn("Editar",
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
                        Models.Facturacion::taller));

        return PageFactory.tablePageWithAction(
                "Facturacion",
                "Genera y consulta las facturas de los pagos",
                tabla,
                ApiService::facturacion,
                "Generar factura",
                FacturacionFormBuilder::showNewDialog);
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
     * Formatea un valor numerico como moneda.
     *
     * @param amount cantidad a formatear
     * @return cadena con formato de moneda
     */
    private static String formatMoney(double amount) {
        return String.format("$ %,.2f", amount);
    }
}
