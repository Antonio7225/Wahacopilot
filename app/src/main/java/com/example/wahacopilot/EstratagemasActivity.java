package com.example.wahacopilot;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.wahacopilot.EstratagemaAdapter;
import com.example.wahacopilot.DBHelper;
import com.example.wahacopilot.Ejercito;
import com.example.wahacopilot.Estratagema;
import com.example.wahacopilot.FaseTurno;

import java.util.ArrayList;
import java.util.List;

public class EstratagemasActivity extends AppCompatActivity {

    private DBHelper dbHelper;
    private Spinner spinnerFiltro;
    private EstratagemaAdapter adapter;

    private final List<Ejercito> opcionesFiltro = new ArrayList<>();
    private Long idEjercitoSeleccionado = null; // null = Todas

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_estratagemas);

        dbHelper = new DBHelper(this);
        spinnerFiltro = findViewById(R.id.spinnerFiltroEjercito);
        RecyclerView rvEstratagemas = findViewById(R.id.rvEstratagemas);
        Button btnAnadir = findViewById(R.id.btnAnadirEstratagema);

        rvEstratagemas.setLayoutManager(new LinearLayoutManager(this));
        adapter = new EstratagemaAdapter(new ArrayList<>(), est ->
                new AlertDialog.Builder(this)
                        .setTitle("Borrar estratagema")
                        .setMessage("¿Seguro que quieres borrar " + est.getNombre() + "?")
                        .setPositiveButton("Borrar", (d, w) -> {
                            dbHelper.borrarEstratagema(est.getId());
                            cargarEstratagemas();
                        })
                        .setNegativeButton("Cancelar", null)
                        .show()
        );
        rvEstratagemas.setAdapter(adapter);

        cargarFiltroEjercitos();

        spinnerFiltro.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                Ejercito sel = opcionesFiltro.get(position);
                idEjercitoSeleccionado = (sel.getId() == -1) ? null : sel.getId();
                cargarEstratagemas();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        btnAnadir.setOnClickListener(v -> mostrarDialogoNuevaEstratagema());
    }

    private void cargarFiltroEjercitos() {
        opcionesFiltro.clear();
        opcionesFiltro.add(new Ejercito(-1, "Todas las estratagemas"));
        opcionesFiltro.addAll(dbHelper.obtenerEjercitos());

        ArrayAdapter<Ejercito> spinnerAdapter = new ArrayAdapter<>(
                this, R.layout.item_spinner, opcionesFiltro);
        spinnerAdapter.setDropDownViewResource(R.layout.item_spinner);
        spinnerFiltro.setAdapter(spinnerAdapter);
    }

    private void cargarEstratagemas() {
        List<Estratagema> lista = dbHelper.obtenerEstratagemas(idEjercitoSeleccionado);
        adapter.actualizarLista(lista);
    }

    private void mostrarDialogoNuevaEstratagema() {
        View view = getLayoutInflater().inflate(R.layout.dialog_estratagema, null);
        EditText etNombre = view.findViewById(R.id.etNombreEst);
        EditText etCoste = view.findViewById(R.id.etCosteCp);
        EditText etQuien = view.findViewById(R.id.etQuienUsa);
        EditText etDesc = view.findViewById(R.id.etDescEst);
        CheckBox cbGenerica = view.findViewById(R.id.cbEsGenerica);
        RadioButton rbPropio = view.findViewById(R.id.rbEstPropio);
        RadioButton rbRival = view.findViewById(R.id.rbEstRival);

        // Si está en "Todas", marcamos genérica por defecto
        if (idEjercitoSeleccionado == null) {
            cbGenerica.setChecked(true);
            cbGenerica.setEnabled(false);
        }

        CheckBox[] cbs = {
                view.findViewById(R.id.cbEstInicio),
                view.findViewById(R.id.cbEstComando),
                view.findViewById(R.id.cbEstMovimiento),
                view.findViewById(R.id.cbEstDisparo),
                view.findViewById(R.id.cbEstCarga),
                view.findViewById(R.id.cbEstPelea),
                view.findViewById(R.id.cbEstFin)
        };
        int[] fasesIds = {
                DBHelper.FASE_INICIO, DBHelper.FASE_COMANDO, DBHelper.FASE_MOVIMIENTO,
                DBHelper.FASE_DISPARO, DBHelper.FASE_CARGA, DBHelper.FASE_PELEA, DBHelper.FASE_FIN
        };

        new AlertDialog.Builder(this)
                .setTitle("Nueva Estratagema")
                .setView(view)
                .setPositiveButton("Guardar", (d, w) -> {
                    String nombre = etNombre.getText().toString().trim();
                    if (nombre.isEmpty()) {
                        Toast.makeText(this, "Ponle un nombre", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    int coste = 1;
                    try {
                        coste = Integer.parseInt(etCoste.getText().toString().trim());
                    } catch (NumberFormatException ignored) {}

                    int turno = rbPropio.isChecked() ? DBHelper.TURNO_PROPIO
                            : (rbRival.isChecked() ? DBHelper.TURNO_RIVAL : DBHelper.TURNO_AMBOS);

                    Long idEj = cbGenerica.isChecked() ? null : idEjercitoSeleccionado;
                    Estratagema est = new Estratagema(0, idEj, nombre, coste,
                            etQuien.getText().toString().trim(),
                            etDesc.getText().toString().trim());

                    for (int i = 0; i < cbs.length; i++) {
                        if (cbs[i].isChecked()) {
                            est.getFases().add(new FaseTurno(fasesIds[i], turno));
                        }
                    }

                    dbHelper.guardarEstratagema(est);
                    cargarEstratagemas();
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }
}