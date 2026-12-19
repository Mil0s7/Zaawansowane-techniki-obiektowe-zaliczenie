package pl.wypozyczalnia.domena;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class KontrolaWypozyczeniaTest {

    private static final LocalDate TERMIN = LocalDate.of(2026, 12, 10);

    private final Klient klient = new Klient("K1", "Anna");
    private final Sprzet wiertarka = new Sprzet("S1", "Wiertarka", Pieniadze.zl("20"));
    private final Sprzet szlifierka = new Sprzet("S2", "Szlifierka", Pieniadze.zl("15"));

    @Test
    void klient_z_zaleglym_zwrotem_nie_moze_wypozyczyc_kolejnego_sprzetu() {
        klient.wypozycz(wiertarka, LocalDate.of(2026, 12, 7), TERMIN);

        assertThatThrownBy(() -> new BrakZaleglosci().sprawdz(klient, szlifierka, TERMIN.plusDays(2)))
                .isInstanceOf(BladDomenowy.class)
                .hasMessageContaining("zaległ");
    }

    @Test
    void klient_bez_zaleglosci_moze_wypozyczyc() {
        klient.wypozycz(wiertarka, LocalDate.of(2026, 12, 7), TERMIN);

        assertThatCode(() -> new BrakZaleglosci().sprawdz(klient, szlifierka, TERMIN)).doesNotThrowAnyException();
    }

    @Test
    void lancuch_przekazuje_sprawe_do_kolejnych_ogniw_po_kolei() {
        List<String> kolejnosc = new ArrayList<>();
        KontrolaWypozyczenia pierwsza = nazwana("pierwsza", kolejnosc);
        pierwsza.potem(nazwana("druga", kolejnosc)).potem(nazwana("trzecia", kolejnosc));

        pierwsza.sprawdz(klient, wiertarka, TERMIN);

        assertThat(kolejnosc).containsExactly("pierwsza", "druga", "trzecia");
    }

    private KontrolaWypozyczenia nazwana(String nazwa, List<String> kolejnosc) {
        return new KontrolaWypozyczenia() {
            @Override
            protected void sprawdzTaKontrole(Klient k, Sprzet s, LocalDate data) {
                kolejnosc.add(nazwa);
            }
        };
    }
}
