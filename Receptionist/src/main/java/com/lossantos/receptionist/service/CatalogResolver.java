package com.lossantos.receptionist.service;

import com.lossantos.receptionist.config.ApiConfig;
import com.lossantos.receptionist.config.ApiResource;
import com.lossantos.receptionist.model.Models;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Resuelve IDs de la API a nombres legibles usando los catalogos de POSTMAN-JSON.
 */
public final class CatalogResolver {

    private final Map<Integer, String> tiposPago;
    private final Map<Integer, String> estadosPago;
    private final Map<Integer, String> metodosPago;
    private final Map<Integer, String> estadosCita;
    private final Map<Integer, String> tiposServicio;
    private final Map<Integer, String> estadosServicio;
    private final Map<Integer, String> direcciones;
    private final Map<Integer, String> talleres;
    private final Map<Integer, String> proveedores;
    private final Map<Integer, String> empleados;
    private final Map<Integer, String> versionesVehiculo;
    private final Map<Integer, Models.Cliente> clientesPorId;
    private final Map<Integer, Models.Vehiculo> vehiculosPorId;
    private final Map<Integer, Models.Cita> citasPorId;
    private final Map<Integer, Models.Servicio> serviciosPorId;

    private CatalogResolver(
            Map<Integer, String> tiposPago,
            Map<Integer, String> estadosPago,
            Map<Integer, String> metodosPago,
            Map<Integer, String> estadosCita,
            Map<Integer, String> tiposServicio,
            Map<Integer, String> estadosServicio,
            Map<Integer, String> direcciones,
            Map<Integer, String> talleres,
            Map<Integer, String> proveedores,
            Map<Integer, String> empleados,
            Map<Integer, String> versionesVehiculo,
            Map<Integer, Models.Cliente> clientesPorId,
            Map<Integer, Models.Vehiculo> vehiculosPorId,
            Map<Integer, Models.Cita> citasPorId,
            Map<Integer, Models.Servicio> serviciosPorId) {
        this.tiposPago = tiposPago;
        this.estadosPago = estadosPago;
        this.metodosPago = metodosPago;
        this.estadosCita = estadosCita;
        this.tiposServicio = tiposServicio;
        this.estadosServicio = estadosServicio;
        this.direcciones = direcciones;
        this.talleres = talleres;
        this.proveedores = proveedores;
        this.empleados = empleados;
        this.versionesVehiculo = versionesVehiculo;
        this.clientesPorId = clientesPorId;
        this.vehiculosPorId = vehiculosPorId;
        this.citasPorId = citasPorId;
        this.serviciosPorId = serviciosPorId;
    }

    public static CatalogResolver load() {
        if (ApiConfig.USE_MOCK_DATA) {
            return mock();
        }
        try {
            Map<Integer, String> direcciones = cargarDirecciones();
            Map<Integer, Models.Cliente> clientes = cargarClientes(direcciones);
            Map<Integer, String> versiones = cargarVersionesModelo();
            Map<Integer, Models.Vehiculo> vehiculos =
                    cargarVehiculos(clientes, versiones);
            Map<Integer, String> estadosCita =
                    cargarCatalogo(ApiResource.ESTADO_CITA, "idEstadoCita");
            Map<Integer, String> talleresMap =
                    cargarCatalogo(ApiResource.TALLER, "idTaller");
            Map<Integer, Models.Cita> citas =
                    cargarCitas(vehiculos, estadosCita, talleresMap);
            Map<Integer, String> tiposServ =
                    cargarCatalogo(ApiResource.TIPO_SERVICIO, "idTipoServicio");
            Map<Integer, String> estadosServ =
                    cargarCatalogo(ApiResource.ESTADO_SERVICIO, "idEstadoServicio");
            Map<Integer, String> empleadosMap =
                    cargarEmpleados();
            Map<Integer, Models.Servicio> servicios =
                    cargarServicios(citas, vehiculos, tiposServ, estadosServ, empleadosMap);

            return new CatalogResolver(
                    cargarCatalogo(ApiResource.TIPO_PAGO, "idTipoPago"),
                    cargarCatalogo(ApiResource.ESTADO_PAGO, "idEstadoPago"),
                    cargarCatalogo(ApiResource.METODO, "idMetodo"),
                    estadosCita,
                    tiposServ,
                    estadosServ,
                    direcciones,
                    talleresMap,
                    cargarProveedores(),
                    empleadosMap,
                    versiones,
                    clientes,
                    vehiculos,
                    citas,
                    servicios);
        } catch (Exception ex) {
            System.err.println("[CatalogResolver] " + ex.getMessage());
            return vacio();
        }
    }

    private static CatalogResolver mock() {
        return vacio();
    }

    private static CatalogResolver vacio() {
        return new CatalogResolver(
                Map.of(), Map.of(), Map.of(), Map.of(), Map.of(), Map.of(),
                Map.of(), Map.of(), Map.of(), Map.of(), Map.of(),
                Map.of(), Map.of(), Map.of(), Map.of());
    }

    // ── Carga en cascada ─────────────────────────────────────────────

    private static Map<Integer, String> cargarDirecciones() throws Exception {
        Map<Integer, String> map = new HashMap<>();
        for (Map<String, Object> m : ApiService.fetchMaps(ApiResource.DIRECCION)) {
            int id = ApiMaps.firstInt(m, "idDireccion", "id");
            if (id > 0) {
                map.put(id, ApiMaps.formatDireccion(m));
            }
        }
        return map;
    }

    private static Map<Integer, Models.Cliente> cargarClientes(
            Map<Integer, String> direcciones) throws Exception {
        Map<Integer, Models.Cliente> map = new HashMap<>();
        for (Map<String, Object> m : ApiService.fetchMaps(ApiResource.CLIENTE)) {
            Models.Cliente c = mapCliente(m, direcciones);
            map.put(c.idCliente(), c);
        }
        return map;
    }

    private static Map<Integer, String> cargarVersionesModelo() throws Exception {
        Map<Integer, String> modelos = cargarCatalogo(ApiResource.MODELO, "idModelo");
        Map<Integer, String> marcas = cargarCatalogo(ApiResource.MARCA, "idMarca");
        Map<Integer, String> versiones = new HashMap<>();
        for (Map<String, Object> m : ApiService.fetchMaps(ApiResource.VERSION_MODELO)) {
            int id = ApiMaps.firstInt(m, "idVersionModelo", "idVersion", "id");
            if (id <= 0) {
                continue;
            }
            String nombreVer = ApiMaps.firstText(m, "nombre");
            int idModelo = ApiMaps.firstInt(m, "idModelo");
            String modelo = modelos.getOrDefault(idModelo, "");
            String etiqueta = nombreVer.isBlank() ? "Version #" + id : nombreVer;
            if (!modelo.isBlank()) {
                etiqueta = modelo + " · " + etiqueta;
            }
            versiones.put(id, etiqueta.trim());
        }
        return versiones;
    }

    private static Map<Integer, Models.Vehiculo> cargarVehiculos(
            Map<Integer, Models.Cliente> clientes,
            Map<Integer, String> versiones) throws Exception {
        Map<Integer, Models.Vehiculo> map = new HashMap<>();
        for (Map<String, Object> m : ApiService.fetchMaps(ApiResource.VEHICULO)) {
            Models.Vehiculo v = mapVehiculo(m, clientes, versiones);
            map.put(v.idVehiculo(), v);
        }
        return map;
    }

    private static Map<Integer, Models.Cita> cargarCitas(
            Map<Integer, Models.Vehiculo> vehiculos,
            Map<Integer, String> estadosCita,
            Map<Integer, String> talleres) throws Exception {
        Map<Integer, Models.Cita> map = new HashMap<>();
        for (Map<String, Object> m : ApiService.fetchMaps(ApiResource.CITA)) {
            Models.Cita c = mapCita(m, vehiculos, estadosCita, talleres);
            map.put(c.idCita(), c);
        }
        return map;
    }

    private static Map<Integer, Models.Servicio> cargarServicios(
            Map<Integer, Models.Cita> citas,
            Map<Integer, Models.Vehiculo> vehiculos,
            Map<Integer, String> tiposServicio,
            Map<Integer, String> estadosServicio,
            Map<Integer, String> empleados) throws Exception {
        Map<Integer, Models.Servicio> map = new HashMap<>();
        for (Map<String, Object> m : ApiService.fetchMaps(ApiResource.SERVICIO)) {
            Models.Servicio s = mapServicio(
                    m, citas, vehiculos, tiposServicio, estadosServicio, empleados);
            map.put(s.idServicio(), s);
        }
        return map;
    }

    private static Map<Integer, String> cargarEmpleados() throws Exception {
        Map<Integer, String> map = new HashMap<>();
        for (Map<String, Object> m : ApiService.fetchMaps(ApiResource.EMPLEADO)) {
            int id = ApiMaps.firstInt(m, "idEmpleado", "id");
            if (id <= 0) {
                continue;
            }
            String nombre = (ApiMaps.firstText(m, "nombre") + " "
                    + ApiMaps.firstText(m, "apellidoP") + " "
                    + ApiMaps.firstText(m, "apellidoM")).trim();
            if (nombre.isBlank()) {
                nombre = ApiMaps.firstText(m, "nombreCompleto");
            }
            map.put(id, nombre.isBlank() ? "Empleado #" + id : nombre);
        }
        return map;
    }

    private static Map<Integer, String> cargarProveedores() throws Exception {
        Map<Integer, String> map = new HashMap<>();
        for (Map<String, Object> m : ApiService.fetchMaps(ApiResource.PROVEEDOR)) {
            int id = ApiMaps.firstInt(m, "idProveedor", "id");
            if (id > 0) {
                map.put(id, ApiMaps.firstText(m, "nombreEmpresa", "nombre"));
            }
        }
        return map;
    }

    private static Map<Integer, String> cargarCatalogo(
            ApiResource resource, String idKey) throws Exception {
        Map<Integer, String> map = new HashMap<>();
        for (Map<String, Object> m : ApiService.fetchMaps(resource)) {
            int id = ApiMaps.firstInt(m, idKey, "id");
            if (id > 0) {
                map.put(id, ApiMaps.nombreCatalogo(m));
            }
        }
        return map;
    }

    // ── Mapeo publico ────────────────────────────────────────────────

    public Models.Cliente mapCliente(Map<String, Object> m) {
        return mapCliente(m, direcciones);
    }

    private static Models.Cliente mapCliente(
            Map<String, Object> m, Map<Integer, String> direcciones) {
        int idDireccion = ApiMaps.resolverId(m, "idDireccion");
        String dir = ApiMaps.firstText(m, "direccion", "direccionCompleta");
        if (dir.isBlank() || dir.matches("\\d+")) {
            dir = ApiMaps.nombrePorId(direcciones, idDireccion, dir);
        }
        return new Models.Cliente(
                ApiMaps.firstInt(m, "idCliente", "id"),
                ApiMaps.firstText(m, "nombre", "nombres"),
                ApiMaps.firstText(m, "apellidoP", "apellidoPaterno"),
                ApiMaps.firstText(m, "apellidoM", "apellidoMaterno"),
                ApiMaps.firstText(m, "rfc"),
                ApiMaps.firstText(m, "telefono"),
                ApiMaps.firstText(m, "correo", "email", "correoFacturacion"),
                dir,
                idDireccion > 0 ? idDireccion : null);
    }

    public Models.Vehiculo mapVehiculo(Map<String, Object> m) {
        return mapVehiculo(m, clientesPorId, versionesVehiculo);
    }

    private static Models.Vehiculo mapVehiculo(
            Map<String, Object> m,
            Map<Integer, Models.Cliente> clientes,
            Map<Integer, String> versiones) {
        int idCliente = ApiMaps.resolverId(m, "idCliente");
        int idVersion = ApiMaps.resolverId(m, "idVersion", "idVersionModelo");
        Models.Cliente cliente = clientes.get(idCliente);
        String clienteNombre = ApiMaps.firstText(m, "clienteNombre", "nombreCliente", "cliente");
        if ((clienteNombre.isBlank() || clienteNombre.matches("\\d+"))
                && cliente != null) {
            clienteNombre = cliente.nombreCompleto();
        }

        String versionLabel = ApiMaps.nombrePorId(versiones, idVersion, "");
        String marca = ApiMaps.firstText(m, "marca", "nombreMarca");
        String modelo = ApiMaps.firstText(m, "modelo", "nombreModelo");
        if (!versionLabel.isBlank()) {
            int sep = versionLabel.indexOf('·');
            if (sep > 0) {
                if (marca.isBlank()) {
                    marca = versionLabel.substring(0, sep).trim();
                }
                if (modelo.isBlank()) {
                    modelo = versionLabel.substring(sep + 1).trim();
                }
            } else if (modelo.isBlank()) {
                modelo = versionLabel;
            }
        }
        if (marca.isBlank()) {
            marca = idVersion > 0 ? "Vehiculo" : "";
        }
        if (modelo.isBlank()) {
            modelo = idVersion > 0 ? "#" + idVersion : "";
        }

        return new Models.Vehiculo(
                ApiMaps.firstInt(m, "idVehiculo", "id"),
                idCliente,
                clienteNombre,
                ApiMaps.firstText(m, "placas"),
                marca,
                modelo,
                ApiMaps.firstInt(m, "anio", "año"),
                ApiMaps.firstText(m, "color"),
                ApiMaps.firstInt(m, "kilometraje"),
                idVersion > 0 ? idVersion : null);
    }

    public Models.Cita mapCita(Map<String, Object> m) {
        return mapCita(m, vehiculosPorId, estadosCita, talleres);
    }

    private static Models.Cita mapCita(
            Map<String, Object> m,
            Map<Integer, Models.Vehiculo> vehiculos,
            Map<Integer, String> estadosCita,
            Map<Integer, String> talleres) {
        int idVehiculo = ApiMaps.resolverId(m, "idVehiculo");
        int idEstado = ApiMaps.resolverId(m, "idEstadoCita", "estadoCita");
        int idTaller = ApiMaps.resolverId(m, "idTaller");

        Models.Vehiculo vehiculo = vehiculos.get(idVehiculo);
        String vehiculoDesc = ApiMaps.firstText(m, "vehiculoDescripcion", "vehiculo");
        String clienteNombre = ApiMaps.firstText(m, "clienteNombre", "cliente");
        if (vehiculo != null) {
            if (vehiculoDesc.isBlank() || vehiculoDesc.matches("\\d+")) {
                vehiculoDesc = vehiculo.descripcion() + " · " + vehiculo.placas();
            }
            if (clienteNombre.isBlank() || clienteNombre.matches("\\d+")) {
                clienteNombre = vehiculo.clienteNombre();
            }
        }

        return new Models.Cita(
                ApiMaps.firstInt(m, "idCita", "id"),
                idVehiculo,
                vehiculoDesc,
                clienteNombre,
                ApiMaps.firstText(m, "fechaHora"),
                ApiMaps.nombrePorId(estadosCita, idEstado,
                        ApiMaps.firstText(m, "estadoCita", "estado")),
                ApiMaps.nullableText(m, "motivoCancelacion"),
                idEstado > 0 ? idEstado : null,
                idTaller > 0 ? idTaller : null,
                ApiMaps.nombrePorId(talleres, idTaller, ""));
    }

    public Models.Servicio mapServicio(Map<String, Object> m) {
        return mapServicio(m, citasPorId, vehiculosPorId,
                tiposServicio, estadosServicio, empleados);
    }

    private static Models.Servicio mapServicio(
            Map<String, Object> m,
            Map<Integer, Models.Cita> citas,
            Map<Integer, Models.Vehiculo> vehiculos,
            Map<Integer, String> tiposServicio,
            Map<Integer, String> estadosServicio,
            Map<Integer, String> empleados) {
        int idCita = ApiMaps.resolverId(m, "idCita");
        int idTipo = ApiMaps.resolverId(m, "idTipoServicio", "tipoServicio");
        int idEstado = ApiMaps.resolverId(m, "idEstadoServicio", "estadoServicio");
        int idMecanico = ApiMaps.resolverId(m, "idMecanico");

        String vehiculoDesc = ApiMaps.firstText(m, "vehiculoDescripcion", "vehiculo");
        String clienteNombre = ApiMaps.firstText(m, "clienteNombre", "cliente");

        Models.Cita cita = citas.get(idCita);
        if (cita != null) {
            if (vehiculoDesc.isBlank() || vehiculoDesc.matches("\\d+")) {
                vehiculoDesc = cita.vehiculoDescripcion();
            }
            if (clienteNombre.isBlank() || clienteNombre.matches("\\d+")) {
                clienteNombre = cita.clienteNombre();
            }
        }

        return new Models.Servicio(
                ApiMaps.firstInt(m, "idServicio", "id"),
                vehiculoDesc,
                clienteNombre,
                ApiMaps.nombrePorId(tiposServicio, idTipo,
                        ApiMaps.firstText(m, "tipoServicio", "tipo")),
                ApiMaps.nombrePorId(estadosServicio, idEstado,
                        ApiMaps.firstText(m, "estadoServicio", "estado")),
                ApiMaps.firstDouble(m, "total", "precioAplicado"),
                ApiMaps.firstText(m, "fechaRegistro", "fecha"),
                idCita > 0 ? idCita : null,
                idTipo > 0 ? idTipo : null,
                idMecanico > 0 ? idMecanico : null,
                idEstado > 0 ? idEstado : null,
                ApiMaps.nombrePorId(empleados, idMecanico,
                        ApiMaps.firstText(m, "mecanico", "mecanicoNombre")));
    }

    public Models.Pago mapPago(Map<String, Object> m) {
        int idTipo = ApiMaps.resolverId(m, "idTipoPago", "tipoPago");
        int idEstado = ApiMaps.resolverId(m, "idEstadoPago", "estadoPago");
        int idMetodo = ApiMaps.resolverId(m, "idMetodo", "metodo", "metodoPago");
        int idServicio = ApiMaps.resolverId(m, "idServicio");

        String clienteNombre = ApiMaps.firstText(m, "clienteNombre", "cliente");
        Models.Servicio servicio = serviciosPorId.get(idServicio);
        if ((clienteNombre.isBlank() || clienteNombre.matches("\\d+"))
                && servicio != null) {
            clienteNombre = servicio.clienteNombre();
        }

        return new Models.Pago(
                ApiMaps.firstInt(m, "idPago", "id"),
                idServicio,
                clienteNombre,
                idTipo > 0 ? idTipo : null,
                ApiMaps.nombrePorId(tiposPago, idTipo,
                        ApiMaps.firstText(m, "tipoPago")),
                idEstado > 0 ? idEstado : null,
                ApiMaps.nombrePorId(estadosPago, idEstado,
                        ApiMaps.firstText(m, "estadoPago")),
                idMetodo > 0 ? idMetodo : null,
                ApiMaps.nombrePorId(metodosPago, idMetodo,
                        ApiMaps.firstText(m, "metodo", "metodoPago")),
                ApiMaps.firstDouble(m, "monto"),
                ApiMaps.firstText(m, "referencia"));
    }

    public Models.Mecanico mapMecanico(Map<String, Object> m) {
        int idEmpleado = ApiMaps.resolverId(m, "idEmpleado");
        String nombre = ApiMaps.firstText(m, "nombreCompleto", "empleado", "nombre");
        if (nombre.isBlank() || nombre.matches("\\d+")) {
            nombre = ApiMaps.nombrePorId(empleados, idEmpleado, nombre);
        }
        return new Models.Mecanico(
                ApiMaps.firstInt(m, "idMecanico", "id"),
                nombre,
                ApiMaps.firstText(m, "especialidad"),
                ApiMaps.firstText(m, "certificaciones"),
                ApiMaps.firstBool(m, "disponible"),
                idEmpleado > 0 ? idEmpleado : null);
    }

    public Models.Repuesto mapRepuesto(Map<String, Object> m) {
        int idProveedor = ApiMaps.resolverId(m, "idProveedor");
        String proveedor = ApiMaps.firstText(m, "proveedor", "nombreProveedor");
        if (proveedor.isBlank() || proveedor.matches("\\d+")) {
            proveedor = ApiMaps.nombrePorId(proveedores, idProveedor, proveedor);
        }
        return new Models.Repuesto(
                ApiMaps.firstInt(m, "idRepuesto", "id"),
                ApiMaps.firstText(m, "nombre"),
                ApiMaps.firstText(m, "marca"),
                ApiMaps.firstDouble(m, "precioUnitario"),
                ApiMaps.firstInt(m, "stock"),
                ApiMaps.firstInt(m, "minStock"),
                ApiMaps.firstText(m, "codigoFabricante"),
                proveedor,
                idProveedor > 0 ? idProveedor : null);
    }

    public Models.Taller mapTaller(Map<String, Object> m) {
        int idDireccion = ApiMaps.resolverId(m, "idDireccion");
        String dir = ApiMaps.firstText(m, "direccion", "direccionCompleta");
        if (dir.isBlank() || dir.matches("\\d+")) {
            dir = ApiMaps.nombrePorId(direcciones, idDireccion, dir);
        }
        return new Models.Taller(
                ApiMaps.firstInt(m, "idTaller", "id"),
                ApiMaps.firstText(m, "nombre"),
                ApiMaps.firstText(m, "rfc"),
                ApiMaps.firstText(m, "regimenFiscal"),
                dir,
                idDireccion > 0 ? idDireccion : null);
    }

    public Models.HistorialVehiculo mapHistorial(Map<String, Object> m) {
        int idVehiculo = ApiMaps.resolverId(m, "idVehiculo");
        int idServicio = ApiMaps.resolverId(m, "idServicio");

        String vehiculoDesc = ApiMaps.firstText(m, "vehiculoDescripcion", "vehiculo");
        String clienteNombre = ApiMaps.firstText(m, "clienteNombre", "cliente");
        String tipoServ = ApiMaps.firstText(m, "tipoServicio", "servicio");
        String estadoServ = ApiMaps.firstText(m, "estadoServicio", "estado");
        String fecha = ApiMaps.firstText(m, "fechaServicio", "fecha");

        Models.Servicio servicio = serviciosPorId.get(idServicio);
        if (servicio != null) {
            if (vehiculoDesc.isBlank() || vehiculoDesc.matches("\\d+")) {
                vehiculoDesc = servicio.vehiculoDescripcion();
            }
            if (clienteNombre.isBlank() || clienteNombre.matches("\\d+")) {
                clienteNombre = servicio.clienteNombre();
            }
            if (tipoServ.isBlank() || tipoServ.matches("\\d+")) {
                tipoServ = servicio.tipoServicio();
            }
            if (estadoServ.isBlank() || estadoServ.matches("\\d+")) {
                estadoServ = servicio.estadoServicio();
            }
            if (fecha.isBlank()) {
                fecha = servicio.fechaRegistro();
            }
        }
        Models.Vehiculo vehiculo = vehiculosPorId.get(idVehiculo);
        if (vehiculo != null) {
            if (vehiculoDesc.isBlank() || vehiculoDesc.matches("\\d+")) {
                vehiculoDesc = vehiculo.descripcion();
            }
            if (clienteNombre.isBlank() || clienteNombre.matches("\\d+")) {
                clienteNombre = vehiculo.clienteNombre();
            }
        }

        return new Models.HistorialVehiculo(
                ApiMaps.firstInt(m, "idHistorial", "idHistorialVehiculo", "id"),
                vehiculoDesc,
                clienteNombre,
                tipoServ,
                estadoServ,
                fecha,
                ApiMaps.firstText(m, "observaciones"));
    }

    public List<Models.CatalogoItem> catalogo(ApiResource resource, String idKey) {
        Map<Integer, String> map = switch (resource) {
            case TIPO_PAGO -> tiposPago;
            case ESTADO_PAGO -> estadosPago;
            case METODO -> metodosPago;
            case ESTADO_CITA -> estadosCita;
            case TIPO_SERVICIO -> tiposServicio;
            case ESTADO_SERVICIO -> estadosServicio;
            case TALLER -> talleres;
            case MARCA, CATEGORIA, MODELO, ROL -> Collections.emptyMap();
            default -> Collections.emptyMap();
        };
        if (map.isEmpty() && !ApiConfig.USE_MOCK_DATA) {
            try {
                return ApiService.catalogoLista(resource, idKey);
            } catch (Exception ex) {
                return List.of();
            }
        }
        return map.entrySet().stream()
                .map(e -> new Models.CatalogoItem(e.getKey(), e.getValue()))
                .toList();
    }

    public List<Models.VersionModelo> versionesModelo() {
        return versionesVehiculo.entrySet().stream()
                .map(e -> new Models.VersionModelo(e.getKey(), e.getValue()))
                .toList();
    }

    public List<Models.CatalogoItem> direccionesLista() {
        return direcciones.entrySet().stream()
                .map(e -> new Models.CatalogoItem(e.getKey(), e.getValue()))
                .toList();
    }
}
