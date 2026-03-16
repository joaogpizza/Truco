package cartas.uno;

import cartas.framework.Carta;

public class CartaUno implements Carta {

    private final TipoCarta tipo;
    private final Cor cor;       
    private final int numero;    

    public CartaUno(TipoCarta tipo, Cor cor, int numero) {
        this.tipo   = tipo;
        this.cor    = cor;
        this.numero = numero;
    }

    public CartaUno(TipoCarta tipo, Cor cor) {
        this(tipo, cor, -1);
    }
    
    public CartaUno(TipoCarta tipo) {
        this(tipo, null, -1);
    }

    public TipoCarta getTipo()   { return tipo;   }
    public Cor getCor()          { return cor;    }
    public int getNumero()       { return numero; }

    public boolean isCoringa()   { return tipo.isCoringa(); }

    @Override
    public String getDescription() {
        return switch (tipo) {
            case NUMERO      -> cor + " " + numero;
            case MAIS_DOIS   -> cor + " +2";
            case BLOQUEIO    -> cor + " Bloqueio";
            case INVERTER    -> cor + " Inverter";
            case CURINGA     -> "Curinga";
            case MAIS_QUATRO -> "+4";
        };
    }

    @Override
    public String toString() {
        return getDescription();
    }
}
