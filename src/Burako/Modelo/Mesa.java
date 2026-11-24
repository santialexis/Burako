package Burako.Modelo;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Stack;

public class Mesa {
    private final List<IJugador> jugadores;
    private final GestorTurnos turno;
    private final Stack<Ficha> pila;
    private final List<Ficha> pozo;

    public Mesa(List<IJugador> jugadores, List<Ficha> fichasDeJuego){
        this.jugadores = jugadores;
        this.turno = new GestorTurnos(jugadores);
        this.pila = new Stack<>();
        this.pozo = new ArrayList<>();

        List<Ficha> fichasMezcladas = new ArrayList<>(fichasDeJuego);
        Collections.shuffle(fichasMezcladas);
        this.pila.addAll(fichasMezcladas);
        repartirFichas();
    }

    private void repartirFichas(){
        for(IJugador j : jugadores){
            //repartir fichas del atril
            for(int a=0; a < 11; a++){
                j.getAtril().agregarFicha(pila.pop());
            }
            //repartir fichas del muerto
            for(int m=0; m < 11; m++){
                j.getMuerto().agregarFicha(pila.pop());
            }
        }
    }

    public Ficha robarDePila(int idJugador){
        puedeRobar(idJugador);
        if(pila.isEmpty()){
            throw new IllegalStateException("No quedan fichas en la pila.");
        }
        Ficha fichaTomada = pila.pop();
        turno.getJugadorTurno().getAtril().agregarFicha(fichaTomada);
        turno.pasarAFaseJuego();
        return fichaTomada;
    }

    public int robarPozo(int idJugador){
        puedeRobar(idJugador);
        if(pozo.isEmpty()){
            throw new IllegalStateException("El pozo esta vacío, roba de la pila.");
        }
        int cantidadTomada = pozo.size();
        turno.getJugadorTurno().getAtril().agregarVariasFichas(pozo);
        pozo.clear();
        turno.pasarAFaseJuego();
        return cantidadTomada;
    }

    public void bajarJugada(int idJugador, List<Ficha> jugada, boolean esEscalera){
        puedeJugar(idJugador);
        IJugador jugadorDeTurno = turno.getJugadorTurno();

        if(!jugadorDeTurno.getAtril().fichasTodasEnAtril(jugada)){
            throw new IllegalArgumentException("No estan todas las fichas de la jugada en el atril.");
        }

        Jugada nuevaJugada = esEscalera ? new Escalera(jugada) : new Pierna(jugada);
        if(!nuevaJugada.esJugadaValida()){
            throw new IllegalArgumentException("La jugada no es valida.");
        }

        jugadorDeTurno.getAtril().quitarVariasFichas(jugada);
        jugadorDeTurno.agregarJugada(nuevaJugada);
    }

    public void agregarFichaAJugada(int idJugada, int indiceJugada, Ficha ficha){
        puedeJugar(idJugada);
        IJugador jugadorDeTurno = turno.getJugadorTurno();

        if(!jugadorDeTurno.getAtril().fichaEstaEnAtril(ficha)){
            throw new IllegalArgumentException("La ficha no se encuentra en el atril.");
        }

        List<Jugada> jugadas = jugadorDeTurno.getJugadasEnMesa();
        if(indiceJugada < 0 || indiceJugada >= jugadas.size()){
            throw new IllegalArgumentException("Numero de jugada invalido.");
        }

        jugadas.get(indiceJugada).agregarFicha(ficha);
        jugadorDeTurno.getAtril().quitarFicha(ficha);
    }

    public void tirarFicha(int idJugador, Ficha ficha){
        puedeJugar(idJugador);
        IJugador jugadorDeTurno = turno.getJugadorTurno();

        if(jugadorDeTurno.getAtril().fichaEstaEnAtril(ficha)){
            throw new IllegalArgumentException("La ficha no se encuentra en el atril.");
        }

        jugadorDeTurno.getAtril().quitarFicha(ficha);
        pozo.add(ficha);
    }

    public void puedeRobar(int idJugador){
        if(turno.getJugadorTurno().getId() != idJugador){
            throw new IllegalStateException("No es tu turno.");
        }
        if(turno.getFaseTurno() != FaseTurno.ROBAR){
            throw new IllegalStateException("Ya robaste en este turno.");
        }
    }

    public void puedeJugar(int idJugador){
        if(turno.getJugadorTurno().getId() != idJugador){
            throw new IllegalStateException("No es tu turno.");
        }
        if(turno.getFaseTurno() != FaseTurno.JUGAR){
            throw new IllegalStateException("Primero se deben robar fichas.");
        }
    }

    public void siguienteTurno(){
        turno.siguienteTurno();
    }

    public int calcularPuntosDeRonda(IJugador jugador){
        int puntosDeJugadas = jugador.getJugadasEnMesa().stream().mapToInt(Jugada::calcularPuntos).sum();
        if(!jugador.hizoCanasta()){
            puntosDeJugadas = -puntosDeJugadas;
        }
        int puntosEnContraDeAtril = jugador.getAtril().calcularPuntos();
        int puntosDeMuerto = jugador.getMuerto().muertoFueTomado() ? 100 : -100;
        int puntosDeCorte = jugador.getAtril().atrilEstaVacio() ? 100 : 0;
        return puntosDeJugadas + puntosDeCorte + puntosDeMuerto - puntosEnContraDeAtril;
    }

    public boolean alguienTerminoLaRonda(){
        boolean alguienCorto = jugadores.stream().anyMatch(j -> j.getAtril().atrilEstaVacio());
        return alguienCorto || (pila.isEmpty() && pozo.isEmpty());
    }

    public IJugador getJugadorDeTurno(){
        return turno.getJugadorTurno();
    }

    public FaseTurno getFaseTurno(){
        return turno.getFaseTurno();
    }

    public int getCantidadDeFichasPila(){
        return pila.size();
    }

    public List<Ficha> getPozo(){
        return new ArrayList<>(pozo);
    }
}