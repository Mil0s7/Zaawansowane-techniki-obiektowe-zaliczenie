package pl.wypozyczalnia.konsola;

import org.junit.jupiter.api.Test;

import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;

import static org.assertj.core.api.Assertions.assertThat;

class KonsolaTest {

    private String uruchomZWejsciem(String wpisane) {
        ByteArrayOutputStream bufor = new ByteArrayOutputStream();
        PrintStream wyjscie = new PrintStream(bufor, true, StandardCharsets.UTF_8);
        new Konsola(new BufferedReader(new StringReader(wpisane)), wyjscie).uruchom();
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
}
