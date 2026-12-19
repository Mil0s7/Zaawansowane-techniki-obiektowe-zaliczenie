package pl.wypozyczalnia.konsola;

import pl.wypozyczalnia.aplikacja.RejestrSpoznien;
import pl.wypozyczalnia.aplikacja.WypozyczalniaSerwis;
import pl.wypozyczalnia.domena.BladDomenowy;
import pl.wypozyczalnia.domena.Klient;
import pl.wypozyczalnia.domena.Pieniadze;
import pl.wypozyczalnia.domena.Sprzet;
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
    private final RejestrSpoznien rejestrSpoznien;

    public Konsola(BufferedReader wejscie, PrintStream wyjscie, WypozyczalniaSerwis serwis,
                   RejestrSpoznien rejestrSpoznien) {
        this.wejscie = wejscie;
        this.wyjscie = wyjscie;
        this.serwis = serwis;
        this.rejestrSpoznien = rejestrSpoznien;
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
            if (wybor.equals("4")) {
                dodajKlienta();
                continue;
            }
            if (wybor.equals("5")) {
                dodajSprzet();
                continue;
            }
            if (wybor.equals("6")) {
                pokazSpoznienia();
                continue;
            }
            wyjscie.println("Nieznana opcja: '" + wybor + "'. Wybierz numer z menu.");
        }
    }

    private void wypozycz() {
        obsluzBledy(() -> {
            String klientId = zapytaj("Id klienta: ");
            String sprzetId = zapytaj("Id sprzętu: ");
            LocalDate od = zapytajODate("Data wypożyczenia (RRRR-MM-DD): ");
            LocalDate doDnia = zapytajODate("Termin zwrotu (RRRR-MM-DD): ");
            serwis.wypozycz(klientId, sprzetId, od, doDnia);
            wyjscie.println("Wypożyczono sprzęt " + sprzetId + " klientowi " + klientId + ".");
        });
    }

    private void zwroc() {
        obsluzBledy(() -> {
            String klientId = zapytaj("Id klienta: ");
            String sprzetId = zapytaj("Id sprzętu: ");
            LocalDate dataZwrotu = zapytajODate("Data zwrotu (RRRR-MM-DD): ");
            Pieniadze doZaplaty = serwis.zwroc(klientId, sprzetId, dataZwrotu);
            wyjscie.println("Zwrócono sprzęt " + sprzetId + ". Do zapłaty: " + doZaplaty.kwota().toPlainString() + " zł.");
        });
    }

    private void pokazWypozyczenia() {
        obsluzBledy(() -> {
            String klientId = zapytaj("Id klienta: ");
            List<Wypozyczenie> lista = serwis.wypozyczeniaKlienta(klientId);
            if (lista.isEmpty()) {
                wyjscie.println("Klient " + klientId + " nie ma aktywnych wypożyczeń.");
            }
            for (Wypozyczenie w : lista) {
                wyjscie.println("- " + w.sprzet().nazwa() + ", zwrot do " + w.terminZwrotu());
            }
        });
    }

    private void pokazSpoznienia() {
        if (rejestrSpoznien.spoznienia().isEmpty()) {
            wyjscie.println("Brak spóźnionych zwrotów.");
        }
        for (RejestrSpoznien.Spoznienie s : rejestrSpoznien.spoznienia()) {
            wyjscie.println("- klient " + s.klientId() + ", " + s.nazwaSprzetu() + ", kara " + s.kara().kwota().toPlainString() + " zł");
        }
    }

    private void dodajKlienta() {
        obsluzBledy(() -> {
            Klient klient = serwis.dodajKlienta(zapytaj("Imię klienta: "));
            wyjscie.println("Dodano klienta " + klient.imie() + " z id " + klient.id() + ".");
        });
    }

    private void dodajSprzet() {
        obsluzBledy(() -> {
            String nazwa = zapytaj("Nazwa sprzętu: ");
            Pieniadze stawka = Pieniadze.zl(zapytaj("Stawka dzienna w zł (np. 12.50): "));
            Sprzet sprzet = serwis.dodajSprzet(nazwa, stawka);
            wyjscie.println("Dodano sprzęt " + sprzet.nazwa() + " z id " + sprzet.id() + ".");
        });
    }

    /** Wykonuje akcję użytkownika; błędne dane lub błąd domenowy to komunikat, a nie awaria programu. */
    private void obsluzBledy(Runnable akcja) {
        try {
            akcja.run();
        } catch (BladDomenowy | DateTimeParseException | IllegalArgumentException e) {
            wyjscie.println("Błąd: " + komunikat(e));
        }
    }

    private String komunikat(Exception e) {
        if (e instanceof DateTimeParseException) {
            return "niepoprawna data, użyj formatu RRRR-MM-DD";
        }
        if (e instanceof NumberFormatException) {
            return "niepoprawna kwota, wpisz liczbę, np. 12.50";
        }
        return e.getMessage();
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
        wyjscie.println("4. Dodaj klienta");
        wyjscie.println("5. Dodaj sprzęt");
        wyjscie.println("6. Pokaż spóźnione zwroty");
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
