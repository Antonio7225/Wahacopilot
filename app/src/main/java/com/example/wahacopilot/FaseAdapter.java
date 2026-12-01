package com.example.wahacopilot;

import android.content.Context;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class FaseAdapter extends RecyclerView.Adapter<FaseAdapter.FaseViewHolder> {

    public static class EstratagemaFase {
        public String nombre;
        public int costeCp;
        public String quienUsa;
        public String descripcion;

        public EstratagemaFase(String nombre, int costeCp, String quienUsa, String descripcion) {
            this.nombre = nombre;
            this.costeCp = costeCp;
            this.quienUsa = quienUsa;
            this.descripcion = descripcion;
        }
    }

    public static class FaseItem {
        public int idFase;
        public String titulo;
        public String descripcion;
        public String textoHabilidades;
        public List<EstratagemaFase> estratagemas = new ArrayList<>();
        public int numHabilidades;
        public int numEstratagemas;
        public boolean expandida = false;

        public FaseItem(int idFase, String titulo, String descripcion) {
            this.idFase = idFase;
            this.titulo = titulo;
            this.descripcion = descripcion;
        }
    }

    public interface OnEstratagemaClickListener {
        void onEstratagemaClick(EstratagemaFase est);
    }

    private List<FaseItem> fases;
    private final OnEstratagemaClickListener listener;

    public FaseAdapter(List<FaseItem> fases) {
        this(fases, null);
    }

    public FaseAdapter(List<FaseItem> fases, OnEstratagemaClickListener listener) {
        this.fases = fases;
        this.listener = listener;
    }

    public void actualizarFases(List<FaseItem> nuevasFases) {
        this.fases = nuevasFases;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public FaseViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_fase, parent, false);
        return new FaseViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull FaseViewHolder holder, int position) {
        FaseItem item = fases.get(position);
        Context ctx = holder.itemView.getContext();

        holder.tvTitulo.setText(item.titulo);
        holder.tvResumen.setText(item.numHabilidades + " hab | " + item.numEstratagemas + " est");
        holder.tvDesc.setText(item.descripcion);
        holder.tvHabilidades.setText(item.textoHabilidades);

        // Renderizar estratagemas individuales pulsables
        holder.llContenedorEstratagemas.removeAllViews();
        if (item.estratagemas.isEmpty()) {
            TextView tvVacio = new TextView(ctx);
            tvVacio.setText("Ninguna estratagema disponible.");
            tvVacio.setTextColor(ContextCompat.getColor(ctx, R.color.text_secondary));
            tvVacio.setTextSize(14f);
            holder.llContenedorEstratagemas.addView(tvVacio);
        } else {
            float density = ctx.getResources().getDisplayMetrics().density;
            int pad = (int) (10 * density);
            int margin = (int) (8 * density);

            for (EstratagemaFase est : item.estratagemas) {
                LinearLayout card = new LinearLayout(ctx);
                card.setOrientation(LinearLayout.VERTICAL);
                card.setBackgroundColor(ContextCompat.getColor(ctx, R.color.bg_input));
                card.setPadding(pad, pad, pad, pad);

                LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT);
                cardParams.setMargins(0, 0, 0, margin);
                card.setLayoutParams(cardParams);

                // Fila superior: Nombre + Etiqueta de CP
                LinearLayout topRow = new LinearLayout(ctx);
                topRow.setOrientation(LinearLayout.HORIZONTAL);
                topRow.setGravity(Gravity.CENTER_VERTICAL);

                TextView tvNombre = new TextView(ctx);
                tvNombre.setText(est.nombre);
                tvNombre.setTextColor(ContextCompat.getColor(ctx, R.color.text_primary));
                tvNombre.setTypeface(null, Typeface.BOLD);
                tvNombre.setTextSize(14f);
                tvNombre.setLayoutParams(new LinearLayout.LayoutParams(
                        0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

                TextView tvBadgeCp = new TextView(ctx);
                tvBadgeCp.setText("-" + est.costeCp + " CP");
                tvBadgeCp.setTextColor(ContextCompat.getColor(ctx, R.color.text_primary));
                tvBadgeCp.setBackgroundColor(ContextCompat.getColor(ctx, R.color.accent_primary));
                tvBadgeCp.setTypeface(null, Typeface.BOLD);
                tvBadgeCp.setTextSize(12f);
                tvBadgeCp.setPadding((int) (8 * density), (int) (3 * density), (int) (8 * density), (int) (3 * density));

                topRow.addView(tvNombre);
                topRow.addView(tvBadgeCp);

                // Quién la usa
                TextView tvQuien = new TextView(ctx);
                tvQuien.setText("Quién: " + est.quienUsa);
                tvQuien.setTextColor(ContextCompat.getColor(ctx, R.color.accent_secondary));
                tvQuien.setTextSize(12f);
                tvQuien.setPadding(0, (int) (4 * density), 0, (int) (2 * density));

                // Descripción
                TextView tvDescEst = new TextView(ctx);
                tvDescEst.setText(est.descripcion);
                tvDescEst.setTextColor(ContextCompat.getColor(ctx, R.color.text_secondary));
                tvDescEst.setTextSize(13f);

                card.addView(topRow);
                card.addView(tvQuien);
                card.addView(tvDescEst);

                card.setOnClickListener(v -> {
                    if (listener != null) {
                        listener.onEstratagemaClick(est);
                    }
                });

                holder.llContenedorEstratagemas.addView(card);
            }
        }

        holder.layoutContenido.setVisibility(item.expandida ? View.VISIBLE : View.GONE);

        holder.layoutCabecera.setOnClickListener(v -> {
            item.expandida = !item.expandida;
            notifyItemChanged(holder.getAdapterPosition());
        });
    }

    @Override
    public int getItemCount() {
        return fases.size();
    }

    static class FaseViewHolder extends RecyclerView.ViewHolder {
        LinearLayout layoutCabecera, layoutContenido, llContenedorEstratagemas;
        TextView tvTitulo, tvResumen, tvDesc, tvHabilidades;

        FaseViewHolder(@NonNull View itemView) {
            super(itemView);
            layoutCabecera = itemView.findViewById(R.id.layoutCabeceraFase);
            layoutContenido = itemView.findViewById(R.id.layoutContenidoFase);
            tvTitulo = itemView.findViewById(R.id.tvTituloFase);
            tvResumen = itemView.findViewById(R.id.tvResumenFase);
            tvDesc = itemView.findViewById(R.id.tvDescFase);
            tvHabilidades = itemView.findViewById(R.id.tvHabilidadesFase);
            llContenedorEstratagemas = itemView.findViewById(R.id.llContenedorEstratagemas);
        }
    }
}