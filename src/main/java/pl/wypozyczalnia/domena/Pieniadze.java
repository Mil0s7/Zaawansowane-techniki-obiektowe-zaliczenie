package pl.wypozyczalnia.domena;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** Obiekt wartości: niemutowalna kwota w złotych, nigdy ujemna. */
public record Pieniadze(BigDecimal kwota) {

    public static final Pieniadze ZERO = new Pieniadze(BigDecimal.ZERO);

    public Pieniadze {
        if (kwota == null || kwota.signum() < 0) {
            throw new BladDomenowy("Kwota nie może być pusta ani ujemna");
        }
        kwota = kwota.setScale(2, RoundingMode.HALF_UP);
    }

    public static Pieniadze zl(String wartosc) {
        return new Pieniadze(new BigDecimal(wartosc));
    }

    public Pieniadze dodaj(Pieniadze inne) {
        return new Pieniadze(kwota.add(inne.kwota));
    }

    public Pieniadze razy(int mnoznik) {
        return new Pieniadze(kwota.multiply(BigDecimal.valueOf(mnoznik)));
    }

    /** Zmniejsza kwotę o podany procent, np. 10 oznacza rabat 10%. */
    public Pieniadze pomniejszOProcent(int procent) {
        BigDecimal wspolczynnik = BigDecimal.valueOf(100 - procent).movePointLeft(2);
        return new Pieniadze(kwota.multiply(wspolczynnik));
    }
}
