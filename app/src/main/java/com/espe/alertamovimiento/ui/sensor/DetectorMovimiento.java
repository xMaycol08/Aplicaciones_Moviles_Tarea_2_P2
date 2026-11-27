package com.espe.alertamovimiento.sensor;

import android.app.Application;
import androidx.lifecycle.AndroidViewModel;

import com.espe.alertamovimiento.data.EventoRepository;
import com.espe.alertamovimiento.model.EventoMovimiento;
import com.espe.alertamovimiento.model.TipoEvento;
import com.espe.alertamovimiento.util.Constantes;

import java.util.concurrent.TimeUnit;

public class DetectorMovimiento extends AndroidViewModel {

    private final EventoRepository repositorio;
    private boolean movimientoEnCurso;
    private long ultimoEventoNs = -1L;
    private float intensidad;

    public DetectorMovimiento(Application app) {
        super(app);
        repositorio = EventoRepository.getInstance(app);
    }

    public float getIntensidad() {
        return intensidad;
    }

    // Devuelve el estado de la lectura, incluso si ya se registró el movimiento.
    public TipoEvento procesar(float x, float y, float z, long tiempoNs) {
        intensidad = (float) Math.sqrt(x * x + y * y + z * z);

        if (intensidad < Constantes.UMBRAL_FUERTE) {
            movimientoEnCurso = false;
            return null; // Normal
        }

        TipoEvento tipo = intensidad >= Constantes.UMBRAL_CAIDA
                ? TipoEvento.POSIBLE_CAIDA : TipoEvento.ALERTA;

        if (!movimientoEnCurso) {
            movimientoEnCurso = true;
            long cooldownNs = TimeUnit.MILLISECONDS.toNanos(Constantes.COOLDOWN_MS);

            if (ultimoEventoNs < 0 || tiempoNs - ultimoEventoNs >= cooldownNs) {
                repositorio.guardar(EventoMovimiento.crear(x, y, z, intensidad, tipo));
                ultimoEventoNs = tiempoNs;
            }
        }
        return tipo;
    }
}