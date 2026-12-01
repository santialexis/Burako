package Burako.Modelo;

import java.util.Comparator;
import java.util.List;

public class Pierna extends Jugada {

    public Pierna(List<Ficha> pierna){
        super(pierna);
        ordenarJugada();
    }

    @Override
    public boolean esJugadaValida(){
        if(jugada == null || jugada.size() < 3 || jugada.size() > 9){
            return false;
        }

        Integer numeroPierna = null;
        int cantComodines = 0;

        //validar piernas de cualquier numero
        for(Ficha f : jugada){
            if(f.getNumero() != 0 && f.getNumero() != 2){
                if(numeroPierna == null){
                    numeroPierna = f.getNumero();
                } else if(numeroPierna != f.getNumero()){
                    return false; //numeros distintos
                }
            }
        }

        //contar comodines
        for(Ficha f : jugada){
            if(numeroPierna == null){
                if(f.getNumero() == 0){
                    cantComodines++; //pierna de 2, solo los COMODINES cuentan como comodines
                }
            } else {
                if(f.getNumero() == 0 || f.getNumero() == 2){
                    cantComodines++; //pierna comun, COMODINES y 2s cuentan como comodines
                }
            }
        }

        return cantComodines <= 1; //si hay mas de 1 comodin, no es valida
    }

    @Override
    protected void ordenarJugada(){
        jugada.sort(Comparator.comparing(Ficha::getColor));
    }

    @Override
    public boolean esEscalera(){
        return false;
    }
}
