package com.espe.alertamovimiento.ui.inicio;

import android.content.res.ColorStateList;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.core.widget.ImageViewCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;

import com.espe.alertamovimiento.R;
import com.espe.alertamovimiento.data.EventoRepository;
import com.espe.alertamovimiento.databinding.FragmentInicioBinding;
import com.espe.alertamovimiento.model.EventoMovimiento;
import com.espe.alertamovimiento.model.TipoEvento;
import com.espe.alertamovimiento.viewmodel.MonitorViewModel;

import java.util.List;

/** Pantalla Inicio: estado del monitoreo, resumen de eventos y último evento. */
public class InicioFragment extends Fragment {

    private FragmentInicioBinding binding;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentInicioBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        MonitorViewModel monitor = new ViewModelProvider(requireActivity())
                .get(MonitorViewModel.class);
        monitor.getMonitoreoActivo().observe(getViewLifecycleOwner(), this::mostrarEstado);

        EventoRepository.getInstance(requireContext()).getEventos()
                .observe(getViewLifecycleOwner(), this::mostrarEventos);

        // Navega por id para que la pestaña inferior quede sincronizada.
        binding.btnIrSensor.setOnClickListener(v ->
                Navigation.findNavController(v).navigate(R.id.sensorFragment));
    }

    private void mostrarEstado(Boolean activo) {
        if (binding == null) {
            return;
        }
        boolean on = Boolean.TRUE.equals(activo);
        int color = ContextCompat.getColor(requireContext(),
                on ? R.color.monitoreo_activo : R.color.monitoreo_detenido);
        binding.txtEstado.setText(on ? R.string.inicio_monitoreo_activo
                : R.string.inicio_monitoreo_detenido);
        binding.txtEstado.setTextColor(color);
        binding.imgEstado.setImageResource(on ? R.drawable.ic_estado_activo
                : R.drawable.ic_estado_detenido);
        ImageViewCompat.setImageTintList(binding.imgEstado, ColorStateList.valueOf(color));
    }

    private void mostrarEventos(List<EventoMovimiento> eventos) {
        if (binding == null) {
            return;
        }
        int alertas = 0;
        int caidas = 0;
        for (EventoMovimiento e : eventos) {
            if (e.getTipo() == TipoEvento.POSIBLE_CAIDA) {
                caidas++;
            } else {
                alertas++;
            }
        }
        binding.txtTotal.setText(getString(R.string.inicio_total, eventos.size()));
        binding.txtAlertas.setText(getString(R.string.inicio_alertas, alertas));
        binding.txtCaidas.setText(getString(R.string.inicio_caidas, caidas));

        if (eventos.isEmpty()) {
            binding.txtSinEventos.setVisibility(View.VISIBLE);
            binding.bloqueUltimo.setVisibility(View.GONE);
            return;
        }
        // La lista viene ordenada del más reciente al más antiguo.
        EventoMovimiento ultimo = eventos.get(0);
        binding.txtSinEventos.setVisibility(View.GONE);
        binding.bloqueUltimo.setVisibility(View.VISIBLE);
        String etiqueta = ultimo.getTipo() != null ? ultimo.getTipo().getEtiqueta() : "";
        binding.txtUltimoTipo.setText(getString(R.string.inicio_ultimo_tipo, etiqueta));
        binding.txtUltimoFecha.setText(getString(R.string.inicio_ultimo_fecha, ultimo.getFecha()));
        binding.txtUltimoHora.setText(getString(R.string.inicio_ultimo_hora, ultimo.getHora()));
        binding.txtUltimoXyz.setText(getString(R.string.inicio_ultimo_xyz,
                ultimo.getX(), ultimo.getY(), ultimo.getZ()));
        int colorTipo = ultimo.getTipo() == TipoEvento.POSIBLE_CAIDA
                ? R.color.posible_caida : R.color.alerta;
        binding.txtUltimoTipo.setTextColor(ContextCompat.getColor(requireContext(), colorTipo));
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
