package pl.wypozyczalnia;

import pl.wypozyczalnia.konsola.Konsola;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

/** Punkt startowy aplikacji: tu ręcznie łączymy obiekty (bez frameworków i kontenerów DI). */
public class Main {

    public static void main(String[] args) {
        PrintStream wyjscie = new PrintStream(System.out, true, StandardCharsets.UTF_8);
        BufferedReader wejscie = new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8));
        new Konsola(wejscie, wyjscie).uruchom();
    }
}
