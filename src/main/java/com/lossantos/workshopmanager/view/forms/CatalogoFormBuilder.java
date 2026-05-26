package com.lossantos.workshopmanager.view.forms;

import com.lossantos.workshopmanager.config.ApiResource;
import com.lossantos.workshopmanager.model.Models;
import com.lossantos.workshopmanager.service.ApiService;
import com.lossantos.workshopmanager.view.components.FormDialog;


/**
 * Formularios CRUD para catalogos simples.
 *
 * Muchos catalogos comparten la misma forma: solo tienen un campo "nombre"
 * (Marca, Categoria, Tipo de Servicio, Estados, Metodo de pago, etc.).
 * Algunos ademas tienen "descripcion" (Estado de Servicio).
 *
 * Esta clase es generica para no duplicar 15 archivos casi identicos.
 * Respeta los metodos HTTP correctos: la mayoria usa PATCH para editar,
 * pero algunos catalogos usan PUT (ver POSTMAN-JSON: Puesto, EstadoCita,
 * EstadoServicio, TipoServicio).
 */
public final class CatalogoFormBuilder {

    private CatalogoFormBuilder() { }

    /** Indica si un recurso usa PUT (reemplazo) en vez de PATCH para editar. */
    private static boolean usaPut(ApiResource resource) {
        return switch (resource) {
            case TIPO_SERVICIO, ESTADO_SERVICIO, ESTADO_CITA, PUESTO -> true;
            default -> false;
        };
    }

    /** Indica si el id del recurso es texto en vez de numero (caso Rol). */
    private static boolean idEsTexto(ApiResource resource) {
        return resource == ApiResource.ROL;
    }

    /**
     * Abre el dialogo para crear un nuevo item de catalogo.
     *
     * @param resource     recurso del API
     * @param singular     nombre singular para los textos (ej. "marca")
     * @param conDescripcion si el catalogo tambien tiene campo descripcion
     */
    public static void showNew(ApiResource resource, String singular, boolean conDescripcion) {
        FormBuilder fb = buildForm(null, conDescripcion, idEsTexto(resource));
        new FormDialog("Crear " + singular, fb.getNode(),
                () -> FormHelper.submit(fb,
                        () -> ApiService.create(resource, fb.collect()),
                        capitalize(singular) + " creado correctamente.")
        ).show();
    }

    /**
     * Abre el dialogo para editar un item de catalogo existente.
     */
    public static void showEdit(ApiResource resource, String singular,
                                boolean conDescripcion, Models.CatalogoItem item) {
        FormBuilder fb = buildForm(item, conDescripcion, idEsTexto(resource));
        new FormDialog("Editar " + singular + ": " + item.nombre(), fb.getNode(),
                () -> FormHelper.submit(fb, () -> {
                    String id = item.id();
                    if (usaPut(resource)) {
                        return idEsTexto(resource)
                                ? ApiService.replace(resource, id, fb.collect())
                                : ApiService.replace(resource, parseId(id), fb.collect());
                    }
                    return idEsTexto(resource)
                            ? ApiService.update(resource, id, fb.collect())
                            : ApiService.update(resource, parseId(id), fb.collect());
                }, capitalize(singular) + " actualizado correctamente.")
        ).show();
    }

    /**
     * Elimina un item de catalogo con confirmacion.
     */
    public static void delete(ApiResource resource, String singular, Models.CatalogoItem item) {
        FormHelper.delete(singular + " \"" + item.nombre() + "\"", () -> {
            String id = item.id();
            return idEsTexto(resource)
                    ? ApiService.delete(resource, id)
                    : ApiService.delete(resource, parseId(id));
        });
    }

    // ---- internos ----

    private static FormBuilder buildForm(Models.CatalogoItem item,
                                         boolean conDescripcion, boolean idTexto) {
        FormBuilder fb = new FormBuilder();
        if (idTexto && item == null) {
            // El recurso Rol pide una clave de texto nueva al crear (no es FK a otro registro)
            fb.text("idRol", "Clave del rol", null, "Ej: supervisor").required();
        }
        fb.text("nombre", "Nombre",
                item == null ? null : item.nombre(), "Nombre del registro").required();
        if (conDescripcion) {
            fb.multiline("descripcion", "Descripcion", null, "Descripcion del registro");
        }
        return fb;
    }

    private static int parseId(String id) {
        try {
            return Integer.parseInt(id.trim());
        } catch (Exception ex) {
            return 0;
        }
    }

    private static String capitalize(String s) {
        if (s == null || s.isEmpty()) {
            return s;
        }
        return Character.toUpperCase(s.charAt(0)) + s.substring(1);
    }
}
