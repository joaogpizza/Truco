package cartas.uno;

import cartas.framework.Baralho;
import cartas.framework.Jogador;
import cartas.framework.Jogo;

import java.util.ArrayList;
import java.util.List;

public class JogoUno extends Jogo<CartaUno> {

    private final List<CartaUno> descarte = new ArrayList<>();
    private Cor corAtual;
    private int sentido = 1;
    private Jogador<CartaUno> vencedor = null;

    public JogoUno(List<Jogador<CartaUno>> jogadores) {
        super(jogadores);
    }

    @Override
    public void setup() {
        baralho = criarBaralho();
        baralho.embaralhar();

        for (Jogador<CartaUno> j : jogadores) {
            for (int i = 0; i < 7; i++) {
                j.getMao().addCarta(baralho.draw());
            }
        }

        CartaUno primeira;
        do {
            primeira = baralho.draw();
            if (primeira.isCoringa()) {
                baralho.addCarta(primeira);
                baralho.embaralhar();
            }
        } while (primeira.isCoringa());

        descarte.add(primeira);
        corAtual = primeira.getCor();
        aplicarEfeitoInicial(primeira);
    }

    private Baralho<CartaUno> criarBaralho() {
        Baralho<CartaUno> b = new Baralho<>();
        for (Cor cor : Cor.values()) {
            b.addCarta(new CartaUno(TipoCarta.NUMERO, cor, 0));
            for (int n = 1; n <= 9; n++) {
                b.addCarta(new CartaUno(TipoCarta.NUMERO, cor, n));
                b.addCarta(new CartaUno(TipoCarta.NUMERO, cor, n));
            }
            for (int i = 0; i < 2; i++) {
                b.addCarta(new CartaUno(TipoCarta.MAIS_DOIS, cor));
                b.addCarta(new CartaUno(TipoCarta.BLOQUEIO,  cor));
                b.addCarta(new CartaUno(TipoCarta.INVERTER,  cor));
            }
        }
        for (int i = 0; i < 4; i++) {
            b.addCarta(new CartaUno(TipoCarta.CURINGA));
            b.addCarta(new CartaUno(TipoCarta.MAIS_QUATRO));
        }
        return b;
    }

    @Override
    public boolean jogadaValida(Jogador<CartaUno> jogador, CartaUno carta, Object... args) {
        if (estado != GameState.RUNNING) return false;
        if (!jogador.equals(getJogadorAtual())) return false;
        if (carta == null) return true;
        if (!jogador.getMao().getCartas().contains(carta)) return false;
        if (carta.isCoringa()) return true;

        CartaUno topo = getTopoDescarte();
        return carta.getCor() == corAtual
            || (carta.getTipo() == TipoCarta.NUMERO
                && topo.getTipo() == TipoCarta.NUMERO
                && carta.getNumero() == topo.getNumero())
            || (carta.getTipo() != TipoCarta.NUMERO
                && carta.getTipo() == topo.getTipo());
    }

    @Override
    public void fazerJogada(Jogador<CartaUno> jogador, CartaUno carta, Object... args) {
        if (!jogadaValida(jogador, carta, args)) {
            throw new IllegalArgumentException("Jogada invalida: " + jogador + " -> " + carta);
        }

        if (carta == null) {
            reabastecerSeNecessario();
            CartaUno comprada = baralho.draw();
            if (comprada != null) jogador.getMao().addCarta(comprada);
            proximoJogadorComSentido();
            return;
        }

        jogador.getMao().removerCarta(carta);
        descarte.add(carta);

        if (jogador.getMao().vazio()) {
            vencedor = jogador;
            setEstado(GameState.GAME_OVER);
            return;
        }

        if (carta.getTipo() != TipoCarta.CURINGA) {
            corAtual = carta.getCor();
        }
        aplicarEfeito(carta, args);
    }

    private void aplicarEfeitoInicial(CartaUno carta) {
        switch (carta.getTipo()) {
            case INVERTER  -> sentido = -sentido;
            case BLOQUEIO  -> proximoJogadorComSentido();
            case MAIS_DOIS -> {
                proximoJogadorComSentido();
                darCartas(getJogadorAtual(), 2);
                proximoJogadorComSentido();
            }
            default -> {}
        }
    }

    private void aplicarEfeito(CartaUno carta, Object... args) {
        switch (carta.getTipo()) {
            case NUMERO -> proximoJogadorComSentido();
            case BLOQUEIO -> {
                proximoJogadorComSentido();
                proximoJogadorComSentido();
            }
            case INVERTER -> {
                sentido = -sentido;
                if (jogadores.size() == 2) {
                    proximoJogadorComSentido();
                    proximoJogadorComSentido();
                } else {
                    proximoJogadorComSentido();
                }
            }
            case MAIS_DOIS -> {
                proximoJogadorComSentido();
                darCartas(getJogadorAtual(), 2);
                proximoJogadorComSentido();
            }
            case CURINGA -> {
                corAtual = extrairCor(args);
                proximoJogadorComSentido();
            }
            case MAIS_QUATRO -> {
                corAtual = extrairCor(args);
                proximoJogadorComSentido();
                darCartas(getJogadorAtual(), 4);
                proximoJogadorComSentido();
            }
        }
    }

    private void darCartas(Jogador<CartaUno> jogador, int qtd) {
        for (int i = 0; i < qtd; i++) {
            reabastecerSeNecessario();
            CartaUno c = baralho.draw();
            if (c != null) jogador.getMao().addCarta(c);
        }
    }

    private void reabastecerSeNecessario() {
        if (!baralho.vazia() || descarte.size() <= 1) return;
        CartaUno topo = descarte.removeLast();
        baralho.addTodas(new ArrayList<>(descarte));
        descarte.clear();
        descarte.add(topo);
        baralho.embaralhar();
    }

    private void proximoJogadorComSentido() {
        int n = jogadores.size();
        indexJogador = ((indexJogador + sentido) % n + n) % n;
    }

    private Cor extrairCor(Object... args) {
        if (args != null && args.length > 0 && args[0] instanceof Cor c) return c;
        throw new IllegalArgumentException("Coringa exige uma Cor como argumento.");
    }

    public CartaUno getTopoDescarte() {
        return descarte.isEmpty() ? null : descarte.getLast();
    }

    public Cor getCorAtual()  { return corAtual; }
    public int getSentido()   { return sentido;  }

    @Override
    public boolean naoGameOver() { return estado != GameState.GAME_OVER; }

    @Override
    public Jogador<CartaUno> getVencedor() { return vencedor; }

    public List<CartaUno> cartasJogaveis(Jogador<CartaUno> jogador) {
        List<CartaUno> jogaveis = new ArrayList<>();
        for (CartaUno c : jogador.getMao().getCartas()) {
            if (jogadaValida(jogador, c)) jogaveis.add(c);
        }
        return jogaveis;
    }
}
