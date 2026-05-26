package com.lossantos.warehouse.view.forms;

import com.lossantos.warehouse.config.ApiResource;
import com.lossantos.warehouse.model.Models;
import com.lossantos.warehouse.service.ApiService;
import com.lossantos.warehouse.util.ApiEventBus;
import com.lossantos.warehouse.view.components.FormDialog;
import com.lossantos.warehouse.view.components.FormFields;
import com.lossantos.warehouse.view.components.Notifier;
import javafx.geometry.Insets;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

import java.util.HashMap;
import java.util.Map;

/**
 * Constructor de formularios para las <b>Categorias</b> de repuestos.
 *
 * <p>Las categorias son un catalogo simple: solo tienen un {@code nombre}.
 * Permite al almacenista dar de alta, renombrar o eliminar una categoria
 * contra {@code /api/categoria}.</p>
 *
 * @author Los Santos Customs - Equipo de Desarrollo
 * @version 2.0.0
 */
public final class CategoriaFormBuilder {

    private CategoriaFormBuilder() {
        // Clase de utilidad, no instanciable
    }

    /**
     * Muestra el dialogo para registrar una categoria nueva.
     */
    public static void showNewDialog() {
        VBox form = buildForm(null);

        FormDialog dialog = new FormDialog(
                "Registrar categoria",
                form,
                () -> {
                    Map<String, Object> data = collectData(form);
                    try {
                        ApiService.create(ApiResource.CATEGORIA, data);
                        Notifier.success("Categoria registrada correctamente.");
                        ApiEventBus.getInstance().notifyChange();
                    } catch (Exception ex) {
                        Notifier.error("No se pudo registrar la categoria:\n"
                                + ex.getMessage());
                    }
                });
        dialog.show();
    }

    /**
     * Muestra el dialogo para editar una categoria existente.
     *
     * @param categoria categoria a editar
     */
    public static void showEditDialog(Models.Categoria categoria) {
        VBox form = buildForm(categoria);

        FormDialog dialog = new FormDialog(
                "Editar categoria #" + categoria.idCategoria(),
                form,
                () -> {
                    Map<String, Object> data = collectData(form);
                    try {
                        ApiService.update(ApiResource.CATEGORIA,
                                categoria.idCategoria(), data);
                        Notifier.success("Categoria actualizada correctamente.");
                        ApiEventBus.getInstance().notifyChange();
                    } catch (Exception ex) {
                        Notifier.error("No se pudo actualizar la categoria:\n"
                                + ex.getMessage());
                    }
                });
        dialog.show();
    }

    /**
     * Elimina una categoria tras confirmar con el usuario.
     *
     * @param categoria categoria a eliminar
     */
    public static void deleteCategoria(Models.Categoria categoria) {
        boolean confirmado = Notifier.confirm(
                "Eliminar categoria",
                "¿Seguro que deseas eliminar la categoria \""
                        + categoria.nombre() + "\" (#"
                        + categoria.idCategoria() + ")?\n"
                        + "Esta accion no se puede deshacer.");
        if (!confirmado) {
            return;
        }
        try {
            ApiService.delete(ApiResource.CATEGORIA, categoria.idCategoria());
            Notifier.success("Categoria eliminada correctamente.");
            ApiEventBus.getInstance().notifyChange();
        } catch (Exception ex) {
            Notifier.error("No se pudo eliminar la categoria:\n"
                    + ex.getMessage());
        }
    }

    /**
     * Construye el formulario de captura de una categoria.
     *
     * @param categoria categoria existente para precargar, o null si es nueva
     * @return contenedor con los campos del formulario
     */
    private static VBox buildForm(Models.Categoria categoria) {
        VBox form = new VBox(14);
        form.setPadding(new Insets(20, 24, 12, 24));

        TextField nombre = FormFields.textField(
                "Nombre", "Ej: Aceites y Lubricantes",
                categoria != null ? categoria.nombre() : null);

        form.setUserData(new Object[]{nombre});

        FormFields.addField(form, "Nombre de la categoria:", nombre);

        return form;
    }

    /**
     * Recopila los datos capturados y arma el cuerpo JSON para la API.
     *
     * @param form formulario del cual extraer los datos
     * @return mapa de datos con los nombres de campo de la API
     */
    private static Map<String, Object> collectData(VBox form) {
        Object[] f = (Object[]) form.getUserData();
        TextField nombre = (TextField) f[0];

        Map<String, Object> data = new HashMap<>();
        String texto = nombre.getText();
        data.put("nombre",
                (texto == null || texto.isBlank()) ? null : texto.trim());
        return data;
    }
}
