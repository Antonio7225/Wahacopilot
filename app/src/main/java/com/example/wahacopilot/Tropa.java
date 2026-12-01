package com.example.wahacopilot;

import java.util.ArrayList;
import java.util.List;

public class Tropa {
    private long id;
    private long idEjercito;
    private String nombre;
    private int puntos;
    private String m;
    private String t;
    private String sv;
    private String w;
    private String ld;
    private String oc;
    private boolean tieneInvu;
    private String valorInvu;
    private String keywords;
    private boolean estaDestruida;

    private List<Arma> armas = new ArrayList<>();
    private List<Habilidad> habilidades = new ArrayList<>();

    // Solo para la interfaz (desplegar/plegar en la lista de Ejército)
    private boolean expandida = false;

    public Tropa() {}

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public long getIdEjercito() { return idEjercito; }
    public void setIdEjercito(long idEjercito) { this.idEjercito = idEjercito; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public int getPuntos() { return puntos; }
    public void setPuntos(int puntos) { this.puntos = puntos; }

    public String getM() { return m; }
    public void setM(String m) { this.m = m; }

    public String getT() { return t; }
    public void setT(String t) { this.t = t; }

    public String getSv() { return sv; }
    public void setSv(String sv) { this.sv = sv; }

    public String getW() { return w; }
    public void setW(String w) { this.w = w; }

    public String getLd() { return ld; }
    public void setLd(String ld) { this.ld = ld; }

    public String getOc() { return oc; }
    public void setOc(String oc) { this.oc = oc; }

    public boolean isTieneInvu() { return tieneInvu; }
    public void setTieneInvu(boolean tieneInvu) { this.tieneInvu = tieneInvu; }

    public String getValorInvu() { return valorInvu; }
    public void setValorInvu(String valorInvu) { this.valorInvu = valorInvu; }

    public String getKeywords() { return keywords; }
    public void setKeywords(String keywords) { this.keywords = keywords; }

    public boolean isEstaDestruida() { return estaDestruida; }
    public void setEstaDestruida(boolean estaDestruida) { this.estaDestruida = estaDestruida; }

    public List<Arma> getArmas() { return armas; }
    public void setArmas(List<Arma> armas) { this.armas = armas; }

    public List<Habilidad> getHabilidades() { return habilidades; }
    public void setHabilidades(List<Habilidad> habilidades) { this.habilidades = habilidades; }

    public boolean isExpandida() { return expandida; }
    public void setExpandida(boolean expandida) { this.expandida = expandida; }
}