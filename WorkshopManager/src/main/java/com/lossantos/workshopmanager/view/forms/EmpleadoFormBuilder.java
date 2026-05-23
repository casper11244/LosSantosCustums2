package com.lossantos.workshopmanager.view.forms;

import com.lossantos.workshopmanager.config.ApiResource;
import com.lossantos.workshopmanager.model.Models;
import com.lossantos.workshopmanager.service.ApiService;
import com.lossantos.workshopmanager.service.ApiService.ApiResult;
import com.lossantos.workshopmanager.view.components.FormDialog;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Formularios CRUD para Empleado -> /api/empleado
 *
 * CREAR (dos pasos):
 *   1. POST /api/autenticacion  -> email, contrasena, idRol
 *      Respuesta: { idAutenticacion, email, idRol } (se obtiene el id por POST y GET)
 *   2. POST /api/empleado       -> datos del empleado + idAutenticacion del paso 1
 *
 * EDITAR: PATCH /api/empleado/{id} con todos los datos del empleado
 *         (nombre, apellidos, curp, rfc, telefono, idAutenticacion, etc.).
 */
public final class EmpleadoFormBuilder {

    private EmpleadoFormBuilder() { }

    public static void showNewEmpleadoDialog() {
        List<FormBuilder.FormOption> roles = loadRolesFromApi();
        if (roles.isEmpty()) {
            return;
        }

        FormBuilder authFb = autenticacionForm(roles, defaultRolId(roles, null));
        final int[] idAutenticacion = { -1 };
        final String[] rolSeleccionado = { null };

        FormDialog paso1 = new FormDialog(
                "Paso 1 de 2 — Cuenta de acceso",
                authFb.getNode(),
                () -> crearAutenticacion(authFb, idAutenticacion, rolSeleccionado),
                "Continuar");
        paso1.show();
        if (!paso1.wasSubmitted() || idAutenticacion[0] < 1) {
            return;
        }

        List<FormBuilder.FormOption> puestos = loadPuestosFromApi();
        if (puestos.isEmpty()) {
            return;
        }
        FormBuilder empFb = empleadoForm(null, roles, rolSeleccionado[0], puestos, null);
        final int idAuth = idAutenticacion[0];
        final String rol = rolSeleccionado[0];
        new FormDialog(
                "Paso 2 de 2 — Datos del empleado (cuenta #" + idAuth + ")",
                empFb.getNode(),
                () -> FormHelper.submit(empFb, () -> ApiService.create(
                        ApiResource.EMPLEADO,
                        buildEmpleadoCreateBody(empFb, idAuth, rol)),
                        "Empleado registrado correctamente.")
        ).show();
    }

    private static boolean crearAutenticacion(
            FormBuilder authFb, int[] idAutenticacionOut, String[] rolOut) {
        String validationError = authFb.validate();
        if (validationError != null) {
            FormHelper.error(validationError);
            return false;
        }
        Map<String, Object> authData = authFb.collect();
        String email = stringVal(authData.get("email"));
        String rol = stringVal(authData.get("idRol"));

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("email", email);
        body.put("contrasena", stringVal(authData.get("contrasena")));
        body.put("idRol", rol);

        ApiResult result;
        try {
            result = ApiService.create(ApiResource.AUTENTICACION, body);
        } catch (Exception ex) {
            FormHelper.error("Error inesperado al crear la cuenta:\n" + ex.getMessage());
            return false;
        }
        if (result == null || !result.ok) {
            FormHelper.error(result == null
                    ? "El servidor no respondio al crear la cuenta."
                    : result.message());
            return false;
        }

        Integer id = ApiService.resolveIdAutenticacion(result, email);
        if (id == null || id < 1) {
            FormHelper.error("No se pudo obtener idAutenticacion de la cuenta creada.\n"
                    + "Revisa que el correo no exista ya en el sistema.");
            return false;
        }

        idAutenticacionOut[0] = id;
        rolOut[0] = rol;
        FormHelper.info("Cuenta creada (idAutenticacion: " + id + "). Completa los datos del empleado.");
        return true;
    }

    private static Map<String, Object> buildEmpleadoCreateBody(
            FormBuilder fb, int idAutenticacion, String rol) {
        Map<String, Object> raw = fb.collect();
        Map<String, Object> body = new LinkedHashMap<>();
        putRequired(body, "nombre", raw.get("nombre"));
        putRequired(body, "apellidoP", raw.get("apellidoP"));
        putOptional(body, "apellidoM", raw.get("apellidoM"));
        putOptional(body, "curp", raw.get("curp"));
        putOptional(body, "rfc", raw.get("rfc"));
        putRequired(body, "telefono", raw.get("telefono"));
        body.put("idAutenticacion", idAutenticacion);
        putRequired(body, "fechaContratacion", raw.get("fechaContratacion"));
        body.put("salarioMensual", raw.get("salarioMensual"));
        body.put("rol", rol);
        body.put("idPuesto", parseIdPuesto(raw.get("idPuesto")));
        body.put("idTaller", raw.get("idTaller"));
        return body;
    }

    private static Map<String, Object> buildEmpleadoUpdateBody(FormBuilder fb, Models.Empleado e) {
        Map<String, Object> raw = fb.collect();
        Map<String, Object> body = new LinkedHashMap<>();
        putRequired(body, "nombre", raw.get("nombre"));
        putRequired(body, "apellidoP", raw.get("apellidoP"));
        putOptional(body, "apellidoM", raw.get("apellidoM"));
        putOptional(body, "curp", raw.get("curp"));
        putOptional(body, "rfc", raw.get("rfc"));
        putRequired(body, "telefono", raw.get("telefono"));
        Object idAuthRaw = raw.get("idAutenticacion");
        Integer idAuth = idAuthRaw instanceof Integer i && i >= 1
                ? i
                : e.idAutenticacion();
        body.put("idAutenticacion", idAuth);
        putRequired(body, "fechaContratacion", raw.get("fechaContratacion"));
        body.put("salarioMensual", raw.get("salarioMensual"));
        putRequired(body, "rol", raw.get("rol"));
        body.put("idPuesto", parseIdPuesto(raw.get("idPuesto")));
        body.put("idTaller", raw.get("idTaller"));
        return body;
    }

    private static Integer parseIdPuesto(Object raw) {
        if (raw == null) {
            return null;
        }
        if (raw instanceof Integer i) {
            return i;
        }
        String text = raw.toString().trim();
        if (text.isBlank()) {
            return null;
        }
        try {
            return Integer.parseInt(text);
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    private static void putRequired(Map<String, Object> body, String key, Object value) {
        body.put(key, value == null ? "" : stringVal(value));
    }

    private static void putOptional(Map<String, Object> body, String key, Object value) {
        if (value != null && !stringVal(value).isBlank()) {
            body.put(key, stringVal(value));
        }
    }

    private static String stringVal(Object o) {
        return o == null ? "" : o.toString().trim();
    }

    public static void showEditEmpleadoDialog(Models.Empleado e) {
        List<FormBuilder.FormOption> roles = loadRolesFromApi();
        if (roles.isEmpty()) {
            return;
        }
        List<FormBuilder.FormOption> puestos = loadPuestosFromApi();
        if (puestos.isEmpty()) {
            return;
        }
        String selectedPuesto = e.idPuesto() == null ? null : String.valueOf(e.idPuesto());
        FormBuilder fb = empleadoForm(e, roles, e.rol(), puestos, selectedPuesto);
        new FormDialog("Editar empleado: " + e.nombreCompleto(), fb.getNode(),
                () -> FormHelper.submit(fb,
                        () -> ApiService.update(ApiResource.EMPLEADO, e.idEmpleado(),
                                buildEmpleadoUpdateBody(fb, e)),
                        "Empleado actualizado correctamente.")
        ).show();
    }

    public static void deleteEmpleado(Models.Empleado e) {
        FormHelper.delete("el empleado " + e.nombreCompleto(),
                () -> ApiService.delete(ApiResource.EMPLEADO, e.idEmpleado()));
    }

    private static List<FormBuilder.FormOption> loadRolesFromApi() {
        List<Models.CatalogoItem> fromApi = ApiService.roles();
        List<FormBuilder.FormOption> options = new ArrayList<>();
        for (Models.CatalogoItem rol : fromApi) {
            if (rol.id() == null || rol.id().isBlank()) {
                continue;
            }
            String nombre = rol.nombre() == null || rol.nombre().isBlank()
                    ? rol.id()
                    : rol.nombre();
            options.add(new FormBuilder.FormOption(rol.id(), nombre));
        }
        if (options.isEmpty()) {
            FormHelper.error("No se pudieron cargar los roles.\n"
                    + "Verifica la conexion y que GET /api/rol responda correctamente.");
        }
        return options;
    }

    private static List<FormBuilder.FormOption> loadPuestosFromApi() {
        List<Models.CatalogoItem> fromApi = ApiService.puestos();
        List<FormBuilder.FormOption> options = new ArrayList<>();
        for (Models.CatalogoItem puesto : fromApi) {
            if (puesto.id() == null || puesto.id().isBlank()) {
                continue;
            }
            String nombre = puesto.nombre() == null || puesto.nombre().isBlank()
                    ? "Puesto #" + puesto.id()
                    : puesto.nombre();
            options.add(new FormBuilder.FormOption(puesto.id().trim(), nombre));
        }
        if (options.isEmpty()) {
            FormHelper.error("No se pudieron cargar los puestos.\n"
                    + "Verifica la conexion y que GET /api/puesto responda correctamente.");
        }
        return options;
    }

    private static String defaultRolId(List<FormBuilder.FormOption> roles, String preferred) {
        if (roles.isEmpty()) {
            return null;
        }
        if (preferred != null) {
            for (FormBuilder.FormOption rol : roles) {
                if (preferred.equalsIgnoreCase(rol.id())) {
                    return rol.id();
                }
            }
        }
        for (FormBuilder.FormOption rol : roles) {
            if ("mecanico".equalsIgnoreCase(rol.id())) {
                return rol.id();
            }
        }
        return roles.get(0).id();
    }

    private static FormBuilder autenticacionForm(
            List<FormBuilder.FormOption> roles, String selectedRolId) {
        FormBuilder fb = new FormBuilder();
        fb.text("email", "Correo (acceso al sistema)", null,
                "Ej: juan.martinez@taller.com").required();
        fb.text("contrasena", "Contrasena", null,
                "Contrasena de acceso").required();
        fb.choiceOptions("idRol", "Rol de acceso", roles, selectedRolId).required();
        return fb;
    }

    private static FormBuilder empleadoForm(
            Models.Empleado e,
            List<FormBuilder.FormOption> roles,
            String selectedRol,
            List<FormBuilder.FormOption> puestos,
            String selectedPuestoId) {
        FormBuilder fb = new FormBuilder();
        fb.text("nombre", "Nombre", e == null ? null : e.nombre(), "Ej: Juan").required();
        fb.text("apellidoP", "Apellido paterno",
                e == null ? null : e.apellidoP(), "Ej: Martinez").required();
        fb.text("apellidoM", "Apellido materno",
                e == null ? null : e.apellidoM(), "Ej: Gonzalez");
        fb.text("curp", "CURP", e == null ? null : e.curp(), "Ej: MAGJ950612HDFRRN09");
        fb.text("rfc", "RFC", e == null ? null : e.rfc(), "Ej: MAGJ950612ABC");
        fb.text("telefono", "Telefono",
                e == null ? null : e.telefono(), "Ej: 5512345678").required();
        fb.date("fechaContratacion", "Fecha de contratacion",
                e == null ? null : e.fechaContratacion()).required();
        fb.decimal("salarioMensual", "Salario mensual",
                e == null ? null : e.salarioMensual(), "Ej: 12500.50").required();
        if (e != null) {
            fb.integer("idAutenticacion", "ID Autenticacion",
                    e.idAutenticacion(), "Ej: 3003").required();
            fb.choiceOptions("rol", "Rol", roles, defaultRolId(roles, selectedRol)).required();
        }
        fb.choiceOptions("idPuesto", "Puesto", puestos, selectedPuestoId).required();
        fb.integer("idTaller", "ID Taller",
                e == null ? 1 : e.idTaller(), "Ej: 1").required();
        return fb;
    }
}
