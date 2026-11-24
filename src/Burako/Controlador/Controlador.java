package Burako.Controlador;

import Burako.Modelo.*;
import Burako.Observer.IObservable;
import Burako.Observer.IObservador;
import Burako.Vista.IVista;

import java.util.ArrayList;
import java.util.List;

public class Controlador implements IObservador {
    private final Partida partida;
    private IVista vista;
    private final List<IJugador> jugadores;

    public Controlador(Partida partida){
        this.partida = partida;
        this.partida.agregarObservador(this);
        this.jugadores = new ArrayList<>();
    }

    public void conectarJugador(String nombre){
        this.jugadores.add(this.partida.conectarJugador(nombre));
    }

    public void comenzarJuego(){
        this.partida.iniciarPartida();
    }

    public void robarDePila(){
        int idActualTurno = partida.getJugadorDeTurno().getId();
        partida.robarDePila(idActualTurno);
    }

    public void tomarPozo(){
        int idActualTurno = partida.getJugadorDeTurno().getId();
        partida.tomarPozo(idActualTurno);
    }

    public void bajarJugada(List<Ficha> jugada, boolean esEscalera){
        int idActualTurno = partida.getJugadorDeTurno().getId();
        partida.bajarJugada(idActualTurno,jugada,esEscalera);
    }

    public void agregarFichaAJugada(int indiceJugada, Ficha ficha){
        int idActualTurno = partida.getJugadorDeTurno().getId();
        partida.agregarFichaAJugada(idActualTurno,indiceJugada,ficha);
    }

    public void tirarFicha(Ficha ficha){
        int idActualTurno = partida.getJugadorDeTurno().getId();
        partida.tirarFicha(idActualTurno,ficha);
    }

    @Override
    public void actualizar(IObservable obs, Object evento){
        Evento e = (Evento) evento;

        IJugador jugadorDeTurno = partida.getJugadorDeTurno();
        int cantidadFichasPila = partida.cantidadDeFichasEnPila();
        List<Ficha> pozo = partida.getPozo();

        switch (e){
            case COMIENZA_RONDA,CAMBIO_TURNO:
                vista.mostrarMesa(jugadorDeTurno,cantidadFichasPila,pozo,jugadores);
                break;

            case CAMBIO_ESTADO_TURNO,CAMBIO_MESA:
                vista.mostrarMesa(jugadorDeTurno,cantidadFichasPila,pozo,jugadores);
                if(partida.getFaseTurno() == FaseTurno.JUGAR){
                    vista.mostrarOpcionesDeJuego();
                }
                break;

            case RONDA_TERMINADA:
                vista.mostrarMensaje("\n=== FIN DE LA RONDA: " + partida.getUltimoMensaje() + " ===");
                break;

            case PARTIDA_TERMINADA:
                vista.mostrarMesa(jugadorDeTurno,cantidadFichasPila,pozo,jugadores);
                vista.mostrarMensaje("\n=== FIN DE LA PARTIDA: " + partida.getUltimoMensaje() + " ===");
        }
    }

    public FaseTurno getFaseTurno(){
        return partida.getFaseTurno();
    }

    public List<Ficha> getFichasDeAtrilActual(){
        return partida.getJugadorDeTurno().getAtril().getFichasAtril();
    }

    public void setVista(IVista vista) {
        this.vista = vista;
    }
}
