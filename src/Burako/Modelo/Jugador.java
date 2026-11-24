package Burako.Modelo;


import java.util.ArrayList;
import java.util.List;

public class Jugador implements IJugador {
    private static int ID = 1;
    private final int id;
    private final String nombre;
    private Atril atril;
    private Muerto muerto;
    private List<Jugada> jugadasEnMesa;
    private int puntaje;

    public Jugador(String nombre){
        this.id = ID++;
        this.nombre = nombre;
        this.atril = new Atril();
        this.muerto = new Muerto();
        this.jugadasEnMesa = new ArrayList<>();
        this.puntaje = 0;
    }

    @Override
    public void limpiarParaNuevaRonda(){
        atril.vaciarAtril();
        muerto.limpiarMuerto();
        jugadasEnMesa.clear();
    }

    @Override
    public void agregarJugada(Jugada j){
        jugadasEnMesa.add(j);
    }

    @Override
    public void sumarPuntos(int puntos){
        this.puntaje += puntos;
    }

    //GETTERS
    @Override
    public int getId(){
        return id;
    }

    @Override
    public String getNombre(){
        return nombre;
    }

    @Override
    public Atril getAtril(){
        return atril;
    }

    @Override
    public Muerto getMuerto(){
        return muerto;
    }

    @Override
    public List<Jugada> getJugadasEnMesa(){
        return jugadasEnMesa;
    }

    @Override
    public int getPuntaje(){
        return puntaje;
    }

    @Override
    public boolean hizoCanasta(){
        return jugadasEnMesa.stream().anyMatch(j -> j.esCanasta);
    }

    @Override
    public String toString(){
        return nombre;
    }
}
