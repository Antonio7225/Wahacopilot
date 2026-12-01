package com.example.wahacopilot;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.wahacopilot.TropaAdapter;
import com.example.wahacopilot.DBHelper;
import com.example.wahacopilot.Ejercito;
import com.example.wahacopilot.FaseTurno;
import com.example.wahacopilot.Habilidad;
import com.example.wahacopilot.Tropa;

import java.util.ArrayList;
import java.util.List;

import android.graphics.Typeface;
import android.view.Gravity;
import android.widget.LinearLayout;
import androidx.core.content.ContextCompat;

import android.content.ClipData;
import android.content.ClipboardManager;

public class EjercitoActivity extends AppCompatActivity {

    private DBHelper dbHelper;
    private Spinner spinnerEjercitos;
    private RecyclerView rvTropas;
    private TextView tvPuntosTotales;
    private TropaAdapter adapter;

    private List<Ejercito> listaEjercitos = new ArrayList<>();
    private long idEjercitoSeleccionado = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ejercito);

        dbHelper = new DBHelper(this);
        spinnerEjercitos = findViewById(R.id.spinnerEjercitos);
        rvTropas = findViewById(R.id.rvTropas);
        tvPuntosTotales = findViewById(R.id.tvPuntosTotales);
        Button btnNuevoEjercito = findViewById(R.id.btnNuevoEjercito);
        Button btnBorrarEjercito = findViewById(R.id.btnBorrarEjercito);
        Button btnAnadirTropa = findViewById(R.id.btnAnadirTropa);

        rvTropas.setLayoutManager(new LinearLayoutManager(this));
        adapter = new TropaAdapter(new ArrayList<>(), new TropaAdapter.OnTropaListener() {
            @Override
            public void onEditarClick(Tropa tropa) {
                Intent intent = new Intent(EjercitoActivity.this, EditarTropaActivity.class);
                intent.putExtra("id_ejercito", idEjercitoSeleccionado);
                intent.putExtra("id_tropa", tropa.getId());
                startActivity(intent);
            }

            @Override
            public void onBorrarClick(Tropa tropa) {
                new AlertDialog.Builder(EjercitoActivity.this)
                        .setTitle("Borrar tropa")
                        .setMessage("¿Seguro que quieres borrar " + tropa.getNombre() + "?")
                        .setPositiveButton("Borrar", (d, w) -> {
                            dbHelper.borrarTropa(tropa.getId());
                            cargarTropas();
                        })
                        .setNegativeButton("Cancelar", null)
                        .show();
            }
        });
        rvTropas.setAdapter(adapter);

        spinnerEjercitos.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                idEjercitoSeleccionado = listaEjercitos.get(position).getId();
                cargarTropas();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                idEjercitoSeleccionado = -1;
            }
        });

        btnNuevoEjercito.setOnClickListener(v -> mostrarDialogoNuevoEjercito());

        btnBorrarEjercito.setOnClickListener(v -> {
            if (idEjercitoSeleccionado == -1) return;
            new AlertDialog.Builder(this)
                    .setTitle("Borrar ejército")
                    .setMessage("Se borrará este ejército y todas sus tropas.")
                    .setPositiveButton("Borrar", (d, w) -> {
                        dbHelper.borrarEjercito(idEjercitoSeleccionado);
                        cargarEjercitos();
                    })
                    .setNegativeButton("Cancelar", null)
                    .show();
        });

        btnAnadirTropa.setOnClickListener(v -> {
            if (idEjercitoSeleccionado == -1) {
                Toast.makeText(this, "Crea un ejército primero (+)", Toast.LENGTH_SHORT).show();
                return;
            }
            Intent intent = new Intent(EjercitoActivity.this, EditarTropaActivity.class);
            intent.putExtra("id_ejercito", idEjercitoSeleccionado);
            startActivity(intent);
        });

        Button btnReglasEjercito = findViewById(R.id.btnReglasEjercito);
        btnReglasEjercito.setOnClickListener(v -> {
            if (idEjercitoSeleccionado == -1) {
                Toast.makeText(this, "Crea un ejército primero (+)", Toast.LENGTH_SHORT).show();
                return;
            }
            mostrarDialogoReglasEjercito();
        });

        Button btnBackup = findViewById(R.id.btnBackup);
        btnBackup.setOnClickListener(v -> mostrarDialogoBackup());
    }

    @Override
    protected void onResume() {
        super.onResume();
        cargarEjercitos();
    }

    private void cargarEjercitos() {
        listaEjercitos = dbHelper.obtenerEjercitos();
        ArrayAdapter<Ejercito> spinnerAdapter = new ArrayAdapter<>(
                this, R.layout.item_spinner, listaEjercitos);
        spinnerAdapter.setDropDownViewResource(R.layout.item_spinner);
        spinnerEjercitos.setAdapter(spinnerAdapter);

        if (listaEjercitos.isEmpty()) {
            idEjercitoSeleccionado = -1;
            adapter.actualizarLista(new ArrayList<>());
            tvPuntosTotales.setText("Puntos: 0");
        } else {
            idEjercitoSeleccionado = listaEjercitos.get(0).getId();
            cargarTropas();
        }
    }

    private void cargarTropas() {
        if (idEjercitoSeleccionado == -1) return;
        List<Tropa> tropas = dbHelper.obtenerTropasPorEjercito(idEjercitoSeleccionado);
        adapter.actualizarLista(tropas);
        int total = dbHelper.obtenerPuntosTotales(idEjercitoSeleccionado);
        tvPuntosTotales.setText("Puntos: " + total);
    }

    private void mostrarDialogoNuevoEjercito() {
        EditText input = new EditText(this);
        input.setHint("Nombre del ejército (ej: Marines del Caos)");

        new AlertDialog.Builder(this)
                .setTitle("Nuevo Ejército")
                .setView(input)
                .setPositiveButton("Crear", (d, w) -> {
                    String nombre = input.getText().toString().trim();
                    if (!nombre.isEmpty()) {
                        dbHelper.insertarEjercito(nombre);
                        cargarEjercitos();
                    }
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void mostrarDialogoReglasEjercito() {
        View view = getLayoutInflater().inflate(R.layout.dialog_reglas_ejercito, null);
        TextView tvSinReglas = view.findViewById(R.id.tvSinReglas);
        LinearLayout llContenedor = view.findViewById(R.id.llContenedorReglas);
        Button btnCerrar = view.findViewById(R.id.btnCerrarReglas);
        Button btnNueva = view.findViewById(R.id.btnNuevaRegla);

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setView(view)
                .create();

        List<Habilidad> reglas = dbHelper.obtenerReglasEjercito(idEjercitoSeleccionado);

        if (reglas.isEmpty()) {
            tvSinReglas.setVisibility(View.VISIBLE);
        } else {
            tvSinReglas.setVisibility(View.GONE);
            int pad = (int) (10 * getResources().getDisplayMetrics().density);
            int margin = (int) (8 * getResources().getDisplayMetrics().density);
            int btnSize = (int) (36 * getResources().getDisplayMetrics().density);

            for (Habilidad regla : reglas) {
                LinearLayout card = new LinearLayout(this);
                card.setOrientation(LinearLayout.HORIZONTAL);
                card.setGravity(Gravity.CENTER_VERTICAL);
                card.setBackgroundColor(ContextCompat.getColor(this, R.color.bg_input));
                card.setPadding(pad, pad, pad, pad);

                LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT);
                cardParams.setMargins(0, 0, 0, margin);
                card.setLayoutParams(cardParams);

                // Textos (Título + Descripción)
                LinearLayout textCol = new LinearLayout(this);
                textCol.setOrientation(LinearLayout.VERTICAL);
                LinearLayout.LayoutParams textParams = new LinearLayout.LayoutParams(
                        0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
                textParams.setMargins(0, 0, margin, 0);
                textCol.setLayoutParams(textParams);

                TextView tvNombre = new TextView(this);
                tvNombre.setText("★ " + regla.getNombre());
                tvNombre.setTextColor(ContextCompat.getColor(this, R.color.text_primary));
                tvNombre.setTypeface(null, Typeface.BOLD);
                tvNombre.setTextSize(15f);

                TextView tvDesc = new TextView(this);
                tvDesc.setText(regla.getDescripcion());
                tvDesc.setTextColor(ContextCompat.getColor(this, R.color.text_secondary));
                tvDesc.setTextSize(13f);

                textCol.addView(tvNombre);
                if (regla.getDescripcion() != null && !regla.getDescripcion().isEmpty()) {
                    textCol.addView(tvDesc);
                }

                // Botón rojo explícito para borrar
                Button btnBorrar = new Button(this);
                btnBorrar.setText("✕");
                btnBorrar.setTextColor(ContextCompat.getColor(this, R.color.text_primary));
                btnBorrar.setBackgroundColor(ContextCompat.getColor(this, R.color.btn_danger));
                btnBorrar.setPadding(0, 0, 0, 0);
                btnBorrar.setLayoutParams(new LinearLayout.LayoutParams(btnSize, btnSize));

                btnBorrar.setOnClickListener(v -> {
                    new AlertDialog.Builder(this)
                            .setTitle("Borrar regla")
                            .setMessage("¿Seguro que quieres borrar \"" + regla.getNombre() + "\"?")
                            .setPositiveButton("Borrar", (d2, w2) -> {
                                dbHelper.borrarReglaEjercito(regla.getId());
                                dialog.dismiss();
                                mostrarDialogoReglasEjercito();
                            })
                            .setNegativeButton("Cancelar", null)
                            .show();
                });

                card.addView(textCol);
                card.addView(btnBorrar);
                llContenedor.addView(card);
            }
        }

        btnCerrar.setOnClickListener(v -> dialog.dismiss());
        btnNueva.setOnClickListener(v -> {
            dialog.dismiss();
            mostrarDialogoNuevaReglaEjercito();
        });

        dialog.show();
    }

    private void mostrarDialogoNuevaReglaEjercito() {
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
                .setTitle("Nueva Regla de Facción")
                .setView(view)
                .setPositiveButton("Guardar", (d, w) -> {
                    String nombre = etNombreH.getText().toString().trim();
                    if (nombre.isEmpty()) return;

                    int turno = rbPropio.isChecked() ? DBHelper.TURNO_PROPIO
                            : (rbRival.isChecked() ? DBHelper.TURNO_RIVAL : DBHelper.TURNO_AMBOS);

                    Habilidad regla = new Habilidad(0, idEjercitoSeleccionado, nombre,
                            etDescH.getText().toString().trim());
                    for (int i = 0; i < cbs.length; i++) {
                        if (cbs[i].isChecked()) {
                            regla.getFases().add(new FaseTurno(fasesIds[i], turno));
                        }
                    }
                    dbHelper.guardarReglaEjercito(idEjercitoSeleccionado, regla);
                    Toast.makeText(this, "Regla de facción guardada", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void mostrarDialogoBackup() {
        String[] opciones = {
                "Compartir ejército (WhatsApp / Telegram / Notas)",
                "Copiar ejército al portapapeles",
                "Importar ejército desde código"
        };

        new AlertDialog.Builder(this)
                .setTitle("Copia de Seguridad")
                .setItems(opciones, (dialog, which) -> {
                    if (which == 0 || which == 1) {
                        if (idEjercitoSeleccionado == -1) {
                            Toast.makeText(this, "Selecciona o crea un ejército primero", Toast.LENGTH_SHORT).show();
                            return;
                        }
                        try {
                            Ejercito actual = (Ejercito) spinnerEjercitos.getSelectedItem();
                            String json = BackupHelper.exportarEjercitoAJson(dbHelper, actual);

                            if (which == 0) {
                                Intent sendIntent = new Intent(Intent.ACTION_SEND);
                                sendIntent.setType("text/plain");
                                sendIntent.putExtra(Intent.EXTRA_SUBJECT, "WahaCopilot - " + actual.getNombre());
                                sendIntent.putExtra(Intent.EXTRA_TEXT, json);
                                startActivity(Intent.createChooser(sendIntent, "Exportar ejército"));
                            } else {
                                ClipboardManager clipboard = (ClipboardManager) getSystemService(CLIPBOARD_SERVICE);
                                ClipData clip = ClipData.newPlainText("WahaCopilot Backup", json);
                                clipboard.setPrimaryClip(clip);
                                Toast.makeText(this, "Copiado al portapapeles", Toast.LENGTH_SHORT).show();
                            }
                        } catch (Exception e) {
                            Toast.makeText(this, "Error al exportar el ejército", Toast.LENGTH_SHORT).show();
                        }
                    } else {
                        EditText inputJson = new EditText(this);
                        inputJson.setHint("Pega aquí el código JSON del ejército...");
                        inputJson.setMaxLines(8);

                        new AlertDialog.Builder(this)
                                .setTitle("Importar Ejército")
                                .setView(inputJson)
                                .setPositiveButton("Importar", (d2, w2) -> {
                                    try {
                                        BackupHelper.importarEjercitoDesdeJson(dbHelper, inputJson.getText().toString());
                                        cargarEjercitos();
                                        Toast.makeText(this, "Ejército importado correctamente", Toast.LENGTH_SHORT).show();
                                    } catch (Exception e) {
                                        Toast.makeText(this, "Código inválido o incompleto", Toast.LENGTH_LONG).show();
                                    }
                                })
                                .setNegativeButton("Cancelar", null)
                                .show();
                    }
                })
                .show();
    }
}