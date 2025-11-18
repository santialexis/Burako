package Burako.Observer;

public interface Observable {
    void agregarObservador(Observador observador);
    void quitarObservador(Observador observador);
    void notificarObservador(Evento e, Object... obj);
}
