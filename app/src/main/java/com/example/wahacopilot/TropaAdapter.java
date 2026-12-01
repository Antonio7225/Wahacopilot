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
import com.example.wahacopilot.DBHelper;
import com.example.wahacopilot.Arma;
import com.example.wahacopilot.Habilidad;
import com.example.wahacopilot.Tropa;

import java.util.List;

public class TropaAdapter extends RecyclerView.Adapter<TropaAdapter.TropaViewHolder> {

    public interface OnTropaListener {
        void onEditarClick(Tropa tropa);
        void onBorrarClick(Tropa tropa);
    }

    private List<Tropa> listaTropas;
    private final OnTropaListener listener;

    public TropaAdapter(List<Tropa> listaTropas, OnTropaListener listener) {
        this.listaTropas = listaTropas;
        this.listener = listener;
    }

    public void actualizarLista(List<Tropa> nuevaLista) {
        this.listaTropas = nuevaLista;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public TropaViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_tropa, parent, false);
        return new TropaViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TropaViewHolder holder, int position) {
        Tropa t = listaTropas.get(position);

        holder.tvNombre.setText(t.getNombre());
        holder.tvPuntos.setText(t.getPuntos() + " pts");

        // Mostrar u ocultar detalles según el estado
        holder.layoutDetalles.setVisibility(t.isExpandida() ? View.VISIBLE : View.GONE);

        // Estadísticas base
        String stats = String.format("M:%s | T:%s | SV:%s | W:%s | LD:%s | OC:%s",
                t.getM(), t.getT(), t.getSv(), t.getW(), t.getLd(), t.getOc());
        holder.tvStats.setText(stats);

        // Salvación invulnerable
        if (t.isTieneInvu() && t.getValorInvu() != null && !t.getValorInvu().isEmpty()) {
            holder.tvInvu.setVisibility(View.VISIBLE);
            holder.tvInvu.setText("Invulnerable: " + t.getValorInvu());
        } else {
            holder.tvInvu.setVisibility(View.GONE);
        }

        // Armas a distancia y melé
        StringBuilder dist = new StringBuilder("ARMAS A DISTANCIA:\n");
        StringBuilder mele = new StringBuilder("ARMAS CUERPO A CUERPO:\n");
        boolean hayDist = false, hayMele = false;

        for (Arma a : t.getArmas()) {
            String linea = String.format("• %s (%s) A:%s BS/WS:%s S:%s AP:%s D:%s [%s]\n",
                    a.getNombre(), a.getAlcance(), a.getA(), a.getBsWs(), a.getS(), a.getAp(), a.getD(), a.getKeywords());
            if (a.getTipo() == DBHelper.ARMA_DISTANCIA) {
                dist.append(linea);
                hayDist = true;
            } else {
                mele.append(linea);
                hayMele = true;
            }
        }

        holder.tvArmasDistancia.setVisibility(hayDist ? View.VISIBLE : View.GONE);
        holder.tvArmasDistancia.setText(dist.toString().trim());

        holder.tvArmasMele.setVisibility(hayMele ? View.VISIBLE : View.GONE);
        holder.tvArmasMele.setText(mele.toString().trim());

        // Habilidades
        if (!t.getHabilidades().isEmpty()) {
            StringBuilder habs = new StringBuilder("HABILIDADES:\n");
            for (Habilidad h : t.getHabilidades()) {
                habs.append("• ").append(h.getNombre()).append(": ").append(h.getDescripcion()).append("\n");
            }
            holder.tvHabilidades.setVisibility(View.VISIBLE);
            holder.tvHabilidades.setText(habs.toString().trim());
        } else {
            holder.tvHabilidades.setVisibility(View.GONE);
        }

        // Keywords
        holder.tvKeywords.setText("Keywords: " + (t.getKeywords() != null ? t.getKeywords() : "-"));

        // Click en cabecera para desplegar/plegar
        holder.layoutCabecera.setOnClickListener(v -> {
            t.setExpandida(!t.isExpandida());
            notifyItemChanged(holder.getAdapterPosition());
        });

        holder.btnEditar.setOnClickListener(v -> listener.onEditarClick(t));
        holder.btnBorrar.setOnClickListener(v -> listener.onBorrarClick(t));
    }

    @Override
    public int getItemCount() {
        return listaTropas.size();
    }

    static class TropaViewHolder extends RecyclerView.ViewHolder {
        LinearLayout layoutCabecera, layoutDetalles;
        TextView tvNombre, tvPuntos, tvStats, tvInvu, tvArmasDistancia, tvArmasMele, tvHabilidades, tvKeywords;
        Button btnEditar, btnBorrar;

        TropaViewHolder(@NonNull View itemView) {
            super(itemView);
            layoutCabecera = itemView.findViewById(R.id.layoutCabecera);
            layoutDetalles = itemView.findViewById(R.id.layoutDetalles);
            tvNombre = itemView.findViewById(R.id.tvNombreTropa);
            tvPuntos = itemView.findViewById(R.id.tvPuntosTropa);
            tvStats = itemView.findViewById(R.id.tvStats);
            tvInvu = itemView.findViewById(R.id.tvInvu);
            tvArmasDistancia = itemView.findViewById(R.id.tvArmasDistancia);
            tvArmasMele = itemView.findViewById(R.id.tvArmasMele);
            tvHabilidades = itemView.findViewById(R.id.tvHabilidades);
            tvKeywords = itemView.findViewById(R.id.tvKeywords);
            btnEditar = itemView.findViewById(R.id.btnEditarTropa);
            btnBorrar = itemView.findViewById(R.id.btnBorrarTropa);
        }
    }
}