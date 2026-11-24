package Burako.Modelo;

import java.util.Comparator;
import java.util.List;

public class Pierna extends Jugada{
    public Pierna(List<Ficha> pierna){
        super(pierna);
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
        jugada.sort(Comparator.comparing(Ficha::getColor));
    }
}
