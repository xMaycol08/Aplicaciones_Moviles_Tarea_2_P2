package com.espe.alertamovimiento.ui.eventos;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.espe.alertamovimiento.R;
import com.espe.alertamovimiento.databinding.ItemEventoBinding;
import com.espe.alertamovimiento.model.EventoMovimiento;
import com.espe.alertamovimiento.model.TipoEvento;

import java.util.ArrayList;
import java.util.List;

/** Adaptador del historial de eventos de movimiento. */
public class EventoAdapter extends RecyclerView.Adapter<EventoAdapter.EventoViewHolder> {

    public interface OnEventoClickListener {
        void onEventoClick(EventoMovimiento evento);
    }

    private final List<EventoMovimiento> eventos = new ArrayList<>();
    private final OnEventoClickListener listener;

    public EventoAdapter(OnEventoClickListener listener) {
        this.listener = listener;
    }

    public void actualizarLista(List<EventoMovimiento> nuevosEventos) {
        eventos.clear();
        if (nuevosEventos != null) {
            eventos.addAll(nuevosEventos);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public EventoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemEventoBinding binding = ItemEventoBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new EventoViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull EventoViewHolder holder, int position) {
        holder.bind(eventos.get(position), listener);
    }

    @Override
    public int getItemCount() {
        return eventos.size();
    }

    static class EventoViewHolder extends RecyclerView.ViewHolder {

        private final ItemEventoBinding binding;

        EventoViewHolder(ItemEventoBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(EventoMovimiento evento, OnEventoClickListener listener) {
            Context context = binding.getRoot().getContext();
            boolean esCaida = evento.getTipo() == TipoEvento.POSIBLE_CAIDA;
            int color = ContextCompat.getColor(context,
                    esCaida ? R.color.posible_caida : R.color.alerta);

            String etiqueta = evento.getTipo() != null
                    ? evento.getTipo().getEtiqueta()
                    : context.getString(R.string.eventos_filtro_alerta);

            binding.indicadorTipo.setBackgroundColor(color);
            binding.txtTipoEvento.setText(etiqueta);
            binding.txtTipoEvento.setTextColor(color);
            binding.txtFechaHora.setText(context.getString(
                    R.string.eventos_fecha_hora, evento.getFecha(), evento.getHora()));
            binding.txtIntensidad.setText(context.getString(
                    R.string.eventos_intensidad, evento.getIntensidad()));
            binding.txtXyz.setText(context.getString(
                    R.string.eventos_xyz, evento.getX(), evento.getY(), evento.getZ()));

            binding.getRoot().setOnClickListener(v -> {
                if (listener != null) {
                    listener.onEventoClick(evento);
                }
            });
        }
    }
}
