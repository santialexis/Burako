package Burako.Modelo;


import java.util.ArrayList;
import java.util.List;

public class Jugador implements IJugador {
    private static int ID = 1;
    private final int id;
    private final String nombre;
    private Atril atril;
    private Muerto muerto;

    public Jugador(String nombre){
        this.id = ID++;
        this.nombre = nombre;
        this.atril = new Atril();
        this.muerto = new Muerto();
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
    public String toString(){
        return nombre;
    }
}
