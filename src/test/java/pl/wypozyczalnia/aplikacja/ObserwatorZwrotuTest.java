package pl.wypozyczalnia.aplikacja;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import pl.wypozyczalnia.domena.BrakZaleglosci;
import pl.wypozyczalnia.domena.FabrykaEncji;
import pl.wypozyczalnia.domena.KaraProcentowa;
import pl.wypozyczalnia.domena.Pieniadze;
import pl.wypozyczalnia.domena.RabatDlaStalegoKlienta;
import pl.wypozyczalnia.infrastruktura.PamieciowoRepozytorium;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class ObserwatorZwrotuTest {

    private static final LocalDate START = LocalDate.of(2026, 12, 7);
    private static final LocalDate TERMIN = LocalDate.of(2026, 12, 10);

    private WypozyczalniaSerwis serwis;
    private final RejestrSpoznien rejestr = new RejestrSpoznien();

    @BeforeEach
    void przygotuj() {
        serwis = new WypozyczalniaSerwis(new PamieciowoRepozytorium<>(), new PamieciowoRepozytorium<>(),
                new KaraProcentowa(50), new RabatDlaStalegoKlienta(10, 5), new BrakZaleglosci(), new FabrykaEncji());
        serwis.dodajKlienta("Anna");
        serwis.dodajSprzet("Wiertarka", Pieniadze.zl("20"));
        serwis.dodajSprzet("Drabina", Pieniadze.zl("10"));
    }

    @Test
    void serwis_powiadamia_wszystkich_obserwatorow_o_zwrocie() {
        List<String> powiadomienia = new ArrayList<>();
        serwis.dodajObserwatora((klient, sprzet, kara) -> powiadomienia.add("pierwszy:" + sprzet.nazwa()));
        serwis.dodajObserwatora((klient, sprzet, kara) -> powiadomienia.add("drugi:" + sprzet.nazwa()));
        serwis.wypozycz("K1", "S1", START, TERMIN);

        serwis.zwroc("K1", "S1", TERMIN);

        assertThat(powiadomienia).containsExactly("pierwszy:Wiertarka", "drugi:Wiertarka");
    }

    @Test
    void rejestr_zapamietuje_tylko_spozniony_zwrot() {
        serwis.dodajObserwatora(rejestr);
        serwis.wypozycz("K1", "S1", START, TERMIN);
        serwis.wypozycz("K1", "S2", START, TERMIN);

        serwis.zwroc("K1", "S1", TERMIN.plusDays(2));
        serwis.zwroc("K1", "S2", TERMIN);

        assertThat(rejestr.spoznienia()).hasSize(1);
        assertThat(rejestr.spoznienia().get(0).nazwaSprzetu()).isEqualTo("Wiertarka");
        assertThat(rejestr.spoznienia().get(0).kara()).isEqualTo(Pieniadze.zl("20"));
    }

    @Test
    void bez_obserwatorow_zwrot_dziala_tak_samo() {
        serwis.wypozycz("K1", "S1", START, TERMIN);

        assertThat(serwis.zwroc("K1", "S1", TERMIN)).isEqualTo(Pieniadze.zl("60"));
    }
}
