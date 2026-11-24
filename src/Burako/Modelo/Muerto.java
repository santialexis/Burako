package Burako.Modelo;

import java.util.ArrayList;
import java.util.List;

public class Muerto {
    private List<Ficha> fichasMuerto;

    public Muerto(){
        fichasMuerto = new ArrayList<>();
    }

    public void agregarFicha(Ficha ficha){
        fichasMuerto.add(ficha);
    }

    public void limpiarMuerto(){
        fichasMuerto.clear();
    }

    public boolean muertoFueTomado(){
        return fichasMuerto.isEmpty();
    }
}
