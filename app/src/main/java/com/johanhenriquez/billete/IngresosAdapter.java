package com.johanhenriquez.billete;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class IngresosAdapter extends RecyclerView.Adapter<IngresosAdapter.VH> {

    public interface OnIngresoInteraction {
        void onEditar(MovimientosRepo.MovimientoItem item);
        void onEliminar(MovimientosRepo.MovimientoItem item);
    }

    private List<MovimientosRepo.MovimientoItem> data;
    private final OnIngresoInteraction listener;

    public IngresosAdapter(List<MovimientosRepo.MovimientoItem> data,
                           OnIngresoInteraction listener) {
        this.data = data;
        this.listener = listener;
    }

    public void setData(List<MovimientosRepo.MovimientoItem> d) {
        this.data = d;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_ingreso, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int pos) {
        MovimientosRepo.MovimientoItem it = data.get(pos);

        h.txtMonto.setText(String.format(Locale.getDefault(),
                "COP %.0f", it.monto));
        h.txtCategoria.setText(it.categoria == null ? "-" : it.categoria);

        String fecha = new SimpleDateFormat("yyyy-MM-dd HH:mm",
                Locale.getDefault()).format(new Date(it.fecha));
        String nota = (it.nota == null ? "" : it.nota);
        h.txtNota.setText(nota + "  •  " + fecha);

        // Click normal -> Editar
        h.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onEditar(it);
        });

        // Long click -> Eliminar
        h.itemView.setOnLongClickListener(v -> {
            if (listener != null) listener.onEliminar(it);
            return true;
        });
    }

    @Override
    public int getItemCount() {
        return data == null ? 0 : data.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        TextView txtMonto, txtCategoria, txtNota;

        VH(View v) {
            super(v);
            txtMonto    = v.findViewById(R.id.txtMonto);
            txtCategoria= v.findViewById(R.id.txtCategoria);
            txtNota     = v.findViewById(R.id.txtNota);
        }
    }
}
