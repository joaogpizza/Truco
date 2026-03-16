package cartas.truco;
import cartas.framework.Baralho;
import cartas.framework.Jogador;
import cartas.framework.Jogo;
import java.util.ArrayList;
import java.util.List;

public class JogoTruco extends Jogo<CartaTruco> {

    // Equipes
    private final Equipe equipeA;
    private final Equipe equipeB;

    // Estado da rodada atual
    private final EstadoTruco estadoTruco = new EstadoTruco();

    // Cartas jogadas na vela atual: index do jogador -> carta
    private final CartaTruco[] cartasVela = new CartaTruco[4];

    // Vencedores de cada vela (0=equipeA, 1=equipeB, 2=empate)
    private final int[] velasGanhas = new int[3]; // resultado de cada vela
    private int velaAtual = 0;          // 0, 1 ou 2
    private int cartasNaVela = 0;       // quantos jogaram nesta vela

    // Quem comeca a vela (rotaciona a cada rodada)
    private int iniciadorVela = 0;

    // Vencedor geral
    private Equipe vencedorGeral = null;

    // Limite de pontos para vencer
    private static final int PONTOS_VITORIA = 12;

    public JogoTruco(List<Jogador<CartaTruco>> jogadores) {
        super(jogadores);
        if (jogadores.size() != 4) {
            throw new IllegalArgumentException("Truco exige exatamente 4 jogadores.");
        }
        equipeA = new Equipe("Equipe A",
            List.of(jogadores.get(0), jogadores.get(2)));
        equipeB = new Equipe("Equipe B",
            List.of(jogadores.get(1), jogadores.get(3)));
    }

    @Override
    public void setup() {
        iniciarRodada();
    }

    private void iniciarRodada() {
        for (Jogador<CartaTruco> j : jogadores) {
            while (!j.getMao().vazio()) j.getMao().removerCarta(0);
        }
        baralho = criarBaralho();
        baralho.embaralhar();

        for (Jogador<CartaTruco> j : jogadores) {
            for (int i = 0; i < 3; i++) j.getMao().addCarta(baralho.draw());
        }

        estadoTruco.recusar();
        for (int i = 0; i < 3; i++) velasGanhas[i] = -1;
        for (int i = 0; i < 4; i++) cartasVela[i] = null;
        velaAtual    = 0;
        cartasNaVela = 0;
        indexJogador = iniciadorVela;
    }

    private Baralho<CartaTruco> criarBaralho() {
        Baralho<CartaTruco> b = new Baralho<>();
        int[] valores = {1, 2, 3, 4, 5, 6, 7, 10, 11, 12};
        for (CartaTruco.Naipe n : CartaTruco.Naipe.values()) {
            for (int v : valores) {
                b.addCarta(new CartaTruco(v, n));
            }
        }
        return b;
    }

    @Override
    public boolean jogadaValida(Jogador<CartaTruco> jogador, CartaTruco carta, Object... args) {
        if (estado != GameState.RUNNING) return false;
        if (!jogador.equals(getJogadorAtual())) return false;

        String acao = extrairAcao(args);

        if (estadoTruco.isAguardandoResposta()) {
            int idxEquipeJogador = indexEquipeDe(jogador);
            int idxEquipePediu  = estadoTruco.getEquipePediu();

            if (idxEquipeJogador != idxEquipePediu) {
                if ("aceitar".equals(acao)) return true;
                if ("correr".equals(acao)) return true;
            }
            return "truco".equals(acao) && estadoTruco.proximoNivel() != null;
        }

        if ("truco".equals(acao)) {
            return estadoTruco.podePedir(indexEquipeDe(jogador));
        }

        if (carta == null) return false;
        return jogador.getMao().getCartas().contains(carta);
    }

    @Override
    public void fazerJogada(Jogador<CartaTruco> jogador, CartaTruco carta, Object... args) {
        if (!jogadaValida(jogador, carta, args)) {
            throw new IllegalArgumentException("Jogada invalida de " + jogador);
        }

        String acao = extrairAcao(args);

        switch (acao) {
            case "truco" -> {
                estadoTruco.pedir(indexEquipeDe(jogador));
                avancarParaAdversario(indexEquipeDe(jogador));
                return;
            }
            case "aceitar" -> {
                estadoTruco.aceitar();
                indexJogador = proximoJogadorQueAindaNaoJogou();
                return;
            }
            case "correr" -> {
                int pts = estadoTruco.pontosSeCorrer();
                int equipeGanhou = estadoTruco.getEquipePediu();
                estadoTruco.recusar();
                encerrarRodadaPorFuga(pts, equipeGanhou);
                return;
            }
        }

        jogador.getMao().removerCarta(carta);
        cartasVela[jogadores.indexOf(jogador)] = carta;
        cartasNaVela++;

        if (cartasNaVela == 4) {
            resolverVela();
        } else {
            proximoJogador();
        }
    }

    private void resolverVela() {
        int melhorForca = -1;
        int vencedorIdx = -1;
        boolean empate  = false;

        for (int i = 0; i < 4; i++) {
            if (cartasVela[i] == null) continue;
            int f = cartasVela[i].getForca();
            if (f > melhorForca) {
                melhorForca = f;
                vencedorIdx = i;
                empate      = false;
            } else if (f == melhorForca) {
                empate = true;
            }
        }

        if (empate && vencedorIdx == -1) {
            velasGanhas[velaAtual] = 2;
        } else if (empate) {
            long count = 0;
            for (int i = 0; i < 4; i++) {
                if (cartasVela[i] != null && cartasVela[i].getForca() == melhorForca) count++;
            }
            if (count > 1) {
                List<Integer> ganhadores = new ArrayList<>();
                for (int i = 0; i < 4; i++) {
                    if (cartasVela[i] != null && cartasVela[i].getForca() == melhorForca)
                        ganhadores.add(i);
                }
                boolean mesmoTime = ganhadores.stream()
                    .allMatch(idx -> indexEquipeDe(jogadores.get(idx))
                        == indexEquipeDe(jogadores.get(ganhadores.getFirst())));
                if (mesmoTime) {
                    velasGanhas[velaAtual] = indexEquipeDe(jogadores.get(ganhadores.getFirst()));
                } else {
                    velasGanhas[velaAtual] = 2;
                }
            } else {
                velasGanhas[velaAtual] = indexEquipeDe(jogadores.get(vencedorIdx));
            }
        } else {
            velasGanhas[velaAtual] = indexEquipeDe(jogadores.get(vencedorIdx));
        }

        if (velasGanhas[velaAtual] != 2) {
            iniciadorVela = jogadores.indexOf(
                equipeDeIndex(velasGanhas[velaAtual]).getMembros().getFirst());
            for (int i = 0; i < 4; i++) {
                if (cartasVela[i] != null
                    && cartasVela[i].getForca() == melhorForca
                    && indexEquipeDe(jogadores.get(i)) == velasGanhas[velaAtual]) {
                    iniciadorVela = i;
                    break;
                }
            }
        }

        velaAtual++;

        int resultado = verificarRodada();
        if (resultado >= 0) {
            encerrarRodada(resultado);
        } else {
            for (int i = 0; i < 4; i++) cartasVela[i] = null;
            cartasNaVela = 0;
            indexJogador = iniciadorVela;
        }
    }

    private int verificarRodada() {
        int winsA = 0, winsB = 0, empates = 0;
        for (int i = 0; i < velaAtual; i++) {
            if      (velasGanhas[i] == 0) winsA++;
            else if (velasGanhas[i] == 1) winsB++;
            else                          empates++;
        }

        if (winsA >= 2) return 0;
        if (winsB >= 2) return 1;

        if (empates >= 1 && winsA == 1) return 0;
        if (empates >= 1 && winsB == 1) return 1;

        if (velaAtual == 3) {
            for (int i = 0; i < 3; i++) {
                if (velasGanhas[i] != 2) return velasGanhas[i];
            }
            return 0; 
        }

        return -1;
    }

    public void encerrarRodada(int indexEquipeVencedora) {
        int pts = estadoTruco.pontosEmJogo();
        equipeDeIndex(indexEquipeVencedora).adicionarPontos(pts);
        verificarVitoriaGeral();
        if (estado != GameState.GAME_OVER) {
            reiniciarEstadoTruco();
            iniciadorVela = (iniciadorVela + 1) % 4;
            iniciarRodada();
        }
    }

    public void encerrarRodadaPorFuga(int pts, int indexEquipeGanhou) {
        equipeDeIndex(indexEquipeGanhou).adicionarPontos(pts);
        verificarVitoriaGeral();
        if (estado != GameState.GAME_OVER) {
            reiniciarEstadoTruco();
            iniciadorVela = (iniciadorVela + 1) % 4;
            iniciarRodada();
        }
    }

    private void reiniciarEstadoTruco() {
        estadoTruco.recusar();
    }

    private void verificarVitoriaGeral() {
        if (equipeA.getPontos() >= PONTOS_VITORIA) {
            vencedorGeral = equipeA;
            setEstado(GameState.GAME_OVER);
        } else if (equipeB.getPontos() >= PONTOS_VITORIA) {
            vencedorGeral = equipeB;
            setEstado(GameState.GAME_OVER);
        }
    }

    private void avancarParaAdversario(int indexEquipePediu) {
        int n = jogadores.size();
        for (int i = 1; i <= n; i++) {
            int idx = (indexJogador + i) % n;
            if (indexEquipeDe(jogadores.get(idx)) != indexEquipePediu) {
                indexJogador = idx;
                return;
            }
        }
    }

    private int proximoJogadorQueAindaNaoJogou() {
        for (int i = 0; i < 4; i++) {
            int idx = (iniciadorVela + i) % 4;
            if (cartasVela[idx] == null) return idx;
        }
        return indexJogador;
    }

    public int indexEquipeDe(Jogador<CartaTruco> j) {
        return equipeA.contemJogador(j) ? 0 : 1;
    }

    public Equipe equipeDeIndex(int idx) {
        return idx == 0 ? equipeA : equipeB;
    }

    private String extrairAcao(Object... args) {
        if (args != null && args.length > 0 && args[0] instanceof String s) {
            return s.toLowerCase();
        }
        return "";
    }

    public Equipe getEquipeA()           { return equipeA;      }
    public Equipe getEquipeB()           { return equipeB;      }
    public EstadoTruco getEstadoTruco()  { return estadoTruco;  }
    public int getVelaAtual()            { return velaAtual + 1;}
    public int[] getVelasGanhas()        { return velasGanhas;  }
    public CartaTruco[] getCartasVela()  { return cartasVela;   }

    @Override
    public boolean naoGameOver() { return estado != GameState.GAME_OVER; }

    @Override
    public Jogador<CartaTruco> getVencedor() {
        return vencedorGeral != null ? vencedorGeral.getMembros().getFirst() : null;
    }

    public Equipe getEquipeVencedora() { return vencedorGeral; }
}
