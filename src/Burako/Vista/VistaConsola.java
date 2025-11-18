package Burako.Vista;

import Burako.Modelo.*;

import java.util.*;

import static Burako.Modelo.Reglas.calcularPuntos;
import static Burako.Modelo.Reglas.esCanastaPura;

public class VistaConsola {
    private Scanner scan = new Scanner(System.in);

    public void mostrarMensaje(String mensaje){
        System.out.println(mensaje);
    }

    public void continuar(){
        System.out.println("\n== Presione ENTER para continuar... ==");
        Scanner scan = new Scanner(System.in);
        scan.nextLine();
    }

    public void limpiar() {
        for (int i = 0; i < 40; i++) {
            System.out.println();
        }
    }

    public void modoDeJuego(){
        System.out.println("Ingrese la cantidad de jugadores");
        System.out.println("2 jugadores -> 1 vs 1");
        System.out.println("4 jugadores -> 2 vs 2");
        System.out.print("-> ");
    }

    public void ganador(Jugador j){
        System.out.println("===================================================");
        System.out.println("EL JUGADOR " + j.getNombre().toUpperCase() + " HA GANADO LA PARTIDA!");
        System.out.println("===================================================");
    }

    public void empate(List<Jugador> ganadores){
        System.out.println("===================================================");
        System.out.println("HA HABIDO UN EMPATE ENTRE LOS JUGADORES:");
        for(Jugador j : ganadores){
            System.out.println(j);
        }
        System.out.println("===================================================");
    }

    public void menuIniciarTurno(Jugador j, Mesa m){
        limpiar();
        System.out.println("\n==== Turno de " + j.getNombre() + " ====");

        System.out.println("\nATRIL:");
        mostrarAtril(j);

        System.out.println("\nJUGADAS:");
        mostrarJugadas(j);

        System.out.print("\nPOZO: ");
        mostrarPozo(m);

        System.out.println("\n1 -> Levantar ficha de la pila <-");
        System.out.println("2 -> Levantar fichas del pozo <-");
    }

    public void mostrarOpcionesJuego(){
        System.out.println("\n==== Seleccione una opcion ====");
        System.out.println("1 -> Bajar jugada del atril <-");
        System.out.println("2 -> Agregar ficha a jugada <-");
        System.out.println("3 -> Mostrar jugadas <-");
        System.out.println("4 -> Descartar ficha (termina turno) <-");
    }

    public int pedirOpcionValida(int min, int max){
        int opcion;
        System.out.print("-> ");
        while(true){
            String num = scan.nextLine();
            num = num.strip();
            if(num.matches("\\d+")){
                opcion = Integer.parseInt(num);
                if(opcion >= min && opcion <= 4){
                    return opcion;
                } else {
                    System.out.print("Opcion invalida! -> ");
                }
            } else {
                System.out.print("Opcion invalida! -> ");
            }
        }
    }

    public int pedirOpcion(){
        int opcion;
        System.out.print("-> ");
        while(true){
            String num = scan.nextLine();
            num = num.strip();
            if(num.matches("\\d+")){
                opcion = Integer.parseInt(num);
                return opcion;
            } else {
                System.out.print("Opcion invalida! -> ");
            }
        }
    }

    public void mostrarPuntajes(List<Jugador> jugadores){
        for(Jugador jug : jugadores){ //calcular los puntos de todos los jugadores al terminar partida
            System.out.println("-> " + jug);
        }
        continuar();
    }

    public String pedirNombre(){
        String nombre = scan.nextLine();
        return nombre;
    }

    public void mostrarAtril(Jugador j){
        Map<Color, List<Ficha>> gruposFichas = new LinkedHashMap<>();
        for(Color c : Color.values()){
            gruposFichas.put(c, new ArrayList<>());
        }

        for(Ficha f : j.getAtril()){
            gruposFichas.get(f.getColor()).add(f);
        }

        for(List<Ficha> grupo : gruposFichas.values()){
            grupo.sort(Comparator.comparingInt(Ficha::getNumero));
        }

        for(Color c : Color.values()){
            List<Ficha> grupo = gruposFichas.get(c);
            if(!grupo.isEmpty()){
                System.out.print(c.emoji() + " ");
                for(Ficha f : grupo){
                    System.out.print("[" + f.toString() + "]");
                }
                System.out.println();
            }
        }
    }

    public void mostrarJugadas(Jugador jug){
        List<Jugada> jugadas = jug.getJugadasEnMesa();
        for(int j=0; j < jugadas.size(); j++){
            System.out.println((j+1) + "º jugada:");
            Jugada jugada = jugadas.get(j);
            for(Ficha f : jugada.getFichas()){
                System.out.print(" [" + f.toString() + "]");
            }
            if(jugada.esCanasta()){
                if(esCanastaPura(jugada)){
                    System.out.print(" (Canasta pura)");
                } else {
                    System.out.print(" (Canasta impura)");
                }
            }
            System.out.println();
        }
    }

    public void mostrarPozo(Mesa m){
        if(m.getPozo().isEmpty()){
            System.out.println("El pozo esta vacio...");
        } else {
            for(Ficha f : m.getPozo()){
                System.out.print("[" + f.toString() + "]");
            }
        }
    }
}
