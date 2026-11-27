package com.espe.alertamovimiento.sensor;

import android.content.Context;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;

public final class AcelerometroManager implements SensorEventListener {

    public interface Listener {
        void alLeer(float x, float y, float z, long tiempoNS);
    }

    private final SensorManager manager;
    private final Sensor sensor;
    private final Listener listener;
    private final boolean activo;

    public AcelerometroManager(Context context, Listener listener){
        this.listener = listener;
        manager = context.getSystemService(SensorManager.class);
        sensor = manager == null ? null
                : manager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
    }

    public boolean disponible() {
        return sensor != null;
    }

    public boolean iniciar(){
        if (!activo && disponible()) {
            activo = manager.registerListener(this, sensor, SensorManager.SENSOR_DELAY_GAME);
        }
        return activo;
    }

    public void detener() {
        if (acivo){
            activo = false;
            manager.unregisterListener(this);
        }
    }

    @Override 
    public void onSensorChanged(SensorEvent evento){
        if(activo){
            listener.alLeer(evento.values[0], evento.values[1], 
                evento.values[2], evento.timestamp);
        }
    }

    @Override 
    public void onAccuracyChanged(Sensor sensor, int precision){
        
    }
}
