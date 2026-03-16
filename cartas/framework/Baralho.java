package cartas.framework;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Baralho<C extends Carta> {
    private final List<C> cartas;

    public Baralho() {
        cartas = new ArrayList<>();
    }

    public void addCarta(C carta) {
        cartas.add(carta);
    }

    public void addTodas(List<C> newCartas) {
        cartas.addAll(newCartas);
    }

    public void embaralhar() {
        Collections.shuffle(cartas);
    }

    public C draw() {
        return cartas.isEmpty() ? null : cartas.removeFirst();
    }

    public boolean vazia() {
        return cartas.isEmpty();
    }

    public List<C> getCartas() {
        return Collections.unmodifiableList(cartas);
    }
}
