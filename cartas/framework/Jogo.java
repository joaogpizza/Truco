package cartas.framework;
import java.util.ArrayList;
import java.util.List;

public abstract class Jogo<C extends Carta> {

    protected List<Jogador<C>> jogadores;
    protected Baralho<C> baralho;
    protected int indexJogador;
    protected GameState estado;

    public Jogo(List<Jogador<C>> jogadores) {
        this.jogadores    = new ArrayList<>(jogadores);
        this.baralho      = new Baralho<>();
        this.indexJogador = 0;
        this.estado       = GameState.NOT_STARTED;
    }

    public abstract void setup();
    public abstract boolean jogadaValida(Jogador<C> jogador, C carta, Object... args);
    public abstract void fazerJogada(Jogador<C> jogador, C carta, Object... args);
    public abstract boolean naoGameOver();
    public abstract Jogador<C> getVencedor();

    public void start() {
        if (estado == GameState.NOT_STARTED) {
            setup();
            estado = GameState.RUNNING;
        }
    }

    public Jogador<C> getJogadorAtual() {
        return jogadores.get(indexJogador);
    }

    public void proximoJogador() {
        indexJogador = (indexJogador + 1) % jogadores.size();
    }

    protected void setEstado(GameState state) { this.estado = state; }

    public List<Jogador<C>> getJogadores() { return new ArrayList<>(jogadores); }

    public enum GameState {
        NOT_STARTED, RUNNING, GAME_OVER
    }
}
