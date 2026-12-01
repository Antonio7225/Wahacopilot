package com.example.wahacopilot;

public class FaseTurno {
    private int fase;
    private int turno;

    public FaseTurno(int fase, int turno) {
        this.fase = fase;
        this.turno = turno;
    }

    public int getFase() { return fase; }
    public void setFase(int fase) { this.fase = fase; }

    public int getTurno() { return turno; }
    public void setTurno(int turno) { this.turno = turno; }
}