package Burako.Vista;

import Burako.Modelo.Ficha;
import Burako.Modelo.IJugador;

import java.util.List;

public interface IVista {
    void iniciarVista();
    void detenerVista();
    void mostrarMesa(IJugador jugadorDeTurno, int cantidadPila, List<Ficha> pozo, List<IJugador> jugadores);
    void mostrarOpcionesDeRobo();
    void mostrarOpcionesDeJuego();
    void mostrarYProcesarOpcionesPrimerTurno();
    void mostrarFinDeRonda();
    void mostrarFinDePartida();
    void mostrarMensaje(String m);
    void mostrarError(String e);
}
