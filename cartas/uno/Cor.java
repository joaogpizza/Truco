package cartas.uno;

public enum Cor {
    VERMELHO, AZUL, VERDE, AMARELO;

    @Override
    public String toString() {
        return switch (this) {
            case VERMELHO -> "Vermelho";
            case AZUL     -> "Azul";
            case VERDE    -> "Verde";
            case AMARELO  -> "Amarelo";
        };
    }
}
