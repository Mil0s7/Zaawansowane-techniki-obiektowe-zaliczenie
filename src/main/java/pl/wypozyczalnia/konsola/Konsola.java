package pl.wypozyczalnia.konsola;

import pl.wypozyczalnia.aplikacja.WypozyczalniaSerwis;
import pl.wypozyczalnia.domena.BladDomenowy;
import pl.wypozyczalnia.domena.Pieniadze;
import pl.wypozyczalnia.domena.Wypozyczenie;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintStream;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

/** Interfejs użytkownika: menu w konsoli. Czyta z podanego wejścia i pisze na podane wyjście, więc da się go testować. */
public class Konsola {

    private final BufferedReader wejscie;
    private final PrintStream wyjscie;
    private final WypozyczalniaSerwis serwis;

    public Konsola(BufferedReader wejscie, PrintStream wyjscie, WypozyczalniaSerwis serwis) {
        this.wejscie = wejscie;
        this.wyjscie = wyjscie;
        this.serwis = serwis;
    }

    public void uruchom() {
        while (true) {
            wyswietlMenu();
            String wybor = czytajLinie();
            if (wybor == null || wybor.equals("0")) {
                wyjscie.println("Do widzenia!");
                return;
            }
            if (wybor.equals("1")) {
                wypozycz();
                continue;
            }
            if (wybor.equals("2")) {
                zwroc();
                continue;
            }
            if (wybor.equals("3")) {
                pokazWypozyczenia();
                continue;
            }
            wyjscie.println("Nieznana opcja: '" + wybor + "'. Wybierz numer z menu.");
        }
    }

    private void wypozycz() {
        try {
            String klientId = zapytaj("Id klienta: ");
            String sprzetId = zapytaj("Id sprzętu: ");
            LocalDate od = zapytajODate("Data wypożyczenia (RRRR-MM-DD): ");
            LocalDate doDnia = zapytajODate("Termin zwrotu (RRRR-MM-DD): ");
            serwis.wypozycz(klientId, sprzetId, od, doDnia);
            wyjscie.println("Wypożyczono sprzęt " + sprzetId + " klientowi " + klientId + ".");
        } catch (BladDomenowy | DateTimeParseException | IllegalArgumentException e) {
            wyjscie.println("Błąd: " + komunikat(e));
        }
    }

    private void zwroc() {
        try {
            String klientId = zapytaj("Id klienta: ");
            String sprzetId = zapytaj("Id sprzętu: ");
            LocalDate dataZwrotu = zapytajODate("Data zwrotu (RRRR-MM-DD): ");
            Pieniadze doZaplaty = serwis.zwroc(klientId, sprzetId, dataZwrotu);
            wyjscie.println("Zwrócono sprzęt " + sprzetId + ". Do zapłaty: " + doZaplaty.kwota().toPlainString() + " zł.");
        } catch (BladDomenowy | DateTimeParseException | IllegalArgumentException e) {
            wyjscie.println("Błąd: " + komunikat(e));
        }
    }

    private void pokazWypozyczenia() {
        try {
            String klientId = zapytaj("Id klienta: ");
            List<Wypozyczenie> lista = serwis.wypozyczeniaKlienta(klientId);
            if (lista.isEmpty()) {
                wyjscie.println("Klient " + klientId + " nie ma aktywnych wypożyczeń.");
            }
            for (Wypozyczenie w : lista) {
                wyjscie.println("- " + w.sprzet().nazwa() + ", zwrot do " + w.terminZwrotu());
            }
        } catch (BladDomenowy | DateTimeParseException | IllegalArgumentException e) {
            wyjscie.println("Błąd: " + komunikat(e));
        }
    }

    private String komunikat(Exception e) {
        return e instanceof DateTimeParseException ? "niepoprawna data, użyj formatu RRRR-MM-DD" : e.getMessage();
    }

    private String zapytaj(String pytanie) {
        wyjscie.print(pytanie);
        String odpowiedz = czytajLinie();
        if (odpowiedz == null || odpowiedz.isBlank()) {
            throw new IllegalArgumentException("wartość nie może być pusta");
        }
        return odpowiedz;
    }

    private LocalDate zapytajODate(String pytanie) {
        return LocalDate.parse(zapytaj(pytanie));
    }

    private void wyswietlMenu() {
        wyjscie.println();
        wyjscie.println("=== Wypożyczalnia sprzętu ===");
        wyjscie.println("1. Wypożycz sprzęt");
        wyjscie.println("2. Zwróć sprzęt");
        wyjscie.println("3. Pokaż wypożyczenia klienta");
        wyjscie.println("0. Wyjście");
        wyjscie.print("Wybierz opcję: ");
    }

    /** Zwraca wpisaną linię albo null, gdy wejście się skończyło (np. Ctrl+D). */
    private String czytajLinie() {
        try {
            String linia = wejscie.readLine();
            return linia == null ? null : linia.trim();
        } catch (IOException e) {
            return null;
        }
    }
}
