import Burako.Controlador.Controlador;
import Burako.Modelo.Partida;
import Burako.Vista.IVista;
import Burako.Vista.VistaConsola;

public class BurakoApp {
    public static void main(String[] args) {
        Partida modelo = new Partida();

        Controlador controlador = new Controlador(modelo);

        IVista vista = new VistaConsola(controlador);

        vista.iniciarVista();
    }
}