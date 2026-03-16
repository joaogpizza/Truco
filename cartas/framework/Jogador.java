package cartas.framework;

public class Jogador<C extends Carta> {
    private final String nome;
    private final Mao<C> mao;

    public Jogador(String nome) {
        this.nome = nome;
        this.mao = new Mao<>();
    }

    public String getNome() {
        return nome;
    }

    public Mao<C> getMao() {
        return mao;
    }

    @Override
    public String toString() {
        return nome;
    }
}