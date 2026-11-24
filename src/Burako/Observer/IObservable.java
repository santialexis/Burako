package Burako.Observer;

public interface IObservable {
    void agregarObservador(IObservador obs);
    void eliminarObservador(IObservador obs);
    void notificarObservadores(Object evento);
}
