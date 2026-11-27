package com.espe.alertamovimiento.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

/**
 * ViewModel compartido entre pantallas (ViewModelProvider(requireActivity())).
 * Guarda si el monitoreo del acelerómetro está activo.
 */
public class MonitorViewModel extends ViewModel {

    private final MutableLiveData<Boolean> monitoreoActivo = new MutableLiveData<>(false);

    public LiveData<Boolean> getMonitoreoActivo() {
        return monitoreoActivo;
    }

    /** Seguro de llamar desde cualquier hilo. */
    public void setMonitoreoActivo(boolean activo) {
        monitoreoActivo.postValue(activo);
    }
}
