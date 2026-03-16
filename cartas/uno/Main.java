package cartas.uno;
import cartas.framework.Jogador;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class Main {

    static final Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {
        System.out.println("==========================");
        System.out.println("          U N O           ");
        System.out.println("==========================");
        System.out.println();

        System.out.print("Seu nome: ");
        String nomeHumano = sc.nextLine().trim();
        if (nomeHumano.isEmpty()) nomeHumano = "Jogador";

        System.out.print("Quantos bots? (1-3): ");
        int numBots = lerInteiro(1, 3);

        List<Jogador<CartaUno>> jogadores = new ArrayList<>();
        Jogador<CartaUno> humano = new Jogador<>(nomeHumano);
        jogadores.add(humano);
        for (int i = 1; i <= numBots; i++) {
            jogadores.add(new Jogador<>("Bot" + i));
        }

        JogoUno jogo = new JogoUno(jogadores);
        jogo.start();

        System.out.println();
        System.out.println("Jogo iniciado! Cada jogador recebeu 7 cartas.");
        System.out.println("Carta inicial : " + jogo.getTopoDescarte());
        System.out.println("Cor inicial   : " + jogo.getCorAtual());
        System.out.println();

        while (jogo.naoGameOver()) {
            Jogador<CartaUno> atual = jogo.getJogadorAtual();

            if (atual.equals(humano)) {
                turnoHumano(jogo, humano);
            } else {
                turnoBot(jogo, atual);
            }

            if (jogo.naoGameOver()) {
                System.out.println();
            }
        }

        System.out.println();
        System.out.println("==========================");
        System.out.println("       FIM DE JOGO        ");
        System.out.println("==========================");
        System.out.println("Vencedor: " + jogo.getVencedor().getNome());
        System.out.println();
        System.out.println("Maos finais:");
        for (Jogador<CartaUno> j : jogadores) {
            if (!j.equals(jogo.getVencedor())) {
                System.out.println("  " + j.getNome()
                    + " (" + j.getMao().tamanho() + " cartas): "
                    + j.getMao().getCartas());
            }
        }
    }

    // ---------------------------------------------------------------
    // TURNO DO HUMANO
    // ---------------------------------------------------------------
    static void turnoHumano(JogoUno jogo, Jogador<CartaUno> humano) {
        imprimirEstado(jogo, humano);

        List<CartaUno> mao      = new ArrayList<>(humano.getMao().getCartas());
        List<CartaUno> jogaveis = jogo.cartasJogaveis(humano);

        if (jogaveis.isEmpty()) {
            System.out.println("[Sem cartas jogaveis. Comprando carta...]");
            int antesQtd = humano.getMao().tamanho();
            jogo.fazerJogada(humano, null);
            int depoisQtd = humano.getMao().tamanho();
            if (depoisQtd > antesQtd) {
                CartaUno comprada = humano.getMao().getCartas().get(depoisQtd - 1);
                System.out.println("Voce comprou: " + comprada);
            }
            return;
        }

        System.out.println("Suas cartas:");
        for (int i = 0; i < mao.size(); i++) {
            CartaUno c = mao.get(i);
            boolean jogavel = jogaveis.contains(c);
            System.out.printf("  [%2d] %-22s %s%n",
                i + 1, c, jogavel ? "<-- jogavel" : "");
        }
        System.out.println("  [ 0] Comprar carta");
        System.out.println();

        CartaUno escolhida = null;
        while (escolhida == null) {
            System.out.print("Escolha o numero da carta (0 para comprar): ");
            int op = lerInteiro(0, mao.size());

            if (op == 0) {
                int antesQtd = humano.getMao().tamanho();
                jogo.fazerJogada(humano, null);
                int depoisQtd = humano.getMao().tamanho();
                if (depoisQtd > antesQtd) {
                    CartaUno comprada = humano.getMao().getCartas().get(depoisQtd - 1);
                    System.out.println("Voce comprou: " + comprada);
                }
                return;
            }

            CartaUno tentativa = mao.get(op - 1);
            if (!jogaveis.contains(tentativa)) {
                System.out.println("Essa carta nao pode ser jogada agora. Tente outra.");
            } else {
                escolhida = tentativa;
            }
        }

        if (escolhida.isCoringa()) {
            Cor cor = escolherCor();
            System.out.println("Voce jogou: " + escolhida + "  -> nova cor: " + cor);
            jogo.fazerJogada(humano, escolhida, cor);
        } else {
            System.out.println("Voce jogou: " + escolhida);
            jogo.fazerJogada(humano, escolhida);
        }

        if (jogo.naoGameOver() && humano.getMao().tamanho() == 1) {
            System.out.println("*** UNO! Voce so tem 1 carta! ***");
        }
    }

    static void turnoBot(JogoUno jogo, Jogador<CartaUno> bot) {
        System.out.println("--- Vez de " + bot.getNome()
            + " (" + bot.getMao().tamanho() + " cartas) ---");

        List<CartaUno> jogaveis = jogo.cartasJogaveis(bot);

        if (jogaveis.isEmpty()) {
            jogo.fazerJogada(bot, null);
            System.out.println(bot.getNome() + " comprou uma carta.");
            return;
        }

        CartaUno escolhida = jogaveis.getFirst();

        if (escolhida.isCoringa()) {
            Cor cor = corMaisFrequente(bot);
            System.out.println(bot.getNome() + " jogou: " + escolhida
                + "  -> escolheu cor: " + cor);
            jogo.fazerJogada(bot, escolhida, cor);
        } else {
            System.out.println(bot.getNome() + " jogou: " + escolhida);
            jogo.fazerJogada(bot, escolhida);
        }

        if (jogo.naoGameOver() && bot.getMao().tamanho() == 1) {
            System.out.println("*** " + bot.getNome() + " gritou UNO! ***");
        }
    }

    static void imprimirEstado(JogoUno jogo, Jogador<CartaUno> humano) {
        System.out.println("------------------------------------------");
        System.out.println("  Topo do descarte : " + jogo.getTopoDescarte());
        System.out.println("  Cor vigente      : " + jogo.getCorAtual());
        System.out.println("  Sentido          : "
            + (jogo.getSentido() == 1 ? "horario" : "anti-horario"));
        System.out.println("------------------------------------------");
        System.out.println("Sua vez, " + humano.getNome() + "!");
    }

    static Cor escolherCor() {
        System.out.println("Escolha a nova cor:");
        Cor[] cores = Cor.values();
        for (int i = 0; i < cores.length; i++) {
            System.out.println("  [" + (i + 1) + "] " + cores[i]);
        }
        System.out.print("Opcao: ");
        int op = lerInteiro(1, cores.length);
        return cores[op - 1];
    }

    static Cor corMaisFrequente(Jogador<CartaUno> jogador) {
        int[] cont = new int[Cor.values().length];
        for (CartaUno c : jogador.getMao().getCartas()) {
            if (c.getCor() != null) cont[c.getCor().ordinal()]++;
        }
        Cor melhor = Cor.VERMELHO;
        for (Cor cor : Cor.values()) {
            if (cont[cor.ordinal()] > cont[melhor.ordinal()]) melhor = cor;
        }
        return melhor;
    }

    static int lerInteiro(int min, int max) {
        while (true) {
            try {
                int v = Integer.parseInt(sc.nextLine().trim());
                if (v >= min && v <= max) return v;
                System.out.print("Digite um numero entre " + min + " e " + max + ": ");
            } catch (NumberFormatException e) {
                System.out.print("Entrada invalida. Tente novamente: ");
            }
        }
    }
}
