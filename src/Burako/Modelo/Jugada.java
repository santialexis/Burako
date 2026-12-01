package Burako.Modelo;

import java.util.ArrayList;
import java.util.List;

public abstract class Jugada {
    protected List<Ficha> jugada;
    protected boolean esCanasta;
    protected boolean esPura;

    public Jugada(List<Ficha> jugada){
        this.jugada = new ArrayList<>(jugada);
        this.esCanasta = this.jugada.size() >= 7;
        this.esPura = jugada.stream().noneMatch(Ficha::esComodin);
    }

    public abstract boolean esJugadaValida();
    protected abstract void ordenarJugada();
    public abstract boolean esEscalera();

    public void agregarFicha(Ficha ficha){
        jugada.add(ficha);
        esCanasta = jugada.size() >= 7;
        esPura = jugada.stream().noneMatch(Ficha::esComodin);
        ordenarJugada();
    }

    public int calcularPuntos(){
        int puntosDeJugada = jugada.stream().mapToInt(Ficha::getPuntos).sum();
        if(esCanasta){
            if(esPura){
                puntosDeJugada += 200;
            } else {
                puntosDeJugada += 100;
            }
        }
        return puntosDeJugada;
    }

    public boolean esJugadaCanasta(){
        return esCanasta;
    }

    public List<Ficha> getFichas(){
        return new ArrayList<>(jugada);
    }

    @Override
    public String toString(){
        String estado = esCanasta ? " (Canasta " + (esPura ? "Pura" : "Sucia") + ")" : "";
        return jugada.toString() + estado;
    }
}