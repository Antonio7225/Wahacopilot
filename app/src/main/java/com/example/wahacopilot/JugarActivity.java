package com.example.wahacopilot;

import android.app.AlertDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.os.Bundle;
import android.view.View;
import android.view.WindowManager;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class JugarActivity extends AppCompatActivity {

    private DBHelper dbHelper;
    private Spinner spinnerEjercitos;
    private TextView tvRonda, tvCp, tvVpPropio, tvVpRival;
    private Button btnCambiarModo;
    private FaseAdapter adapter;

    private List<Ejercito> listaEjercitos = new ArrayList<>();
    private long idEjercitoSeleccionado = -1;

    private int turnoActual = 1; // 1 a 5
    private int cpActual = 0;
    private int modoActual = DBHelper.TURNO_PROPIO;
    private int vpPropio = 0;
    private int vpRival = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_jugar);

        // Mantener pantalla encendida durante la partida
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);

        dbHelper = new DBHelper(this);
        spinnerEjercitos = findViewById(R.id.spinnerEjercitoJugar);
        tvRonda = findViewById(R.id.tvRonda);
        tvCp = findViewById(R.id.tvCp);
        tvVpPropio = findViewById(R.id.tvVpPropio);
        tvVpRival = findViewById(R.id.tvVpRival);
        btnCambiarModo = findViewById(R.id.btnCambiarModo);

        Button btnReset = findViewById(R.id.btnResetPartida);
        Button btnMenosCp = findViewById(R.id.btnMenosCp);
        Button btnMasCp = findViewById(R.id.btnMasCp);
        Button btnPasarTurno = findViewById(R.id.btnPasarTurno);
        Button btnBajas = findViewById(R.id.btnBajas);
        RecyclerView rvFases = findViewById(R.id.rvFases);

        rvFases.setLayoutManager(new LinearLayoutManager(this));
        adapter = new FaseAdapter(new ArrayList<>(), est -> confirmarUsoEstratagema(est));
        rvFases.setAdapter(adapter);

        // Cargar estado guardado ANTES de pintar los contadores en pantalla
        cargarEstadoPartida();
        actualizarContadoresUI();

        cargarEjercitos();

        spinnerEjercitos.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                idEjercitoSeleccionado = listaEjercitos.get(position).getId();
                recargarFases();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                idEjercitoSeleccionado = -1;
            }
        });

        btnMasCp.setOnClickListener(v -> {
            cpActual++;
            actualizarContadoresUI();
        });

        btnMenosCp.setOnClickListener(v -> {
            if (cpActual > 0) {
                cpActual--;
                actualizarContadoresUI();
            }
        });

        findViewById(R.id.btnMenosVpPropio).setOnClickListener(v -> {
            if (vpPropio > 0) {
                vpPropio--;
                actualizarContadoresUI();
            }
        });

        findViewById(R.id.btnMasVpPropio).setOnClickListener(v -> {
            vpPropio++;
            actualizarContadoresUI();
        });

        findViewById(R.id.btnMenosVpRival).setOnClickListener(v -> {
            if (vpRival > 0) {
                vpRival--;
                actualizarContadoresUI();
            }
        });

        findViewById(R.id.btnMasVpRival).setOnClickListener(v -> {
            vpRival++;
            actualizarContadoresUI();
        });

        btnCambiarModo.setOnClickListener(v -> {
            modoActual = (modoActual == DBHelper.TURNO_PROPIO)
                    ? DBHelper.TURNO_RIVAL
                    : DBHelper.TURNO_PROPIO;
            actualizarContadoresUI();
            recargarFases();
        });

        btnPasarTurno.setOnClickListener(v -> {
            cpActual++; // +1 CP automático al pasar turno
            if (modoActual == DBHelper.TURNO_PROPIO) {
                modoActual = DBHelper.TURNO_RIVAL;
            } else {
                modoActual = DBHelper.TURNO_PROPIO;
                turnoActual++;
            }
            actualizarContadoresUI();
            recargarFases();
        });

        btnReset.setOnClickListener(v -> {
            if (idEjercitoSeleccionado == -1) return;
            new AlertDialog.Builder(this)
                    .setTitle("Reiniciar partida")
                    .setMessage("Se reiniciarán el turno, los CP, los VP y todas las tropas volverán a estar vivas.")
                    .setPositiveButton("Reiniciar", (d, w) -> {
                        dbHelper.resetearPartida(idEjercitoSeleccionado);
                        turnoActual = 1;
                        cpActual = 0;
                        vpPropio = 0;
                        vpRival = 0;
                        modoActual = DBHelper.TURNO_PROPIO;
                        actualizarContadoresUI();
                        recargarFases();
                    })
                    .setNegativeButton("Cancelar", null)
                    .show();
        });

        btnBajas.setOnClickListener(v -> mostrarDialogoBajas());

        // Botones de acceso rápido
        findViewById(R.id.btnIrEjercito).setOnClickListener(v ->
                startActivity(new Intent(JugarActivity.this, EjercitoActivity.class)));

        findViewById(R.id.btnIrEstratagemas).setOnClickListener(v ->
                startActivity(new Intent(JugarActivity.this, EstratagemasActivity.class)));

        findViewById(R.id.btnIrCore).setOnClickListener(v ->
                startActivity(new Intent(JugarActivity.this, CoreActivity.class)));
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (idEjercitoSeleccionado != -1) {
            recargarFases();
        }
    }

    private void actualizarContadoresUI() {
        tvRonda.setText("Turno: " + turnoActual);
        tvCp.setText(cpActual + " CP");
        tvVpPropio.setText("VP: " + vpPropio);
        tvVpRival.setText("Rival: " + vpRival);
        btnCambiarModo.setText(modoActual == DBHelper.TURNO_PROPIO ? "Modo: PROPIO" : "Modo: RIVAL");
        guardarEstadoPartida();
    }

    private void guardarEstadoPartida() {
        SharedPreferences prefs = getSharedPreferences("waha_partida", MODE_PRIVATE);
        prefs.edit()
                .putInt("turno", turnoActual)
                .putInt("cp", cpActual)
                .putInt("modo", modoActual)
                .putInt("vp_propio", vpPropio)
                .putInt("vp_rival", vpRival)
                .apply();
    }

    private void cargarEstadoPartida() {
        SharedPreferences prefs = getSharedPreferences("waha_partida", MODE_PRIVATE);
        turnoActual = prefs.getInt("turno", 1);
        cpActual = prefs.getInt("cp", 0);
        modoActual = prefs.getInt("modo", DBHelper.TURNO_PROPIO);
        vpPropio = prefs.getInt("vp_propio", 0);
        vpRival = prefs.getInt("vp_rival", 0);
    }

    private void cargarEjercitos() {
        listaEjercitos = dbHelper.obtenerEjercitos();
        ArrayAdapter<Ejercito> spinnerAdapter = new ArrayAdapter<>(
                this, R.layout.item_spinner, listaEjercitos);
        spinnerAdapter.setDropDownViewResource(R.layout.item_spinner);
        spinnerEjercitos.setAdapter(spinnerAdapter);

        if (listaEjercitos.isEmpty()) {
            Toast.makeText(this, "Crea un ejército primero en la pantalla Ejército", Toast.LENGTH_LONG).show();
        }
    }

    private void recargarFases() {
        List<FaseAdapter.FaseItem> fases = crearFasesBase();

        if (idEjercitoSeleccionado != -1) {
            for (FaseAdapter.FaseItem fase : fases) {
                StringBuilder sbHab = new StringBuilder();
                int countHab = 0;

                // 1. Cargar reglas de facción / ejército
                Cursor cReglas = dbHelper.obtenerReglasEjercitoPorFase(idEjercitoSeleccionado, fase.idFase, modoActual);
                while (cReglas.moveToNext()) {
                    String nombreRegla = cReglas.getString(cReglas.getColumnIndexOrThrow("nombre"));
                    String descRegla = cReglas.getString(cReglas.getColumnIndexOrThrow("descripcion"));
                    sbHab.append("★ [FACCIÓN] ").append(nombreRegla)
                            .append(": ").append(descRegla).append("\n\n");
                    countHab++;
                }
                cReglas.close();

                // 2. Cargar habilidades de tropas VIVAS
                Cursor cHab = dbHelper.obtenerHabilidadesPorFase(idEjercitoSeleccionado, fase.idFase, modoActual);
                while (cHab.moveToNext()) {
                    String tropa = cHab.getString(cHab.getColumnIndexOrThrow("nombre_tropa"));
                    String hab = cHab.getString(cHab.getColumnIndexOrThrow("nombre_habilidad"));
                    String desc = cHab.getString(cHab.getColumnIndexOrThrow("descripcion"));
                    sbHab.append("• [").append(tropa).append("] ").append(hab)
                            .append(": ").append(desc).append("\n\n");
                    countHab++;
                }
                cHab.close();

                fase.numHabilidades = countHab;
                fase.textoHabilidades = (countHab > 0) ? sbHab.toString().trim() : "Ninguna habilidad activa.";

                // 3. Cargar estratagemas
                List<FaseAdapter.EstratagemaFase> listaEst = new ArrayList<>();
                Cursor cEst = dbHelper.obtenerEstratagemasPorFase(idEjercitoSeleccionado, fase.idFase, modoActual);
                while (cEst.moveToNext()) {
                    String nombre = cEst.getString(cEst.getColumnIndexOrThrow("nombre"));
                    int coste = cEst.getInt(cEst.getColumnIndexOrThrow("coste_cp"));
                    String quien = cEst.getString(cEst.getColumnIndexOrThrow("quien_usa"));
                    String desc = cEst.getString(cEst.getColumnIndexOrThrow("descripcion"));
                    listaEst.add(new FaseAdapter.EstratagemaFase(nombre, coste, quien, desc));
                }
                cEst.close();

                fase.estratagemas = listaEst;
                fase.numEstratagemas = listaEst.size();
            }
        }

        adapter.actualizarFases(fases);
    }

    private List<FaseAdapter.FaseItem> crearFasesBase() {
        List<FaseAdapter.FaseItem> lista = new ArrayList<>();
        lista.add(new FaseAdapter.FaseItem(DBHelper.FASE_INICIO, "Inicio de turno",
                "Resuelve habilidades que ocurran al inicio del turno o ronda de batalla."));
        lista.add(new FaseAdapter.FaseItem(DBHelper.FASE_COMANDO, "Fase de Comando",
                "Gana +1 CP, resuelve habilidades de comando y realiza chequeos de Battle-shock."));
        lista.add(new FaseAdapter.FaseItem(DBHelper.FASE_MOVIMIENTO, "Fase de Movimiento",
                "Mueve unidades y despliega reservas/refuerzos al final de la fase."));
        lista.add(new FaseAdapter.FaseItem(DBHelper.FASE_DISPARO, "Fase de Disparo",
                "Selecciona unidades elegibles y resuelve ataques con armas a distancia."));
        lista.add(new FaseAdapter.FaseItem(DBHelper.FASE_CARGA, "Fase de Carga",
                "Declara cargas a unidades enemigas y tira 2D6 para entrar en rango de combate."));
        lista.add(new FaseAdapter.FaseItem(DBHelper.FASE_PELEA, "Fase de Pelea",
                "Primero combaten unidades con 'Fights First' o que hayan cargado (en caso de empate empieza quien tiene el turno), luego combaten las unidades trabadas. Se van alternando los jugadores."));
        lista.add(new FaseAdapter.FaseItem(DBHelper.FASE_FIN, "Fin de turno",
                "Comprueba objetivos secundarios y resuelve efectos de fin de turno."));
        return lista;
    }

    private void mostrarDialogoBajas() {
        if (idEjercitoSeleccionado == -1) return;

        List<Tropa> tropas = dbHelper.obtenerTropasPorEjercito(idEjercitoSeleccionado);
        if (tropas.isEmpty()) {
            Toast.makeText(this, "No hay tropas en este ejército", Toast.LENGTH_SHORT).show();
            return;
        }

        String[] nombres = new String[tropas.size()];
        boolean[] destruidas = new boolean[tropas.size()];
        for (int i = 0; i < tropas.size(); i++) {
            nombres[i] = tropas.get(i).getNombre();
            destruidas[i] = tropas.get(i).isEstaDestruida();
        }

        new AlertDialog.Builder(this)
                .setTitle("Marcar tropas destruidas")
                .setMultiChoiceItems(nombres, destruidas, (dialog, which, isChecked) -> {
                    destruidas[which] = isChecked;
                    dbHelper.marcarTropaDestruida(tropas.get(which).getId(), isChecked);
                })
                .setPositiveButton("Aceptar", (d, w) -> recargarFases())
                .show();
    }

    private void confirmarUsoEstratagema(FaseAdapter.EstratagemaFase est) {
        if (cpActual < est.costeCp) {
            new AlertDialog.Builder(this)
                    .setTitle("CP insuficientes")
                    .setMessage("Tienes " + cpActual + " CP y \"" + est.nombre + "\" cuesta " + est.costeCp + " CP.\n\n¿Quieres usarla gratis (0 CP) por alguna habilidad de reducción de coste?")
                    .setPositiveButton("Usar (0 CP)", (d, w) ->
                            Toast.makeText(this, "Usada: " + est.nombre + " (0 CP)", Toast.LENGTH_SHORT).show())
                    .setNegativeButton("Cancelar", null)
                    .show();
            return;
        }

        new AlertDialog.Builder(this)
                .setTitle("Usar Estratagema")
                .setMessage("¿Gastar " + est.costeCp + " CP en \"" + est.nombre + "\"?")
                .setPositiveButton("Usar (-" + est.costeCp + " CP)", (d, w) -> {
                    cpActual -= est.costeCp;
                    actualizarContadoresUI();
                    Toast.makeText(this, "Usada: " + est.nombre + " (-" + est.costeCp + " CP)", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }
}