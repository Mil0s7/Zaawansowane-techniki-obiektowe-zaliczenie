package pl.wypozyczalnia.aplikacja;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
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

class WypozyczalniaSerwisTest {

    private static final LocalDate START = LocalDate.of(2026, 12, 7);
    private static final LocalDate TERMIN = LocalDate.of(2026, 12, 10);

    private Repozytorium<Klient> klienci;
    private Repozytorium<Sprzet> sprzety;
    private WypozyczalniaSerwis serwis;

    @BeforeEach
    void przygotuj() {
        klienci = new PamieciowoRepozytorium<>();
        sprzety = new PamieciowoRepozytorium<>();
        serwis = new WypozyczalniaSerwis(klienci, sprzety, new KaraProcentowa(50), new RabatDlaStalegoKlienta(10, 5), new BrakZaleglosci(), new FabrykaEncji());
        klienci.zapisz(new Klient("K1", "Anna"));
        sprzety.zapisz(new Sprzet("S1", "Wiertarka", Pieniadze.zl("20")));
    }

    @Test
    void klient_wypozycza_dostepny_sprzet() {
        serwis.wypozycz("K1", "S1", START, TERMIN);

        assertThat(sprzety.znajdzPoId("S1").orElseThrow().czyDostepny()).isFalse();
    }

    @Test
    void nie_mozna_wypozyczyc_dla_nieistniejacego_klienta() {
        assertThatThrownBy(() -> serwis.wypozycz("brak", "S1", START, TERMIN))
                .isInstanceOf(BladDomenowy.class)
                .hasMessageContaining("klienta");
    }

    @Test
    void nie_mozna_wypozyczyc_nieistniejacego_sprzetu() {
        assertThatThrownBy(() -> serwis.wypozycz("K1", "brak", START, TERMIN))
                .isInstanceOf(BladDomenowy.class)
                .hasMessageContaining("sprzętu");
    }

    @Test
    void zwrot_w_terminie_kosztuje_cene_wynajmu() {
        serwis.wypozycz("K1", "S1", START, TERMIN);

        Pieniadze doZaplaty = serwis.zwroc("K1", "S1", TERMIN);

        assertThat(doZaplaty).isEqualTo(Pieniadze.zl("60"));
        assertThat(sprzety.znajdzPoId("S1").orElseThrow().czyDostepny()).isTrue();
    }

    @Test
    void spozniony_zwrot_dolicza_kare_bez_rabatu() {
        serwis.wypozycz("K1", "S1", START, TERMIN);

        Pieniadze doZaplaty = serwis.zwroc("K1", "S1", TERMIN.plusDays(2));

        assertThat(doZaplaty).isEqualTo(Pieniadze.zl("80"));
    }

    @Test
    void staly_klient_ma_rabat_na_cene_wynajmu_ale_nie_na_kare() {
        Klient staly = new Klient("K2", "Piotr");
        klienci.zapisz(staly);
        for (int i = 0; i < 5; i++) {
            sprzety.zapisz(new Sprzet("P" + i, "Sprzęt", Pieniadze.zl("1")));
            serwis.wypozycz("K2", "P" + i, START, TERMIN);
            serwis.zwroc("K2", "P" + i, TERMIN);
        }
        serwis.wypozycz("K2", "S1", START, TERMIN);

        Pieniadze doZaplaty = serwis.zwroc("K2", "S1", TERMIN.plusDays(2));

        assertThat(doZaplaty).isEqualTo(Pieniadze.zl("74"));
    }

    @Test
    void nie_mozna_zwrocic_sprzetu_ktorego_klient_nie_wypozyczyl() {
        assertThatThrownBy(() -> serwis.zwroc("K1", "S1", TERMIN)).isInstanceOf(BladDomenowy.class);
    }

    @Test
    void lista_wypozyczen_klienta_pokazuje_jego_sprzet() {
        serwis.wypozycz("K1", "S1", START, TERMIN);

        assertThat(serwis.wypozyczeniaKlienta("K1")).extracting(w -> w.sprzet().nazwa()).containsExactly("Wiertarka");
    }

    @Test
    void nie_mozna_pobrac_listy_dla_nieistniejacego_klienta() {
        assertThatThrownBy(() -> serwis.wypozyczeniaKlienta("brak")).isInstanceOf(BladDomenowy.class);
    }

    @Test
    void klient_z_zaleglym_zwrotem_nie_moze_wypozyczyc_przez_serwis() {
        sprzety.zapisz(new Sprzet("S2", "Szlifierka", Pieniadze.zl("15")));
        serwis.wypozycz("K1", "S1", START, TERMIN);

        assertThatThrownBy(() -> serwis.wypozycz("K1", "S2", TERMIN.plusDays(1), TERMIN.plusDays(5)))
                .isInstanceOf(BladDomenowy.class)
                .hasMessageContaining("zaległ");
    }

    @Test
    void dodany_klient_i_sprzet_trafiaja_do_repozytoriow_z_nowym_id() {
        Klient nowy = serwis.dodajKlienta("Piotr");
        Sprzet drabina = serwis.dodajSprzet("Drabina", Pieniadze.zl("10"));

        assertThat(klienci.znajdzPoId(nowy.id())).contains(nowy);
        assertThat(sprzety.znajdzPoId(drabina.id())).contains(drabina);
    }

    @Test
    void nie_mozna_dodac_klienta_bez_imienia() {
        assertThatThrownBy(() -> serwis.dodajKlienta(" ")).isInstanceOf(BladDomenowy.class);
    }
}
