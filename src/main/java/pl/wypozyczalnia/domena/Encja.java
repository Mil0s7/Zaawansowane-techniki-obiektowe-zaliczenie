package pl.wypozyczalnia.domena;

import java.util.Objects;

/** Klasa bazowa encji: dwie encje są tym samym obiektem, gdy mają to samo id. */
public abstract class Encja {

    private final String id;

    protected Encja(String id) {
        if (id == null || id.isBlank()) {
            throw new BladDomenowy("Identyfikator nie może być pusty");
        }
        this.id = id;
    }

    public String id() {
        return id;
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof Encja inna && getClass() == inna.getClass() && id.equals(inna.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(getClass(), id);
    }
}
