package pl.wypozyczalnia.bdd;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import pl.wypozyczalnia.aplikacja.WypozyczalniaSerwis;
import pl.wypozyczalnia.domena.BladDomenowy;
import pl.wypozyczalnia.domena.BrakZaleglosci;
import pl.wypozyczalnia.domena.FabrykaEncji;
import pl.wypozyczalnia.domena.KaraProcentowa;
import pl.wypozyczalnia.domena.Klient;
import pl.wypozyczalnia.domena.Pieniadze;
import pl.wypozyczalnia.domena.RabatDlaStalegoKlienta;
import pl.wypozyczalnia.domena.Repozytorium;
import pl.wypozyczalnia.domena.Sprzet;
import pl.wypozyczalnia.infrastruktura.PamieciowoRepozytorium;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Scenariusze BDD (Zakładając / Gdy / Wtedy) opisane w dokumentacji. Każdy test ma te same trzy części
 * i przechodzi przez warstwę aplikacji, tak jak użytkownik w konsoli.
 */
class ScenariuszeBddTest {

    private static final LocalDate START = LocalDate.of(2026, 12, 7);
    private static final LocalDate TERMIN = LocalDate.of(2026, 12, 10);

    private Repozytorium<Sprzet> sprzety;
    private WypozyczalniaSerwis serwis;

    @BeforeEach
    void przygotuj() {
        Repozytorium<Klient> klienci = new PamieciowoRepozytorium<>();
        sprzety = new PamieciowoRepozytorium<>();
        serwis = new WypozyczalniaSerwis(klienci, sprzety, new KaraProcentowa(50),
                new RabatDlaStalegoKlienta(10, 5), new BrakZaleglosci(), new FabrykaEncji());
    }

    // Scenariusz 1: limit wypożyczeń
    @Test
    void scenariusz_klient_z_trzema_sprzetami_nie_wypozyczy_czwartego() {
        // Zakładając, że klient Anna ma już wypożyczone trzy sprzęty
        serwis.dodajKlienta("Anna");
        serwis.dodajSprzet("Wiertarka", Pieniadze.zl("20"));
        serwis.dodajSprzet("Szlifierka", Pieniadze.zl("15"));
        serwis.dodajSprzet("Drabina", Pieniadze.zl("10"));
        serwis.dodajSprzet("Młotek", Pieniadze.zl("5"));
        serwis.wypozycz("K1", "S1", START, TERMIN);
        serwis.wypozycz("K1", "S2", START, TERMIN);
        serwis.wypozycz("K1", "S3", START, TERMIN);

        // Gdy próbuje wypożyczyć czwarty sprzęt
        assertThatThrownBy(() -> serwis.wypozycz("K1", "S4", START, TERMIN))
                // Wtedy wypożyczenie zostaje odrzucone z informacją o limicie
                .isInstanceOf(BladDomenowy.class)
                .hasMessageContaining("limit");
        // i czwarty sprzęt nadal jest dostępny dla innych klientów
        assertThat(sprzety.znajdzPoId("S4").orElseThrow().czyDostepny()).isTrue();
    }
}
