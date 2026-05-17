package wirtualnyswiat;

import wirtualnyswiat.Organizm.Polozenie;
import javax.swing.SwingUtilities;
import java.util.Random;

public class Main {
    public static void main(String[] args) {
        // Odpalenie interfejsu Swingowego w bezpiecznym wątku
        SwingUtilities.invokeLater(() -> {
            Swiat swiat = new Swiat(20, 20);
            zaludnijSwiat(swiat);

            // Tworzenie i wyświetlenie interfejsu graficznego
            new SwiatGUI(swiat);
        });
    }

    private static void zaludnijSwiat(Swiat swiat) {
        Random rand = new Random();
        int szer = swiat.getSzerokosc();
        int wys = swiat.getWysokosc();

        // Dodajemy jednego Człowieka
        dodajNaPustePole(swiat, new Czlowiek(swiat, new Polozenie(0, 0)), rand, szer, wys);

        // Dodajemy zwierzęta (po 2-3 sztuki)
        for(int i=0; i<3; i++) dodajNaPustePole(swiat, new Wilk(swiat, null), rand, szer, wys);
        for(int i=0; i<3; i++) dodajNaPustePole(swiat, new Owca(swiat, null), rand, szer, wys);
        for(int i=0; i<2; i++) dodajNaPustePole(swiat, new Lis(swiat, null), rand, szer, wys);
        for(int i=0; i<2; i++) dodajNaPustePole(swiat, new Zolw(swiat, null), rand, szer, wys);
        for(int i=0; i<2; i++) dodajNaPustePole(swiat, new Antylopa(swiat, null), rand, szer, wys);
        dodajNaPustePole(swiat, new Cyberowca(swiat, null), rand, szer, wys); // Jedna cyberowca

        // Dodajemy rośliny (po 2 sztuki)
        for(int i=0; i<2; i++) dodajNaPustePole(swiat, new Trawa(swiat, null), rand, szer, wys);
        for(int i=0; i<2; i++) dodajNaPustePole(swiat, new Mlecz(swiat, null), rand, szer, wys);
        for(int i=0; i<2; i++) dodajNaPustePole(swiat, new Guarana(swiat, null), rand, szer, wys);
        for(int i=0; i<2; i++) dodajNaPustePole(swiat, new WilczeJagody(swiat, null), rand, szer, wys);
        for(int i=0; i<2; i++) dodajNaPustePole(swiat, new BarszczSosnowskiego(swiat, null), rand, szer, wys);
    }

    // Helper do losowania pustego pola podczas inicjalizacji
    private static void dodajNaPustePole(Swiat swiat, Organizm org, Random rand, int szer, int wys) {
        int x, y;
        do {
            x = rand.nextInt(szer);
            y = rand.nextInt(wys);
        } while (swiat.zwrocOrganizm(x, y) != null);
        
        // Trzeba zaktualizować pozycję organizmu przed dodaniem
        org.setPolozenie(x, y);
        swiat.dodajOrganizm(org);
    }
}