package com.lossantos.receptionist.util;

import java.util.ArrayList;
import java.util.List;

/**
 * Bus de eventos sencillo (patron Singleton + Observer).
 *
 * <p>Permite que las vistas se enteren cuando hay un cambio en los datos
 * (por ejemplo, tras registrar mano de obra) y se refresquen sin estar
 * acopladas entre si.</p>
 *
 * @author Los Santos Customs - Equipo de Desarrollo
 * @version 1.0.0
 */
public final class ApiEventBus {

    /** Unica instancia del bus de eventos. */
    private static final ApiEventBus INSTANCE = new ApiEventBus();

    /** Lista de listeners suscritos a los cambios. */
    private final List<Runnable> listeners = new ArrayList<>();

    private ApiEventBus() {
        // Constructor privado: patron Singleton
    }

    /**
     * @return la instancia unica del bus de eventos
     */
    public static ApiEventBus getInstance() {
        return INSTANCE;
    }

    /**
     * Registra un listener que se ejecutara cuando haya cambios.
     *
     * @param listener accion a ejecutar al notificarse un cambio
     */
    public void addListener(Runnable listener) {
        if (listener != null && !listeners.contains(listener)) {
            listeners.add(listener);
        }
    }

    /**
     * Elimina un listener previamente registrado.
     *
     * @param listener listener a remover
     */
    public void removeListener(Runnable listener) {
        listeners.remove(listener);
    }

    /**
     * Notifica a todos los listeners que los datos han cambiado.
     */
    public void notifyChange() {
        for (Runnable listener : new ArrayList<>(listeners)) {
            try {
                listener.run();
            } catch (Exception ex) {
                System.err.println("[ApiEventBus] listener fallo: "
                        + ex.getMessage());
            }
        }
    }

    /**
     * Notifica que la configuracion de la API ha cambiado (host,
     * credenciales, endpoints). Alias de {@link #notifyChange()} usado por
     * la vista de Ajustes para que las vistas se refresquen solas.
     */
    public void notifyConfigChanged() {
        notifyChange();
    }
}
