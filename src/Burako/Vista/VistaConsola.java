package Burako.Vista;

import Burako.Controlador.Controlador;
import Burako.Modelo.*;

import java.util.*;

public class VistaConsola implements IVista{
    private final Controlador controlador;
    private Scanner scanner;
    private boolean ejecutando = false;

    public VistaConsola(Controlador controlador){
        this.controlador = controlador;
        this.scanner = new Scanner(System.in);
        this.controlador.setVista(this);
    }

    @Override
    public void iniciarVista(){
        ejecutando = true;
        System.out.println("==================== BURAKO ====================");

        // cargar jugadores
        for(int i=0; i < 2; i++){
            System.out.print("Jugador " + (i+1) + ": ");
            String nombre = scanner.nextLine();
            try {
                controlador.conectarJugador(nombre);
            } catch (IllegalArgumentException e) {
                mostrarError("Nombre no valido: " + e.getMessage());
                i--;
            }
        }

        controlador.comenzarJuego();

        while(ejecutando){
            System.out.print("Elija una opcion: ");
            if(controlador.getFaseTurno() == FaseTurno.ROBAR){
                String opcion = scanner.nextLine().trim();
                procesarFaseRobar(opcion);
            } else {
                String opcion = scanner.nextLine().trim();
                procesarFaseJugar(opcion);
            }
        }
    }

    @Override
    public void mostrarOpcionesDeRobo() {
        System.out.println("\n--- OPCIONES DE ROBO ---");
        System.out.println("1. Robar una ficha de la pila");
        System.out.println("2. Tomar el pozo");
    }

    private void procesarFaseRobar(String opcion){
        switch (opcion) {
            case "1":
                this.controlador.robarDePila();
                break;
            case "2":
                this.controlador.tomarPozo();
                break;
            default:
                mostrarError("Opcion invalida.");
                break;
        }
    }

    @Override
    public void mostrarOpcionesDeJuego(){
        System.out.println("\n--- OPCIONES DE JUEGO ---");
        System.out.println("1. Bajar nueva jugada");
        System.out.println("2. Agregar ficha a jugada en mesa");
        System.out.println("3. Tirar ficha (terminar turno)");
    }

    private void procesarFaseJugar(String opcion){
        switch (opcion){
            case "1":

        }
    }

    @Override
    public void mostrarMesa(IJugador jugadorDeTurno, int cantidadPila, List<Ficha> pozo, List<IJugador> jugadores){
        System.out.println("\n=======================================================");
        System.out.println("TURNO DE: " + jugadorDeTurno.getNombre());
        System.out.println("=======================================================");
        System.out.println("PILA: " + cantidadPila + " fichas restantes");
        System.out.println("POZO: " + (pozo.isEmpty() ? "(vacío)" : pozo));

        System.out.println("\n--- JUGADAS EN MESA ---");
        for (IJugador j : jugadores) {
            mostrarJugadasEnMesa(j);
        }

        System.out.println("\n--- TU ATRIL (" + jugadorDeTurno.getNombre() + ") ---");
        mostrarAtril(jugadorDeTurno.getAtril().getFichasAtril());
    }

    private void mostrarAtril(List<Ficha> atril){
        Color colorActual = null;
        for (Ficha f : atril){
            if (f.getColor() != colorActual){
                if(colorActual != null){
                    System.out.println();
                }
                colorActual = f.getColor();
                String grupoFichas = (colorActual == Color.SIN_COLOR) ? "COMODIN" : colorActual.name();
                System.out.print(grupoFichas + ":_");
            }
            System.out.print("[" + f + "]_");
        }
        System.out.println();
    }

    private void mostrarJugadasEnMesa(IJugador jugador){
        System.out.println("Jugadas de " + jugador.getNombre() + ":");
        System.out.println("==========================================");
        for (Jugada j : jugador.getJugadasEnMesa()){
            System.out.println(j);
        }
        System.out.println("==========================================");
    }

    public void mostrarMensaje(String mensaje){
        System.out.println(mensaje);
    }

    public void mostrarError(String mensaje){
        System.out.println("[ERROR]: " + mensaje);
    }
}
