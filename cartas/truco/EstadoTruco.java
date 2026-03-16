package cartas.truco;
public class EstadoTruco {

    public enum Nivel { NORMAL, TRUCO, SEIS, NOVE, DOZE }
    private Nivel nivelAtual   = Nivel.NORMAL;
    private Nivel nivelPedido  = null;   
    private int   equipePediu  = -1;  
    private boolean aguardandoResposta = false;

    public int pontosEmJogo() {
        return switch (nivelAtual) {
            case NORMAL -> 1;
            case TRUCO  -> 3;
            case SEIS   -> 6;
            case NOVE   -> 9;
            case DOZE   -> 12;
        };
    }

    public int pontosSeCorrer() {
        if (nivelPedido == null) return pontosEmJogo();
        return switch (nivelPedido) {
            case SEIS  -> 3;
            case NOVE  -> 6;
            case DOZE  -> 9;
            default    -> 1;
        };
    }

    public int pontosSeAceitar() {
        if (nivelPedido == null) return pontosEmJogo();
        return switch (nivelPedido) {
            case TRUCO -> 3;
            case SEIS  -> 6;
            case NOVE  -> 9;
            case DOZE  -> 12;
            default    -> 1;
        };
    }

    public int   getEquipePediu() { return equipePediu; }
    public boolean isAguardandoResposta() { return aguardandoResposta; }

    public Nivel proximoNivel() {
        Nivel base = (nivelPedido != null) ? nivelPedido : nivelAtual;
        return switch (base) {
            case NORMAL -> Nivel.TRUCO;
            case TRUCO  -> Nivel.SEIS;
            case SEIS   -> Nivel.NOVE;
            case NOVE   -> Nivel.DOZE;
            case DOZE   -> null;
        };
    }

    public boolean podePedir(int indexEquipe) {
        if (aguardandoResposta) return false;
        if (nivelAtual == Nivel.DOZE) return false;
        return equipePediu != indexEquipe || nivelAtual == Nivel.NORMAL;
    }

    public void pedir(int indexEquipe) {
        nivelPedido = proximoNivel();
        equipePediu = indexEquipe;
        aguardandoResposta = true;
    }

    public void aceitar() {
        nivelAtual = nivelPedido;
        nivelPedido = null;
        aguardandoResposta = false;
    }

    public void recusar() {
        nivelAtual = Nivel.NORMAL;
        nivelPedido = null;
        aguardandoResposta = false;
    }

    public String nomePedido() {
        if (nivelPedido == null) return "";
        return switch (nivelPedido) {
            case TRUCO -> "TRUCO";
            case SEIS  -> "SEIS";
            case NOVE  -> "NOVE";
            case DOZE  -> "DOZE";
            default    -> "";
        };
    }

    public String nomeDoPedido(Nivel nivel) {
        if (nivel == null) return "";
        return switch (nivel) {
            case TRUCO -> "TRUCO";
            case SEIS  -> "SEIS";
            case NOVE  -> "NOVE";
            case DOZE  -> "DOZE";
            default    -> "";
        };
    }

    public String nomeAtual() {
        return switch (nivelAtual) {
            case NORMAL -> "normal(1pt)";
            case TRUCO  -> "truco(3pts)";
            case SEIS   -> "seis(6pts)";
            case NOVE   -> "nove(9pts)";
            case DOZE   -> "doze(12pts)";
        };
    }
}
