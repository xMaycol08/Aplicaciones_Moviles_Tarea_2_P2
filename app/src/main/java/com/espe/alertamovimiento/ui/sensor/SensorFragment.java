package com.espe.alertamovimiento.ui.sensor;

import android.os.Bundle;
import android.view.View;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.espe.alertamovimiento.R;
import com.espe.alertamovimiento.databinding.FragmentSensorBinding;
import com.espe.alertamovimiento.model.TipoEvento;
import com.espe.alertamovimiento.sensor.AcelerometroManager;
import com.espe.alertamovimiento.sensor.DetectorMovimiento;
import com.espe.alertamovimiento.viewmodel.MonitorViewModel;

public class SensorFragment extends Fragment {

    private FragmentSensorBinding binding;
    private AcelerometroManager acelerometro;
    private DetectorMovimiento detector;
    private MonitorViewModel monitor;

    public SensorFragment() {
        super(R.layout.fragment_sensor);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        binding = FragmentSensorBinding.bind(view);

        ViewModelProvider modelos = new ViewModelProvider(requireActivity());
        monitor = modelos.get(MonitorViewModel.class);
        detector = modelos.get(DetectorMovimiento.class);
        acelerometro = new AcelerometroManager(requireContext(), this::mostrarLectura);

        binding.btnIniciar.setOnClickListener(v -> iniciar());
        binding.btnDetener.setOnClickListener(v -> detener());
        detener();
    }

    private void iniciar() {
        boolean activo = acelerometro.iniciar();
        mostrarControles(activo, activo ? R.string.sensor_esperando : R.string.sensor_error);
    }

    private void detener() {
        acelerometro.detener();
        mostrarControles(false, acelerometro.disponible()
                ? R.string.sensor_detenido : R.string.sensor_ausente);
    }

    private void mostrarControles(boolean activo, int mensaje) {
        monitor.setMonitoreoActivo(activo);
        binding.btnIniciar.setEnabled(!activo && acelerometro.disponible());
        binding.btnDetener.setEnabled(activo);
        binding.txtEstado.setText(mensaje);
        binding.txtLecturaX.setText(R.string.sensor_valor_sin_lecturas);
        binding.txtLecturaY.setText(R.string.sensor_valor_sin_lecturas);
        binding.txtLecturaZ.setText(R.string.sensor_valor_sin_lecturas);
        binding.txtLecturaIntensidad.setText(R.string.sensor_valor_sin_lecturas);
    }

    private void mostrarLectura(float x, float y, float z, long tiempoNs) {
        TipoEvento tipo = detector.procesar(x, y, z, tiempoNs);
        binding.txtEstado.setText(tipo == null
                ? getString(R.string.sensor_normal) : tipo.getEtiqueta());
        binding.txtLecturaX.setText(getString(R.string.sensor_valor_lectura, x));
        binding.txtLecturaY.setText(getString(R.string.sensor_valor_lectura, y));
        binding.txtLecturaZ.setText(getString(R.string.sensor_valor_lectura, z));
        binding.txtLecturaIntensidad.setText(getString(
                R.string.sensor_valor_lectura, detector.getIntensidad()));
    }

    @Override
    public void onPause() {
        detener();
        super.onPause();
    }

    @Override
    public void onDestroyView() {
        detener();
        binding = null;
        acelerometro = null;
        super.onDestroyView();
    }
}