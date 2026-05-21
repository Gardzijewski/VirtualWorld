package wirtualnyswiat;

import wirtualnyswiat.Organizm.Polozenie;
import javax.swing.*;
import java.awt.*;
import java.util.Random;

public class Main {
    public static void main(String[] args) {
        // Odpalamy menu startowe zamiast od razu generować grę
        SwingUtilities.invokeLater(() -> pokazMenuStartowe());
    }

    public static void pokazMenuStartowe() {
        JFrame frame = new JFrame("Konfiguracja Wirtualnego Świata");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(400, 250);
        frame.setLayout(new GridLayout(4, 2, 10, 10)); // 4 wiersze, 2 kolumny, odstępy

        // --- Elementy interfejsu menu ---
        JLabel lblSzer = new JLabel("  Szerokość mapy (X):");
        JSpinner spinSzer = new JSpinner(new SpinnerNumberModel(20, 5, 100, 1)); // domyślnie 20, od 5 do 100

        JLabel lblWys = new JLabel("  Wysokość mapy (Y):");
        JSpinner spinWys = new JSpinner(new SpinnerNumberModel(20, 5, 100, 1));

        JLabel lblTyp = new JLabel("  Typ mapy:");
        String[] typy = {"Krata (8 kierunków)", "Hex (6 kierunków)"};
        JComboBox<String> comboTyp = new JComboBox<>(typy);

        JButton btnStart = new JButton("Rozpocznij Symulację");
        btnStart.setFont(new Font("Arial", Font.BOLD, 14));
        btnStart.setBackground(new Color(60, 179, 113)); // Przyjemny zielony kolor
        btnStart.setForeground(Color.WHITE);
        btnStart.setFocusPainted(false);

        // --- Dodawanie komponentów do okna ---
        frame.add(lblSzer);
        frame.add(spinSzer);
        frame.add(lblWys);
        frame.add(spinWys);
        frame.add(lblTyp);
        frame.add(comboTyp);
        
        frame.add(new JLabel()); // Puste pole dla zachowania siatki
        frame.add(btnStart);

        // --- Akcja przycisku START ---
        btnStart.addActionListener(e -> {
            int w = (int) spinSzer.getValue();
            int h = (int) spinWys.getValue();
            boolean isHex = comboTyp.getSelectedIndex() == 1; // 0 to Krata, 1 to Hex

            frame.dispose(); // Zamykamy okno menu

            // TODO: W kolejnym kroku dodamy tu if (isHex) { swiat = new SwiatHex(w, h); }
            // Na razie tworzymy zwykły świat, niezależnie od wyboru, by przetestować UI
            Swiat swiat;
            if (isHex) {
                swiat = new SwiatHex(w, h);
            } else {
                swiat = new SwiatKrata(w, h);
            }
            
            zaludnijSwiat(swiat);
            
            // Otwieramy główne okno gry
            new SwiatGUI(swiat);
        });

        // Wypośrodkowanie okna na ekranie
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    private static void zaludnijSwiat(Swiat swiat) {
        Random rand = new Random();

        // Dodajemy Człowieka
        swiat.dodajOrganizm(new Czlowiek(swiat, losujPustePolozenie(swiat, rand)));

        // Zwierzęta
        for(int i=0; i<3; i++) swiat.dodajOrganizm(new Wilk(swiat, losujPustePolozenie(swiat, rand)));
        for(int i=0; i<3; i++) swiat.dodajOrganizm(new Owca(swiat, losujPustePolozenie(swiat, rand)));
        for(int i=0; i<2; i++) swiat.dodajOrganizm(new Lis(swiat, losujPustePolozenie(swiat, rand)));
        for(int i=0; i<2; i++) swiat.dodajOrganizm(new Zolw(swiat, losujPustePolozenie(swiat, rand)));
        for(int i=0; i<2; i++) swiat.dodajOrganizm(new Antylopa(swiat, losujPustePolozenie(swiat, rand)));
        swiat.dodajOrganizm(new Cyberowca(swiat, losujPustePolozenie(swiat, rand)));

        // Rośliny
        for(int i=0; i<2; i++) swiat.dodajOrganizm(new Trawa(swiat, losujPustePolozenie(swiat, rand)));
        for(int i=0; i<2; i++) swiat.dodajOrganizm(new Mlecz(swiat, losujPustePolozenie(swiat, rand)));
        for(int i=0; i<2; i++) swiat.dodajOrganizm(new Guarana(swiat, losujPustePolozenie(swiat, rand)));
        for(int i=0; i<2; i++) swiat.dodajOrganizm(new WilczeJagody(swiat, losujPustePolozenie(swiat, rand)));
        for(int i=0; i<2; i++) swiat.dodajOrganizm(new BarszczSosnowskiego(swiat, losujPustePolozenie(swiat, rand)));
    }

    private static Polozenie losujPustePolozenie(Swiat swiat, Random rand) {
        int x, y;
        do {
            x = rand.nextInt(swiat.getSzerokosc());
            y = rand.nextInt(swiat.getWysokosc());
        } while (swiat.zwrocOrganizm(x, y) != null);
        return new Polozenie(x, y);
    }
}