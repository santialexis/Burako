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
        esPrimerTurno = true;
    }

    private int turnoInicial(List<IJugador> jugadores){
        Random rand = new Random();
        int mayorNumero = 0;
        int indiceJugadorInicial = 0;

        for(int i=0; i < jugadores.size(); i++){
            int dado = rand.nextInt(1,7);
            if(dado > mayorNumero){
                mayorNumero = dado;
                indiceJugadorInicial = i;
            }
        }
        return indiceJugadorInicial;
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

    public void pasarAFaseJuego(){
        this.faseTurno = FaseTurno.JUGAR;
    }

    public void setPrimerTurno(boolean esPrimerTurno){
        this.esPrimerTurno = esPrimerTurno;
    }

    public void siguienteTurno(){
        this.indiceTurnoActual = (this.indiceTurnoActual + 1) % jugadores.size();
        this.faseTurno = FaseTurno.ROBAR;
    }
}
