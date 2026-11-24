package Burako.Modelo;

import java.util.List;

public interface IJugador {
    int getId();
    String getNombre();
    Atril getAtril();
    Muerto getMuerto();
    int getPuntaje();
    List<Jugada> getJugadasEnMesa();
    void agregarJugada(Jugada j);
    boolean hizoCanasta();
    void sumarPuntos(int puntos);
    void limpiarParaNuevaRonda();
}
