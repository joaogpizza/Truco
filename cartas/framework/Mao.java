package cartas.framework;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Mao<C extends Carta> {
    private final List<C> cartas;

    public Mao() {
        cartas = new ArrayList<>();
    }

    public void addCarta(C carta) {
        cartas.add(carta);
    }

    public void removerCarta(int index) {
        cartas.remove(index);
    }

    public void removerCarta(C carta) {
        cartas.remove(carta);
    }

    public List<C> getCartas() {
        return Collections.unmodifiableList(cartas);
    }

    public int tamanho() {
        return cartas.size();
    }

    public boolean vazio() {
        return cartas.isEmpty();
    }
}