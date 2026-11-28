package com.espe.alertamovimiento.ui.eventos;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.espe.alertamovimiento.R;
import com.espe.alertamovimiento.data.EventoRepository;
import com.espe.alertamovimiento.databinding.FragmentEventosBinding;
import com.espe.alertamovimiento.model.EventoMovimiento;
import com.espe.alertamovimiento.model.TipoEvento;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.ArrayList;
import java.util.List;

/** Pantalla Eventos: historial de movimientos detectados, filtros y detalle. */
public class EventosFragment extends Fragment {

    private FragmentEventosBinding binding;
    private EventoRepository repositorio;
    private EventoAdapter adapter;
    private final List<EventoMovimiento> todosLosEventos = new ArrayList<>();
    @Nullable
    private TipoEvento filtroActual = null;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentEventosBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        repositorio = EventoRepository.getInstance(requireContext());
        adapter = new EventoAdapter(this::mostrarDetalleEvento);
        binding.recyclerEventos.setAdapter(adapter);

        binding.chipGroupFiltro.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.isEmpty()) {
                return;
            }
            int id = checkedIds.get(0);
            if (id == R.id.chip_alerta) {
                filtroActual = TipoEvento.ALERTA;
            } else if (id == R.id.chip_caida) {
                filtroActual = TipoEvento.POSIBLE_CAIDA;
            } else {
                filtroActual = null;
            }
            aplicarFiltro();
        });

        binding.btnBorrarHistorial.setOnClickListener(v -> confirmarBorrado());

        repositorio.getEventos().observe(getViewLifecycleOwner(), eventos -> {
            todosLosEventos.clear();
            if (eventos != null) {
                todosLosEventos.addAll(eventos);
            }
            aplicarFiltro();
        });
    }

    private void aplicarFiltro() {
        if (binding == null) {
            return;
        }
        List<EventoMovimiento> filtrados = new ArrayList<>();
        for (EventoMovimiento evento : todosLosEventos) {
            if (filtroActual == null || evento.getTipo() == filtroActual) {
                filtrados.add(evento);
            }
        }

        adapter.actualizarLista(filtrados);

        int cantidad = filtrados.size();
        binding.txtContador.setText(cantidad == 1
                ? getString(R.string.eventos_contador_uno)
                : getString(R.string.eventos_contador, cantidad));

        boolean sinRegistros = filtrados.isEmpty();
        binding.recyclerEventos.setVisibility(sinRegistros ? View.GONE : View.VISIBLE);
        binding.estadoVacio.setVisibility(sinRegistros ? View.VISIBLE : View.GONE);
        if (sinRegistros) {
            binding.txtVacio.setText(todosLosEventos.isEmpty()
                    ? R.string.eventos_vacio
                    : R.string.eventos_vacio_filtro);
        }

        binding.btnBorrarHistorial.setEnabled(!todosLosEventos.isEmpty());
    }

    private void mostrarDetalleEvento(EventoMovimiento evento) {
        String etiqueta = evento.getTipo() != null
                ? evento.getTipo().getEtiqueta()
                : getString(R.string.eventos_filtro_alerta);

        String mensaje = getString(
                R.string.eventos_detalle_mensaje,
                etiqueta,
                evento.getFecha(),
                evento.getHora(),
                evento.getX(),
                evento.getY(),
                evento.getZ(),
                evento.getIntensidad()
        );

        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.eventos_detalle_titulo)
                .setMessage(mensaje)
                .setPositiveButton(R.string.eventos_accion_cerrar, null)
                .show();
    }

    private void confirmarBorrado() {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.eventos_confirmar_borrar_titulo)
                .setMessage(R.string.eventos_confirmar_borrar_mensaje)
                .setNegativeButton(R.string.eventos_accion_cancelar, null)
                .setPositiveButton(R.string.eventos_accion_eliminar,
                        (dialog, which) -> repositorio.limpiar())
                .show();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
