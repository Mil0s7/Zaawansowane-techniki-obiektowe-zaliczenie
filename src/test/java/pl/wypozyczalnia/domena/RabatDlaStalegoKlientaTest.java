package pl.wypozyczalnia.domena;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

class RabatDlaStalegoKlientaTest {

    private static final LocalDate START = LocalDate.of(2026, 12, 7);
    private static final LocalDate TERMIN = LocalDate.of(2026, 12, 10);
    private static final PolitykaKar KARA = new KaraProcentowa(50);

    private final PolitykaRabatu rabat = new RabatDlaStalegoKlienta(10, 5);

    private Klient klientZ(int zakonczone) {
        Klient klient = new Klient("K1", "Anna");
        for (int i = 0; i < zakonczone; i++) {
            Sprzet sprzet = new Sprzet("S" + i, "Sprzęt", Pieniadze.zl("10"));
            klient.wypozycz(sprzet, START, TERMIN);
            klient.zwroc(sprzet, TERMIN, KARA);
        }
        return klient;
    }

    @Test
    void staly_klient_dostaje_10_procent_rabatu() {
        assertThat(rabat.zastosuj(Pieniadze.zl("100"), klientZ(5))).isEqualTo(Pieniadze.zl("90"));
    }

    @Test
    void nowy_klient_nie_dostaje_rabatu() {
        assertThat(rabat.zastosuj(Pieniadze.zl("100"), klientZ(4))).isEqualTo(Pieniadze.zl("100"));
    }
}
