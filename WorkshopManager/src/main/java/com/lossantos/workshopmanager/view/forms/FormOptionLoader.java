package com.lossantos.workshopmanager.view.forms;

import com.lossantos.workshopmanager.config.ApiResource;
import com.lossantos.workshopmanager.model.Models;
import com.lossantos.workshopmanager.service.ApiService;
import com.lossantos.workshopmanager.service.CatalogLabels;
import com.lossantos.workshopmanager.service.MecanicoLabels;
import com.lossantos.workshopmanager.service.NameResolver;

import java.util.ArrayList;
import java.util.List;

/**
 * Carga listas del API y las convierte en opciones de desplegable (id + nombre legible).
 */
public final class FormOptionLoader {

    private FormOptionLoader() { }

    public static List<FormBuilder.FormOption> clientes() {
        return fromList(ApiService.clientes(), "clientes", "GET /api/clientes",
                c -> option(c.idCliente(), labelCliente(c)));
    }

    public static List<FormBuilder.FormOption> vehiculos() {
        return fromList(ApiService.vehiculos(), "vehiculos", "GET /api/vehiculo",
                v -> option(v.idVehiculo(), labelVehiculo(v)));
    }

    public static List<FormBuilder.FormOption> citas() {
        return fromList(ApiService.citas(), "citas", "GET /api/cita",
                c -> option(c.idCita(), labelCita(c)));
    }

    public static List<FormBuilder.FormOption> servicios() {
        return fromList(ApiService.servicios(), "servicios", "GET /api/servicio",
                s -> option(s.idServicio(), labelServicio(s)));
    }

    public static List<FormBuilder.FormOption> mecanicos() {
        return fromList(ApiService.mecanicos(), "mecanicos", "GET /api/mecanico",
                m -> option(m.idMecanico(), labelMecanico(m)));
    }

    public static List<FormBuilder.FormOption> empleados() {
        return fromList(ApiService.empleados(), "empleados", "GET /api/empleado",
                e -> option(e.idEmpleado(), labelEmpleado(e)));
    }

    public static List<FormBuilder.FormOption> proveedores() {
        return fromList(ApiService.proveedores(), "proveedores", "GET /api/proveedor",
                p -> option(p.idProveedor(), labelProveedor(p)));
    }

    public static List<FormBuilder.FormOption> talleres() {
        return fromList(ApiService.talleres(), "talleres", "GET /api/taller",
                t -> option(t.idTaller(), labelTaller(t)));
    }

    public static List<FormBuilder.FormOption> direcciones() {
        return fromList(ApiService.direcciones(), "direcciones", "GET /api/direccion",
                d -> option(d.idDireccion(), d.etiqueta()));
    }

    public static List<FormBuilder.FormOption> cuentasAcceso() {
        return fromList(ApiService.autenticaciones(), "cuentas de acceso", "GET /api/autenticacion",
                cuenta -> {
            String label = cuenta.email() == null || cuenta.email().isBlank()
                    ? "Cuenta #" + cuenta.idAutenticacion()
                    : cuenta.email().trim();
            return option(cuenta.idAutenticacion(), label);
        });
    }

    public static List<FormBuilder.FormOption> roles() {
        return catalogo(ApiResource.ROL, "roles", "GET /api/rol");
    }

    public static List<FormBuilder.FormOption> puestos() {
        return catalogo(ApiResource.PUESTO, "puestos", "GET /api/puesto");
    }

    public static List<FormBuilder.FormOption> estadosCita() {
        return catalogo(ApiResource.ESTADO_CITA, "estados de cita", "GET /api/estado-cita");
    }

    public static List<FormBuilder.FormOption> tiposServicio() {
        return catalogo(ApiResource.TIPO_SERVICIO, "tipos de servicio", "GET /api/tipo-servicio");
    }

    public static List<FormBuilder.FormOption> estadosServicio() {
        return catalogo(ApiResource.ESTADO_SERVICIO, "estados de servicio", "GET /api/estado-servicio");
    }

    public static List<FormBuilder.FormOption> tiposPago() {
        return catalogo(ApiResource.TIPO_PAGO, "tipos de pago", "GET /api/tipo-pago");
    }

    public static List<FormBuilder.FormOption> estadosPago() {
        return catalogo(ApiResource.ESTADO_PAGO, "estados de pago", "GET /api/estado-pago");
    }

    public static List<FormBuilder.FormOption> metodosPago() {
        return catalogo(ApiResource.METODO, "metodos de pago", "GET /api/metodo");
    }

    public static List<FormBuilder.FormOption> versionesModelo() {
        return catalogo(ApiResource.VERSION_MODELO, "versiones de modelo", "GET /api/version-modelo");
    }

    public static List<FormBuilder.FormOption> catalogo(
            ApiResource resource, String nombrePlural, String endpoint) {
        List<FormBuilder.FormOption> options = new ArrayList<>();
        for (Models.CatalogoItem item : ApiService.catalogo(resource)) {
            if (item.id() == null || item.id().isBlank()) {
                continue;
            }
            String nombre = item.nombre() == null || item.nombre().isBlank()
                    ? item.id()
                    : item.nombre().trim();
            options.add(new FormBuilder.FormOption(item.id().trim(), nombre));
        }
        if (options.isEmpty()) {
            FormHelper.error("No se pudieron cargar los " + nombrePlural + ".\n"
                    + "Verifica la conexion y que " + endpoint + " responda correctamente.");
        }
        return options;
    }

    public static String selectedId(Integer id) {
        return id == null ? null : String.valueOf(id);
    }

    // ---- etiquetas legibles ----

    static String labelCliente(Models.Cliente c) {
        String nombre = c.nombreCompleto().trim();
        if (c.rfc() != null && !c.rfc().isBlank()) {
            return nombre + " — RFC " + c.rfc().trim();
        }
        return nombre.isBlank() ? "Cliente #" + c.idCliente() : nombre;
    }

    static String labelVehiculo(Models.Vehiculo v) {
        StringBuilder sb = new StringBuilder();
        if (v.placas() != null && !v.placas().isBlank()) {
            sb.append(v.placas().trim());
        }
        String marcaModelo = NameResolver.versionDescripcion(v.idVersion());
        if (marcaModelo != null && !marcaModelo.isBlank()
                && !marcaModelo.startsWith("Sin version")) {
            if (!sb.isEmpty()) {
                sb.append(" · ");
            }
            sb.append(marcaModelo);
        }
        String cliente = NameResolver.cliente(v.idCliente());
        if (cliente != null && !cliente.isBlank() && !"-".equals(cliente)) {
            if (!sb.isEmpty()) {
                sb.append(" — ");
            }
            sb.append(cliente);
        }
        return sb.isEmpty() ? "Vehiculo #" + v.idVehiculo() : sb.toString();
    }

    static String labelCita(Models.Cita c) {
        String desc = NameResolver.vehiculo(c.idVehiculo());
        String fecha = c.fechaHora() == null ? "" : c.fechaHora().trim();
        if (desc != null && !desc.isBlank() && !"-".equals(desc)) {
            return fecha.isBlank() ? desc : desc + " — " + fecha;
        }
        return "Cita #" + c.idCita()
                + (fecha.isBlank() ? "" : " — " + fecha);
    }

    static String labelServicio(Models.Servicio s) {
        String tipo = CatalogLabels.tipoServicio(s.idTipoServicio());
        String mecanico = s.nombreMecanico();
        String estado = CatalogLabels.estadoServicio(s.idEstadoServicio());
        String base = joinNonBlank(" · ", tipo, mecanico, estado);
        if (!base.isBlank()) {
            return base + " (#" + s.idServicio() + ")";
        }
        return "Servicio #" + s.idServicio();
    }

    static String labelMecanico(Models.Mecanico m) {
        String nombre = MecanicoLabels.nombreLegible(m);
        String esp = m.especialidad();
        if (esp != null && !esp.isBlank()) {
            return nombre + " — " + esp.trim();
        }
        return nombre;
    }

    static String labelEmpleado(Models.Empleado e) {
        String nombre = e.nombreCompleto().trim();
        if (!nombre.isBlank()) {
            String puesto = e.puesto();
            return puesto == null || puesto.isBlank()
                    ? nombre
                    : nombre + " — " + puesto.trim();
        }
        return "Empleado #" + e.idEmpleado();
    }

    static String labelProveedor(Models.Proveedor p) {
        String nombre = p.nombre();
        return nombre == null || nombre.isBlank()
                ? "Proveedor #" + p.idProveedor()
                : nombre.trim();
    }

    static String labelTaller(Models.Taller t) {
        String nombre = t.nombre();
        if (nombre != null && !nombre.isBlank()) {
            String dir = t.direccion();
            return dir == null || dir.isBlank()
                    ? nombre.trim()
                    : nombre.trim() + " — " + dir.trim();
        }
        return "Taller #" + t.idTaller();
    }

    // ---- internos ----

    @FunctionalInterface
    private interface OptionMapper<T> {
        FormBuilder.FormOption map(T item);
    }

    private static <T> List<FormBuilder.FormOption> fromList(
            List<T> list,
            String nombrePlural,
            String endpoint,
            OptionMapper<T> mapper) {
        List<FormBuilder.FormOption> options = new ArrayList<>();
        for (T item : list) {
            FormBuilder.FormOption opt = mapper.map(item);
            if (opt != null) {
                options.add(opt);
            }
        }
        if (options.isEmpty()) {
            FormHelper.error("No se pudieron cargar los " + nombrePlural + ".\n"
                    + "Verifica la conexion y que " + endpoint + " responda correctamente.");
        }
        return options;
    }

    private static FormBuilder.FormOption option(int id, String label) {
        return new FormBuilder.FormOption(String.valueOf(id), label);
    }

    private static String joinNonBlank(String sep, String... parts) {
        StringBuilder sb = new StringBuilder();
        for (String part : parts) {
            if (part == null || part.isBlank()) {
                continue;
            }
            if (!sb.isEmpty()) {
                sb.append(sep);
            }
            sb.append(part.trim());
        }
        return sb.toString();
    }
}
