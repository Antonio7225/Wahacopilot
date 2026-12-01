package com.example.wahacopilot;

public class Arma {
    private long id;
    private long idTropa;
    private String nombre;
    private int tipo; // DBHelper.ARMA_DISTANCIA o DBHelper.ARMA_MELE
    private String alcance;
    private String a;
    private String bsWs;
    private String s;
    private String ap;
    private String d;
    private String keywords;

    public Arma() {}

    public Arma(long id, long idTropa, String nombre, int tipo, String alcance,
                String a, String bsWs, String s, String ap, String d, String keywords) {
        this.id = id;
        this.idTropa = idTropa;
        this.nombre = nombre;
        this.tipo = tipo;
        this.alcance = alcance;
        this.a = a;
        this.bsWs = bsWs;
        this.s = s;
        this.ap = ap;
        this.d = d;
        this.keywords = keywords;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public long getIdTropa() { return idTropa; }
    public void setIdTropa(long idTropa) { this.idTropa = idTropa; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public int getTipo() { return tipo; }
    public void setTipo(int tipo) { this.tipo = tipo; }

    public String getAlcance() { return alcance; }
    public void setAlcance(String alcance) { this.alcance = alcance; }

    public String getA() { return a; }
    public void setA(String a) { this.a = a; }

    public String getBsWs() { return bsWs; }
    public void setBsWs(String bsWs) { this.bsWs = bsWs; }

    public String getS() { return s; }
    public void setS(String s) { this.s = s; }

    public String getAp() { return ap; }
    public void setAp(String ap) { this.ap = ap; }

    public String getD() { return d; }
    public void setD(String d) { this.d = d; }

    public String getKeywords() { return keywords; }
    public void setKeywords(String keywords) { this.keywords = keywords; }
}