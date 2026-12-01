package com.example.wahacopilot;

import java.util.ArrayList;
import java.util.List;

public class Estratagema {
    private long id;
    private Long idEjercito; // null si es genérica/Core
    private String nombre;
    private int costeCp;
    private String quienUsa;
    private String descripcion;
    private List<FaseTurno> fases = new ArrayList<>();

    public Estratagema() {}

    public Estratagema(long id, Long idEjercito, String nombre, int costeCp,
                       String quienUsa, String descripcion) {
        this.id = id;
        this.idEjercito = idEjercito;
        this.nombre = nombre;
        this.costeCp = costeCp;
        this.quienUsa = quienUsa;
        this.descripcion = descripcion;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public Long getIdEjercito() { return idEjercito; }
    public void setIdEjercito(Long idEjercito) { this.idEjercito = idEjercito; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public int getCosteCp() { return costeCp; }
    public void setCosteCp(int costeCp) { this.costeCp = costeCp; }

    public String getQuienUsa() { return quienUsa; }
    public void setQuienUsa(String quienUsa) { this.quienUsa = quienUsa; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    public List<FaseTurno> getFases() { return fases; }
    public void setFases(List<FaseTurno> fases) { this.fases = fases; }
}
