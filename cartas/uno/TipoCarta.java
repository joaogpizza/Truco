package cartas.uno;

public enum TipoCarta {
    NUMERO,
    MAIS_DOIS,
    BLOQUEIO,
    INVERTER,
    CURINGA,
    MAIS_QUATRO;

    public boolean isCoringa() {
        return this == CURINGA || this == MAIS_QUATRO;
    }

}
