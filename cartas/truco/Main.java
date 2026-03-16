package cartas.truco;
import cartas.framework.Jogador;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Scanner;

public class Main {

    static final Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {
        System.out.println("==================================");
        System.out.println("           T R U C O             ");
        System.out.println("==================================");
        System.out.println();

        System.out.print("Seu nome: ");
        String nome = sc.nextLine().trim();
        if (nome.isEmpty()) nome = "Voce";

        List<Jogador<CartaTruco>> jogadores = new ArrayList<>();
        Jogador<CartaTruco> humano    = new Jogador<>(nome);
        Jogador<CartaTruco> parceiro  = new Jogador<>("Parceiro");
        Jogador<CartaTruco> bot1      = new Jogador<>("Bot1");
        Jogador<CartaTruco> bot2      = new Jogador<>("Bot2");

        // Ordem: humano(0/A), bot1(1/B), parceiro(2/A), bot2(3/B)
        jogadores.add(humano);
        jogadores.add(bot1);
        jogadores.add(parceiro);
        jogadores.add(bot2);

        JogoTruco jogo = new JogoTruco(jogadores);
        jogo.start();

        System.out.println();
        System.out.println("Equipe A: " + nome + " & Parceiro");
        System.out.println("Equipe B: Bot1 & Bot2");
        System.out.println("Primeiro a 12 pontos vence!");
        System.out.println();

        int rodada = 1;
        int rodadaAnterior = 1;

        while (jogo.naoGameOver()) {
            if (rodada != rodadaAnterior || rodada == 1) {
                imprimirCabecalhoRodada(jogo, rodada);
                rodadaAnterior = rodada;
            }

            Jogador<CartaTruco> atual = jogo.getJogadorAtual();
            //boolean eraGameOver = jogo.gameOver();

            if (atual.equals(humano)) {
                turnoHumano(jogo, humano);
            } else {
                turnoBot(jogo, atual);
            }

            if (jogo.naoGameOver()) {
                if (jogo.getVelaAtual() == 1 && jogo.getVelasGanhas()[0] == -1) {
                    rodada++;
                }
            }
        }

        System.out.println();
        System.out.println("==================================");
        System.out.println("          FIM DE JOGO            ");
        System.out.println("==================================");
        Equipe v = jogo.getEquipeVencedora();
        System.out.println("Vencedor: " + v.getNome());
        System.out.println("  " + jogo.getEquipeA().getNome() + ": "
            + jogo.getEquipeA().getPontos() + " pts");
        System.out.println("  " + jogo.getEquipeB().getNome() + ": "
            + jogo.getEquipeB().getPontos() + " pts");
    }

    static void turnoHumano(JogoTruco jogo, Jogador<CartaTruco> humano) {
        EstadoTruco et = jogo.getEstadoTruco();

        if (et.isAguardandoResposta()) {
            int equipePediu = et.getEquipePediu();
            int equipeHumano = jogo.indexEquipeDe(humano);

            if (equipeHumano != equipePediu) {
                System.out.println();
                System.out.println(">>> " + jogo.equipeDeIndex(equipePediu).getNome()
                    + " pediu " + et.nomePedido() + "! <<<");
                System.out.println("    Vale " + et.pontosSeAceitar() + " pts se aceitar.");
                System.out.println("    Adversario ganha " + et.pontosSeCorrer() + " pts se correr.");
                System.out.println("  [1] Aceitar");
                System.out.println("  [2] Correr");
                if (et.proximoNivel() != null) {
                    System.out.println("  [3] Aumentar (" + et.proximoNivel() + ")");
                }
                System.out.print("Resposta: ");
                int max = et.proximoNivel() != null ? 3 : 2;
                int op = lerInteiro(max);
                if (op == 1) {
                    System.out.println(humano.getNome() + " aceitou o " + et.nomePedido() + "!");
                    jogo.fazerJogada(humano, null, "aceitar");
                } else if (op == 2) {
                    System.out.println(humano.getNome() + " correu!");
                    jogo.fazerJogada(humano, null, "correr");
                    jogo.encerrarRodadaPorFuga(et.pontosEmJogo() - 1, equipePediu);
                } else {
                    System.out.println(humano.getNome() + " aumentou para "
                        + et.proximoNivel() + "!");
                    jogo.fazerJogada(humano, null, "truco");
                }
            } else {
                System.out.println("Seu parceiro pediu " + et.nomePedido()
                    + ". Aguardando resposta dos adversarios...");
            }
        }

        imprimirEstadoVela(jogo);
        System.out.println("Sua vez, " + humano.getNome() + "!");

        List<CartaTruco> mao = new ArrayList<>(humano.getMao().getCartas());

        System.out.println("Suas cartas:");
        for (int i = 0; i < mao.size(); i++) {
            CartaTruco c = mao.get(i);
            String extra = c.isManilha() ? " [MANILHA]" : "";
            System.out.printf("  [%d] %s%s%n", i + 1, c, extra);
        }

        boolean podePedirTruco = jogo.getEstadoTruco().podePedir(
            jogo.indexEquipeDe(humano));

        if (podePedirTruco) {
            EstadoTruco.Nivel proximo = et.proximoNivel();
            if (proximo != null) {
                System.out.println("  [T] Pedir " + et.nomeDoPedido(proximo));
            }
        }
        System.out.println();

        while (true) {
            System.out.print("Escolha uma carta (1-" + mao.size() + ")"
                + (podePedirTruco ? " ou T para truco" : "") + ": ");
            String entrada = sc.nextLine().trim().toUpperCase();

            if (podePedirTruco && "T".equals(entrada)) {
                System.out.println(humano.getNome() + " pediu "
                    + et.nomeDoPedido(et.proximoNivel()) + "!");
                jogo.fazerJogada(humano, null, "truco");
                processarRespostaBots(jogo);
                return;
            }

            try {
                int op = Integer.parseInt(entrada);
                if (op >= 1 && op <= mao.size()) {
                    CartaTruco escolhida = mao.get(op - 1);
                    System.out.println(humano.getNome() + " jogou: " + escolhida);
                    jogo.fazerJogada(humano, escolhida);
                    return;
                }
            } catch (NumberFormatException ignored) {}

            System.out.print("Entrada invalida. ");
        }
    }

    static void turnoBot(JogoTruco jogo, Jogador<CartaTruco> bot) {
        EstadoTruco et = jogo.getEstadoTruco();

        if (et.isAguardandoResposta()) {
            int equipeBot   = jogo.indexEquipeDe(bot);
            int equipePediu = et.getEquipePediu();

            if (equipeBot != equipePediu) {
                boolean temManilha = bot.getMao().getCartas().stream()
                    .anyMatch(CartaTruco::isManilha);
                if (temManilha) {
                    double CHANCE_AUMENTAR = 0.7;
                    boolean aumenta = Math.random() >= CHANCE_AUMENTAR;
                    if (aumenta && et.podePedir(equipeBot)) {
                        System.out.println(bot.getNome() + " pediu " + et.proximoNivel() + "!");
                        jogo.fazerJogada(bot, null, "truco");
                    }
                    else {
                        System.out.println(bot.getNome() + " aceitou o " + et.nomePedido() + "!");
                        jogo.fazerJogada(bot, null, "aceitar");
                    }
                } else {
                    System.out.println(bot.getNome() + " correu do " + et.nomePedido() + "!");
                    jogo.fazerJogada(bot, null, "correr");
                    jogo.encerrarRodadaPorFuga(et.pontosEmJogo() - 1, equipePediu);
                }
            } else {
                jogo.fazerJogada(bot, null, "aceitar");
            }
            return;
        }

        System.out.println("--- Vez de " + bot.getNome() + " ---");

        List<CartaTruco> mao = new ArrayList<>(bot.getMao().getCartas());

        long manilhas = mao.stream().filter(CartaTruco::isManilha).count();
        boolean podePedir = et.podePedir(jogo.indexEquipeDe(bot));
        if (podePedir && manilhas >= 2) {
            System.out.println(bot.getNome() + " pediu "
                + et.nomeDoPedido(et.proximoNivel()) + "!");
            jogo.fazerJogada(bot, null, "truco");
            processarRespostaBots(jogo);
            return;
        }

        mao.sort(Comparator.comparingInt(CartaTruco::getForca));
        CartaTruco escolhida = mao.getFirst();
        System.out.println(bot.getNome() + " jogou: " + escolhida);
        jogo.fazerJogada(bot, escolhida);
    }


    static void processarRespostaBots(JogoTruco jogo) {
        int seguranca = 0;
        while (jogo.getEstadoTruco().isAguardandoResposta()
                && jogo.naoGameOver()
                && seguranca++ < 10) {
            Jogador<CartaTruco> atual = jogo.getJogadorAtual();
            if (!atual.getNome().equals("Bot1") && !atual.getNome().equals("Bot2")
                    && !atual.getNome().equals("Parceiro")) {
                break;
            }
            turnoBot(jogo, atual);
        }
    }


    static void imprimirCabecalhoRodada(JogoTruco jogo, int rodada) {
        System.out.println();
        System.out.println("==========================================");
        System.out.printf ("  Rodada %d  |  %s: %d pts  x  %s: %d pts%n",
            rodada,
            jogo.getEquipeA().getNome(), jogo.getEquipeA().getPontos(),
            jogo.getEquipeB().getNome(), jogo.getEquipeB().getPontos());
        System.out.println("==========================================");
    }

    static void imprimirEstadoVela(JogoTruco jogo) {
        System.out.println("------------------------------------------");
        System.out.println("  Vela : " + jogo.getVelaAtual() + " de 3");
        System.out.println("  Aposta: " + jogo.getEstadoTruco().nomeAtual());

        CartaTruco[] cv = jogo.getCartasVela();
        List<Jogador<CartaTruco>> jogadores2 = jogo.getJogadores();
        StringBuilder mesa = new StringBuilder("  Mesa : ");
        for (int i = 0; i < 4; i++) {
            mesa.append(jogadores2.get(i).getNome())
                .append("=").append(cv[i] != null ? cv[i] : "?")
                .append("  ");
        }
        System.out.println(mesa);

        int[] vg = jogo.getVelasGanhas();
        StringBuilder velas = new StringBuilder("  Velas ganhas: ");
        for (int i = 0; i < jogo.getVelaAtual() - 1; i++) {
            velas.append(i+1);
            velas.append(": ");
            if (vg[i] == 0)      velas.append("A");
            else if (vg[i] == 1) velas.append("B");
            else                 velas.append("E ");
            if (i > 0)           velas.append(",");
            velas.append(" ");
        }
        if (jogo.getVelaAtual() > 1) System.out.println(velas);
        System.out.println("------------------------------------------");
    }

    static int lerInteiro(int max) {
        while (true) {
            try {
                int v = Integer.parseInt(sc.nextLine().trim());
                if (v >= 1 && v <= max) return v;
                System.out.print("Digite entre " + 1 + " e " + max + ": ");
            } catch (NumberFormatException e) {
                System.out.print("Entrada invalida. Tente novamente: ");
            }
        }
    }
}
