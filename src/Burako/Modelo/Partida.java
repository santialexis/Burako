package Burako.Modelo;

import Burako.Observer.Evento;
import Burako.Observer.Observable;
import Burako.Observer.Observador;

import java.util.*;
import static Burako.Modelo.Reglas.*;

public class Partida implements Observable {
    private List<Jugador> jugadores;
    private Mesa mesa;
    private int turno;
    private boolean primerTurno; //en el primer turno puede tomar hasta 2 fichas
    private boolean enCurso;
    private List<Observador> observadores;

    public Partida(List<Jugador> jugadores){
        this.jugadores = jugadores;
        this.mesa = new Mesa();
        this.enCurso = true;
        this.primerTurno = true;
        this.turno = turnoInicial(jugadores);
        repartirFichas(jugadores,mesa);
    }

    public void setEnCurso(boolean enCurso){
        this.enCurso = enCurso;
    }

    /* METODOS DE PARTIDA */
    private int turnoInicial(List<Jugador> jugadores){
        Random rand = new Random();
        int mayorNumero = -1;
        Jugador jugadorInicial = jugadores.get(0);

        for(Jugador j : jugadores){
            int num = rand.nextInt(1,7);
            notificarObservador(Evento.TIRO_DADO, j, num);
            if(num > mayorNumero){
                mayorNumero = num;
                jugadorInicial = j;
            }
        }
        notificarObservador(Evento.COMIENZA_PARTIDA,jugadorInicial);
        return jugadores.indexOf(jugadorInicial);
    }

    public void iniciarPartida(){
        while(enCurso){
            Jugador actual = jugadores.get(turno);
            notificarObservador(Evento.INICIA_TURNO,actual,mesa); //turno del jugador actual

            if(mesa.pilaVacia() && mesa.pozoVacio() && enCurso){ //verificar fin por falta de fichas
                notificarObservador(Evento.MESA_SIN_FICHAS);
                enCurso = false;
            }

            turno = (turno + 1) % jugadores.size(); //siguiente turno
        }

        for(Jugador jug : jugadores){ //calcular los puntos de todos los jugadores al terminar partida
            jug.setPuntaje(calcularPuntos(jug));
        }
    }

    public void recogerFichas(int opcion, Jugador jugador){
        Ficha fichaPila; //guarda la ficha a tomar si se toma de la pila
        if(opcion == 1){
            fichaPila = mesa.robarDePila();
            if(fichaPila != null){
                jugador.tomarFicha(fichaPila);
                notificarObservador(Evento.FICHA_TOMADA,fichaPila);
                if(primerTurno){
                    notificarObservador(Evento.PRIMER_TURNO,jugador,fichaPila);
                }
            }
        } else {
            if(!mesa.pozoVacio()){
                jugador.tomarPozo(mesa.robarPozo());
                notificarObservador(Evento.POZO_TOMADO);
            } else {
                notificarObservador(Evento.POZO_VACIO);
            }
        }
    }

    public void usarPrimerTurno(Jugador jugador, Ficha fichaTomada){
        jugador.descartarFicha(fichaTomada);
        mesa.fichaAlPozo(fichaTomada);
        Ficha fichaNueva = mesa.robarDePila();
        jugador.tomarFicha(fichaNueva);
        notificarObservador(Evento.FICHA_TOMADA);
        primerTurno = false;
    }

    public void jugarTurno(int opcion, Jugador jugador){
        boolean descarto = false; //puede jugar hasta que descarte una fich
        Ficha fichaDescarte; //ficha a descartar
        Jugada jugadaMod; //jugada a modificar (si se quiere)
        Ficha fichaAdd; //ficha a agregar a la jugada (si se quiere)

        while(!descarto && !jugador.atrilVacio()){ //juega hasta que descarte una ficha o se quede sin
            notificarObservador(Evento.CAMBIO_ATRIL,jugador);

            switch (opcion) {
                case 1:
                    notificarObservador(Evento.JUGADA_BAJADA,jugador);

                    jugador.jugarFichas(jugador.armarJugada());
                    if(jugador.atrilVacio()){
                        jugador.intentarCortar(this);
                    }
                    limpiar();
                    break;

                case 2:
                    if((jugadaMod = jugador.elegirJugada()) != null && (fichaAdd = jugador.elegirFicha()) != null){
                        jugador.agregarFichaAJugada(fichaAdd,jugadaMod);
                        if(jugador.atrilVacio()){
                            jugador.intentarCortar(this);
                        }
                    }
                    limpiar();
                    break;

                case 3:
                    if(jugador.getJugadasEnMesa().isEmpty()){
                        System.out.println("-> No tiene jugadas en mesa... <-");
                    } else {
                        jugador.mostrarJugadas();
                    }
                    continuar();
                    limpiar();
                    break;

                case 4:
                    if((fichaDescarte = jugador.elegirFicha()) != null){
                        mesa.fichaAlPozo(fichaDescarte);
                        jugador.descartarFicha(fichaDescarte);
                        descarto = true;
                        if(jugador.atrilVacio()){
                            jugador.intentarCortar(this);
                        }
                    }
                    limpiar();
                    break;

                default:
                    System.out.println("Opcion invalida!");
                    break;
            }
        }
    }

    @Override
    public void agregarObservador(Observador observador) {
        observadores.add(observador);
    }

    @Override
    public void quitarObservador(Observador observador) {
        observadores.remove(observador);
    }

    @Override
    public void notificarObservador(Evento e, Object... obj) {
        for(Observador obs : observadores){
            obs.actualizar(e,obj);
        }
    }
}