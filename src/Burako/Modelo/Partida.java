package Burako.Modelo;

import Burako.Observer.Observable;

import java.util.*;

public class Partida extends Observable {
    private final Map<Integer, IJugador> jugadores;
    private final Map<Integer, Integer> puntajes;
    private final Map<Integer, Integer> puntosUltimaRonda = new HashMap<>();
    private final List<Ficha> fichasDelJuego;
    private Mesa mesa;
    private boolean enCurso;
    private final int PUNTAJE_GANADOR = 2000;

    public Partida(){
        jugadores = new HashMap<>();
        puntajes = new HashMap<>();
        fichasDelJuego = crearFichasDelJuego();
        enCurso = false;
    }

    private List<Ficha> crearFichasDelJuego() {
        List<Ficha> fichasJuego = new ArrayList<>();

        for (int j = 0; j < 2; j++){
            for (Color col : Color.values()){
                if(col.equals(Color.SIN_COLOR)){continue;}
                for (int num = 1; num <= 13; num++){
                    fichasJuego.add(new Ficha(num,col));
                }
            }
            fichasJuego.add(new Ficha(0, Color.SIN_COLOR));
        }
        return fichasJuego;
    }

    public void conectarJugador(String nombre){
        IJugador j = new Jugador(nombre);
        jugadores.put(j.getId(),j);
        puntajes.put(j.getId(),0);
    }

    public void iniciarPartida(){
        this.enCurso = true;
        iniciarNuevaRonda();
    }

    public void iniciarNuevaRonda(){
        for (IJugador j : jugadores.values()){
            j.getAtril().vaciarAtril();
            j.getMuerto().limpiarMuerto();
        }
        this.mesa = new Mesa(new ArrayList<>(jugadores.values()),this.fichasDelJuego);
        notificarObservadores(Evento.COMENZO_RONDA);
    }

    public void usarPrimerTurno(int idJugador){
        mesa.usarPrimerTurno(idJugador);
        notificarObservadores(Evento.CAMBIO_MESA);
    }

    public void descartarPrimerTurno(){
        mesa.pasoPrimerTurno();
    }

    public void robarDePila(int idJugador){
        if(!mesa.puedeRobar(idJugador)){
            notificarObservadores(Evento.TURNO_INVALIDO);
            return;
        }

        Ficha fichaTomada = mesa.robarDePila(idJugador);

        if(fichaTomada != null){
            notificarObservadores(Evento.CAMBIO_MESA);
            if(mesa.esPrimerTurno()){
                notificarObservadores(Evento.PRIMER_TURNO);
            }
        } else {
            notificarObservadores(Evento.PILA_ESTA_VACIA);
        }
    }

    public void tomarPozo(int idJugador){
        if(!mesa.puedeRobar(idJugador)){
            notificarObservadores(Evento.TURNO_INVALIDO);
            return;
        }
        if(mesa.robarPozo(idJugador)){
            notificarObservadores(Evento.CAMBIO_MESA);
        } else {
            notificarObservadores(Evento.POZO_ESTA_VACIO);
        }
    }

    public void bajarJugada(int idJugador, List<Ficha> jugada, boolean esEscalera){
        if(!mesa.puedeJugar(idJugador)){
            notificarObservadores(Evento.TURNO_INVALIDO);
            return;
        }
        if(mesa.bajarJugada(idJugador,jugada,esEscalera)){
            if(mesa.terminoLaRonda()){
                finalizarRonda();
            } else {
                notificarObservadores(Evento.CAMBIO_MESA);
            }
        } else {
            notificarObservadores(Evento.JUGADA_INVALIDA);
        }
    }

    public void agregarFichaAJugada(int idJugador, int indiceJugada, Ficha ficha){
        if(!mesa.puedeJugar(idJugador)){
            notificarObservadores(Evento.TURNO_INVALIDO);
            return;
        }
        if (mesa.agregarFichaAJugada(idJugador,indiceJugada,ficha)){
            if(mesa.terminoLaRonda()){
                finalizarRonda();
            } else {
                notificarObservadores(Evento.CAMBIO_MESA);
            }
        } else {
            notificarObservadores(Evento.JUGADA_INVALIDA);
        }
    }

    public void tirarFicha(int idJugador, Ficha ficha){
        if(!mesa.puedeJugar(idJugador)){
            notificarObservadores(Evento.TURNO_INVALIDO);
            return;
        }
        if(mesa.tirarFicha(idJugador,ficha)){
            if(mesa.terminoLaRonda() || mesa.pilaEstaVacia()){
                finalizarRonda();
            } else {
                notificarObservadores(Evento.CAMBIO_TURNO);
            }
        } else {
            notificarObservadores(Evento.JUGADA_INVALIDA);
        }
    }

    private void finalizarRonda(){
        puntosUltimaRonda.clear();
        for (IJugador j : jugadores.values()){
            int pts = mesa.calcularPuntosDeRonda(j);
            puntosUltimaRonda.put(j.getId(),pts);
            puntajes.merge(j.getId(),pts,Integer::sum);
        }

        boolean alguienGano = puntajes.values().stream().anyMatch(p -> p >= PUNTAJE_GANADOR);

        if(alguienGano){
            this.enCurso = false;
            notificarObservadores(Evento.PARTIDA_TERMINADA);
        } else {
            notificarObservadores(Evento.RONDA_TERMINADA);
            iniciarNuevaRonda();
        }
    }

    public List<Jugada> solicitarJugadasEnMesa(int idJugador){
        return mesa.getJugadasEnMesaDeJugador(idJugador);
    }

    public boolean isEnCurso(){
        return enCurso;
    }

    public List<IJugador> getJugadores(){
        return new ArrayList<>(jugadores.values());
    }

    public int getPuntajeJugador(int idJugador){
        return puntajes.get(idJugador);
    }

    public int getCantidadDeFichasPila(){
        return mesa.getCantidadDeFichasPila();
    }

    public List<Ficha> getPozo(){
        return mesa != null ? mesa.getPozo() : Collections.emptyList();
    }

    public IJugador getJugadorDeTurno(){
        return mesa.getJugadorDeTurno();
    }

    public FaseTurno getFaseTurno(){
        return mesa.getFaseTurno();
    }

    public String getJugadorQueCorto() {
        IJugador corto = mesa != null ? mesa.getJugadorQueCorto() : null;
        return corto != null ? corto.getNombre() : null;
    }

    public void probarCortarRonda() {
        mesa.probarCortarConCanasta();
        finalizarRonda();
    }

    public void probarGanarPartida() {
        IJugador j = mesa.getJugadorDeTurno();
        puntajes.put(j.getId(), PUNTAJE_GANADOR);
        mesa.probarCortarConCanasta();
        finalizarRonda();
    }

    public void probarDejarAUnaFIcha() {
        mesa.probarDejarAUnaFicha();
        notificarObservadores(Evento.CAMBIO_MESA);
    }

    public void probarTomarMuertoAlBajar() {
        mesa.probarTomarMuertoAlBajar();
        notificarObservadores(Evento.CAMBIO_MESA);
    }
}