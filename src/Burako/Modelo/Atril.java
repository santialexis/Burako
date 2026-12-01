package Burako.Modelo;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class Atril {
    private final List<Ficha> fichasAtril = new ArrayList<>();

    public void agregarFicha(Ficha f){
        fichasAtril.add(f);
        ordenarAtril();
    }

    public void agregarVariasFichas(List<Ficha> fichas){
        fichasAtril.addAll(fichas);
        ordenarAtril();
    }

    public Ficha buscarFicha(int numero, Color color){
        return fichasAtril.stream()
                .filter(f -> f.getNumero() == numero && f.getColor() == color)
                .findFirst()
                .orElse(null);
    }

    public boolean fichaEstaEnAtril(Ficha ficha){
        return fichasAtril.contains(ficha);
    }

    public boolean fichasTodasEnAtril(List<Ficha> fichasABuscar){
        List<Ficha> copiaAtril = new ArrayList<>(fichasAtril);
        for (Ficha f : fichasABuscar){
            if(!copiaAtril.remove(f)){
                return false;
            }
        }
        return true;
    }

    public void quitarFicha(Ficha ficha){
        fichasAtril.remove(ficha);
    }

    public void quitarVariasFichas(List<Ficha> fichas){
        for (Ficha f : fichas){
            quitarFicha(f);
        }
    }

    public void ordenarAtril(){
        fichasAtril.sort(Comparator.comparing(Ficha::getColor).thenComparingInt(Ficha::getNumero));
    }

    public int calcularPuntos(){
        return fichasAtril.stream().mapToInt(Ficha::getPuntos).sum();
    }

    public void vaciarAtril(){
        fichasAtril.clear();
    }

    public boolean atrilEstaVacio(){
        return fichasAtril.isEmpty();
    }

    public List<Ficha> getFichasAtril(){
        return new ArrayList<>(fichasAtril);
    }
}
