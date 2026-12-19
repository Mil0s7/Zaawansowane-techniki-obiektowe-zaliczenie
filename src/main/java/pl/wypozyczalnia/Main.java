package pl.wypozyczalnia;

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

        Repozytorium<Klient> klienci = new PamieciowoRepozytorium<>();
        Repozytorium<Sprzet> sprzety = new PamieciowoRepozytorium<>();
        klienci.zapisz(new Klient("K1", "Anna"));
        klienci.zapisz(new Klient("K2", "Piotr"));
        sprzety.zapisz(new Sprzet("S1", "Wiertarka", Pieniadze.zl("20")));
        sprzety.zapisz(new Sprzet("S2", "Szlifierka", Pieniadze.zl("15")));
        sprzety.zapisz(new Sprzet("S3", "Drabina", Pieniadze.zl("10")));

        WypozyczalniaSerwis serwis = new WypozyczalniaSerwis(
                klienci, sprzety, new KaraProcentowa(50), new RabatDlaStalegoKlienta(10, 5), new BrakZaleglosci(), new FabrykaEncji());
        new Konsola(wejscie, wyjscie, serwis).uruchom();
    }
}
