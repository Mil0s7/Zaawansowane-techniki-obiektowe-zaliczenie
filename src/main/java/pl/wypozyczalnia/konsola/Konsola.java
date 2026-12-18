package pl.wypozyczalnia.konsola;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintStream;

/** Interfejs użytkownika: menu w konsoli. Czyta z podanego wejścia i pisze na podane wyjście, więc da się go testować. */
public class Konsola {

    private final BufferedReader wejscie;
    private final PrintStream wyjscie;

    public Konsola(BufferedReader wejscie, PrintStream wyjscie) {
        this.wejscie = wejscie;
        this.wyjscie = wyjscie;
    }

    public void uruchom() {
        while (true) {
            wyswietlMenu();
            String wybor = czytajLinie();
            if (wybor == null || wybor.equals("0")) {
                wyjscie.println("Do widzenia!");
                return;
            }
            wyjscie.println("Nieznana opcja: '" + wybor + "'. Wybierz numer z menu.");
        }
    }

    private void wyswietlMenu() {
        wyjscie.println();
        wyjscie.println("=== Wypożyczalnia sprzętu ===");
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
