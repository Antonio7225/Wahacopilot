package com.example.wahacopilot;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

public class DBHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "wahaguide.db";
    private static final int DATABASE_VERSION = 3;

    // Constantes de Tipo de Arma
    public static final int ARMA_DISTANCIA = 1;
    public static final int ARMA_MELE = 2;

    // Constantes de Fases
    public static final int FASE_INICIO = 1;
    public static final int FASE_COMANDO = 2;
    public static final int FASE_MOVIMIENTO = 3;
    public static final int FASE_DISPARO = 4;
    public static final int FASE_CARGA = 5;
    public static final int FASE_PELEA = 6;
    public static final int FASE_FIN = 7;

    // Constantes de Turno
    public static final int TURNO_PROPIO = 1;
    public static final int TURNO_RIVAL = 2;
    public static final int TURNO_AMBOS = 3;

    public DBHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        db.setForeignKeyConstraintsEnabled(true);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // 1. Ejércitos
        db.execSQL("CREATE TABLE ejercitos (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "nombre TEXT NOT NULL" +
                ");");

        // 2. Tropas
        db.execSQL("CREATE TABLE tropas (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "id_ejercito INTEGER NOT NULL, " +
                "nombre TEXT NOT NULL, " +
                "puntos INTEGER DEFAULT 0, " +
                "m TEXT, " +
                "t TEXT, " +
                "sv TEXT, " +
                "w TEXT, " +
                "ld TEXT, " +
                "oc TEXT, " +
                "tiene_invu INTEGER DEFAULT 0, " +
                "valor_invu TEXT, " +
                "keywords TEXT, " +
                "esta_destruida INTEGER DEFAULT 0, " +
                "FOREIGN KEY(id_ejercito) REFERENCES ejercitos(id) ON DELETE CASCADE" +
                ");");

        // 3. Armas
        db.execSQL("CREATE TABLE armas (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "id_tropa INTEGER NOT NULL, " +
                "nombre TEXT NOT NULL, " +
                "tipo INTEGER NOT NULL, " +
                "alcance TEXT, " +
                "a TEXT, " +
                "bs_ws TEXT, " +
                "s TEXT, " +
                "ap TEXT, " +
                "d TEXT, " +
                "keywords TEXT, " +
                "FOREIGN KEY(id_tropa) REFERENCES tropas(id) ON DELETE CASCADE" +
                ");");

        // 4. Habilidades de tropa
        db.execSQL("CREATE TABLE habilidades (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "id_tropa INTEGER NOT NULL, " +
                "nombre TEXT NOT NULL, " +
                "descripcion TEXT, " +
                "FOREIGN KEY(id_tropa) REFERENCES tropas(id) ON DELETE CASCADE" +
                ");");

        // 5. Fases de cada habilidad
        db.execSQL("CREATE TABLE habilidad_fases (" +
                "id_habilidad INTEGER NOT NULL, " +
                "fase INTEGER NOT NULL, " +
                "turno INTEGER NOT NULL, " +
                "PRIMARY KEY(id_habilidad, fase, turno), " +
                "FOREIGN KEY(id_habilidad) REFERENCES habilidades(id) ON DELETE CASCADE" +
                ");");

        // 6. Estratagemas
        db.execSQL("CREATE TABLE estratagemas (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "id_ejercito INTEGER, " +
                "nombre TEXT NOT NULL, " +
                "coste_cp INTEGER DEFAULT 1, " +
                "quien_usa TEXT, " +
                "descripcion TEXT, " +
                "FOREIGN KEY(id_ejercito) REFERENCES ejercitos(id) ON DELETE CASCADE" +
                ");");

        // 7. Fases de cada estratagema
        db.execSQL("CREATE TABLE estratagema_fases (" +
                "id_estratagema INTEGER NOT NULL, " +
                "fase INTEGER NOT NULL, " +
                "turno INTEGER NOT NULL, " +
                "PRIMARY KEY(id_estratagema, fase, turno), " +
                "FOREIGN KEY(id_estratagema) REFERENCES estratagemas(id) ON DELETE CASCADE" +
                ");");

        // 8 y 9. Reglas de facción / ejército
        crearTablasReglasEjercito(db);

        // 10. Estratagemas Core precargadas (para todos los ejércitos)
        insertarEstratagemasCore(db);
    }

    private void crearTablasReglasEjercito(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE IF NOT EXISTS reglas_ejercito (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "id_ejercito INTEGER NOT NULL, " +
                "nombre TEXT NOT NULL, " +
                "descripcion TEXT, " +
                "FOREIGN KEY(id_ejercito) REFERENCES ejercitos(id) ON DELETE CASCADE" +
                ");");

        db.execSQL("CREATE TABLE IF NOT EXISTS regla_ejercito_fases (" +
                "id_regla INTEGER NOT NULL, " +
                "fase INTEGER NOT NULL, " +
                "turno INTEGER NOT NULL, " +
                "PRIMARY KEY(id_regla, fase, turno), " +
                "FOREIGN KEY(id_regla) REFERENCES reglas_ejercito(id) ON DELETE CASCADE" +
                ");");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 2) {
            crearTablasReglasEjercito(db);
        }
        if (oldVersion < 3) {
            insertarEstratagemasCore(db);
        }
    }

    private void insertarEstratagemasCore(SQLiteDatabase db) {
        insertarUnaEstratagemaCore(db,
                "Command Re-roll", 1,
                "Cualquier unidad (Cualquier fase)",
                "Cuándo: Cualquier fase, justo después de tirar un dado.\nEfecto: Repites una tirada de Avance, Carga, Daño, Peligro, Impactar, Herir, Salvación o número de ataques. (En tiradas de 2D6 como Carga, debes repetir ambos dados).",
                TURNO_AMBOS,
                FASE_INICIO, FASE_COMANDO, FASE_MOVIMIENTO, FASE_DISPARO, FASE_CARGA, FASE_PELEA, FASE_FIN);

        insertarUnaEstratagemaCore(db,
                "Counteroffensive", 2,
                "Unidad elegible para combatir",
                "Cuándo: Paso de Combate, justo después de que una unidad enemiga termine de atacar.\nEfecto: Eliges una unidad tuya elegible para combatir; gana Fights First y debe ser la siguiente en atacar inmediatamente, rompiendo el orden de alternancia.",
                TURNO_AMBOS,
                FASE_PELEA);

        insertarUnaEstratagemaCore(db,
                "Fire Overwatch / Snap Shooting", 1,
                "Unidad no trabada, no TITANIC",
                "Cuándo: Final de la Fase de Movimiento del rival.\nEfecto: Una unidad tuya no trabada (no TITANIC) dispara a un enemigo visible a 24\" o menos. Solo impacta sacando 6 naturales en los dados (sin repeticiones ni críticos).",
                TURNO_RIVAL,
                FASE_MOVIMIENTO);

        insertarUnaEstratagemaCore(db,
                "Heroic Intervention", 1,
                "Unidad no trabada a 12\" o menos",
                "Cuándo: Final de la Fase de Carga del rival.\nEfecto: Una unidad tuya no trabada a 12\" o menos declara una contra-carga:\n• Por 1 CP: Solo puedes cargar contra una unidad enemiga que haya cargado este turno.\n• Por 2 CP (+1 CP): Puedes cargar contra cualquier enemigo a 6\" o menos (el resultado de carga se limita a un máximo de 6\").",
                TURNO_RIVAL,
                FASE_CARGA);

        insertarUnaEstratagemaCore(db,
                "Rapid Ingress", 1,
                "Unidad en Reservas Estratégicas",
                "Cuándo: Final de la Fase de Movimiento del rival (a partir de la Ronda 2).\nEfecto: Permite que una unidad tuya en Reservas Estratégicas entre en el tablero en pleno turno del oponente siguiendo las reglas normales de llegada.",
                TURNO_RIVAL,
                FASE_MOVIMIENTO);

        insertarUnaEstratagemaCore(db,
                "Explosives", 1,
                "Unidad EXPLOSIVES o GRENADES",
                "Cuándo: Tu Fase de Disparo.\nEfecto: Eliges una unidad tuya con la palabra clave EXPLOSIVES o GRENADES que no haya avanzado ni esté trabada, y un enemigo visible a 8\" o menos. Tiras 6D6: por cada 4+, el enemigo sufre 1 Herida Mortal.",
                TURNO_PROPIO,
                FASE_DISPARO);

        insertarUnaEstratagemaCore(db,
                "Crushing Impact", 1,
                "MONSTER o VEHICLE tras cargar",
                "Cuándo: Tu Fase de Carga, justo después de que un MONSTER o VEHICLE termine una carga.\nEfecto: Eliges un enemigo trabado y tiras tantos D6 como la Resistencia (T) de tu monstruo/vehículo: por cada 5+, el enemigo sufre 1 Herida Mortal (máximo 6), pero por cada 1 tu propia unidad sufre 1 Herida Mortal.",
                TURNO_PROPIO,
                FASE_CARGA);

        insertarUnaEstratagemaCore(db,
                "Smokescreen", 1,
                "Unidad con palabra clave SMOKE",
                "Cuándo: Inicio de la Fase de Disparo del rival.\nEfecto: Eliges una unidad tuya con la palabra clave SMOKE. Hasta el final de la fase, tanto ella como cualquier unidad aliada que quede parcialmente tapada por ella ganan el Beneficio de Cobertura (-1 a la BS del atacante).",
                TURNO_RIVAL,
                FASE_DISPARO);

        insertarUnaEstratagemaCore(db,
                "Epic Challenge", 1,
                "Unidad con CHARACTER al pelear",
                "Cuándo: Fase de Combate, al elegir una unidad tuya con un CHARACTER para pelear.\nEfecto: Las armas cuerpo a cuerpo de ese Personaje ganan la habilidad [PRECISION] hasta el final de la fase, permitiéndole atacar directamente al líder enemigo.",
                TURNO_AMBOS,
                FASE_PELEA);

        insertarUnaEstratagemaCore(db,
                "Insane Bravery", 1,
                "Unidad antes de chequear Battle-shock",
                "Cuándo: Paso de Battle-shock en tu Fase de Mando, justo antes de tirar los dados por una unidad.\nEfecto: La unidad supera automáticamente el chequeo de Battle-shock sin tirar dados. Solo puede usarse una vez por partida.",
                TURNO_PROPIO,
                FASE_COMANDO);
    }

    private void insertarUnaEstratagemaCore(SQLiteDatabase db, String nombre, int costeCp,
                                            String quienUsa, String descripcion,
                                            int turno, int... fases) {
        // Evitar duplicados si ya existe
        Cursor c = db.rawQuery(
                "SELECT id FROM estratagemas WHERE nombre = ? AND id_ejercito IS NULL",
                new String[]{nombre}
        );
        boolean existe = c.moveToFirst();
        c.close();
        if (existe) return;

        ContentValues cv = new ContentValues();
        cv.putNull("id_ejercito"); // NULL = estratagema universal para todos los ejércitos
        cv.put("nombre", nombre);
        cv.put("coste_cp", costeCp);
        cv.put("quien_usa", quienUsa);
        cv.put("descripcion", descripcion);
        long idEst = db.insert("estratagemas", null, cv);

        for (int fase : fases) {
            ContentValues cvFase = new ContentValues();
            cvFase.put("id_estratagema", idEst);
            cvFase.put("fase", fase);
            cvFase.put("turno", turno);
            db.insertWithOnConflict("estratagema_fases", null, cvFase, SQLiteDatabase.CONFLICT_IGNORE);
        }
    }

    // =========================================================================
    // EJÉRCITOS
    // =========================================================================

    public long insertarEjercito(String nombre) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("nombre", nombre);
        return db.insert("ejercitos", null, cv);
    }

    public List<Ejercito> obtenerEjercitos() {
        List<Ejercito> lista = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT id, nombre FROM ejercitos ORDER BY nombre ASC", null);
        while (c.moveToNext()) {
            lista.add(new Ejercito(
                    c.getLong(c.getColumnIndexOrThrow("id")),
                    c.getString(c.getColumnIndexOrThrow("nombre"))
            ));
        }
        c.close();
        return lista;
    }

    public void borrarEjercito(long idEjercito) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete("ejercitos", "id = ?", new String[]{String.valueOf(idEjercito)});
    }

    public int obtenerPuntosTotales(long idEjercito) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery(
                "SELECT SUM(puntos) FROM tropas WHERE id_ejercito = ?",
                new String[]{String.valueOf(idEjercito)}
        );
        int total = 0;
        if (c.moveToFirst()) {
            total = c.getInt(0);
        }
        c.close();
        return total;
    }

    // =========================================================================
    // TROPAS, ARMAS Y HABILIDADES
    // =========================================================================

    public long guardarTropaCompleta(Tropa tropa) {
        SQLiteDatabase db = this.getWritableDatabase();
        long idTropa = tropa.getId();

        db.beginTransaction();
        try {
            ContentValues cv = new ContentValues();
            cv.put("id_ejercito", tropa.getIdEjercito());
            cv.put("nombre", tropa.getNombre());
            cv.put("puntos", tropa.getPuntos());
            cv.put("m", tropa.getM());
            cv.put("t", tropa.getT());
            cv.put("sv", tropa.getSv());
            cv.put("w", tropa.getW());
            cv.put("ld", tropa.getLd());
            cv.put("oc", tropa.getOc());
            cv.put("tiene_invu", tropa.isTieneInvu() ? 1 : 0);
            cv.put("valor_invu", tropa.getValorInvu());
            cv.put("keywords", tropa.getKeywords());

            if (idTropa > 0) {
                db.update("tropas", cv, "id = ?", new String[]{String.valueOf(idTropa)});
                db.delete("armas", "id_tropa = ?", new String[]{String.valueOf(idTropa)});
                db.delete("habilidades", "id_tropa = ?", new String[]{String.valueOf(idTropa)});
            } else {
                cv.put("esta_destruida", 0);
                idTropa = db.insert("tropas", null, cv);
            }

            // Insertar armas
            for (Arma a : tropa.getArmas()) {
                ContentValues cvArma = new ContentValues();
                cvArma.put("id_tropa", idTropa);
                cvArma.put("nombre", a.getNombre());
                cvArma.put("tipo", a.getTipo());
                cvArma.put("alcance", a.getAlcance());
                cvArma.put("a", a.getA());
                cvArma.put("bs_ws", a.getBsWs());
                cvArma.put("s", a.getS());
                cvArma.put("ap", a.getAp());
                cvArma.put("d", a.getD());
                cvArma.put("keywords", a.getKeywords());
                db.insert("armas", null, cvArma);
            }

            // Insertar habilidades y sus fases
            for (Habilidad h : tropa.getHabilidades()) {
                ContentValues cvHab = new ContentValues();
                cvHab.put("id_tropa", idTropa);
                cvHab.put("nombre", h.getNombre());
                cvHab.put("descripcion", h.getDescripcion());
                long idHab = db.insert("habilidades", null, cvHab);

                for (FaseTurno ft : h.getFases()) {
                    ContentValues cvFase = new ContentValues();
                    cvFase.put("id_habilidad", idHab);
                    cvFase.put("fase", ft.getFase());
                    cvFase.put("turno", ft.getTurno());
                    db.insertWithOnConflict("habilidad_fases", null, cvFase, SQLiteDatabase.CONFLICT_IGNORE);
                }
            }

            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
        return idTropa;
    }

    public List<Tropa> obtenerTropasPorEjercito(long idEjercito) {
        List<Tropa> lista = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery(
                "SELECT * FROM tropas WHERE id_ejercito = ? ORDER BY nombre ASC",
                new String[]{String.valueOf(idEjercito)}
        );
        while (c.moveToNext()) {
            Tropa t = cursorATropa(c);
            t.getArmas().addAll(obtenerArmasPorTropa(db, t.getId()));
            t.getHabilidades().addAll(obtenerHabilidadesPorTropa(db, t.getId()));
            lista.add(t);
        }
        c.close();
        return lista;
    }

    public Tropa obtenerTropaPorId(long idTropa) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery(
                "SELECT * FROM tropas WHERE id = ?",
                new String[]{String.valueOf(idTropa)}
        );
        Tropa t = null;
        if (c.moveToFirst()) {
            t = cursorATropa(c);
            t.getArmas().addAll(obtenerArmasPorTropa(db, t.getId()));
            t.getHabilidades().addAll(obtenerHabilidadesPorTropa(db, t.getId()));
        }
        c.close();
        return t;
    }

    private Tropa cursorATropa(Cursor c) {
        Tropa t = new Tropa();
        t.setId(c.getLong(c.getColumnIndexOrThrow("id")));
        t.setIdEjercito(c.getLong(c.getColumnIndexOrThrow("id_ejercito")));
        t.setNombre(c.getString(c.getColumnIndexOrThrow("nombre")));
        t.setPuntos(c.getInt(c.getColumnIndexOrThrow("puntos")));
        t.setM(c.getString(c.getColumnIndexOrThrow("m")));
        t.setT(c.getString(c.getColumnIndexOrThrow("t")));
        t.setSv(c.getString(c.getColumnIndexOrThrow("sv")));
        t.setW(c.getString(c.getColumnIndexOrThrow("w")));
        t.setLd(c.getString(c.getColumnIndexOrThrow("ld")));
        t.setOc(c.getString(c.getColumnIndexOrThrow("oc")));
        t.setTieneInvu(c.getInt(c.getColumnIndexOrThrow("tiene_invu")) == 1);
        t.setValorInvu(c.getString(c.getColumnIndexOrThrow("valor_invu")));
        t.setKeywords(c.getString(c.getColumnIndexOrThrow("keywords")));
        t.setEstaDestruida(c.getInt(c.getColumnIndexOrThrow("esta_destruida")) == 1);
        return t;
    }

    private List<Arma> obtenerArmasPorTropa(SQLiteDatabase db, long idTropa) {
        List<Arma> armas = new ArrayList<>();
        Cursor c = db.rawQuery("SELECT * FROM armas WHERE id_tropa = ?", new String[]{String.valueOf(idTropa)});
        while (c.moveToNext()) {
            Arma a = new Arma();
            a.setId(c.getLong(c.getColumnIndexOrThrow("id")));
            a.setIdTropa(idTropa);
            a.setNombre(c.getString(c.getColumnIndexOrThrow("nombre")));
            a.setTipo(c.getInt(c.getColumnIndexOrThrow("tipo")));
            a.setAlcance(c.getString(c.getColumnIndexOrThrow("alcance")));
            a.setA(c.getString(c.getColumnIndexOrThrow("a")));
            a.setBsWs(c.getString(c.getColumnIndexOrThrow("bs_ws")));
            a.setS(c.getString(c.getColumnIndexOrThrow("s")));
            a.setAp(c.getString(c.getColumnIndexOrThrow("ap")));
            a.setD(c.getString(c.getColumnIndexOrThrow("d")));
            a.setKeywords(c.getString(c.getColumnIndexOrThrow("keywords")));
            armas.add(a);
        }
        c.close();
        return armas;
    }

    private List<Habilidad> obtenerHabilidadesPorTropa(SQLiteDatabase db, long idTropa) {
        List<Habilidad> habilidades = new ArrayList<>();
        Cursor c = db.rawQuery("SELECT * FROM habilidades WHERE id_tropa = ?", new String[]{String.valueOf(idTropa)});
        while (c.moveToNext()) {
            long idHab = c.getLong(c.getColumnIndexOrThrow("id"));
            Habilidad h = new Habilidad(
                    idHab,
                    idTropa,
                    c.getString(c.getColumnIndexOrThrow("nombre")),
                    c.getString(c.getColumnIndexOrThrow("descripcion"))
            );

            Cursor cFases = db.rawQuery(
                    "SELECT fase, turno FROM habilidad_fases WHERE id_habilidad = ?",
                    new String[]{String.valueOf(idHab)}
            );
            while (cFases.moveToNext()) {
                h.getFases().add(new FaseTurno(
                        cFases.getInt(cFases.getColumnIndexOrThrow("fase")),
                        cFases.getInt(cFases.getColumnIndexOrThrow("turno"))
                ));
            }
            cFases.close();
            habilidades.add(h);
        }
        c.close();
        return habilidades;
    }

    public void borrarTropa(long idTropa) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete("tropas", "id = ?", new String[]{String.valueOf(idTropa)});
    }

    public void marcarTropaDestruida(long idTropa, boolean destruida) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("esta_destruida", destruida ? 1 : 0);
        db.update("tropas", cv, "id = ?", new String[]{String.valueOf(idTropa)});
    }

    public void resetearPartida(long idEjercito) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("esta_destruida", 0);
        db.update("tropas", cv, "id_ejercito = ?", new String[]{String.valueOf(idEjercito)});
    }

    // =========================================================================
    // ESTRATAGEMAS
    // =========================================================================

    public long guardarEstratagema(Estratagema est) {
        SQLiteDatabase db = this.getWritableDatabase();
        long idEst;
        db.beginTransaction();
        try {
            ContentValues cv = new ContentValues();
            if (est.getIdEjercito() != null) {
                cv.put("id_ejercito", est.getIdEjercito());
            } else {
                cv.putNull("id_ejercito");
            }
            cv.put("nombre", est.getNombre());
            cv.put("coste_cp", est.getCosteCp());
            cv.put("quien_usa", est.getQuienUsa());
            cv.put("descripcion", est.getDescripcion());
            idEst = db.insert("estratagemas", null, cv);

            for (FaseTurno ft : est.getFases()) {
                ContentValues cvFase = new ContentValues();
                cvFase.put("id_estratagema", idEst);
                cvFase.put("fase", ft.getFase());
                cvFase.put("turno", ft.getTurno());
                db.insertWithOnConflict("estratagema_fases", null, cvFase, SQLiteDatabase.CONFLICT_IGNORE);
            }
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
        return idEst;
    }

    public List<Estratagema> obtenerEstratagemas(Long idEjercito) {
        List<Estratagema> lista = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c;
        if (idEjercito == null) {
            c = db.rawQuery("SELECT * FROM estratagemas ORDER BY nombre ASC", null);
        } else {
            c = db.rawQuery(
                    "SELECT * FROM estratagemas WHERE id_ejercito = ? OR id_ejercito IS NULL ORDER BY nombre ASC",
                    new String[]{String.valueOf(idEjercito)}
            );
        }

        while (c.moveToNext()) {
            long id = c.getLong(c.getColumnIndexOrThrow("id"));
            int colEj = c.getColumnIndexOrThrow("id_ejercito");
            Long idEj = c.isNull(colEj) ? null : c.getLong(colEj);

            Estratagema est = new Estratagema(
                    id,
                    idEj,
                    c.getString(c.getColumnIndexOrThrow("nombre")),
                    c.getInt(c.getColumnIndexOrThrow("coste_cp")),
                    c.getString(c.getColumnIndexOrThrow("quien_usa")),
                    c.getString(c.getColumnIndexOrThrow("descripcion"))
            );
            lista.add(est);
        }
        c.close();
        return lista;
    }

    public void borrarEstratagema(long idEst) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete("estratagemas", "id = ?", new String[]{String.valueOf(idEst)});
    }

    // =========================================================================
    // REGLAS DE FACCIÓN / EJÉRCITO
    // =========================================================================

    public long guardarReglaEjercito(long idEjercito, Habilidad regla) {
        SQLiteDatabase db = this.getWritableDatabase();
        long idRegla;
        db.beginTransaction();
        try {
            ContentValues cv = new ContentValues();
            cv.put("id_ejercito", idEjercito);
            cv.put("nombre", regla.getNombre());
            cv.put("descripcion", regla.getDescripcion());
            idRegla = db.insert("reglas_ejercito", null, cv);

            for (FaseTurno ft : regla.getFases()) {
                ContentValues cvFase = new ContentValues();
                cvFase.put("id_regla", idRegla);
                cvFase.put("fase", ft.getFase());
                cvFase.put("turno", ft.getTurno());
                db.insertWithOnConflict("regla_ejercito_fases", null, cvFase, SQLiteDatabase.CONFLICT_IGNORE);
            }
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
        return idRegla;
    }

    public List<Habilidad> obtenerReglasEjercito(long idEjercito) {
        List<Habilidad> lista = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery(
                "SELECT id, nombre, descripcion FROM reglas_ejercito WHERE id_ejercito = ? ORDER BY nombre ASC",
                new String[]{String.valueOf(idEjercito)}
        );
        while (c.moveToNext()) {
            lista.add(new Habilidad(
                    c.getLong(c.getColumnIndexOrThrow("id")),
                    idEjercito,
                    c.getString(c.getColumnIndexOrThrow("nombre")),
                    c.getString(c.getColumnIndexOrThrow("descripcion"))
            ));
        }
        c.close();
        return lista;
    }

    public void borrarReglaEjercito(long idRegla) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete("reglas_ejercito", "id = ?", new String[]{String.valueOf(idRegla)});
    }

    // =========================================================================
    // CONSULTAS PARA JUGARACTIVITY (FILTRADO POR FASE Y TURNO)
    // =========================================================================

    public Cursor obtenerReglasEjercitoPorFase(long idEjercito, int fase, int turnoActual) {
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT r.nombre, r.descripcion " +
                "FROM reglas_ejercito r " +
                "INNER JOIN regla_ejercito_fases rf ON r.id = rf.id_regla " +
                "WHERE r.id_ejercito = ? " +
                "AND rf.fase = ? " +
                "AND (rf.turno = ? OR rf.turno = " + TURNO_AMBOS + ")";
        return db.rawQuery(query, new String[]{
                String.valueOf(idEjercito),
                String.valueOf(fase),
                String.valueOf(turnoActual)
        });
    }

    public Cursor obtenerHabilidadesPorFase(long idEjercito, int fase, int turnoActual) {
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT t.nombre AS nombre_tropa, h.nombre AS nombre_habilidad, h.descripcion " +
                "FROM habilidades h " +
                "INNER JOIN tropas t ON h.id_tropa = t.id " +
                "INNER JOIN habilidad_fases hf ON h.id = hf.id_habilidad " +
                "WHERE t.id_ejercito = ? " +
                "AND t.esta_destruida = 0 " +
                "AND hf.fase = ? " +
                "AND (hf.turno = ? OR hf.turno = " + TURNO_AMBOS + ")";
        return db.rawQuery(query, new String[]{
                String.valueOf(idEjercito),
                String.valueOf(fase),
                String.valueOf(turnoActual)
        });
    }

    public Cursor obtenerEstratagemasPorFase(long idEjercito, int fase, int turnoActual) {
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT e.nombre, e.coste_cp, e.quien_usa, e.descripcion " +
                "FROM estratagemas e " +
                "INNER JOIN estratagema_fases ef ON e.id = ef.id_estratagema " +
                "WHERE (e.id_ejercito = ? OR e.id_ejercito IS NULL) " +
                "AND ef.fase = ? " +
                "AND (ef.turno = ? OR ef.turno = " + TURNO_AMBOS + ")";
        return db.rawQuery(query, new String[]{
                String.valueOf(idEjercito),
                String.valueOf(fase),
                String.valueOf(turnoActual)
        });
    }
}