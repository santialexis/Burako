package Burako.Controlador;

import Burako.Modelo.*;
import Burako.Observer.IObservable;
import Burako.Observer.IObservador;
import Burako.Vista.IVista;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class Controlador implements IObservador {
    private final Partida partida;
    private IVista vista;

    public Controlador(Partida partida) {
        this.partida = partida;
        this.partida.agregarObservador(this);
    }

    public void conectarJugador(String nombre) {
        this.partida.conectarJugador(nombre);
    }

    public void comenzarJuego() {
        this.partida.iniciarPartida();
    }

    public void usarPrimerTurno(){
        partida.usarPrimerTurno(partida.getJugadorDeTurno().getId());
    }

    public void descartarPrimerTurno(){
        partida.descartarPrimerTurno();
    }

    public void robarDePila() {
        int idJugadorDeTurno = partida.getJugadorDeTurno().getId();
        partida.robarDePila(idJugadorDeTurno);
    }

    public void tomarPozo() {
        int idActualTurno = partida.getJugadorDeTurno().getId();
        partida.tomarPozo(idActualTurno);
    }

    public void bajarJugada(List<Ficha> jugada, boolean esEscalera) {
        int idActualTurno = partida.getJugadorDeTurno().getId();
        partida.bajarJugada(idActualTurno, jugada, esEscalera);
    }

    public void bajarJugadaPorIndices(List<Integer> indices, boolean esEscalera) {
        if (!partidaEnCurso()) {
            return;
        }

        if(indices.size() < 3){
            vista.mostrarError("La jugada debe tener 3 ficha como minimo!");
            return;
        }

        List<Ficha> fichasAtril = getFichasDeAtrilActual(); //fichas del atril
        List<Ficha> fichasValidas = new ArrayList<>(); //fichas validadas
        Set<Integer> indicesUsados = new HashSet<>(); //indices ya seleccionados

        for (int idx : indices) {
            if (idx < 1 || idx > fichasAtril.size()) { //validar indice fuera de rango
                vista.mostrarError("Indice de ficha fuera de rango: " + idx);
                return;
            }
            if (!indicesUsados.add(idx)) { //validar indices repetidos
                vista.mostrarError("Indice repetido: " + idx);
                return;
            }
            fichasValidas.add(fichasAtril.get(idx - 1));
        }
        bajarJugada(fichasValidas, esEscalera);
    }

    public void agregarFichaAJugada(int indiceJugada, Ficha ficha) {
        int idActualTurno = partida.getJugadorDeTurno().getId();
        partida.agregarFichaAJugada(idActualTurno, indiceJugada, ficha);
    }

    public void agregarFichaAJugadaPorIndice(int indiceJugada, int indiceFicha) {
        List<Jugada> jugadas = partida.solicitarJugadasEnMesa(partida.getJugadorDeTurno().getId());
        if (indiceJugada < 1 || indiceJugada > jugadas.size()) { //validar indice de jugada
            vista.mostrarError("Indice de jugada fuera de rango!");
            return;
        }

        List<Ficha> atril = getFichasDeAtrilActual();
        if (indiceFicha < 1 || indiceFicha > atril.size()) { //validar indice de ficha
            vista.mostrarError("Indice de ficha fuera de rango!");
            return;
        }
        agregarFichaAJugada(indiceJugada - 1, atril.get(indiceFicha - 1));
    }

    public void tirarFicha(Ficha ficha) {
        int idJugadorDeTurno = partida.getJugadorDeTurno().getId();
        partida.tirarFicha(idJugadorDeTurno, ficha);
    }

    public void tirarFichaPorIndice(int indiceFicha) {
        if (!partidaEnCurso()) {
            return;
        }
        List<Ficha> atril = getFichasDeAtrilActual();
        if (indiceFicha < 1 || indiceFicha > atril.size()) {
            vista.mostrarError("Indice invalido!");
            return;
        }
        tirarFicha(atril.get(indiceFicha - 1));
    }

    private boolean partidaEnCurso() {
        if (!partida.isEnCurso()) {
            if (vista != null) {
                vista.mostrarError("La partida no esta en curso.");
            }
            return false;
        }
        return true;
    }

    private void actualizarMesa() {
        vista.mostrarMesa(
                partida.getJugadorDeTurno(),
                partida.getCantidadDeFichasPila(),
                partida.getPozo(),
                partida.getJugadores());
    }

    public List<Jugada> solicitarJugadasEnMesa(int idJugador){
        return partida.solicitarJugadasEnMesa(idJugador);
    }

    public int solicitarIdJugadorDeTurno(){
        return partida.getJugadorDeTurno().getId();
    }

    public String getJugadorQueCorto(){
        return partida.getJugadorQueCorto();
    }

    public List<String> getPuntajes() {
        List<String> jugadoresYPuntos = new ArrayList<>();
        for (IJugador j : partida.getJugadores()) {
            jugadoresYPuntos.add(j.getNombre() + ": " + partida.getPuntajeJugador(j.getId()) + " pts");
        }
        return jugadoresYPuntos;
    }

    @Override
    public void actualizar(IObservable obs, Object evento) {
        Evento e = (Evento) evento;

        switch (e) {
            case COMENZO_RONDA:
                vista.mostrarMensaje("=== ¡Comenzo la ronda! ===");
                actualizarMesa();
                break;

            case PRIMER_TURNO:
                vista.mostrarYProcesarOpcionesPrimerTurno();
                break;

            case CAMBIO_MESA, CAMBIO_TURNO:
                actualizarMesa();
                break;

            case PILA_ESTA_VACIA:
                vista.mostrarError("No hay mas fichas en la pila!");
                break;

            case POZO_ESTA_VACIO:
                vista.mostrarError("El pozo esta vacio!");
                break;

            case JUGADA_INVALIDA:
                vista.mostrarError("Jugada Invalida!");
                break;

            case TURNO_INVALIDO:
                vista.mostrarError("No es tu turno!");
                break;

            case RONDA_TERMINADA:
                vista.mostrarFinDeRonda();
                break;

            case PARTIDA_TERMINADA:
                vista.mostrarFinDePartida();
                vista.detenerVista();
                break;
        }
    }

    public boolean esFaseRobo() {
        return partida.getFaseTurno() == FaseTurno.ROBAR;
    }

    public List<Ficha> getFichasDeAtrilActual() {
        return partida.getJugadorDeTurno().getAtril().getFichasAtril();
    }

    public void setVista(IVista vista) {
        this.vista = vista;
    }

    public void probarCortarRonda(){
        partida.probarCortarRonda();
    }

    public void probarGanarPartida(){
        partida.probarGanarPartida();
    }

    public void probarDejarAUnaFicha(){
        partida.probarDejarAUnaFIcha();
    }

    public void probarTomarMuerto(){
        partida.probarTomarMuertoAlBajar();
    }
}
