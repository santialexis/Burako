package Burako.Modelo;

import java.util.ArrayList;
import java.util.List;

public abstract class Jugada {
    protected List<Ficha> jugada;
    protected boolean esCanasta;
    protected boolean esPura;

    public Jugada(List<Ficha> jugada){
        this.jugada = new ArrayList<>(jugada);
        this.esCanasta = jugada.size() >= 7;
        this.esPura = esJugadaPura();
    }

    public abstract boolean esJugadaValida();
    protected abstract void ordenarJugada();

    public void agregarFicha(Ficha ficha){
        jugada.add(ficha);
        this.esPura = esJugadaPura();
        ordenarJugada();
    }

    private boolean esJugadaPura(){
        return jugada.stream().noneMatch(Ficha::esComodin);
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

    public boolean getEsPura(){
        return esPura;
    }

    public List<Ficha> getFichas(){
        return new ArrayList<>(jugada);
    }

    @Override
    public String toString(){
        return jugada.toString() + (esCanasta ? (esPura ? " (Canasta Pura)" : " (Canasta Sucia)") : "");
    }
}