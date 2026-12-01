package com.example.wahacopilot;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.wahacopilot.R;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class CoreAdapter extends RecyclerView.Adapter<CoreAdapter.CoreViewHolder> {

    public static class ReglaCore {
        public String titulo;
        public String categoria;
        public String descripcion;
        public boolean expandida = false;

        public ReglaCore(String titulo, String categoria, String descripcion) {
            this.titulo = titulo;
            this.categoria = categoria;
            this.descripcion = descripcion;
        }
    }

    private final List<ReglaCore> listaOriginal;
    private List<ReglaCore> listaFiltrada;
    private String textoBusqueda = "";
    private String categoriaSeleccionada = "TODAS";

    public CoreAdapter(List<ReglaCore> lista) {
        this.listaOriginal = new ArrayList<>(lista);
        // Ordenar alfabéticamente por título (sin importar mayúsculas/minúsculas)
        Collections.sort(this.listaOriginal, (r1, r2) ->
                r1.titulo.compareToIgnoreCase(r2.titulo));
        this.listaFiltrada = new ArrayList<>(this.listaOriginal);
    }

    public void filtrarTexto(String texto) {
        this.textoBusqueda = texto.toLowerCase().trim();
        aplicarFiltros();
    }

    public void filtrarCategoria(String categoria) {
        this.categoriaSeleccionada = categoria;
        aplicarFiltros();
    }

    private void aplicarFiltros() {
        List<ReglaCore> temp = new ArrayList<>();
        for (ReglaCore r : listaOriginal) {
            boolean coincideCategoria = categoriaSeleccionada.equalsIgnoreCase("TODAS")
                    || r.categoria.equalsIgnoreCase(categoriaSeleccionada);

            boolean coincideTexto = textoBusqueda.isEmpty()
                    || r.titulo.toLowerCase().contains(textoBusqueda)
                    || r.descripcion.toLowerCase().contains(textoBusqueda);

            if (coincideCategoria && coincideTexto) {
                temp.add(r);
            }
        }
        listaFiltrada = temp;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public CoreViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_core, parent, false);
        return new CoreViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CoreViewHolder holder, int position) {
        ReglaCore item = listaFiltrada.get(position);

        holder.tvTitulo.setText(item.titulo);
        holder.tvCategoria.setText(item.categoria);
        holder.tvDesc.setText(item.descripcion);
        holder.tvDesc.setVisibility(item.expandida ? View.VISIBLE : View.GONE);

        holder.layoutCabecera.setOnClickListener(v -> {
            item.expandida = !item.expandida;
            notifyItemChanged(holder.getAdapterPosition());
        });
    }

    @Override
    public int getItemCount() {
        return listaFiltrada.size();
    }

    static class CoreViewHolder extends RecyclerView.ViewHolder {
        LinearLayout layoutCabecera;
        TextView tvTitulo, tvCategoria, tvDesc;

        CoreViewHolder(@NonNull View itemView) {
            super(itemView);
            layoutCabecera = itemView.findViewById(R.id.layoutCabeceraCore);
            tvTitulo = itemView.findViewById(R.id.tvTituloCore);
            tvCategoria = itemView.findViewById(R.id.tvCategoriaCore);
            tvDesc = itemView.findViewById(R.id.tvDescCore);
        }
    }
}