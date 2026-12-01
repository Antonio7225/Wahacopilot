package com.example.wahacopilot;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.wahacopilot.R;
import com.example.wahacopilot.Estratagema;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class EstratagemaAdapter extends RecyclerView.Adapter<EstratagemaAdapter.EstViewHolder> {

    public interface OnEstratagemaListener {
        void onBorrarClick(Estratagema est);
    }

    private List<Estratagema> lista;
    private final OnEstratagemaListener listener;
    private final Set<Long> expandidas = new HashSet<>();

    public EstratagemaAdapter(List<Estratagema> lista, OnEstratagemaListener listener) {
        this.lista = lista;
        this.listener = listener;
    }

    public void actualizarLista(List<Estratagema> nuevaLista) {
        this.lista = nuevaLista;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public EstViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_estratagema, parent, false);
        return new EstViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull EstViewHolder holder, int position) {
        Estratagema e = lista.get(position);
        boolean estaExpandida = expandidas.contains(e.getId());

        holder.tvNombre.setText(e.getNombre());
        holder.tvCosteCp.setText(e.getCosteCp() + " CP");
        holder.tvQuienUsa.setText("Quién puede usarla: " + (e.getQuienUsa() != null ? e.getQuienUsa() : "-"));
        holder.tvDesc.setText(e.getDescripcion());

        holder.layoutDetalles.setVisibility(estaExpandida ? View.VISIBLE : View.GONE);

        holder.layoutCabecera.setOnClickListener(v -> {
            if (expandidas.contains(e.getId())) {
                expandidas.remove(e.getId());
            } else {
                expandidas.add(e.getId());
            }
            notifyItemChanged(holder.getAdapterPosition());
        });

        holder.btnBorrar.setOnClickListener(v -> listener.onBorrarClick(e));
    }

    @Override
    public int getItemCount() {
        return lista.size();
    }

    static class EstViewHolder extends RecyclerView.ViewHolder {
        LinearLayout layoutCabecera, layoutDetalles;
        TextView tvNombre, tvCosteCp, tvQuienUsa, tvDesc;
        Button btnBorrar;

        EstViewHolder(@NonNull View itemView) {
            super(itemView);
            layoutCabecera = itemView.findViewById(R.id.layoutCabeceraEst);
            layoutDetalles = itemView.findViewById(R.id.layoutDetallesEst);
            tvNombre = itemView.findViewById(R.id.tvNombreEst);
            tvCosteCp = itemView.findViewById(R.id.tvCosteCp);
            tvQuienUsa = itemView.findViewById(R.id.tvQuienUsa);
            tvDesc = itemView.findViewById(R.id.tvDescEst);
            btnBorrar = itemView.findViewById(R.id.btnBorrarEst);
        }
    }
}