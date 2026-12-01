package com.example.wahacopilot;

import java.util.ArrayList;
import java.util.List;

public class Habilidad {
    private long id;
    private long idTropa;
    private String nombre;
    private String descripcion;
    private List<FaseTurno> fases = new ArrayList<>();

    public Habilidad() {}

    public Habilidad(long id, long idTropa, String nombre, String descripcion) {
        this.id = id;
        this.idTropa = idTropa;
        this.nombre = nombre;
        this.descripcion = descripcion;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public long getIdTropa() { return idTropa; }
    public void setIdTropa(long idTropa) { this.idTropa = idTropa; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    public List<FaseTurno> getFases() { return fases; }
    public void setFases(List<FaseTurno> fases) { this.fases = fases; }
}