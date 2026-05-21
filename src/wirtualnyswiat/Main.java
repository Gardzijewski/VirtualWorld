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

        // Dodajemy jednego Człowieka
        swiat.dodajOrganizm(new Czlowiek(swiat, losujPustePolozenie(swiat, rand)));

        // Dodajemy zwierzęta
        for(int i=0; i<3; i++) swiat.dodajOrganizm(new Wilk(swiat, losujPustePolozenie(swiat, rand)));
        for(int i=0; i<3; i++) swiat.dodajOrganizm(new Owca(swiat, losujPustePolozenie(swiat, rand)));
        for(int i=0; i<2; i++) swiat.dodajOrganizm(new Lis(swiat, losujPustePolozenie(swiat, rand)));
        for(int i=0; i<2; i++) swiat.dodajOrganizm(new Zolw(swiat, losujPustePolozenie(swiat, rand)));
        for(int i=0; i<2; i++) swiat.dodajOrganizm(new Antylopa(swiat, losujPustePolozenie(swiat, rand)));
        swiat.dodajOrganizm(new Cyberowca(swiat, losujPustePolozenie(swiat, rand)));

        // Dodajemy rośliny
        for(int i=0; i<2; i++) swiat.dodajOrganizm(new Trawa(swiat, losujPustePolozenie(swiat, rand)));
        for(int i=0; i<2; i++) swiat.dodajOrganizm(new Mlecz(swiat, losujPustePolozenie(swiat, rand)));
        for(int i=0; i<2; i++) swiat.dodajOrganizm(new Guarana(swiat, losujPustePolozenie(swiat, rand)));
        for(int i=0; i<2; i++) swiat.dodajOrganizm(new WilczeJagody(swiat, losujPustePolozenie(swiat, rand)));
        for(int i=0; i<2; i++) swiat.dodajOrganizm(new BarszczSosnowskiego(swiat, losujPustePolozenie(swiat, rand)));
    }

    // Nowa funkcja losująca współrzędne ZANIM stworzymy obiekt
    private static Polozenie losujPustePolozenie(Swiat swiat, Random rand) {
        int x, y;
        do {
            x = rand.nextInt(swiat.getSzerokosc());
            y = rand.nextInt(swiat.getWysokosc());
        } while (swiat.zwrocOrganizm(x, y) != null);
        return new Polozenie(x, y);
    }
}