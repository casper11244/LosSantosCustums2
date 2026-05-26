package com.lossantos.mechanic.view.forms;

import com.lossantos.mechanic.config.ApiConfig;
import com.lossantos.mechanic.config.ApiResource;
import com.lossantos.mechanic.model.Models;
import com.lossantos.mechanic.service.ApiService;
import com.lossantos.mechanic.service.CatalogOption;
import com.lossantos.mechanic.util.ApiEventBus;
import com.lossantos.mechanic.view.components.FormDialog;
import com.lossantos.mechanic.view.components.FormFields;
import com.lossantos.mechanic.view.components.Notifier;
import javafx.geometry.Insets;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Constructor de formularios CRUD para el recurso <b>Servicio</b>.
 *
 * <p>Permite al mecanico <b>registrar</b>, <b>editar</b> y <b>eliminar</b> sus
 * propios servicios, igual que el jefe de taller hace en su panel. El cuerpo
 * JSON enviado a {@code POST/PATCH /api/servicio} sigue la coleccion Postman:
 * {@code idCita}, {@code idTipoServicio}, {@code idMecanico},
 * {@code idEstadoServicio}, {@code precioAplicado}, {@code fechaRegistro},
 * {@code fechaEntrega}, {@code observaciones} e {@code idTaller}.</p>
 *
 * <p>El campo {@code idMecanico} se fija automaticamente al mecanico que ha
 * iniciado sesion: el mecanico solo crea trabajo para si mismo.</p>
 *
 * @author Los Santos Customs - Equipo de Desarrollo
 * @version 1.0.0
 */
public final class ServicioFormBuilder {

    private ServicioFormBuilder() {
        // Clase de utilidad, no instanciable
    }

    // ════════════════════════════════════════════════════════════════
    // ALTA
    // ════════════════════════════════════════════════════════════════

    /**
     * Muestra el dialogo para registrar un nuevo servicio.
     */
    public static void showNewDialog() {
        VBox form = buildForm(null);

        FormDialog dialog = new FormDialog(
                "Registrar nuevo servicio",
                form,
                () -> {
                    Map<String, Object> data = collectData(form);
                    try {
                        ApiService.create(ApiResource.SERVICIO, data);
                        Notifier.success(
                                "Servicio registrado correctamente.");
                        ApiEventBus.getInstance().notifyChange();
                    } catch (Exception ex) {
                        Notifier.error("No se pudo registrar el servicio:\n"
                                + ex.getMessage());
                    }
                });
        dialog.show();
    }

    // ════════════════════════════════════════════════════════════════
    // EDICION
    // ════════════════════════════════════════════════════════════════

    /**
     * Muestra el dialogo para editar un servicio existente.
     *
     * @param servicio servicio a editar
     */
    public static void showEditDialog(Models.Servicio servicio) {
        VBox form = buildForm(servicio);

        FormDialog dialog = new FormDialog(
                "Editar servicio #" + servicio.idServicio(),
                form,
                () -> {
                    Map<String, Object> data = collectData(form);
                    try {
                        ApiService.update(ApiResource.SERVICIO,
                                servicio.idServicio(), data);
                        Notifier.success(
                                "Servicio actualizado correctamente.");
                        ApiEventBus.getInstance().notifyChange();
                    } catch (Exception ex) {
                        Notifier.error("No se pudo actualizar el servicio:\n"
                                + ex.getMessage());
                    }
                });
        dialog.show();
    }

    // ════════════════════════════════════════════════════════════════
    // BAJA
    // ════════════════════════════════════════════════════════════════

    /**
     * Elimina un servicio tras confirmar con el usuario.
     *
     * @param servicio servicio a eliminar
     */
    public static void deleteServicio(Models.Servicio servicio) {
        boolean confirmado = Notifier.confirm(
                "Eliminar servicio",
                "¿Seguro que deseas eliminar el servicio #"
                        + servicio.idServicio() + "?\n"
                        + "Esta accion no se puede deshacer.");
        if (!confirmado) {
            return;
        }
        try {
            ApiService.delete(ApiResource.SERVICIO, servicio.idServicio());
            Notifier.success("Servicio eliminado correctamente.");
            ApiEventBus.getInstance().notifyChange();
        } catch (Exception ex) {
            Notifier.error("No se pudo eliminar el servicio:\n"
                    + ex.getMessage());
        }
    }

    // ════════════════════════════════════════════════════════════════
    // CONSTRUCCION DEL FORMULARIO
    // ════════════════════════════════════════════════════════════════

    /**
     * Construye el formulario de captura de un servicio.
     *
     * @param servicio servicio existente para precargar, o null si es nuevo
     * @return contenedor VBox con los campos del formulario
     */
    private static VBox buildForm(Models.Servicio servicio) {
        VBox form = new VBox(14);
        form.setPadding(new Insets(20, 24, 12, 24));

        // ---- Cita asociada ----
        List<CatalogOption> citas = ApiService.opcionesCita();
        ComboBox<CatalogOption> citaCombo =
                FormFields.comboBox(citas, null);
        citaCombo.setConverter(optionConverter());
        if (servicio != null) {
            seleccionarPorId(citaCombo, servicio.idCita());
        }

        // ---- Tipo de servicio ----
        List<CatalogOption> tipos = ApiService.opcionesTipoServicio();
        ComboBox<CatalogOption> tipoCombo =
                FormFields.comboBox(tipos, null);
        tipoCombo.setConverter(optionConverter());
        if (servicio != null && servicio.idTipoServicio() != null) {
            seleccionarPorId(tipoCombo, servicio.idTipoServicio());
        }

        // ---- Estado del servicio ----
        List<CatalogOption> estados = ApiService.opcionesEstadoServicio();
        ComboBox<CatalogOption> estadoCombo =
                FormFields.comboBox(estados, null);
        estadoCombo.setConverter(optionConverter());
        if (servicio != null && servicio.idEstadoServicio() != null) {
            seleccionarPorId(estadoCombo, servicio.idEstadoServicio());
        }

        // ---- Campos de texto ----
        TextField precio = FormFields.textField(
                "Precio aplicado", "Ej: 1500.00",
                servicio != null
                        ? String.valueOf(servicio.precioAplicado()) : null);

        TextField fechaRegistro = FormFields.textField(
                "Fecha de registro", "Ej: 2025-06-15T10:30:00",
                servicio != null ? servicio.fechaRegistro() : null);

        TextField fechaEntrega = FormFields.textField(
                "Fecha de entrega (opcional)", "Ej: 2025-06-20T14:00:00",
                servicio != null ? servicio.fechaEntrega() : null);

        TextArea observaciones = FormFields.textArea(
                "Notas tecnicas del servicio",
                servicio != null ? servicio.observaciones() : null);

        form.setUserData(new Object[]{
                citaCombo, tipoCombo, estadoCombo,
                precio, fechaRegistro, fechaEntrega, observaciones});

        FormFields.addField(form, "Cita asociada:", citaCombo);
        FormFields.addField(form, "Tipo de servicio:", tipoCombo);
        FormFields.addField(form, "Estado del servicio:", estadoCombo);
        FormFields.addField(form, "Precio aplicado ($):", precio);
        FormFields.addField(form, "Fecha de registro (ISO 8601):",
                fechaRegistro);
        FormFields.addField(form, "Fecha de entrega (ISO 8601, opcional):",
                fechaEntrega);
        FormFields.addField(form, "Observaciones:", observaciones);

        return form;
    }

    /**
     * Recopila los datos capturados y arma el cuerpo JSON para la API.
     *
     * <p>El {@code idMecanico} se toma de la sesion activa: el mecanico solo
     * registra trabajo para si mismo.</p>
     *
     * @param form formulario del cual extraer los datos
     * @return mapa de datos con los nombres de campo de la API
     */
    @SuppressWarnings("unchecked")
    private static Map<String, Object> collectData(VBox form) {
        Object[] fields = (Object[]) form.getUserData();
        ComboBox<CatalogOption> citaCombo =
                (ComboBox<CatalogOption>) fields[0];
        ComboBox<CatalogOption> tipoCombo =
                (ComboBox<CatalogOption>) fields[1];
        ComboBox<CatalogOption> estadoCombo =
                (ComboBox<CatalogOption>) fields[2];
        TextField precio = (TextField) fields[3];
        TextField fechaRegistro = (TextField) fields[4];
        TextField fechaEntrega = (TextField) fields[5];
        TextArea observaciones = (TextArea) fields[6];

        Map<String, Object> data = new HashMap<>();
        data.put("idCita", selectedId(citaCombo));
        data.put("idTipoServicio", selectedId(tipoCombo));
        data.put("idEstadoServicio", selectedId(estadoCombo));
        // El mecanico solo crea/edita trabajo para si mismo
        data.put("idMecanico", ApiConfig.getInstance().getMecanicoId());
        data.put("precioAplicado", parseDouble(precio.getText()));
        data.put("fechaRegistro", emptyToNull(fechaRegistro.getText()));
        data.put("fechaEntrega", emptyToNull(fechaEntrega.getText()));
        data.put("observaciones", emptyToNull(observaciones.getText()));
        data.put("idTaller", ApiConfig.getInstance().getTallerId());
        return data;
    }

    // ════════════════════════════════════════════════════════════════
    // UTILIDADES
    // ════════════════════════════════════════════════════════════════

    /**
     * Selecciona en un combo la opcion cuyo id coincide.
     *
     * @param combo desplegable de opciones de catalogo
     * @param id    id buscado
     */
    private static void seleccionarPorId(ComboBox<CatalogOption> combo,
                                          int id) {
        combo.getItems().stream()
                .filter(o -> o.id() == id)
                .findFirst()
                .ifPresent(o -> combo.getSelectionModel().select(o));
    }

    /**
     * @param combo desplegable de opciones
     * @return id de la opcion seleccionada, o {@code null}
     */
    private static Integer selectedId(ComboBox<CatalogOption> combo) {
        CatalogOption opt = combo.getSelectionModel().getSelectedItem();
        return opt == null ? null : opt.id();
    }

    /**
     * @return convertidor que muestra el nombre legible de una opcion
     */
    private static StringConverter<CatalogOption> optionConverter() {
        return new StringConverter<>() {
            @Override
            public String toString(CatalogOption o) {
                return o == null ? "" : o.label();
            }

            @Override
            public CatalogOption fromString(String string) {
                return null;
            }
        };
    }

    /**
     * Convierte una cadena vacia en {@code null}.
     *
     * @param value texto a evaluar
     * @return {@code null} si esta vacio, el texto recortado en otro caso
     */
    private static String emptyToNull(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }

    /**
     * Convierte texto a double de forma segura.
     *
     * @param value texto a convertir
     * @return valor numerico, o 0 si el texto no es valido
     */
    private static double parseDouble(String value) {
        try {
            return Double.parseDouble(value.trim());
        } catch (NumberFormatException | NullPointerException ex) {
            return 0.0;
        }
    }
}
