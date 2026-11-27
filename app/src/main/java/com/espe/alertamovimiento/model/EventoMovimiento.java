package com.espe.alertamovimiento.model;

import com.espe.alertamovimiento.util.Constantes;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/** Evento detectado por el acelerómetro. POJO serializable con Gson. */
public class EventoMovimiento {

    private long id;
    private String fecha;
    private String hora;
    private float x;
    private float y;
    private float z;
    private float intensidad;
    private TipoEvento tipo;

    /** Constructor vacío (requerido por Gson). */
    public EventoMovimiento() { }

    public EventoMovimiento(long id, String fecha, String hora, float x, float y, float z,
                            float intensidad, TipoEvento tipo) {
        this.id = id;
        this.fecha = fecha;
        this.hora = hora;
        this.x = x;
        this.y = y;
        this.z = z;
        this.intensidad = intensidad;
        this.tipo = tipo;
    }

    /** Crea un evento con id y fecha/hora del momento actual. */
    public static EventoMovimiento crear(float x, float y, float z, float intensidad,
                                         TipoEvento tipo) {
        Date ahora = new Date();
        Locale locale = Locale.getDefault();
        String fecha = new SimpleDateFormat(Constantes.FORMATO_FECHA, locale).format(ahora);
        String hora = new SimpleDateFormat(Constantes.FORMATO_HORA, locale).format(ahora);
        return new EventoMovimiento(System.currentTimeMillis(), fecha, hora, x, y, z,
                intensidad, tipo);
    }

    public long getId() { return id; }
    public String getFecha() { return fecha; }
    public String getHora() { return hora; }
    public float getX() { return x; }
    public float getY() { return y; }
    public float getZ() { return z; }
    public float getIntensidad() { return intensidad; }
    public TipoEvento getTipo() { return tipo; }
}
