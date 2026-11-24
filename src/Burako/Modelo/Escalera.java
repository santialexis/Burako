package Burako.Modelo;

import java.util.Comparator;
import java.util.List;

public class Escalera extends Jugada {
    public Escalera(List<Ficha> jugada){
        super(jugada);
    }

    @Override
    public boolean esJugadaValida(){
        if(jugada.size() < 3){
            return false;
        }

        return true;
    }

    @Override
    protected void ordenarJugada(){
        jugada.sort(Comparator.comparing(Ficha::getNumero));
    }
}