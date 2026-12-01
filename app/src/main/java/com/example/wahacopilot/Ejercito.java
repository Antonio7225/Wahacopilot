package com.example.wahacopilot;

public class Ejercito {
    private long id;
    private String nombre;

    public Ejercito() {}

    public Ejercito(long id, String nombre) {
        this.id = id;
        this.nombre = nombre;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    // Útil para mostrar el nombre directamente en un Spinner
    @Override
    public String toString() {
        return nombre;
    }
}
