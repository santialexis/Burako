package Burako.Modelo;

import java.util.*;

public class Mesa {
    private final List<IJugador> jugadores;
    private final Map<Integer, List<Jugada>> jugadasEnMesa;
    private final GestorTurnos turno;
    private final Stack<Ficha> pila;
    private final List<Ficha> pozo;
    private Ficha fichaPrimerTurno;

    public Mesa(List<IJugador> jugadores, List<Ficha> fichasDeJuego){
        this.jugadores = jugadores;
        jugadasEnMesa = new HashMap<>();
        cargarJugadores(jugadores);
        this.turno = new GestorTurnos(jugadores);
        this.pila = new Stack<>();
        this.pozo = new ArrayList<>();

        List<Ficha> fichasMezcladas = new ArrayList<>(fichasDeJuego);
        Collections.shuffle(fichasMezcladas);
        this.pila.addAll(fichasMezcladas);
        repartirFichas();
    }

    private void cargarJugadores(List<IJugador> js){
        for (IJugador j : js){
            jugadasEnMesa.put(j.getId(),new ArrayList<>());
        }
    }

    private void repartirFichas(){
        for(IJugador j : jugadores){
            //repartir fichas del atril
            for(int a=0; a < 11; a++){
                j.getAtril().agregarFicha(pila.pop());
            }
            //repartir fichas del muerto
            for(int m=0; m < 11; m++){
                j.getMuerto().agregarFicha(pila.pop());
            }
        }
    }

    public void usarPrimerTurno(int idJugador){
        tirarFicha(idJugador,fichaPrimerTurno);
        robarDePila(idJugador);
        fichaPrimerTurno = null;
        turno.pasoPrimerTurno();
    }

    public void pasoPrimerTurno(){
        fichaPrimerTurno = null;
        turno.pasoPrimerTurno();
    }

    public boolean esPrimerTurno(){
        return turno.getEsPrimerTurno();
    }

    public Ficha robarDePila(int idJugador){
        if(pila.isEmpty() || !puedeRobar(idJugador)){
            return null; //verificar que la pila tenga fichas y se pueda jugar
        }

        Ficha fichaTomada = pila.pop();
        turno.getJugadorTurno().getAtril().agregarFicha(fichaTomada);

        if(turno.getEsPrimerTurno()){ //si es el primer turno, se guarda la ficha
            fichaPrimerTurno = fichaTomada;
        }

        turno.pasarAFaseJuego();
        return fichaTomada;
    }

    public boolean robarPozo(int idJugador){
        if(pozo.isEmpty() || !puedeRobar(idJugador)){
            return false;
        }
        turno.getJugadorTurno().getAtril().agregarVariasFichas(pozo);
        pozo.clear();
        turno.pasarAFaseJuego();
        return true;
    }

    public boolean bajarJugada(int idJugador, List<Ficha> jugada, boolean esEscalera){
        if(!puedeJugar(idJugador)){
            return false; //validar turno y fase de juego
        }

        if(jugada == null || jugada.size() < 3){
            return false;
        }

        IJugador jugadorDeTurno = turno.getJugadorTurno();
        if(!jugadorDeTurno.getAtril().fichasTodasEnAtril(jugada)){
            return false; //validar que todas las fichas esten en el atril
        }

        Jugada nuevaJugada = esEscalera ? new Escalera(jugada) : new Pierna(jugada);
        if(!nuevaJugada.esJugadaValida()){
            return false; //validar jugada
        }

        boolean sonUltimasFichas = jugadorDeTurno.getAtril().getFichasAtril().size() == jugada.size();
        if(sonUltimasFichas && //si son las ultimas fichas del atril
                jugadorDeTurno.getMuerto().muertoFueTomado() && //no se tomo el muerto
                !jugadorHizoCanasta(idJugador) && //no hizo canasta aun
                !nuevaJugada.esJugadaCanasta()){ //y la jugada a bajar no es canasta
            return false; //no se puede bajar
        }

        jugadorDeTurno.getAtril().quitarVariasFichas(jugada); //quitar las fichas del atril
        jugadasEnMesa.get(idJugador).add(nuevaJugada); //agregar la jugada a la mesa
        verificarYEntregarMuerto(jugadorDeTurno); //verificar si puede tomar el muerto
        return true;
    }

    public boolean agregarFichaAJugada(int idJugador, int indiceJugada, Ficha ficha){
        if (!puedeJugar(idJugador)){
            return false; //validar turno y fase de juego
        }

        IJugador jugadorDeTurno = turno.getJugadorTurno();
        if(!jugadorDeTurno.getAtril().fichaEstaEnAtril(ficha)){
            return false; //validar que la ficha este en el atril
        }

        List<Jugada> jugadas = jugadasEnMesa.get(idJugador);
        if(ficha == null || indiceJugada < 0 || indiceJugada > jugadas.size()){
            return false; //validar indice de jugada valido
        }

        Jugada j = jugadas.get(indiceJugada);

        Jugada copia = j.esEscalera() ? new Escalera(j.getFichas()) : new Pierna(j.getFichas());
        copia.agregarFicha(ficha); //copia para validar la modificacion

        if(!copia.esJugadaValida()){
            return false; //validar la copia ya modificada
        }

        boolean esUltimaFicha = jugadorDeTurno.getAtril().getFichasAtril().size() == 1;
        if(esUltimaFicha && //si es la ultima ficha
                jugadorDeTurno.getMuerto().muertoFueTomado() && //el muerto fue tomado
                !jugadorHizoCanasta(idJugador) && //no se hizo canasta aun
                !copia.esJugadaCanasta()){ //y la modificacion no forma una canasta
            return false; //no se puede bajar la ficha
        }

        j.agregarFicha(ficha); //se agrega la ficha a la jugada original
        jugadorDeTurno.getAtril().quitarFicha(ficha); //se quita la ficha del atril
        verificarYEntregarMuerto(jugadorDeTurno); //verificar si puede tomar el muerto
        return true;
    }

    public boolean tirarFicha(int idJugador, Ficha ficha){
        if(!puedeJugar(idJugador)){ //verificar turno
            return false;
        }

        IJugador jugadorDeTurno = turno.getJugadorTurno();
        //verificar que esta la ficha
        if(!jugadorDeTurno.getAtril().fichaEstaEnAtril(ficha)){
            return false;
        }

        boolean esUltimaFicha = jugadorDeTurno.getAtril().getFichasAtril().size() == 1;
        //verificar si puede tirar la ficha y quedarse sin fichas en el atril (toma muerto o corta)
        if(esUltimaFicha && jugadorDeTurno.getMuerto().muertoFueTomado() && !jugadorHizoCanasta(idJugador)){
            return false;
        }

        jugadorDeTurno.getAtril().quitarFicha(ficha);
        pozo.add(ficha);
        verificarYEntregarMuerto(jugadorDeTurno);

        if (!terminoLaRonda()){
            if(turno.getEsPrimerTurno()){
                turno.pasoPrimerTurno();
            } else {
                turno.siguienteTurno();
            }
        }

        return true;
    }

    private boolean jugadorHizoCanasta(int idJugador){
        return jugadasEnMesa.get(idJugador).stream().anyMatch(Jugada::esJugadaCanasta);
    }

    private void verificarYEntregarMuerto(IJugador jugador){
        if(jugador.getAtril().atrilEstaVacio() && !jugador.getMuerto().muertoFueTomado()){
            jugador.getAtril().agregarVariasFichas(jugador.getMuerto().tomarFichas());
        }
    }

    public boolean puedeRobar(int idJugador){
        return turno.getJugadorTurno().getId() == idJugador && turno.getFaseTurno() == FaseTurno.ROBAR;
    }

    public boolean puedeJugar(int idJugador){
        return turno.getJugadorTurno().getId() == idJugador && turno.getFaseTurno() == FaseTurno.JUGAR;
    }

    public int calcularPuntosDeRonda(IJugador jugador){
        int puntosDeJugadas = jugadasEnMesa.get(jugador.getId())
                .stream()
                .mapToInt(Jugada::calcularPuntos).sum();

        if(!jugadorHizoCanasta(jugador.getId())){
            puntosDeJugadas = -puntosDeJugadas;
        }

        int puntosEnContraDeAtril = jugador.getAtril().calcularPuntos();
        int puntosDeMuerto = jugador.getMuerto().muertoFueTomado() ? 100 : -100;
        int puntosDeCorte = (jugador.getAtril().atrilEstaVacio() && jugador.getMuerto().muertoFueTomado()) ? 100 : 0;

        return puntosDeJugadas + puntosDeCorte + puntosDeMuerto - puntosEnContraDeAtril;
    }

    public boolean terminoLaRonda(){
        //termina la ronda si alguien corto o si la pila no tiene mas fichas
        return jugadores.stream().anyMatch(
                j -> j.getAtril().atrilEstaVacio() &&
                        j.getMuerto().muertoFueTomado() &&
                        jugadorHizoCanasta(j.getId()));
    }

    public IJugador getJugadorQueCorto(){
        return jugadores.stream()
                .filter(j -> j.getAtril().atrilEstaVacio() &&
                        j.getMuerto().muertoFueTomado() &&
                        jugadorHizoCanasta(j.getId()))
                .findFirst()
                .orElse(null);
    }

    public boolean pilaEstaVacia(){
        return pila.isEmpty();
    }

    public int getCantidadDeFichasPila(){
        return pila.size();
    }

    public List<Ficha> getPozo(){
        return new ArrayList<>(pozo);
    }

    public IJugador getJugadorDeTurno(){
        return turno.getJugadorTurno();
    }

    public List<Jugada> getJugadasEnMesaDeJugador(int idJugador){
        return new ArrayList<>(jugadasEnMesa.get(idJugador));
    }

    public FaseTurno getFaseTurno(){
        return turno.getFaseTurno();
    }

    public void probarCortarConCanasta(){
        IJugador j = turno.getJugadorTurno();
        j.getAtril().vaciarAtril();
        j.getMuerto().limpiarMuerto();

        if (!jugadorHizoCanasta(j.getId())) {
            List<Ficha> canasta = new ArrayList<>();
            for (int num = 1; num <= 7; num++) {
                canasta.add(new Ficha(num, Color.ROJO));
            }
            jugadasEnMesa.get(j.getId()).add(new Escalera(canasta));
        }
    }

    public void probarDejarAUnaFicha() {
        IJugador j = turno.getJugadorTurno();
        j.getAtril().vaciarAtril();
        j.getMuerto().limpiarMuerto();

        if (!jugadorHizoCanasta(j.getId())) {
            List<Ficha> canasta = new ArrayList<>();
            for (int num = 1; num <= 7; num++) {
                canasta.add(new Ficha(num, Color.AZUL));
            }
            jugadasEnMesa.get(j.getId()).add(new Escalera(canasta));
        }
        j.getAtril().agregarFicha(new Ficha(1, Color.ROJO));
    }

    public void probarTomarMuertoAlBajar() {
        IJugador j = turno.getJugadorTurno();
        j.getAtril().vaciarAtril();
        j.getAtril().agregarFicha(new Ficha(3, Color.AMARILLO));
        j.getAtril().agregarFicha(new Ficha(4, Color.AMARILLO));
        j.getAtril().agregarFicha(new Ficha(5, Color.AMARILLO));
    }
}