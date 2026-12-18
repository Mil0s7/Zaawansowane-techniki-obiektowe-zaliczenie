package pl.wypozyczalnia.aplikacja;

import pl.wypozyczalnia.domena.BladDomenowy;
import pl.wypozyczalnia.domena.Klient;
import pl.wypozyczalnia.domena.Repozytorium;
import pl.wypozyczalnia.domena.Sprzet;

import java.time.LocalDate;

/** Warstwa aplikacji: przypadki użycia. Sama nie ma reguł biznesowych, tylko łączy obiekty domeny. */
public class WypozyczalniaSerwis {

    private final Repozytorium<Klient> klienci;
    private final Repozytorium<Sprzet> sprzety;

    public WypozyczalniaSerwis(Repozytorium<Klient> klienci, Repozytorium<Sprzet> sprzety) {
        this.klienci = klienci;
        this.sprzety = sprzety;
    }

    public void wypozycz(String klientId, String sprzetId, LocalDate dataWypozyczenia, LocalDate terminZwrotu) {
        Klient klient = znajdzKlienta(klientId);
        Sprzet sprzet = znajdzSprzet(sprzetId);
        klient.wypozycz(sprzet, dataWypozyczenia, terminZwrotu);
    }

    private Klient znajdzKlienta(String id) {
        return klienci.znajdzPoId(id)
                .orElseThrow(() -> new BladDomenowy("Nie znaleziono klienta o id: " + id));
    }

    private Sprzet znajdzSprzet(String id) {
        return sprzety.znajdzPoId(id)
                .orElseThrow(() -> new BladDomenowy("Nie znaleziono sprzętu o id: " + id));
    }
}
