package com.lossantos.mechanic.service;

import com.lossantos.mechanic.model.Models;

import java.util.ArrayList;
import java.util.List;

/**
 * Proveedor de datos simulados (mock) para la interfaz del Mecanico.
 *
 * <p>Mientras la API real no esta conectada, esta clase entrega listas de
 * objetos de ejemplo para que la interfaz se vea poblada y funcional.</p>
 *
 * <p>El mecanico activo en esta demo es <b>Miguel Torres (idMecanico = 1)</b>.
 * Los servicios marcados con {@code idMecanico = 1} son "Mis Servicios".</p>
 *
 * @author Los Santos Customs - Equipo de Desarrollo
 * @version 1.0.0
 */
public final class MockDataProvider {

    private MockDataProvider() {
        // Clase de utilidad, no instanciable
    }

    /** ID del mecanico que ha iniciado sesion en esta demo. */
    public static final int MECANICO_ACTUAL_ID = 1;

    // ════════════════════════════════════════════════════════════════
    // PERFIL DEL MECANICO ACTUAL
    // ════════════════════════════════════════════════════════════════
    /**
     * @return perfil del mecanico que ha iniciado sesion
     */
    public static Models.Mecanico mecanicoActual() {
        return new Models.Mecanico(
                1, 1, "Miguel Torres Reyes",
                "Motores a gasolina y diesel",
                "ASE Master Technician, Certificacion Bosch",
                true
        );
    }

    // ════════════════════════════════════════════════════════════════
    // SERVICIOS
    // ════════════════════════════════════════════════════════════════
    /**
     * @return lista completa de servicios simulados del taller
     */
    public static List<Models.Servicio> servicios() {
        List<Models.Servicio> lista = new ArrayList<>();
        lista.add(new Models.Servicio(
                1, 1, "Toyota Corolla LE 2022 - ABC-1234",
                1, "Cambio de Aceite",
                new Models.ServicioMecanicoRef(1, "Miguel Torres Reyes"),
                2, "En Progreso", 3500.00,
                "2025-06-20T09:30:00", null,
                "Cambio de aceite sintetico, filtro de aire y revision general",
                1));
        lista.add(new Models.Servicio(
                2, 3, "Nissan Sentra 2021 - XYZ-9876",
                2, "Frenos",
                new Models.ServicioMecanicoRef(1, "Miguel Torres Reyes"),
                1, "Pendiente", 2800.00,
                "2025-06-21T11:00:00", null,
                "Reemplazo de balatas delanteras y rectificado de discos",
                1));
        lista.add(new Models.Servicio(
                3, 5, "Honda Civic Sport 2023 - JKL-4567",
                3, "Diagnostico",
                new Models.ServicioMecanicoRef(1, "Miguel Torres Reyes"),
                3, "Requiere Aprobacion", 1200.00,
                "2025-06-22T08:15:00", null,
                "Falla intermitente en sistema electrico, requiere escaner",
                1));
        lista.add(new Models.Servicio(
                4, 7, "Mazda 3 Hatchback 2020 - MNO-7788",
                4, "Suspension y Direccion",
                new Models.ServicioMecanicoRef(1, "Miguel Torres Reyes"),
                4, "Completado", 5400.00,
                "2025-06-18T10:00:00", "2025-06-19T16:30:00",
                "Cambio de amortiguadores y alineacion completa",
                1));
        // Servicio de OTRO mecanico (no debe aparecer en "Mis Servicios")
        lista.add(new Models.Servicio(
                5, 9, "Ford Focus 2019 - PQR-3344",
                5, "Transmision",
                new Models.ServicioMecanicoRef(2, "Laura Mendez Cruz"),
                2, "En Progreso", 8900.00,
                "2025-06-20T13:00:00", null,
                "Reconstruccion de transmision automatica",
                1));
        return lista;
    }

    /**
     * Filtra los servicios asignados al mecanico actual.
     *
     * @return servicios donde {@code idMecanico == MECANICO_ACTUAL_ID}
     */
    public static List<Models.Servicio> misServicios() {
        return servicios().stream()
                .filter(s -> s.idMecanico() == MECANICO_ACTUAL_ID)
                .toList();
    }

    // ════════════════════════════════════════════════════════════════
    // VEHICULOS
    // ════════════════════════════════════════════════════════════════
    /**
     * @return lista de vehiculos simulados del taller
     */
    public static List<Models.Vehiculo> vehiculos() {
        List<Models.Vehiculo> lista = new ArrayList<>();
        lista.add(new Models.Vehiculo(
                1, "ABC-1234", "Juan Perez Lopez",
                "Toyota", "Corolla", "LE 2022", 2022, "Rojo", 18000));
        lista.add(new Models.Vehiculo(
                2, "XYZ-9876", "Maria Garcia Hernandez",
                "Nissan", "Sentra", "Advance 2021", 2021, "Plata", 32500));
        lista.add(new Models.Vehiculo(
                3, "JKL-4567", "Carlos Ramirez Soto",
                "Honda", "Civic", "Sport 2023", 2023, "Negro", 9800));
        lista.add(new Models.Vehiculo(
                4, "MNO-7788", "Ana Lopez Vega",
                "Mazda", "3", "Hatchback 2020", 2020, "Azul", 45200));
        lista.add(new Models.Vehiculo(
                5, "PQR-3344", "Roberto Diaz Mora",
                "Ford", "Focus", "SE 2019", 2019, "Blanco", 67800));
        return lista;
    }

    // ════════════════════════════════════════════════════════════════
    // CITAS
    // ════════════════════════════════════════════════════════════════
    /**
     * @return lista de citas simuladas
     */
    public static List<Models.Cita> citas() {
        List<Models.Cita> lista = new ArrayList<>();
        lista.add(new Models.Cita(
                1, "Toyota Corolla LE 2022 - ABC-1234",
                "2025-06-20T09:00:00", "En Curso", null));
        lista.add(new Models.Cita(
                3, "Nissan Sentra 2021 - XYZ-9876",
                "2025-06-21T10:30:00", "Confirmada", null));
        lista.add(new Models.Cita(
                5, "Honda Civic Sport 2023 - JKL-4567",
                "2025-06-22T08:00:00", "Programada", null));
        lista.add(new Models.Cita(
                7, "Mazda 3 Hatchback 2020 - MNO-7788",
                "2025-06-18T09:30:00", "Completada", null));
        lista.add(new Models.Cita(
                9, "Ford Focus 2019 - PQR-3344",
                "2025-06-20T12:30:00", "En Curso", null));
        return lista;
    }

    // ════════════════════════════════════════════════════════════════
    // DETALLE DE SERVICIO (MANO DE OBRA)
    // ════════════════════════════════════════════════════════════════
    /**
     * @return lista de detalles de mano de obra simulados
     */
    public static List<Models.DetalleServicio> detallesServicio() {
        List<Models.DetalleServicio> lista = new ArrayList<>();
        lista.add(new Models.DetalleServicio(
                1, 1, "Cambio de aceite sintetico", 850.00, 0.5, 425.00));
        lista.add(new Models.DetalleServicio(
                2, 1, "Revision general de niveles", 600.00, 1.0, 600.00));
        lista.add(new Models.DetalleServicio(
                3, 4, "Cambio de amortiguadores", 1200.00, 3.0, 3600.00));
        lista.add(new Models.DetalleServicio(
                4, 4, "Alineacion y balanceo", 900.00, 1.5, 1350.00));
        return lista;
    }

    // ════════════════════════════════════════════════════════════════
    // DETALLE DE REPUESTO (REFACCIONES USADAS)
    // ════════════════════════════════════════════════════════════════
    /**
     * @return lista de detalles de repuestos usados simulados
     */
    public static List<Models.DetalleRepuesto> detallesRepuesto() {
        List<Models.DetalleRepuesto> lista = new ArrayList<>();
        lista.add(new Models.DetalleRepuesto(
                1, 1, 1, "Aceite de motor 5W30", 4, 350.00, 1400.00));
        lista.add(new Models.DetalleRepuesto(
                2, 1, 2, "Filtro de aire premium", 1, 280.00, 280.00));
        lista.add(new Models.DetalleRepuesto(
                3, 4, 4, "Amortiguador delantero", 2, 1850.00, 3700.00));
        return lista;
    }

    // ════════════════════════════════════════════════════════════════
    // REPUESTOS (INVENTARIO)
    // ════════════════════════════════════════════════════════════════
    /**
     * @return lista del inventario de repuestos simulado
     */
    public static List<Models.Repuesto> repuestos() {
        List<Models.Repuesto> lista = new ArrayList<>();
        lista.add(new Models.Repuesto(
                1, "Aceite de motor 5W30", "Mobil", 350.00, 20,
                "MOB-5W30-4L", 5));
        lista.add(new Models.Repuesto(
                2, "Filtro de aire premium", "Bosch", 280.00, 15,
                "BOSCH-AF1234", 3));
        lista.add(new Models.Repuesto(
                3, "Balatas delanteras ceramicas", "Brembo", 920.00, 8,
                "BRE-BD-7788", 4));
        lista.add(new Models.Repuesto(
                4, "Amortiguador delantero", "Monroe", 1850.00, 2,
                "MON-AMT-3321", 4));
        lista.add(new Models.Repuesto(
                5, "Bujia de iridio", "NGK", 180.00, 40,
                "NGK-IR-9090", 10));
        lista.add(new Models.Repuesto(
                6, "Liquido de frenos DOT 4", "Castrol", 145.00, 1,
                "CAS-DOT4-1L", 6));
        return lista;
    }
}
