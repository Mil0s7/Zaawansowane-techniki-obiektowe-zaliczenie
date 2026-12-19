package pl.wypozyczalnia.konsola;

import org.junit.jupiter.api.Test;
import pl.wypozyczalnia.aplikacja.RejestrSpoznien;
import pl.wypozyczalnia.aplikacja.WypozyczalniaSerwis;
import pl.wypozyczalnia.domena.BrakZaleglosci;
import pl.wypozyczalnia.domena.FabrykaEncji;
import pl.wypozyczalnia.domena.KaraProcentowa;
import pl.wypozyczalnia.domena.Klient;
import pl.wypozyczalnia.domena.Pieniadze;
import pl.wypozyczalnia.domena.RabatDlaStalegoKlienta;
import pl.wypozyczalnia.domena.Repozytorium;
import pl.wypozyczalnia.domena.Sprzet;
import pl.wypozyczalnia.infrastruktura.PamieciowoRepozytorium;

import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;

import static org.assertj.core.api.Assertions.assertThat;

class KonsolaTest {

    private final Repozytorium<Klient> klienci = new PamieciowoRepozytorium<>();
    private final Repozytorium<Sprzet> sprzety = new PamieciowoRepozytorium<>();
    private final WypozyczalniaSerwis serwis =
            new WypozyczalniaSerwis(klienci, sprzety, new KaraProcentowa(50), new RabatDlaStalegoKlienta(10, 5), new BrakZaleglosci(), new FabrykaEncji());

    private final RejestrSpoznien rejestr = new RejestrSpoznien();

    {
        serwis.dodajObserwatora(rejestr);
    }

    private String uruchomZWejsciem(String wpisane) {
        ByteArrayOutputStream bufor = new ByteArrayOutputStream();
        PrintStream wyjscie = new PrintStream(bufor, true, StandardCharsets.UTF_8);
        new Konsola(new BufferedReader(new StringReader(wpisane)), wyjscie, serwis, rejestr).uruchom();
        return bufor.toString(StandardCharsets.UTF_8);
    }

    @Test
    void zero_konczy_program() {
        assertThat(uruchomZWejsciem("0\n")).contains("Do widzenia!");
    }

    @Test
    void bledny_wybor_nie_wywala_programu_i_menu_wraca() {
        String wynik = uruchomZWejsciem("abc\n99\n\n0\n");

        assertThat(wynik).contains("Nieznana opcja: 'abc'").contains("Nieznana opcja: '99'").contains("Do widzenia!");
    }

    @Test
    void koniec_wejscia_konczy_program_zamiast_zapetlac() {
        assertThat(uruchomZWejsciem("")).contains("Do widzenia!");
    }

    @Test
    void opcja_wypozycz_wypozycza_sprzet_klientowi() {
        klienci.zapisz(new Klient("K1", "Anna"));
        sprzety.zapisz(new Sprzet("S1", "Wiertarka", Pieniadze.zl("20")));

        String wynik = uruchomZWejsciem("1\nK1\nS1\n2026-12-07\n2026-12-10\n0\n");

        assertThat(wynik).contains("Wypożyczono sprzęt S1 klientowi K1.");
        assertThat(sprzety.znajdzPoId("S1").orElseThrow().czyDostepny()).isFalse();
    }

    @Test
    void opcja_wypozycz_pokazuje_blad_dla_nieistniejacego_klienta_i_nie_konczy_programu() {
        String wynik = uruchomZWejsciem("1\nbrak\nS1\n2026-12-07\n2026-12-10\n0\n");

        assertThat(wynik).contains("Błąd: Nie znaleziono klienta o id: brak").contains("Do widzenia!");
    }

    @Test
    void opcja_wypozycz_odrzuca_zla_date_i_puste_id() {
        String zlaData = uruchomZWejsciem("1\nK1\nS1\njutro\n0\n");
        String pusteId = uruchomZWejsciem("1\n\n0\n");

        assertThat(zlaData).contains("Błąd: niepoprawna data, użyj formatu RRRR-MM-DD").contains("Do widzenia!");
        assertThat(pusteId).contains("Błąd: wartość nie może być pusta").contains("Do widzenia!");
    }

    @Test
    void opcja_zwroc_podaje_kwote_do_zaplaty_z_kara() {
        klienci.zapisz(new Klient("K1", "Anna"));
        sprzety.zapisz(new Sprzet("S1", "Wiertarka", Pieniadze.zl("20")));

        String wynik = uruchomZWejsciem(
                "1\nK1\nS1\n2026-12-07\n2026-12-10\n2\nK1\nS1\n2026-12-12\n0\n");

        assertThat(wynik).contains("Zwrócono sprzęt S1. Do zapłaty: 80.00 zł.");
        assertThat(sprzety.znajdzPoId("S1").orElseThrow().czyDostepny()).isTrue();
    }

    @Test
    void opcja_zwroc_pokazuje_blad_gdy_klient_nie_wypozyczyl_sprzetu() {
        klienci.zapisz(new Klient("K1", "Anna"));
        sprzety.zapisz(new Sprzet("S1", "Wiertarka", Pieniadze.zl("20")));

        String wynik = uruchomZWejsciem("2\nK1\nS1\n2026-12-12\n0\n");

        assertThat(wynik).contains("Błąd: Klient nie wypożyczył sprzętu 'Wiertarka'").contains("Do widzenia!");
    }

    @Test
    void opcja_zwroc_odrzuca_zla_date() {
        assertThat(uruchomZWejsciem("2\nK1\nS1\nwczoraj\n0\n")).contains("Błąd: niepoprawna data");
    }

    @Test
    void opcja_lista_pokazuje_aktywne_wypozyczenia_klienta() {
        klienci.zapisz(new Klient("K1", "Anna"));
        sprzety.zapisz(new Sprzet("S1", "Wiertarka", Pieniadze.zl("20")));

        String wynik = uruchomZWejsciem("1\nK1\nS1\n2026-12-07\n2026-12-10\n3\nK1\n0\n");

        assertThat(wynik).contains("- Wiertarka, zwrot do 2026-12-10");
    }

    @Test
    void opcja_lista_informuje_gdy_klient_nic_nie_wypozyczyl_albo_nie_istnieje() {
        klienci.zapisz(new Klient("K1", "Anna"));

        assertThat(uruchomZWejsciem("3\nK1\n0\n")).contains("Klient K1 nie ma aktywnych wypożyczeń.");
        assertThat(uruchomZWejsciem("3\nbrak\n0\n")).contains("Błąd: Nie znaleziono klienta o id: brak");
    }

    @Test
    void opcja_dodaj_klienta_nadaje_id_i_zapisuje_klienta() {
        String wynik = uruchomZWejsciem("4\nAnna\n0\n");

        assertThat(wynik).contains("Dodano klienta Anna z id K1.");
        assertThat(klienci.znajdzPoId("K1")).isPresent();
    }

    @Test
    void opcja_dodaj_sprzet_nadaje_id_i_odrzuca_bledne_dane() {
        String poprawny = uruchomZWejsciem("5\nDrabina\n12.50\n0\n");
        String zlaKwota = uruchomZWejsciem("5\nDrabina\nabc\n0\n");
        String ujemna = uruchomZWejsciem("5\nDrabina\n-5\n0\n");
        String bezNazwy = uruchomZWejsciem("5\n\n0\n");

        assertThat(poprawny).contains("Dodano sprzęt Drabina z id S1.");
        assertThat(zlaKwota).contains("Błąd: niepoprawna kwota").contains("Do widzenia!");
        assertThat(ujemna).contains("Błąd: Kwota nie może być pusta ani ujemna").contains("Do widzenia!");
        assertThat(bezNazwy).contains("Błąd: wartość nie może być pusta").contains("Do widzenia!");
    }

    @Test
    void opcja_spoznienia_pokazuje_spozniony_zwrot_z_kara() {
        klienci.zapisz(new Klient("K1", "Anna"));
        sprzety.zapisz(new Sprzet("S1", "Wiertarka", Pieniadze.zl("20")));

        String wynik = uruchomZWejsciem(
                "1\nK1\nS1\n2026-12-07\n2026-12-10\n2\nK1\nS1\n2026-12-12\n6\n0\n");

        assertThat(wynik).contains("- klient K1, Wiertarka, kara 20.00 zł");
    }

    @Test
    void opcja_spoznienia_informuje_gdy_nikt_sie_nie_spoznil() {
        assertThat(uruchomZWejsciem("6\n0\n")).contains("Brak spóźnionych zwrotów.");
    }
}
