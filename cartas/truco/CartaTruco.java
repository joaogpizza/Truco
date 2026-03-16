package cartas.truco;
import cartas.framework.Carta;

public class CartaTruco implements Carta {

    public enum Naipe {
        PAUS("P"), COPAS("C"), ESPADAS("E"), OUROS("O");

        private final String simbolo;
        Naipe(String s) { this.simbolo = s; }
        public String getSimbolo() { return simbolo; }
    }

    private final int valor;   // 4,5,6,7,10(Q),11(J),12(K),1(A),2,3
    private final Naipe naipe;

    public CartaTruco(int valor, Naipe naipe) {
        this.valor = valor;
        this.naipe = naipe;
    }

    public boolean isManilha() {
        return getForceManilha() >= 0;
    }

    public int getForceManilha() {
        if (valor == 4  && naipe == Naipe.PAUS)    return 3; 
        if (valor == 7  && naipe == Naipe.ESPADAS)  return 2;
        if (valor == 1  && naipe == Naipe.ESPADAS)  return 1; 
        if (valor == 7  && naipe == Naipe.COPAS)    return 0; 
        return -1;
    }

    public int getForca() {
        if (isManilha()) return 100 + getForceManilha();
        return switch (valor) {
            case 3  -> 9;
            case 2  -> 8;
            case 1  -> 7;  
            case 12 -> 6;  // Rei
            case 11 -> 5;  // Valete
            case 10 -> 4;  // Dama
            case 7  -> 3; 
            case 6  -> 2;
            case 5  -> 1;
            case 4  -> 0;  
            default -> -1;
        };
    }

    @Override
    public String getDescription() {
        String nomeValor = switch (valor) {
            case 1  -> "A";
            case 10 -> "Q";
            case 11 -> "J";
            case 12 -> "K";
            default -> String.valueOf(valor);
        };
        return nomeValor + naipe.getSimbolo();
    }

    @Override
    public String toString() {
        return getDescription();
    }
}
