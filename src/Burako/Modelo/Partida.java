package Burako.Modelo;

import Burako.Observer.Observable;

import java.util.*;

public class Partida extends Observable {
    private final HashMap<Integer, IJugador> jugadores;
    private final List<Ficha> fichasDelJuego;
    private Mesa mesa;
    private boolean enCurso;
    private String ultimoMensaje = "";
    private final int PUNTAJE_GANADOR = 3000;

    //================= CONSTRUCTOR ===================
    public Partida(){
        this.jugadores = new HashMap<>();
        this.fichasDelJuego = crearFichasDelJuego();
        this.enCurso = false;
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
    //=================================================
    /* METODOS DE PARTIDA */
    public IJugador conectarJugador(String nombre){
        IJugador j = new Jugador(nombre);
        this.jugadores.put(j.getId(),j);
        return j;
    }

    public void iniciarPartida(){
        if (jugadores.size() < 2) {
            throw new IllegalStateException("Se necesitan al menos 2 jugadores.");
        }
        this.enCurso = true;
        iniciarNuevaRonda();
    }

    public void iniciarNuevaRonda(){
        for (IJugador j : jugadores.values()){
            j.limpiarParaNuevaRonda();
        }
        this.mesa = new Mesa(new ArrayList<>(jugadores.values()),this.fichasDelJuego);
        this.ultimoMensaje = "Comienza la ronda. Turno de " + mesa.getJugadorDeTurno();
        notificarObservadores(Evento.COMIENZA_RONDA);
    }

    public void robarDePila(int idJugador){
        Ficha fichaTomada = mesa.robarDePila(idJugador);
        this.ultimoMensaje = mesa.getJugadorDeTurno().getNombre() + " robo un " + fichaTomada.toString();
        notificarObservadores(Evento.CAMBIO_ESTADO_TURNO);
    }

    public void tomarPozo(int idJugador){
        int cantidad = mesa.robarPozo(idJugador);
        this.ultimoMensaje = mesa.getJugadorDeTurno().getNombre() + " tomo " + cantidad + " ficha(s) del pozo";
        notificarObservadores(Evento.CAMBIO_ESTADO_TURNO);
    }

    public void bajarJugada(int idJugador, List<Ficha> jugada, boolean esEscalera){
        mesa.bajarJugada(idJugador,jugada,esEscalera);
        this.ultimoMensaje = mesa.getJugadorDeTurno().getNombre() + " bajo una jugada.";

        if(mesa.alguienTerminoLaRonda()){
            finalizarRonda();
        } else {
            notificarObservadores(Evento.CAMBIO_MESA);
        }
    }

    public void agregarFichaAJugada(int idJugador, int indiceJugada, Ficha ficha){
        mesa.agregarFichaAJugada(idJugador,indiceJugada,ficha);
        this.ultimoMensaje = mesa.getJugadorDeTurno().getNombre() + "agrego " + ficha + " a una jugada.";

        if(mesa.alguienTerminoLaRonda()){
            finalizarRonda();
        } else {
            notificarObservadores(Evento.CAMBIO_MESA);
        }
    }

    public void tirarFicha(int idJugador, Ficha ficha){
        String quienTiroFicha = jugadores.get(idJugador).getNombre();
        mesa.tirarFicha(idJugador,ficha);

        if(mesa.alguienTerminoLaRonda()){
            finalizarRonda();
        } else {
            this.ultimoMensaje = quienTiroFicha + " tiro un " + ficha;
            notificarObservadores(Evento.CAMBIO_TURNO);
        }
    }

    private void finalizarRonda(){
        for (IJugador j : jugadores.values()){
            int puntosDeRonda = mesa.calcularPuntosDeRonda(j);
            j.sumarPuntos(puntosDeRonda);
        }

        boolean alguienGano = jugadores.values().stream().anyMatch(j -> j.getPuntaje() >= PUNTAJE_GANADOR);

        if(alguienGano){
            this.enCurso = false;
            this.ultimoMensaje = "Se ha alcanzado el puntaje ganador! (" + PUNTAJE_GANADOR + ").";
            notificarObservadores(Evento.PARTIDA_TERMINADA);
        } else {
            this.ultimoMensaje = "La ronda ha terminado, se sumaron los puntos.";
            notificarObservadores(Evento.RONDA_TERMINADA);
            iniciarNuevaRonda();
        }
    }

    public boolean isEnCurso(){
        return enCurso;
    }

    public String getUltimoMensaje(){
        return ultimoMensaje;
    }

    public IJugador getJugadorDeTurno(){
        return mesa.getJugadorDeTurno();
    }

    public FaseTurno getFaseTurno(){
        return mesa.getFaseTurno();
    }

    public int cantidadDeFichasEnPila(){
        return mesa.getCantidadDeFichasPila();
    }

    public List<Ficha> getPozo(){
        return mesa.getPozo();
    }

    public List<IJugador> getJugadores(){
        return new ArrayList<>(jugadores.values());
    }

//    public void usarPrimerTurno(Jugador jugador, Ficha fichaTomada){
//        jugador.descartarFicha(fichaTomada);
//        mesa.fichaAlPozo(fichaTomada);
//        Ficha fichaNueva = mesa.robarDePila();
//        jugador.tomarFicha(fichaNueva);
//        notificarObservador(Evento.FICHA_TOMADA);
//        primerTurno = false;
//    }
}