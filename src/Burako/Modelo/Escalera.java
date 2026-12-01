package Burako.Modelo;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class Escalera extends Jugada {

    public Escalera(List<Ficha> jugada) {
        super(jugada);
        ordenarJugada();
    }

    @Override
    public boolean esJugadaValida() {
        if (jugada == null || jugada.size() < 3 || jugada.size() > 14) {
            return false;
        }

        Color colorEscalera = null;
        List<Ficha> fichasComunes = new ArrayList<>();
        int cantComodines = 0;
        List<Ficha> dosDelMismoColor = new ArrayList<>();

        //filtrar las fichas comunes y verificar mismo color
        for (Ficha f : jugada) {
            if (f.getNumero() != 0 && f.getNumero() != 2) { //recorrer las fichas comunes
                if (colorEscalera == null) {
                    colorEscalera = f.getColor();
                } else if (colorEscalera != f.getColor()) {
                    return false; //ficha de distinto color, jugada no valida
                }
                fichasComunes.add(f);
            }
        }

        if(colorEscalera == null){
            return false;
        }

        //contar comodines y 2
        for (Ficha f : jugada) {
            if (f.getNumero() == 0) {
                cantComodines++;
            } else if (f.getNumero() == 2) {
                if(f.getColor() == colorEscalera){
                    dosDelMismoColor.add(f);
                } else {
                    cantComodines++;
                }
            }
        }

        if(cantComodines > 1){
            return false;
        }

        //no hay comodines y hay 1 dos que puede o no ser comodin
        if(cantComodines == 0 && dosDelMismoColor.size() == 1){
            List<Ficha> fichasConElDos = new ArrayList<>(fichasComunes);
            fichasConElDos.add(dosDelMismoColor.get(0));
            fichasConElDos.sort(Comparator.comparing(Ficha::getNumero));

            if(validarHuecos(fichasConElDos,0)){ //el 2 no es comodin
                esPura = true;
                return true;
            } else {
                esPura = false;
                return validarHuecos(fichasComunes,1); //el 2 si es comodin
            }
        }

        //hay 2 dos, uno comun y uno comodin
        if(cantComodines == 0 && dosDelMismoColor.size() == 2){
            List<Ficha> fichasConUnDos = new ArrayList<>(fichasComunes);
            fichasConUnDos.add(dosDelMismoColor.get(0));
            fichasConUnDos.sort(Comparator.comparing(Ficha::getNumero));

            esPura = false;
            return validarHuecos(fichasConUnDos,1);
        }

        //no puede haber mas de 1 comodin
        if(cantComodines == 1 && dosDelMismoColor.size() > 1){
            return false;
        }

        //hay 1 comodin y 1 dos que si o si debe ser comun
        List<Ficha> fichasConElDos = new ArrayList<>(fichasComunes);
        if(dosDelMismoColor.size() == 1){
            fichasConElDos.add(dosDelMismoColor.get(0));
            fichasConElDos.sort(Comparator.comparing(Ficha::getNumero));
        }
        esPura = (cantComodines == 0);
        return validarHuecos(fichasConElDos,cantComodines);
    }

    private boolean validarHuecos(List<Ficha> fichas, int cantComodines){
        int huecos = 0;
        int sumaHuecos;
        //contar huecos y comparar con cantidad de comodines para llenarlos
        for(int i=1; i < fichas.size(); i++){
            Ficha actual = fichas.get(i);
            Ficha anterior = fichas.get(i-1);

            sumaHuecos = actual.getNumero() - anterior.getNumero() - 1;

            if(sumaHuecos > 1){ //hueco de dos fichas, jugada invalida
                return false;
            }

            huecos += sumaHuecos;
        }

        return huecos <= cantComodines;
    }

    @Override
    protected void ordenarJugada() {
        jugada.sort(Comparator.comparing(Ficha::getNumero));
    }

    @Override
    public boolean esEscalera() {
        return true;
    }
}