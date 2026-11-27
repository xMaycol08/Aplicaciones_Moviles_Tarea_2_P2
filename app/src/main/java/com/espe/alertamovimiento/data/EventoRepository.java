package com.espe.alertamovimiento.data;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.espe.alertamovimiento.model.EventoMovimiento;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

/**
 * Repositorio singleton de eventos. Persiste en SharedPreferences como JSON (Gson).
 * Thread-safe: las operaciones están sincronizadas y el LiveData usa postValue.
 */
public class EventoRepository {

    private static final String PREFS = "alerta_movimiento_prefs";
    private static final String CLAVE_EVENTOS = "eventos_json";
    private static final Type TIPO_LISTA = new TypeToken<List<EventoMovimiento>>() { }.getType();

    private static volatile EventoRepository instancia;

    private final SharedPreferences prefs;
    private final Gson gson = new Gson();
    private final MutableLiveData<List<EventoMovimiento>> eventos = new MutableLiveData<>();
    private final List<EventoMovimiento> lista;

    private EventoRepository(Context context) {
        prefs = context.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        lista = cargar();
        eventos.setValue(new ArrayList<>(lista));
    }

    public static EventoRepository getInstance(Context context) {
        if (instancia == null) {
            synchronized (EventoRepository.class) {
                if (instancia == null) {
                    instancia = new EventoRepository(context);
                }
            }
        }
        return instancia;
    }

    /** Agrega el evento al inicio (más reciente primero), persiste y notifica. */
    public synchronized void guardar(EventoMovimiento evento) {
        if (evento == null) {
            return;
        }
        lista.add(0, evento);
        persistirYNotificar();
    }

    /** Lista ordenada del más reciente al más antiguo. Nunca es null. */
    public LiveData<List<EventoMovimiento>> getEventos() {
        return eventos;
    }

    /** Borra todos los eventos. */
    public synchronized void limpiar() {
        lista.clear();
        persistirYNotificar();
    }

    private void persistirYNotificar() {
        prefs.edit().putString(CLAVE_EVENTOS, gson.toJson(lista, TIPO_LISTA)).apply();
        eventos.postValue(new ArrayList<>(lista));
    }

    /** Carga desde disco; con datos ausentes o JSON corrupto devuelve lista vacía. */
    private List<EventoMovimiento> cargar() {
        String json = prefs.getString(CLAVE_EVENTOS, null);
        if (json == null || json.isEmpty()) {
            return new ArrayList<>();
        }
        try {
            List<EventoMovimiento> leida = gson.fromJson(json, TIPO_LISTA);
            return leida != null ? new ArrayList<>(leida) : new ArrayList<>();
        } catch (Exception e) {
            return new ArrayList<>();
        }
    }
}
