package com.example.wahacopilot;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import org.json.JSONArray;
import org.json.JSONObject;

public class BackupHelper {

    public static String exportarEjercitoAJson(DBHelper db, Ejercito ejercito) throws Exception {
        JSONObject root = new JSONObject();
        root.put("nombre", ejercito.getNombre());

        // 1. Tropas (con armas y habilidades + fases)
        JSONArray arrTropas = new JSONArray();
        for (Tropa t : db.obtenerTropasPorEjercito(ejercito.getId())) {
            JSONObject objT = new JSONObject();
            objT.put("nombre", t.getNombre());
            objT.put("puntos", t.getPuntos());
            objT.put("m", t.getM());
            objT.put("t", t.getT());
            objT.put("sv", t.getSv());
            objT.put("w", t.getW());
            objT.put("ld", t.getLd());
            objT.put("oc", t.getOc());
            objT.put("tiene_invu", t.isTieneInvu());
            objT.put("valor_invu", t.getValorInvu());
            objT.put("keywords", t.getKeywords());

            JSONArray arrArmas = new JSONArray();
            for (Arma a : t.getArmas()) {
                JSONObject objA = new JSONObject();
                objA.put("nombre", a.getNombre());
                objA.put("tipo", a.getTipo());
                objA.put("alcance", a.getAlcance());
                objA.put("a", a.getA());
                objA.put("bs_ws", a.getBsWs());
                objA.put("s", a.getS());
                objA.put("ap", a.getAp());
                objA.put("d", a.getD());
                objA.put("keywords", a.getKeywords());
                arrArmas.put(objA);
            }
            objT.put("armas", arrArmas);

            JSONArray arrHabs = new JSONArray();
            for (Habilidad h : t.getHabilidades()) {
                JSONObject objH = new JSONObject();
                objH.put("nombre", h.getNombre());
                objH.put("descripcion", h.getDescripcion());
                JSONArray arrFases = new JSONArray();
                for (FaseTurno ft : h.getFases()) {
                    JSONObject objF = new JSONObject();
                    objF.put("fase", ft.getFase());
                    objF.put("turno", ft.getTurno());
                    arrFases.put(objF);
                }
                objH.put("fases", arrFases);
                arrHabs.put(objH);
            }
            objT.put("habilidades", arrHabs);
            arrTropas.put(objT);
        }
        root.put("tropas", arrTropas);

        SQLiteDatabase readableDb = db.getReadableDatabase();

        // 2. Reglas de facción (con sus fases y turno)
        JSONArray arrReglas = new JSONArray();
        for (Habilidad r : db.obtenerReglasEjercito(ejercito.getId())) {
            JSONObject objR = new JSONObject();
            objR.put("nombre", r.getNombre());
            objR.put("descripcion", r.getDescripcion());

            JSONArray arrFasesR = new JSONArray();
            Cursor cFasesR = readableDb.rawQuery(
                    "SELECT fase, turno FROM regla_ejercito_fases WHERE id_regla = ?",
                    new String[]{String.valueOf(r.getId())}
            );
            while (cFasesR.moveToNext()) {
                JSONObject objF = new JSONObject();
                objF.put("fase", cFasesR.getInt(0));
                objF.put("turno", cFasesR.getInt(1));
                arrFasesR.put(objF);
            }
            cFasesR.close();
            objR.put("fases", arrFasesR);
            arrReglas.put(objR);
        }
        root.put("reglas", arrReglas);

        // 3. Estratagemas propias del ejército (excluye las Core universales)
        JSONArray arrEst = new JSONArray();
        for (Estratagema e : db.obtenerEstratagemas(ejercito.getId())) {
            if (e.getIdEjercito() != null) {
                JSONObject objE = new JSONObject();
                objE.put("nombre", e.getNombre());
                objE.put("coste_cp", e.getCosteCp());
                objE.put("quien_usa", e.getQuienUsa());
                objE.put("descripcion", e.getDescripcion());

                JSONArray arrFasesE = new JSONArray();
                Cursor cFasesE = readableDb.rawQuery(
                        "SELECT fase, turno FROM estratagema_fases WHERE id_estratagema = ?",
                        new String[]{String.valueOf(e.getId())}
                );
                while (cFasesE.moveToNext()) {
                    JSONObject objF = new JSONObject();
                    objF.put("fase", cFasesE.getInt(0));
                    objF.put("turno", cFasesE.getInt(1));
                    arrFasesE.put(objF);
                }
                cFasesE.close();
                objE.put("fases", arrFasesE);
                arrEst.put(objE);
            }
        }
        root.put("estratagemas", arrEst);

        return root.toString();
    }

    public static void importarEjercitoDesdeJson(DBHelper db, String jsonTexto) throws Exception {
        JSONObject root = new JSONObject(jsonTexto.trim());
        String nombreEjercito = root.getString("nombre");
        long nuevoIdEjercito = db.insertarEjercito(nombreEjercito);

        // Importar tropas
        JSONArray arrTropas = root.optJSONArray("tropas");
        if (arrTropas != null) {
            for (int i = 0; i < arrTropas.length(); i++) {
                JSONObject objT = arrTropas.getJSONObject(i);
                Tropa t = new Tropa();
                t.setIdEjercito(nuevoIdEjercito);
                t.setNombre(objT.getString("nombre"));
                t.setPuntos(objT.optInt("puntos", 0));
                t.setM(objT.optString("m", ""));
                t.setT(objT.optString("t", ""));
                t.setSv(objT.optString("sv", ""));
                t.setW(objT.optString("w", ""));
                t.setLd(objT.optString("ld", ""));
                t.setOc(objT.optString("oc", ""));
                t.setTieneInvu(objT.optBoolean("tiene_invu", false));
                t.setValorInvu(objT.optString("valor_invu", ""));
                t.setKeywords(objT.optString("keywords", ""));

                JSONArray arrArmas = objT.optJSONArray("armas");
                if (arrArmas != null) {
                    for (int j = 0; j < arrArmas.length(); j++) {
                        JSONObject objA = arrArmas.getJSONObject(j);
                        t.getArmas().add(new Arma(
                                0, 0,
                                objA.getString("nombre"),
                                objA.optInt("tipo", DBHelper.ARMA_DISTANCIA),
                                objA.optString("alcance", ""),
                                objA.optString("a", ""),
                                objA.optString("bs_ws", ""),
                                objA.optString("s", ""),
                                objA.optString("ap", ""),
                                objA.optString("d", ""),
                                objA.optString("keywords", "")
                        ));
                    }
                }

                JSONArray arrHabs = objT.optJSONArray("habilidades");
                if (arrHabs != null) {
                    for (int j = 0; j < arrHabs.length(); j++) {
                        JSONObject objH = arrHabs.getJSONObject(j);
                        Habilidad h = new Habilidad(0, 0,
                                objH.getString("nombre"),
                                objH.optString("descripcion", ""));
                        JSONArray arrFases = objH.optJSONArray("fases");
                        if (arrFases != null) {
                            for (int k = 0; k < arrFases.length(); k++) {
                                JSONObject objF = arrFases.getJSONObject(k);
                                h.getFases().add(new FaseTurno(
                                        objF.getInt("fase"),
                                        objF.getInt("turno")
                                ));
                            }
                        }
                        t.getHabilidades().add(h);
                    }
                }
                db.guardarTropaCompleta(t);
            }
        }

        // Importar reglas de facción
        JSONArray arrReglas = root.optJSONArray("reglas");
        if (arrReglas != null) {
            for (int i = 0; i < arrReglas.length(); i++) {
                JSONObject objR = arrReglas.getJSONObject(i);
                Habilidad r = new Habilidad(0, nuevoIdEjercito,
                        objR.getString("nombre"),
                        objR.optString("descripcion", ""));
                JSONArray arrFasesR = objR.optJSONArray("fases");
                if (arrFasesR != null) {
                    for (int k = 0; k < arrFasesR.length(); k++) {
                        JSONObject objF = arrFasesR.getJSONObject(k);
                        r.getFases().add(new FaseTurno(
                                objF.getInt("fase"),
                                objF.getInt("turno")
                        ));
                    }
                }
                db.guardarReglaEjercito(nuevoIdEjercito, r);
            }
        }

        // Importar estratagemas propias
        JSONArray arrEst = root.optJSONArray("estratagemas");
        if (arrEst != null) {
            for (int i = 0; i < arrEst.length(); i++) {
                JSONObject objE = arrEst.getJSONObject(i);
                Estratagema est = new Estratagema(
                        0, nuevoIdEjercito,
                        objE.getString("nombre"),
                        objE.optInt("coste_cp", 1),
                        objE.optString("quien_usa", ""),
                        objE.optString("descripcion", "")
                );
                JSONArray arrFasesE = objE.optJSONArray("fases");
                if (arrFasesE != null) {
                    for (int k = 0; k < arrFasesE.length(); k++) {
                        JSONObject objF = arrFasesE.getJSONObject(k);
                        est.getFases().add(new FaseTurno(
                                objF.getInt("fase"),
                                objF.getInt("turno")
                        ));
                    }
                }
                db.guardarEstratagema(est);
            }
        }
    }
}