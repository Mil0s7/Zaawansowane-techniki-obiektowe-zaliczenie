package pl.wypozyczalnia.aplikacja;

import pl.wypozyczalnia.domena.BladDomenowy;
import pl.wypozyczalnia.domena.FabrykaEncji;
import pl.wypozyczalnia.domena.Klient;
import pl.wypozyczalnia.domena.KontrolaWypozyczenia;
import pl.wypozyczalnia.domena.Pieniadze;
import pl.wypozyczalnia.domena.PolitykaKar;
import pl.wypozyczalnia.domena.PolitykaRabatu;
import pl.wypozyczalnia.domena.Wypozyczenie;
import pl.wypozyczalnia.domena.Repozytorium;
import pl.wypozyczalnia.domena.Sprzet;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Warstwa aplikacji: przypadki użycia. Sama nie ma reguł biznesowych, tylko łączy obiekty domeny. */
public class WypozyczalniaSerwis {

    private final Repozytorium<Klient> klienci;
    private final Repozytorium<Sprzet> sprzety;
    private final PolitykaKar politykaKar;
    private final PolitykaRabatu politykaRabatu;
    private final KontrolaWypozyczenia kontrole;
    private final FabrykaEncji fabryka;
    private final List<ObserwatorZwrotu> obserwatorzy = new ArrayList<>();

    public WypozyczalniaSerwis(Repozytorium<Klient> klienci, Repozytorium<Sprzet> sprzety,
                               PolitykaKar politykaKar, PolitykaRabatu politykaRabatu,
                               KontrolaWypozyczenia kontrole, FabrykaEncji fabryka) {
        this.klienci = klienci;
        this.sprzety = sprzety;
        this.politykaKar = politykaKar;
        this.politykaRabatu = politykaRabatu;
        this.kontrole = kontrole;
        this.fabryka = fabryka;
    }

    public void dodajObserwatora(ObserwatorZwrotu obserwator) {
        obserwatorzy.add(obserwator);
    }

    public Klient dodajKlienta(String imie) {
        Klient klient = fabryka.nowyKlient(imie);
        klienci.zapisz(klient);
        return klient;
    }

    public Sprzet dodajSprzet(String nazwa, Pieniadze stawkaDzienna) {
        Sprzet sprzet = fabryka.nowySprzet(nazwa, stawkaDzienna);
        sprzety.zapisz(sprzet);
        return sprzet;
    }

    public void wypozycz(String klientId, String sprzetId, LocalDate dataWypozyczenia, LocalDate terminZwrotu) {
        Klient klient = znajdzKlienta(klientId);
        Sprzet sprzet = znajdzSprzet(sprzetId);
        kontrole.sprawdz(klient, sprzet, dataWypozyczenia);
        klient.wypozycz(sprzet, dataWypozyczenia, terminZwrotu);
    }

    /** Zwraca sprzęt i podaje kwotę do zapłaty: cena wynajmu z rabatem plus kara (kary rabat nie obejmuje). */
    public Pieniadze zwroc(String klientId, String sprzetId, LocalDate dataZwrotu) {
        Klient klient = znajdzKlienta(klientId);
        Sprzet sprzet = znajdzSprzet(sprzetId);
        Wypozyczenie wypozyczenie = klient.zwroc(sprzet);
        Pieniadze kara = wypozyczenie.obliczKare(dataZwrotu, politykaKar);
        Pieniadze cenaPoRabacie = politykaRabatu.zastosuj(wypozyczenie.cenaWynajmu(), klient);
        obserwatorzy.forEach(o -> o.zwrocono(klient, sprzet, kara));
        return cenaPoRabacie.dodaj(kara);
    }

    /** Lista aktywnych wypożyczeń klienta. */
    public List<Wypozyczenie> wypozyczeniaKlienta(String klientId) {
        return znajdzKlienta(klientId).aktywneWypozyczenia();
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
