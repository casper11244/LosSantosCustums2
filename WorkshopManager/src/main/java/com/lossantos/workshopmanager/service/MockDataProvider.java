package com.lossantos.workshopmanager.service;

import com.lossantos.workshopmanager.model.Models.*;

import java.util.List;

/**
 * Proveedor de datos de MUESTRA (mock).
 *
 * IMPORTANTE: En esta entrega la aplicacion es PURA INTERFAZ y NO se conecta
 * a la API. Esta clase entrega datos ficticios coherentes con la estructura
 * descrita en POSTMAN_COLLECTION para que las tablas y tarjetas se vean
 * pobladas y realistas.
 *
 * Cuando se integre la API real, esta clase se reemplaza por un servicio
 * HTTP (ApiClient) que use ApiConfig para resolver URLs y BasicAuth.
 */
public final class MockDataProvider {

    private MockDataProvider() { }

    public static List<Cliente> clientes() {
        return List.of(
            new Cliente(1, "Juan", "Perez", "Lopez", "PELJ900101ABC", "5512345678", "juan@email.com", 1, 2),
            new Cliente(2, "Maria", "Garcia", "Hernandez", "GAHM850101XYZ", "5544332211", "maria.garcia@email.com", 2, 4),
            new Cliente(3, "Franklin", "Clinton", "S.", "CLIF920714FRK", "5588990011", "franklin@ls.com", 3, 5),
            new Cliente(4, "Michael", "De Santa", "T.", "DSAM700220MIC", "5510102020", "michael@ls.com", 4, 6),
            new Cliente(5, "Trevor", "Philips", "P.", "PHIT751130TRV", "5530304040", "trevor@te.com", 5, 7),
            new Cliente(6, "Lamar", "Davis", "D.", "DAVL930505LMR", "5560607080", "lamar@ls.com", 6, 8)
        );
    }

    public static List<Vehiculo> vehiculos() {
        return List.of(
            new Vehiculo(1, 1, "Juan Perez Lopez", 1, "Toyota", "Corolla", "ABC-1234", 2022, "Rojo", 15000),
            new Vehiculo(2, 2, "Maria Garcia H.", 2, "Honda", "Civic", "XYZ-9988", 2021, "Azul", 28400),
            new Vehiculo(3, 3, "Franklin Clinton", 3, "Chevrolet", "Camaro", "LSC-0001", 2023, "Naranja", 8200),
            new Vehiculo(4, 4, "Michael De Santa", 4, "BMW", "Serie 3", "GTA-5050", 2020, "Negro", 41000),
            new Vehiculo(5, 5, "Trevor Philips", 5, "Ford", "Lobo", "TRV-6666", 2019, "Blanco", 99800),
            new Vehiculo(6, 6, "Lamar Davis", 6, "Nissan", "Sentra", "LMR-3210", 2022, "Gris", 19200)
        );
    }

    public static List<Cita> citas() {
        return List.of(
            new Cita(1, 1, "Toyota Corolla ABC-1234", "2025-06-20 09:00", null, "Programada", 1),
            new Cita(2, 2, "Honda Civic XYZ-9988", "2025-06-20 11:30", null, "Confirmada", 1),
            new Cita(3, 3, "Chevrolet Camaro LSC-0001", "2025-06-21 10:00", null, "En Curso", 1),
            new Cita(4, 4, "BMW Serie 3 GTA-5050", "2025-06-21 14:00", null, "Completada", 1),
            new Cita(5, 5, "Ford Lobo TRV-6666", "2025-06-19 08:00", "El cliente no asistio", "Cancelada", 1),
            new Cita(6, 6, "Nissan Sentra LMR-3210", "2025-06-22 16:00", null, "Programada", 1)
        );
    }

    public static List<Servicio> servicios() {
        return List.of(
            new Servicio(1, 1, "Cambio de Aceite", "Carlos Martinez", "Completado", 3500.00,
                    "2025-06-20 09:30", "2025-06-20 14:00", "Aceite sintetico, filtro de aire y revision general"),
            new Servicio(2, 2, "Frenos", "Luis Ramirez", "En Progreso", 4800.00,
                    "2025-06-20 12:00", null, "Cambio de balatas delanteras y rectificado de discos"),
            new Servicio(3, 3, "Reparacion Mayor", "Carlos Martinez", "Requiere Aprobacion", 18500.00,
                    "2025-06-21 10:15", null, "Reconstruccion de motor, requiere autorizacion del cliente"),
            new Servicio(4, 4, "Diagnostico", "Ana Torres", "Entregado", 850.00,
                    "2025-06-21 14:10", "2025-06-21 15:00", "Diagnostico computarizado completo"),
            new Servicio(5, 6, "Suspension y Direccion", "Luis Ramirez", "Pendiente", 6200.00,
                    "2025-06-22 16:20", null, "Cambio de amortiguadores y alineacion")
        );
    }

    public static List<Repuesto> repuestos() {
        return List.of(
            new Repuesto(1, "Aceite de motor 5W30", "Mobil", 350.00, 20, 5, "MOB-5W30-4L", "Autopartes Garcia"),
            new Repuesto(2, "Filtro de aire premium", "Bosch", 280.00, 2, 3, "BOSCH-AF1234", "Autopartes Garcia"),
            new Repuesto(3, "Balatas delanteras", "Brembo", 1200.00, 12, 4, "BRE-BD-0099", "Refacciones LS"),
            new Repuesto(4, "Bujias iridio (x4)", "NGK", 640.00, 30, 8, "NGK-IR-4PK", "Refacciones LS"),
            new Repuesto(5, "Amortiguador trasero", "Monroe", 1850.00, 1, 2, "MON-AT-7788", "Autopartes Garcia"),
            new Repuesto(6, "Liquido de frenos DOT4", "ATE", 190.00, 25, 6, "ATE-DOT4-1L", "Refacciones LS")
        );
    }

    public static List<Proveedor> proveedores() {
        return List.of(
            new Proveedor(1, "Autopartes Garcia S.A. de C.V.", "Lic. Garcia", "5587654321", "ventas@autopartesgarcia.com"),
            new Proveedor(2, "Refacciones LS", "Ing. Mendoza", "5512987654", "contacto@refaccionesls.com"),
            new Proveedor(3, "Distribuidora Customs MX", "C. Vega", "5544001122", "compras@customsmx.com")
        );
    }

    public static List<Pago> pagos() {
        return List.of(
            new Pago(1, 1, "Contado", "Pagado", "Efectivo", 3500.00, "PAGO-COMPLETO-001"),
            new Pago(2, 2, "Abono", "Pendiente", "Tarjeta Credito", 2400.00, "ABONO-001"),
            new Pago(3, 4, "Contado", "Pagado", "Transferencia", 850.00, "PAGO-DIAG-004"),
            new Pago(4, 3, "Credito", "Vencido", "Transferencia", 9000.00, "CRED-MTR-003")
        );
    }

    public static List<Facturacion> facturaciones() {
        return List.of(
            new Facturacion(1, 1, 3500.00, "2025-06-20 15:30", "Juan Perez Lopez", "PELJ900101ABC",
                    "Los Santos Customs", "LSC123456ABC", "Persona Moral"),
            new Facturacion(2, 3, 850.00, "2025-06-21 16:00", "Michael De Santa", "DSAM700220MIC",
                    "Los Santos Customs", "LSC123456ABC", "Persona Moral")
        );
    }

    public static List<Empleado> empleados() {
        return List.of(
            new Empleado(1, "Carlos", "Martinez", "Gomez", "MAGC850101HDFRRL09", "MAGC850101ABC",
                    "5511223344", "2024-01-15", 18000.00, "mecanico", "Mecanico General"),
            new Empleado(2, "Luis", "Ramirez", "Soto", "RASL880312HDFRRL05", "RASL880312DEF",
                    "5522334455", "2023-08-01", 16500.00, "mecanico", "Mecanico de Frenos"),
            new Empleado(3, "Ana", "Torres", "Vega", "TOVA910707MDFRRL02", "TOVA910707GHI",
                    "5533445566", "2024-03-10", 19500.00, "mecanico", "Diagnostico Electronico"),
            new Empleado(4, "Sofia", "Reyes", "Luna", "RELS950909MDFRRL01", "RELS950909JKL",
                    "5544556677", "2024-05-20", 14000.00, "empleado", "Recepcion")
        );
    }

    public static List<Mecanico> mecanicos() {
        return List.of(
            new Mecanico(1, 1, "Carlos Martinez Gomez", "Motores a gasolina", "ASE Master Technician", true),
            new Mecanico(2, 2, "Luis Ramirez Soto", "Frenos y suspension", "Certificacion Brembo", true),
            new Mecanico(3, 3, "Ana Torres Vega", "Diagnostico electronico", "Bosch Diagnostics Pro", false)
        );
    }

    public static List<Taller> talleres() {
        return List.of(
            new Taller(1, "Los Santos Customs Sucursal Centro", "LSC123456ABC", "Persona Moral",
                    "Av. Reforma 100, Centro, CDMX"),
            new Taller(2, "Los Santos Customs Sandy Shores", "LSS987654XYZ", "Persona Moral",
                    "Carretera Senora 45, Sandy Shores")
        );
    }

    // ---- Catalogos simples ----
    public static List<CatalogoItem> tipoServicio() {
        return List.of(
            new CatalogoItem("1", "Mantenimiento Preventivo"),
            new CatalogoItem("2", "Reparacion Mayor"),
            new CatalogoItem("3", "Cambio de Aceite"),
            new CatalogoItem("4", "Diagnostico"),
            new CatalogoItem("5", "Suspension y Direccion"),
            new CatalogoItem("6", "Sistema Electrico"),
            new CatalogoItem("7", "Transmision"),
            new CatalogoItem("8", "Frenos")
        );
    }

    public static List<CatalogoItem> marcas() {
        return List.of(
            new CatalogoItem("1", "Toyota"), new CatalogoItem("2", "Nissan"),
            new CatalogoItem("3", "Honda"), new CatalogoItem("4", "Chevrolet"),
            new CatalogoItem("5", "Ford"), new CatalogoItem("6", "Volkswagen"),
            new CatalogoItem("7", "Mazda"), new CatalogoItem("8", "BMW"),
            new CatalogoItem("9", "Mercedes-Benz")
        );
    }
}
