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

    // Scenariusz 2: rabat dla stałego klienta nie obejmuje kary
    @Test
    void scenariusz_staly_klient_ma_rabat_na_wynajem_ale_placi_pelna_kare() {
        // Zakładając, że Piotr zakończył już 5 wypożyczeń (jest stałym klientem)
        serwis.dodajKlienta("Piotr");
        serwis.dodajSprzet("Wiertarka", Pieniadze.zl("20"));
        serwis.dodajSprzet("Drabina", Pieniadze.zl("1"));
        for (int i = 0; i < 5; i++) {
            serwis.wypozycz("K1", "S2", START, TERMIN);
            serwis.zwroc("K1", "S2", TERMIN);
        }
        // i wypożyczył wiertarkę (20 zł dziennie) na 3 dni
        serwis.wypozycz("K1", "S1", START, TERMIN);

        // Gdy oddaje ją dwa dni po terminie
        Pieniadze doZaplaty = serwis.zwroc("K1", "S1", TERMIN.plusDays(2));

        // Wtedy płaci 54 zł za wynajem (60 zł minus 10% rabatu) plus 20 zł kary bez rabatu
        assertThat(doZaplaty).isEqualTo(Pieniadze.zl("74"));
    }

    // Scenariusz 3: zaległy zwrot blokuje kolejne wypożyczenie
    @Test
    void scenariusz_klient_z_zaleglym_zwrotem_nie_wypozyczy_nowego_sprzetu_dopoki_nie_odda() {
        // Zakładając, że Marek wypożyczył wiertarkę z terminem zwrotu 10.12 i jej nie oddał
        serwis.dodajKlienta("Marek");
        serwis.dodajSprzet("Wiertarka", Pieniadze.zl("20"));
        serwis.dodajSprzet("Szlifierka", Pieniadze.zl("15"));
        serwis.wypozycz("K1", "S1", START, TERMIN);
        LocalDate dwaDniPoTerminie = TERMIN.plusDays(2);

        // Gdy 12.12 próbuje wypożyczyć szlifierkę
        assertThatThrownBy(() -> serwis.wypozycz("K1", "S2", dwaDniPoTerminie, dwaDniPoTerminie.plusDays(3)))
                // Wtedy wypożyczenie zostaje odrzucone z informacją o zaległości
                .isInstanceOf(BladDomenowy.class)
                .hasMessageContaining("zaległ");
        assertThat(sprzety.znajdzPoId("S2").orElseThrow().czyDostepny()).isTrue();

        // a po oddaniu zaległej wiertarki ten sam klient może wypożyczyć szlifierkę
        serwis.zwroc("K1", "S1", dwaDniPoTerminie);
        serwis.wypozycz("K1", "S2", dwaDniPoTerminie, dwaDniPoTerminie.plusDays(3));
        assertThat(sprzety.znajdzPoId("S2").orElseThrow().czyDostepny()).isFalse();
    }
}
