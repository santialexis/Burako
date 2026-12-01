package Burako.Vista;

import Burako.Controlador.Controlador;
import Burako.Modelo.*;
import java.util.*;

public class VistaConsola implements IVista{
    private final Controlador controlador;
    private final Scanner scanner;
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

        int cantidadJugadores = pedirCantidadJugadores();
        List<String> nombres = new ArrayList<>();

        for(int i=0; i < cantidadJugadores; i++){
            System.out.print("Jugador " + (i + 1) + ": ");
            String nombre = scanner.nextLine();
            if(!nombres.contains(nombre)){
                nombres.add(nombre);
            } else {
                mostrarError("El nombre ya pertenece a un jugador!");
                i--;
            }
        }

        for(String n : nombres){
            controlador.conectarJugador(n);
        }

        controlador.comenzarJuego();

        while(ejecutando){
            if(controlador.esFaseRobo()){
                mostrarOpcionesDeRobo();
                System.out.print("Elija una opcion: ");
                String opcion = scanner.nextLine().trim();
                procesarFaseRobar(opcion);
            } else {
                mostrarOpcionesDeJuego();
                System.out.print("Elija una opcion: ");
                String opcion = scanner.nextLine().trim();
                procesarFaseJugar(opcion);
            }
        }
    }

    private int pedirCantidadJugadores(){
        while(true){
            System.out.print("Cantidad de jugadores (2 a 4): ");
            String cantidad = scanner.nextLine().trim();
            try {
                int cant = Integer.parseInt(cantidad);
                if(cant >= 2 && cant <= 4){
                    return cant;
                }
                mostrarError("Deben ser entre 2 y 4 jugadores!");
            } catch (NumberFormatException e) {
                mostrarError("Ingrese una opcion valida!");
            }
        }
    }

    @Override
    public void detenerVista(){
        ejecutando = false;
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
        System.out.println("4. Probar cortar la ronda");
        System.out.println("5. Probar ganar la partida");
        System.out.println("6. Probar dejar jugador con una ficha");
        System.out.println("7. Probar toma de muerto");
    }

    private void procesarFaseJugar(String opcion){
        switch (opcion){
            case "1":
                pedirFichasParaBajar();
                break;

            case "2":
                pedirJugadaYFichaParaModificar();
                break;

            case "3":
                pedirFichaParaTirar();
                break;

            case "4":
                controlador.probarCortarRonda();
                break;

            case "5":
                controlador.probarGanarPartida();
                break;

            case "6":
                controlador.probarDejarAUnaFicha();
                break;

            case "7":
                controlador.probarTomarMuerto();
                break;

            default:
                mostrarError("Opcion invalida.");
                break;
        }
    }

    private void pedirFichasParaBajar(){
        Integer tipoJugada = pedirInt("Tipo de jugada: 1. Escalera | 2. Pierna | 0. Salir");
        if(tipoJugada == null || tipoJugada == 0){ //seleccionar el tipo de jugada
            return;
        }

        if(tipoJugada != 1 && tipoJugada != 2){
            mostrarError("Tipo de jugada invalida!");
            return; //validar tipo de jugada valida
        }
        boolean esEscalera = (tipoJugada == 1);

        System.out.println("Ingrese las posiciones de las fichas a jugar separadas por comas [Ej: 2,7,5] (0. Salir)");
        String posiciones = scanner.nextLine().trim();
        //pedir indices de las fichas a jugar en un solo string
        if(posiciones.isEmpty() || posiciones.equals("0")){
            return;
        }

        //separar el string por comas
        String[] indices = posiciones.split("[,\\s+]");
        List<Integer> fichas = new ArrayList<>();

        try {
            for(String s : indices){
                fichas.add(Integer.parseInt(s));
            }
        } catch (NumberFormatException e){
            mostrarError("Posiciones de fichas invalidas!");
            return;
        }

        controlador.bajarJugadaPorIndices(fichas,esEscalera);
    }

    private void pedirJugadaYFichaParaModificar(){
        int idJugador = controlador.solicitarIdJugadorDeTurno();
        List<Jugada> jugadas = controlador.solicitarJugadasEnMesa(idJugador);

        if(jugadas.isEmpty()){ //validar si no hay jugadas para modificar
            mostrarError("No hay jugadas para modificar!");
            return;
        }

        System.out.println("--- Jugadas en mesa ---");
        for(int i=0; i<jugadas.size(); i++){
            System.out.println((i+1) + ". " + jugadas.get(i));
        }

        Integer indiceJugada = pedirInt("Indice de la jugada a modificar (0. Salir): ");
        if(indiceJugada == null || indiceJugada == 0){
            mostrarError("Indice de jugadas invalido!");
            return;
        }

        Integer indiceFicha = pedirInt("Indice de la ficha a agregar (0. Salir)");
        if(indiceFicha == null || indiceFicha == 0){
            mostrarError("Indice de ficha invalido!");
            return;
        }

        controlador.agregarFichaAJugadaPorIndice(indiceJugada,indiceFicha);
    }

    private void pedirFichaParaTirar(){
        Integer indiceFicha = pedirInt("Indice de la ficha a tirar (0. salir): ");
        if (indiceFicha == null || indiceFicha == 0){
            return;
        }
        controlador.tirarFichaPorIndice(indiceFicha);
    }

    private Integer pedirInt(String msj){
        System.out.println(msj);
        System.out.print("-> ");
        String indice = scanner.nextLine().trim();
        try {
            return Integer.parseInt(indice);
        } catch (NumberFormatException e) {
            mostrarError("Opcion invalida!");
            return null;
        }
    }

    @Override
    public void mostrarYProcesarOpcionesPrimerTurno(){
        System.out.println("--- Descartar primera ficha? (Primer turno) ---");
        System.out.println("1. Descartar y tomar otra");
        System.out.println("2. Conservar ficha tomada");

        String opcion = scanner.nextLine().trim();
        while(!opcion.equals("1") && !opcion.equals("2")){
            mostrarError("Opcion invalida! (1 o 2)");
            opcion = scanner.nextLine().trim();
        }

        if(opcion.equals("1")){
            controlador.usarPrimerTurno();
        } else {
            controlador.descartarPrimerTurno();
        }
    }

    @Override
    public void mostrarMesa(IJugador jugadorDeTurno, int cantidadPila, List<Ficha> pozo, List<IJugador> jugadores){
        System.out.println("\n=======================================================");
        System.out.println("TURNO DE: " + jugadorDeTurno.getNombre());
        System.out.println("=======================================================");
        System.out.println("PILA: " + cantidadPila + " fichas restantes");
        System.out.println("POZO: " + (pozo.isEmpty() ? "vacio..." : pozo));

        System.out.println("\n--- JUGADAS EN MESA ---");
        for (IJugador j : jugadores) {
            mostrarJugadasEnMesa(j);
        }

        System.out.println("\n------ ATRIL ------");
        mostrarAtril(jugadorDeTurno.getAtril());
    }

    private void mostrarAtril(Atril atril){
        List<Ficha> fichas = atril.getFichasAtril();
        Color colorAnterior = null;
        for (int i = 0; i < fichas.size(); i++){
            Ficha f = fichas.get(i);
            if(colorAnterior != f.getColor()){
                colorAnterior = f.getColor();
                System.out.println();
                System.out.print("  ");
            }
            System.out.print((i + 1) + ":" + f + "  ");
        }
        System.out.println();
    }

    private void mostrarJugadasEnMesa(IJugador jugador){
        String estadoMuerto = jugador.getMuerto().muertoFueTomado() ? "muerto tomado" : "con muerto";
        System.out.println("Jugadas de " + jugador.getNombre() + " (" + estadoMuerto + "):");

        System.out.println("=========================================");
        List<Jugada> jugadas = controlador.solicitarJugadasEnMesa(jugador.getId());

        if(jugadas.isEmpty()){
            System.out.println("(sin jugadas)");
        } else {
            for (int i = 0; i < jugadas.size(); i++){
                System.out.println((i + 1) + ". " + jugadas.get(i));
            }
        }
        System.out.println("-----------------------------------------");
    }

    private void mostrarPuntajes(){
        String quienCorto = controlador.getJugadorQueCorto();

        System.out.println(quienCorto != null ? "Corto: " + quienCorto : "No hay mas fichas en la pila!");
        for (String p : controlador.getPuntajes()) {
            System.out.println(p);
        }
    }

    @Override
    public void mostrarFinDeRonda(){
        System.out.println("===== FIN DE LA RONDA =====");
        mostrarPuntajes();
        System.out.println("Presione ENTER para jugar la siguiente ronda...");
        continuar();
    }

    @Override
    public void mostrarFinDePartida(){
        mostrarFinDeRonda();
        System.out.println("===== FIN DE LA PARTIDA =====");
    }

    @Override
    public void mostrarMensaje(String mensaje){
        System.out.println(mensaje);
    }

    @Override
    public void mostrarError(String mensaje){
        System.out.println("[ERROR]: " + mensaje);
    }

    private void continuar(){
        scanner.nextLine();
    }
}
