package pl.wypozyczalnia.infrastruktura;

import pl.wypozyczalnia.domena.Encja;
import pl.wypozyczalnia.domena.Repozytorium;

import java.util.List;
import java.util.Optional;

/** Repozytorium trzymające encje w pamięci (po zamknięciu aplikacji dane znikają). */
public class PamieciowoRepozytorium<T extends Encja> implements Repozytorium<T> {

    @Override
    public void zapisz(T encja) {
        // celowo niedokończone: czerwony test
    }

    @Override
    public Optional<T> znajdzPoId(String id) {
        return Optional.empty();
    }

    @Override
    public List<T> wszystkie() {
        return List.of();
    }
}
