package pl.wypozyczalnia.infrastruktura;

import pl.wypozyczalnia.domena.Encja;
import pl.wypozyczalnia.domena.Repozytorium;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Repozytorium trzymające encje w pamięci (po zamknięciu aplikacji dane znikają). */
public class PamieciowoRepozytorium<T extends Encja> implements Repozytorium<T> {

    private final Map<String, T> dane = new LinkedHashMap<>();

    @Override
    public void zapisz(T encja) {
        dane.put(encja.id(), encja);
    }

    @Override
    public Optional<T> znajdzPoId(String id) {
        return Optional.ofNullable(dane.get(id));
    }

    @Override
    public List<T> wszystkie() {
        return new ArrayList<>(dane.values());
    }
}
