package com.example.wahacopilot;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.wahacopilot.DBHelper;
import com.example.wahacopilot.Arma;
import com.example.wahacopilot.FaseTurno;
import com.example.wahacopilot.Habilidad;
import com.example.wahacopilot.Tropa;

import java.util.ArrayList;
import java.util.List;

public class EditarTropaActivity extends AppCompatActivity {

    private DBHelper dbHelper;
    private long idEjercito;
    private long idTropa = 0; // 0 = nueva tropa

    private EditText etNombre, etPuntos, etM, etT, etSv, etW, etLd, etOc, etValorInvu, etKeywords;
    private CheckBox cbTieneInvu;
    private LinearLayout contenedorArmas, contenedorHabilidades;

    private final List<Arma> listaArmas = new ArrayList<>();
    private final List<Habilidad> listaHabilidades = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_editar_tropa);

        dbHelper = new DBHelper(this);
        idEjercito = getIntent().getLongExtra("id_ejercito", -1);
        idTropa = getIntent().getLongExtra("id_tropa", 0);

        etNombre = findViewById(R.id.etNombreTropa);
        etPuntos = findViewById(R.id.etPuntosTropa);
        etM = findViewById(R.id.etM);
        etT = findViewById(R.id.etT);
        etSv = findViewById(R.id.etSv);
        etW = findViewById(R.id.etW);
        etLd = findViewById(R.id.etLd);
        etOc = findViewById(R.id.etOc);
        cbTieneInvu = findViewById(R.id.cbTieneInvu);
        etValorInvu = findViewById(R.id.etValorInvu);
        etKeywords = findViewById(R.id.etKeywords);
        contenedorArmas = findViewById(R.id.contenedorArmas);
        contenedorHabilidades = findViewById(R.id.contenedorHabilidades);

        Button btnAnadirArma = findViewById(R.id.btnAnadirArma);
        Button btnAnadirHabilidad = findViewById(R.id.btnAnadirHabilidad);
        Button btnGuardar = findViewById(R.id.btnGuardarTropa);

        cbTieneInvu.setOnCheckedChangeListener((btn, isChecked) ->
                etValorInvu.setVisibility(isChecked ? View.VISIBLE : View.GONE));

        btnAnadirArma.setOnClickListener(v -> mostrarDialogoArma());
        btnAnadirHabilidad.setOnClickListener(v -> mostrarDialogoHabilidad());
        btnGuardar.setOnClickListener(v -> guardarTropa());

        if (idTropa > 0) {
            cargarDatosTropa();
        }
    }

    private void cargarDatosTropa() {
        List<Tropa> tropas = dbHelper.obtenerTropasPorEjercito(idEjercito);
        for (Tropa t : tropas) {
            if (t.getId() == idTropa) {
                etNombre.setText(t.getNombre());
                etPuntos.setText(String.valueOf(t.getPuntos()));
                etM.setText(t.getM());
                etT.setText(t.getT());
                etSv.setText(t.getSv());
                etW.setText(t.getW());
                etLd.setText(t.getLd());
                etOc.setText(t.getOc());
                cbTieneInvu.setChecked(t.isTieneInvu());
                etValorInvu.setText(t.getValorInvu());
                etKeywords.setText(t.getKeywords());

                listaArmas.addAll(t.getArmas());
                listaHabilidades.addAll(t.getHabilidades());
                refrescarArmasUI();
                refrescarHabilidadesUI();
                break;
            }
        }
    }

    private void mostrarDialogoArma() {
        View view = getLayoutInflater().inflate(R.layout.dialog_arma, null);
        RadioButton rbDistancia = view.findViewById(R.id.rbDistancia);
        EditText etNombreA = view.findViewById(R.id.etNombreArma);
        EditText etAlcance = view.findViewById(R.id.etAlcance);
        EditText etA = view.findViewById(R.id.etA);
        EditText etBsWs = view.findViewById(R.id.etBsWs);
        EditText etS = view.findViewById(R.id.etS);
        EditText etAp = view.findViewById(R.id.etAp);
        EditText etD = view.findViewById(R.id.etD);
        EditText etKw = view.findViewById(R.id.etKeywordsArma);

        new AlertDialog.Builder(this)
                .setTitle("Añadir Arma")
                .setView(view)
                .setPositiveButton("Añadir", (d, w) -> {
                    String nombre = etNombreA.getText().toString().trim();
                    if (nombre.isEmpty()) return;

                    int tipo = rbDistancia.isChecked() ? DBHelper.ARMA_DISTANCIA : DBHelper.ARMA_MELE;
                    Arma arma = new Arma(0, idTropa, nombre, tipo,
                            etAlcance.getText().toString().trim(),
                            etA.getText().toString().trim(),
                            etBsWs.getText().toString().trim(),
                            etS.getText().toString().trim(),
                            etAp.getText().toString().trim(),
                            etD.getText().toString().trim(),
                            etKw.getText().toString().trim());
                    listaArmas.add(arma);
                    refrescarArmasUI();
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void mostrarDialogoHabilidad() {
        View view = getLayoutInflater().inflate(R.layout.dialog_habilidad, null);
        EditText etNombreH = view.findViewById(R.id.etNombreHab);
        EditText etDescH = view.findViewById(R.id.etDescHab);
        RadioButton rbPropio = view.findViewById(R.id.rbPropio);
        RadioButton rbRival = view.findViewById(R.id.rbRival);

        CheckBox[] cbs = {
                view.findViewById(R.id.cbFaseInicio),
                view.findViewById(R.id.cbFaseComando),
                view.findViewById(R.id.cbFaseMovimiento),
                view.findViewById(R.id.cbFaseDisparo),
                view.findViewById(R.id.cbFaseCarga),
                view.findViewById(R.id.cbFasePelea),
                view.findViewById(R.id.cbFaseFin)
        };
        int[] fasesIds = {
                DBHelper.FASE_INICIO, DBHelper.FASE_COMANDO, DBHelper.FASE_MOVIMIENTO,
                DBHelper.FASE_DISPARO, DBHelper.FASE_CARGA, DBHelper.FASE_PELEA, DBHelper.FASE_FIN
        };

        new AlertDialog.Builder(this)
                .setTitle("Añadir Habilidad")
                .setView(view)
                .setPositiveButton("Añadir", (d, w) -> {
                    String nombre = etNombreH.getText().toString().trim();
                    if (nombre.isEmpty()) return;

                    int turno = rbPropio.isChecked() ? DBHelper.TURNO_PROPIO
                            : (rbRival.isChecked() ? DBHelper.TURNO_RIVAL : DBHelper.TURNO_AMBOS);

                    Habilidad hab = new Habilidad(0, idTropa, nombre, etDescH.getText().toString().trim());
                    for (int i = 0; i < cbs.length; i++) {
                        if (cbs[i].isChecked()) {
                            hab.getFases().add(new FaseTurno(fasesIds[i], turno));
                        }
                    }
                    listaHabilidades.add(hab);
                    refrescarHabilidadesUI();
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void refrescarArmasUI() {
        contenedorArmas.removeAllViews();
        for (int i = 0; i < listaArmas.size(); i++) {
            Arma a = listaArmas.get(i);
            int index = i;
            String tipoStr = (a.getTipo() == DBHelper.ARMA_DISTANCIA) ? "[Dist]" : "[Melé]";
            agregarFilaEliminable(contenedorArmas, tipoStr + " " + a.getNombre() + " (A:" + a.getA() + " S:" + a.getS() + ")", () -> {
                listaArmas.remove(index);
                refrescarArmasUI();
            });
        }
    }

    private void refrescarHabilidadesUI() {
        contenedorHabilidades.removeAllViews();
        for (int i = 0; i < listaHabilidades.size(); i++) {
            Habilidad h = listaHabilidades.get(i);
            int index = i;
            agregarFilaEliminable(contenedorHabilidades, h.getNombre() + " (" + h.getFases().size() + " fases)", () -> {
                listaHabilidades.remove(index);
                refrescarHabilidadesUI();
            });
        }
    }

    private void agregarFilaEliminable(LinearLayout contenedor, String texto, Runnable onEliminar) {
        LinearLayout fila = new LinearLayout(this);
        fila.setOrientation(LinearLayout.HORIZONTAL);
        fila.setBackgroundColor(getColor(R.color.bg_card));
        fila.setPadding(16, 12, 16, 12);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        params.bottomMargin = 8;
        fila.setLayoutParams(params);

        TextView tv = new TextView(this);
        tv.setText(texto);
        tv.setTextColor(getColor(R.color.text_secondary));
        tv.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

        Button btnX = new Button(this);
        btnX.setText("X");
        btnX.setOnClickListener(v -> onEliminar.run());

        fila.addView(tv);
        fila.addView(btnX);
        contenedor.addView(fila);
    }

    private void guardarTropa() {
        String nombre = etNombre.getText().toString().trim();
        if (nombre.isEmpty()) {
            Toast.makeText(this, "Ponle un nombre a la tropa", Toast.LENGTH_SHORT).show();
            return;
        }

        int puntos = 0;
        try {
            puntos = Integer.parseInt(etPuntos.getText().toString().trim());
        } catch (NumberFormatException ignored) {}

        Tropa tropa = new Tropa();
        tropa.setId(idTropa);
        tropa.setIdEjercito(idEjercito);
        tropa.setNombre(nombre);
        tropa.setPuntos(puntos);
        tropa.setM(etM.getText().toString().trim());
        tropa.setT(etT.getText().toString().trim());
        tropa.setSv(etSv.getText().toString().trim());
        tropa.setW(etW.getText().toString().trim());
        tropa.setLd(etLd.getText().toString().trim());
        tropa.setOc(etOc.getText().toString().trim());
        tropa.setTieneInvu(cbTieneInvu.isChecked());
        tropa.setValorInvu(etValorInvu.getText().toString().trim());
        tropa.setKeywords(etKeywords.getText().toString().trim());
        tropa.setArmas(listaArmas);
        tropa.setHabilidades(listaHabilidades);

        dbHelper.guardarTropaCompleta(tropa);
        Toast.makeText(this, "Tropa guardada", Toast.LENGTH_SHORT).show();
        finish();
    }
}