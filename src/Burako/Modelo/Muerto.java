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

    public List<Ficha> tomarFichas(){
        List<Ficha> fichas = new ArrayList<>(fichasMuerto);
        fichasMuerto.clear();
        return fichas;
    }

    public boolean muertoFueTomado(){
        return fichasMuerto.isEmpty();
    }
}
