package pl.wypozyczalnia.aplikacja;

import pl.wypozyczalnia.domena.Klient;
import pl.wypozyczalnia.domena.Repozytorium;
import pl.wypozyczalnia.domena.Sprzet;

/** Warstwa aplikacji: przypadki użycia. Sama nie ma reguł biznesowych, tylko łączy obiekty domeny. */
public class WypozyczalniaSerwis {

    private final Repozytorium<Klient> klienci;
    private final Repozytorium<Sprzet> sprzety;

    public WypozyczalniaSerwis(Repozytorium<Klient> klienci, Repozytorium<Sprzet> sprzety) {
        this.klienci = klienci;
        this.sprzety = sprzety;
    }

    public void wypozycz(String klientId, String sprzetId) {
        // celowo niedokończone: czerwony test
    }
}
