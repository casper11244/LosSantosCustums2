package com.lossantos.workshopmanager.view;

import com.lossantos.workshopmanager.config.ApiResource;
import com.lossantos.workshopmanager.service.ApiService;
import com.lossantos.workshopmanager.view.components.PageFactory;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.Region;

import java.util.function.Supplier;

/**
 * Registro central de vistas de WorkshopManager.
 *
 * En lugar de tener 30 archivos casi identicos, esta clase construye cada
 * modulo CRUD de forma declarativa usando PageFactory. Cada modulo es una
 * pagina con titulo + barra de herramientas + tabla.
 *
 * El ContentRouter consulta este registro por id de vista.
 *
 * Las tablas se llenan con datos de MockDataProvider (PURA INTERFAZ, sin API).
 */
public final class ViewRegistry {

    private ViewRegistry() { }

    /**
     * Devuelve un proveedor de la vista solicitada por su id.
     * Devuelve null si el id no existe.
     */
    public static Supplier<Region> get(String viewId) {
        return switch (viewId) {
            case "dashboard"    -> DashboardView::build;
            case "clientes"     -> ViewRegistry::clientesView;
            case "vehiculos"    -> ViewRegistry::vehiculosView;
            case "citas"        -> ViewRegistry::citasView;
            case "servicios"    -> ViewRegistry::serviciosView;
            case "repuestos"    -> ViewRegistry::repuestosView;
            case "proveedores"  -> ViewRegistry::proveedoresView;
            case "pagos"        -> ViewRegistry::pagosView;
            case "facturacion"  -> ViewRegistry::facturacionView;
            case "empleados"    -> ViewRegistry::empleadosView;
            case "mecanicos"    -> ViewRegistry::mecanicosView;
            case "talleres"     -> ViewRegistry::talleresView;
            case "tipo-servicio"-> ViewRegistry::tipoServicioView;
            case "marcas"       -> ViewRegistry::marcasView;
            case "ajustes"      -> SettingsView::build;
            default             -> null;
        };
    }

    // =====================================================================
    //  CLIENTES
    // =====================================================================
    private static Region clientesView() {
        TableView<com.lossantos.workshopmanager.model.Models.Cliente> tv =
                PageFactory.tableOf(ApiService.clientes());
        tv.getColumns().setAll(
                PageFactory.col("ID", c -> String.valueOf(c.idCliente())),
                PageFactory.col("Nombre completo", c -> c.nombreCompleto()),
                PageFactory.col("RFC", c -> c.rfc()),
                PageFactory.col("Telefono", c -> c.telefono()),
                PageFactory.col("Correo", c -> c.correo())
        );
        return PageFactory.tablePageWithActions("Clientes",
                "Gestion de clientes del taller", tv, com.lossantos.workshopmanager.service.ApiService::clientes,
                () -> com.lossantos.workshopmanager.view.forms.ClienteFormBuilder.showNewClienteDialog(),
                cliente -> com.lossantos.workshopmanager.view.forms.ClienteFormBuilder.showEditClienteDialog(cliente),
                cliente -> ApiService.delete(ApiResource.CLIENTES, cliente.idCliente())
        );
    }

    // =====================================================================
    //  VEHICULOS
    // =====================================================================
    private static Region vehiculosView() {
        TableView<com.lossantos.workshopmanager.model.Models.Vehiculo> tv =
                PageFactory.tableOf(ApiService.vehiculos());
        tv.getColumns().setAll(
                PageFactory.col("ID", v -> String.valueOf(v.idVehiculo())),
                PageFactory.col("Cliente", v -> v.clienteNombre()),
                PageFactory.col("Marca", v -> v.marca()),
                PageFactory.col("Modelo", v -> v.modelo()),
                PageFactory.col("Placas", v -> v.placas()),
                PageFactory.col("Anio", v -> String.valueOf(v.anio())),
                PageFactory.col("Color", v -> v.color()),
                PageFactory.col("Kilometraje", v -> v.kilometraje() + " km")
        );
        return PageFactory.tablePageWithActions("Vehiculos",
                "Vehiculos registrados de los clientes", tv, com.lossantos.workshopmanager.service.ApiService::vehiculos,
                () -> com.lossantos.workshopmanager.view.forms.VehiculoFormBuilder.showNewVehiculoDialog(),
                vehiculo -> com.lossantos.workshopmanager.view.forms.VehiculoFormBuilder.showEditVehiculoDialog(vehiculo),
                vehiculo -> ApiService.delete(ApiResource.VEHICULOS, vehiculo.idVehiculo())
        );
    }

    // =====================================================================
    //  CITAS
    // =====================================================================
    private static Region citasView() {
        TableView<com.lossantos.workshopmanager.model.Models.Cita> tv =
                PageFactory.tableOf(ApiService.citas());
        tv.getColumns().setAll(
                PageFactory.col("ID", c -> String.valueOf(c.idCita())),
                PageFactory.col("Vehiculo", c -> c.vehiculoDescripcion()),
                PageFactory.col("Fecha / Hora", c -> c.fechaHora()),
                PageFactory.col("Estado", c -> c.estadoCita()),
                PageFactory.col("Motivo cancelacion",
                        c -> c.motivoCancelacion() == null ? "-" : c.motivoCancelacion())
        );
        return PageFactory.tablePage("Citas",
                "Agenda de citas del taller", tv, com.lossantos.workshopmanager.service.ApiService::citas);
    }

    // =====================================================================
    //  SERVICIOS
    // =====================================================================
    private static Region serviciosView() {
        TableView<com.lossantos.workshopmanager.model.Models.Servicio> tv =
                PageFactory.tableOf(ApiService.servicios());
        tv.getColumns().setAll(
                PageFactory.col("ID", s -> String.valueOf(s.idServicio())),
                PageFactory.col("Tipo", s -> s.tipoServicio()),
                PageFactory.col("Mecanico", s -> s.mecanico()),
                PageFactory.col("Estado", s -> s.estadoServicio()),
                PageFactory.col("Precio", s -> String.format("$%,.2f", s.precioAplicado())),
                PageFactory.col("Registro", s -> s.fechaRegistro()),
                PageFactory.col("Entrega", s -> s.fechaEntrega() == null ? "-" : s.fechaEntrega())
        );
        return PageFactory.tablePage("Servicios",
                "Ordenes de servicio y trabajos del taller", tv, com.lossantos.workshopmanager.service.ApiService::servicios);
    }

    // =====================================================================
    //  REPUESTOS
    // =====================================================================
    private static Region repuestosView() {
        TableView<com.lossantos.workshopmanager.model.Models.Repuesto> tv =
                PageFactory.tableOf(ApiService.repuestos());
        tv.getColumns().setAll(
                PageFactory.col("ID", r -> String.valueOf(r.idRepuesto())),
                PageFactory.col("Nombre", r -> r.nombre()),
                PageFactory.col("Marca", r -> r.marca()),
                PageFactory.col("Precio", r -> String.format("$%,.2f", r.precioUnitario())),
                PageFactory.col("Stock", r -> String.valueOf(r.stock())),
                PageFactory.col("Min", r -> String.valueOf(r.minStock())),
                PageFactory.col("Codigo", r -> r.codigoFabricante()),
                PageFactory.col("Proveedor", r -> r.proveedor())
        );
        return PageFactory.tablePageWithActions("Inventario / Repuestos",
                "Catalogo de repuestos y existencias", tv, com.lossantos.workshopmanager.service.ApiService::repuestos,
                () -> com.lossantos.workshopmanager.view.forms.RepuestoFormBuilder.showNewRepuestoDialog(),
                repuesto -> com.lossantos.workshopmanager.view.forms.RepuestoFormBuilder.showEditRepuestoDialog(repuesto),
                repuesto -> ApiService.delete(ApiResource.REPUESTO, repuesto.idRepuesto())
        );
    }

    // =====================================================================
    //  PROVEEDORES
    // =====================================================================
    private static Region proveedoresView() {
        TableView<com.lossantos.workshopmanager.model.Models.Proveedor> tv =
                PageFactory.tableOf(ApiService.proveedores());
        tv.getColumns().setAll(
                PageFactory.col("ID", p -> String.valueOf(p.idProveedor())),
                PageFactory.col("Nombre", p -> p.nombre()),
                PageFactory.col("Contacto", p -> p.contacto()),
                PageFactory.col("Telefono", p -> p.telefono()),
                PageFactory.col("Correo", p -> p.correo())
        );
        return PageFactory.tablePageWithActions("Proveedores",
                "Proveedores de refacciones y materiales", tv, com.lossantos.workshopmanager.service.ApiService::proveedores,
                () -> com.lossantos.workshopmanager.view.forms.ProveedorFormBuilder.showNewProveedorDialog(),
                proveedor -> com.lossantos.workshopmanager.view.forms.ProveedorFormBuilder.showEditProveedorDialog(proveedor),
                proveedor -> ApiService.delete(ApiResource.PROVEEDOR, proveedor.idProveedor())
        );
    }

    // =====================================================================
    //  PAGOS
    // =====================================================================
    private static Region pagosView() {
        TableView<com.lossantos.workshopmanager.model.Models.Pago> tv =
                PageFactory.tableOf(ApiService.pagos());
        tv.getColumns().setAll(
                PageFactory.col("ID", p -> String.valueOf(p.idPago())),
                PageFactory.col("Servicio", p -> "#" + p.idServicio()),
                PageFactory.col("Tipo", p -> p.tipoPago()),
                PageFactory.col("Estado", p -> p.estadoPago()),
                PageFactory.col("Metodo", p -> p.metodo()),
                PageFactory.col("Monto", p -> String.format("$%,.2f", p.monto())),
                PageFactory.col("Referencia", p -> p.referencia())
        );
        return PageFactory.tablePage("Pagos",
                "Registro de pagos y abonos", tv, com.lossantos.workshopmanager.service.ApiService::pagos);
    }

    // =====================================================================
    //  FACTURACION
    // =====================================================================
    private static Region facturacionView() {
        TableView<com.lossantos.workshopmanager.model.Models.Facturacion> tv =
                PageFactory.tableOf(ApiService.facturaciones());
        tv.getColumns().setAll(
                PageFactory.col("ID", f -> String.valueOf(f.idFacturacion())),
                PageFactory.col("Pago", f -> "#" + f.idPago()),
                PageFactory.col("Monto", f -> String.format("$%,.2f", f.montoPago())),
                PageFactory.col("Fecha", f -> f.fechaPago()),
                PageFactory.col("Cliente", f -> f.clienteNombre()),
                PageFactory.col("RFC Cliente", f -> f.rfcCliente()),
                PageFactory.col("Taller", f -> f.tallerNombre()),
                PageFactory.col("Regimen", f -> f.regimenFiscal())
        );
        return PageFactory.tablePage("Facturacion",
                "Facturas emitidas con datos fiscales", tv, com.lossantos.workshopmanager.service.ApiService::facturaciones);
    }

    // =====================================================================
    //  EMPLEADOS
    // =====================================================================
    private static Region empleadosView() {
        TableView<com.lossantos.workshopmanager.model.Models.Empleado> tv =
                PageFactory.tableOf(ApiService.empleados());
        tv.getColumns().setAll(
                PageFactory.col("ID", e -> String.valueOf(e.idEmpleado())),
                PageFactory.col("Nombre", e -> e.nombreCompleto()),
                PageFactory.col("RFC", e -> e.rfc()),
                PageFactory.col("Telefono", e -> e.telefono()),
                PageFactory.col("Contratacion", e -> e.fechaContratacion()),
                PageFactory.col("Salario", e -> String.format("$%,.2f", e.salarioMensual())),
                PageFactory.col("Rol", e -> e.rol()),
                PageFactory.col("Puesto", e -> e.puesto())
        );
        return PageFactory.tablePage("Empleados",
                "Plantilla de personal del taller", tv, com.lossantos.workshopmanager.service.ApiService::empleados);
    }

    // =====================================================================
    //  MECANICOS
    // =====================================================================
    private static Region mecanicosView() {
        TableView<com.lossantos.workshopmanager.model.Models.Mecanico> tv =
                PageFactory.tableOf(ApiService.mecanicos());
        tv.getColumns().setAll(
                PageFactory.col("ID", m -> String.valueOf(m.idMecanico())),
                PageFactory.col("Empleado", m -> m.empleadoNombre()),
                PageFactory.col("Especialidad", m -> m.especialidad()),
                PageFactory.col("Certificaciones", m -> m.certificaciones()),
                PageFactory.col("Disponible", m -> m.disponible() ? "Si" : "No")
        );
        return PageFactory.tablePage("Mecanicos",
                "Mecanicos y sus especialidades", tv, com.lossantos.workshopmanager.service.ApiService::mecanicos);
    }

    // =====================================================================
    //  TALLERES
    // =====================================================================
    private static Region talleresView() {
        TableView<com.lossantos.workshopmanager.model.Models.Taller> tv =
                PageFactory.tableOf(ApiService.talleres());
        tv.getColumns().setAll(
                PageFactory.col("ID", t -> String.valueOf(t.idTaller())),
                PageFactory.col("Nombre", t -> t.nombre()),
                PageFactory.col("RFC", t -> t.rfc()),
                PageFactory.col("Regimen fiscal", t -> t.regimenFiscal()),
                PageFactory.col("Direccion", t -> t.direccion())
        );
        return PageFactory.tablePage("Talleres / Sucursales",
                "Sucursales registradas de Los Santos Customs", tv, com.lossantos.workshopmanager.service.ApiService::talleres);
    }

    // =====================================================================
    //  CATALOGOS  (ejemplos representativos)
    // =====================================================================
    private static Region tipoServicioView() {
        TableView<com.lossantos.workshopmanager.model.Models.CatalogoItem> tv =
                PageFactory.tableOf(ApiService.tipoServicio());
        tv.getColumns().setAll(
                PageFactory.col("ID", i -> i.id()),
                PageFactory.col("Nombre", i -> i.nombre())
        );
        return PageFactory.tablePage("Catalogo: Tipos de Servicio",
                "Tipos de servicio que ofrece el taller", tv, com.lossantos.workshopmanager.service.ApiService::tipoServicio);
    }

    private static Region marcasView() {
        TableView<com.lossantos.workshopmanager.model.Models.CatalogoItem> tv =
                PageFactory.tableOf(ApiService.marcas());
        tv.getColumns().setAll(
                PageFactory.col("ID", i -> i.id()),
                PageFactory.col("Nombre", i -> i.nombre())
        );
        return PageFactory.tablePage("Catalogo: Marcas",
                "Marcas de vehiculos registradas", tv, com.lossantos.workshopmanager.service.ApiService::marcas);
    }
}
