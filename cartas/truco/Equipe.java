package cartas.truco;
import cartas.framework.Jogador;
import java.util.List;

public class Equipe {

    private final String nome;
    private final List<Jogador<CartaTruco>> membros;
    private int pontos;

    public Equipe(String nome, List<Jogador<CartaTruco>> membros) {
        this.nome    = nome;
        this.membros = membros;
        this.pontos  = 0;
    }

    public String getNome()                          { return nome;    }
    public List<Jogador<CartaTruco>> getMembros()    { return membros; }
    public int getPontos()                           { return pontos;  }

    public void adicionarPontos(int p)  { pontos += p; }

    public boolean contemJogador(Jogador<CartaTruco> j) {
        return membros.contains(j);
    }

    @Override
    public String toString() { return nome + "(" + pontos + "pts)"; }
}
