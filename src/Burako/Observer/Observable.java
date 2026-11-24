package Burako.Observer;

import java.util.ArrayList;
import java.util.List;

public class Observable implements IObservable {
    private List<IObservador> observadores = new ArrayList<>();

    @Override
    public void agregarObservador(IObservador obs){
        observadores.add(obs);
    }

    @Override
    public void eliminarObservador(IObservador obs){
        observadores.remove(obs);
    }

    @Override
    public void notificarObservadores(Object evento){
        for(IObservador o : observadores){
            o.actualizar(this,evento);
        }
    }
}
