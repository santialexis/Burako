package Burako.Modelo;

import java.util.List;
import java.util.Random;

public class GestorTurnos {
    private final List<IJugador> jugadores;
    private int indiceTurnoActual;
    private FaseTurno faseTurno;
    private boolean esPrimerTurno;

    public GestorTurnos(List<IJugador> jugadores){
        this.jugadores = jugadores;
        indiceTurnoActual = turnoInicial(jugadores);
        this.faseTurno = FaseTurno.ROBAR;
        esPrimerTurno = true;
    }

    private int turnoInicial(List<IJugador> jugadores){
        return new Random().nextInt(jugadores.size());
    }

    public IJugador getJugadorTurno(){
        return jugadores.get(indiceTurnoActual);
    }

    public FaseTurno getFaseTurno(){
        return faseTurno;
    }

    public boolean getEsPrimerTurno(){
        return esPrimerTurno;
    }

    public void pasoPrimerTurno(){
        esPrimerTurno = false;
    }

    public void pasarAFaseJuego(){
        faseTurno = FaseTurno.JUGAR;
    }

    public void siguienteTurno(){
        indiceTurnoActual = (indiceTurnoActual + 1) % jugadores.size();
        faseTurno = FaseTurno.ROBAR;
    }
}
