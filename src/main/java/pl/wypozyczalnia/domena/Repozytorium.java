package pl.wypozyczalnia.domena;

import java.util.List;
import java.util.Optional;

/**
 * Generyczne repozytorium: umowa "gdzie przechowujemy encje", bez mówienia jak.
 * Ograniczenie {@code T extends Encja} gwarantuje, że każdy element ma id.
 */
public interface Repozytorium<T extends Encja> {

    void zapisz(T encja);

    Optional<T> znajdzPoId(String id);

    List<T> wszystkie();
}
