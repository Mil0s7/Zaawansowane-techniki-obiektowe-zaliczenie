package pl.wypozyczalnia.domena;

/** Bazowy wyjątek dla naruszenia reguły biznesowej. */
public class BladDomenowy extends RuntimeException {

    public BladDomenowy(String komunikat) {
        super(komunikat);
    }
}
