package pl.wypozyczalnia;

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
        WypozyczalniaSerwis serwis = new WypozyczalniaSerwis(
                klienci, sprzety, new KaraProcentowa(50), new RabatDlaStalegoKlienta(10, 5), new BrakZaleglosci(), new FabrykaEncji());
        RejestrSpoznien rejestrSpoznien = new RejestrSpoznien();
        serwis.dodajObserwatora(rejestrSpoznien);
        serwis.dodajKlienta("Anna");
        serwis.dodajKlienta("Piotr");
        serwis.dodajSprzet("Wiertarka", Pieniadze.zl("20"));
        serwis.dodajSprzet("Szlifierka", Pieniadze.zl("15"));
        serwis.dodajSprzet("Drabina", Pieniadze.zl("10"));

        new Konsola(wejscie, wyjscie, serwis, rejestrSpoznien).uruchom();
    }
}
