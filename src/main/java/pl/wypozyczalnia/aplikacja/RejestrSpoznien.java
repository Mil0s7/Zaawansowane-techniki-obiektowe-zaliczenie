package pl.wypozyczalnia.aplikacja;

import pl.wypozyczalnia.domena.Klient;
import pl.wypozyczalnia.domena.Pieniadze;
import pl.wypozyczalnia.domena.Sprzet;

import java.util.ArrayList;
import java.util.List;

/** Obserwator zwrotów: zapamiętuje tylko te zwroty, za które naliczono karę. */
public class RejestrSpoznien implements ObserwatorZwrotu {

    public record Spoznienie(String klientId, String nazwaSprzetu, Pieniadze kara) {
    }

    private final List<Spoznienie> spoznienia = new ArrayList<>();

    @Override
    public void zwrocono(Klient klient, Sprzet sprzet, Pieniadze kara) {
        // celowo niedokończone: czerwony test
    }

    public List<Spoznienie> spoznienia() {
        return List.copyOf(spoznienia);
    }
}
