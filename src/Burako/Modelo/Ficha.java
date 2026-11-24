package Burako.Modelo;

import java.util.Objects;

public class Ficha {
    private static int ID = 1;
    private final int id;
    private final int numero;
    private final Color color;
    private final int puntos;
    private final boolean comodin;

    public Ficha(int numero, Color color){
        this.id = ID++;
        this.numero = numero;
        this.color = color;
        this.puntos = puntosFicha();
        this.comodin = (numero == 0 || numero == 2);
    }

    private int puntosFicha(){
        if(numero == 0) {return 50;}
        if(numero == 1) {return 15;}
        if(numero == 2) {return 20;}
        if(numero >= 8) {return 10;}
        return 5;
    }

    //GETTERS
    public int getId(){ return id; }

    public int getNumero(){ return numero; }

    public Color getColor(){ return color; }

    public int getPuntos(){ return puntos; }

    public boolean esComodin(){ return comodin; }

    @Override
    public String toString(){
        if(numero == 0){
            return "[Comodin]";
        }
        else{
            return "[" + numero + " " + color + "]";
        }
    }

    @Override
    public boolean equals(Object o){
        if(this == o) {return true;}
        if(!(o instanceof Ficha f)) {return false;}
        return id == f.id;
    }

    @Override
    public int hashCode(){
        return Objects.hash(id);
    }
}