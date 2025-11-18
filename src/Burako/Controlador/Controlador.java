package Burako.Controlador;

import Burako.Modelo.*;
import Burako.Observer.Evento;
import Burako.Observer.Observador;
import Burako.Vista.VistaConsola;
import java.util.List;

public class Controlador implements Observador {
    private Partida partida;
    private VistaConsola vista;

    public Controlador(Partida partida, VistaConsola vista){
        this.partida = partida;
        this.vista = vista;
        this.partida.agregarObservador(this);
    }

    public void iniciar(){
        int opcion = vista.pedirOpcion();
        while(opcion != 2 && opcion != 4){
            vista.mostrarMensaje("Opcion invalida -> ");
            opcion = vista.pedirOpcion();
        }
    }

    @Override
    public void actualizar(Evento e, Object... obj) {
        switch (e){
            case TIRO_DADO:
                vista.mostrarMensaje("El jugador " + ((Jugador) obj[0]).getNombre() + " saco un " + (int) obj[1]);
                break;

            case COMIENZA_PARTIDA:
                System.out.println("\n-> Comienza " + ((Jugador) obj[0]).getNombre() + " <-");
                vista.continuar();
                break;

            case MESA_SIN_FICHAS:
                vista.mostrarMensaje("\n==== No quedan mas fichas en la mesa!!! ====\n");
                break;

            case INICIA_TURNO:
                vista.menuIniciarTurno((Jugador) obj[0], (Mesa) obj[1]);
                int opcion = vista.pedirOpcionValida(1,2);
                partida.recogerFichas(opcion,(Jugador) obj[0]);

                vista.mostrarOpcionesJuego();
                opcion = vista.pedirOpcionValida(1,4);
                partida.jugarTurno(opcion,(Jugador) obj[0]);
                break;

            case FICHA_TOMADA:
                vista.mostrarMensaje("Se levanto un " + (Ficha) obj[0]);
                vista.continuar();
                vista.limpiar();
                break;

            case PRIMER_TURNO:
                vista.mostrarMensaje("Descartar y recoger otra? (1: Si / 2: No) -> ");
                int op = vista.pedirOpcionValida(1,2);
                if(op == 1){
                    partida.usarPrimerTurno((Jugador) obj[0], (Ficha) obj[1]);
                }
                break;

            case POZO_TOMADO:
                vista.mostrarMensaje("Se ha tomado el pozo!");
                vista.continuar();
                vista.limpiar();
                break;

            case POZO_VACIO:
                vista.mostrarMensaje("\n-> El pozo no tiene fichas para levantar! <-");
                break;

            case CAMBIO_ATRIL:
                vista.mostrarMensaje("\nATRIL:");
                vista.mostrarAtril((Jugador) obj[0]);
                break;

            case JUGADA_BAJADA:


            case PARTIDA_TERMINADA:
                vista.mostrarPuntajes((List<Jugador>) obj[0]);
                break;
        }
    }
}
