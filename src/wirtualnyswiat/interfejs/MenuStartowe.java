package wirtualnyswiat.interfejs;

import javax.swing.*;
import java.awt.*;
import java.util.Random;

import wirtualnyswiat.swiat.Swiat;
import wirtualnyswiat.swiat.SwiatHex;
import wirtualnyswiat.swiat.SwiatKrata;
import wirtualnyswiat.organizmy.abstrakcja.Organizm.Polozenie;
import wirtualnyswiat.organizmy.zwierzeta.*;
import wirtualnyswiat.organizmy.rosliny.*;

public class MenuStartowe {

    public MenuStartowe() {
        pokazMenu();
    }

    public void pokazMenu() {
        JFrame frame = new JFrame("Konfiguracja Wirtualnego Świata");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(400, 250);
        frame.setLayout(new GridLayout(4, 2, 10, 10)); 

        JLabel lblSzer = new JLabel("  Szerokość mapy (X):");
        JSpinner spinSzer = new JSpinner(new SpinnerNumberModel(20, 5, 100, 1)); 

        JLabel lblWys = new JLabel("  Wysokość mapy (Y):");
        JSpinner spinWys = new JSpinner(new SpinnerNumberModel(20, 5, 100, 1));

        JLabel lblTyp = new JLabel("  Typ mapy:");
        String[] typy = {"Krata (8 kierunków)", "Hex (6 kierunków)"};
        JComboBox<String> comboTyp = new JComboBox<>(typy);

        JButton btnStart = new JButton("Rozpocznij Symulację");
        btnStart.setFont(new Font("Arial", Font.BOLD, 14));
        btnStart.setBackground(new Color(60, 179, 113)); 
        btnStart.setForeground(Color.WHITE);
        btnStart.setFocusPainted(false);

        frame.add(lblSzer);
        frame.add(spinSzer);
        frame.add(lblWys);
        frame.add(spinWys);
        frame.add(lblTyp);
        frame.add(comboTyp);
        
        frame.add(new JLabel()); 
        frame.add(btnStart);

        btnStart.addActionListener(e -> {
            int w = (int) spinSzer.getValue();
            int h = (int) spinWys.getValue();
            boolean isHex = comboTyp.getSelectedIndex() == 1; 

            frame.dispose(); 

            // Fabryka odpowiedniego świata w zależności od wyboru gracza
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

        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    private void zaludnijSwiat(Swiat swiat) {
        Random rand = new Random();

        // Człowieka zawsze dodajemy dokładnie jednego
        swiat.dodajOrganizm(new Czlowiek(swiat, losujPustePolozenie(swiat, rand)));

        // --- LOSOWE SPAWNOWANIE ZWIERZĄT ---
        // Wilk: od 1 do 4
        int losWilkow = rand.nextInt(4) + 1;
        for(int i = 0; i < losWilkow; i++) swiat.dodajOrganizm(new Wilk(swiat, losujPustePolozenie(swiat, rand)));

        // Owca: od 1 do 4
        int losOwiec = rand.nextInt(4) + 1;
        for(int i = 0; i < losOwiec; i++) swiat.dodajOrganizm(new Owca(swiat, losujPustePolozenie(swiat, rand)));

        // Lis: od 1 to 3
        int losLisow = rand.nextInt(3) + 1;
        for(int i = 0; i < losLisow; i++) swiat.dodajOrganizm(new Lis(swiat, losujPustePolozenie(swiat, rand)));

        // Żółw: od 1 do 3
        int losZolwi = rand.nextInt(3) + 1;
        for(int i = 0; i < losZolwi; i++) swiat.dodajOrganizm(new Zolw(swiat, losujPustePolozenie(swiat, rand)));

        // Antylopa: od 1 do 3
        int losAntylop = rand.nextInt(3) + 1;
        for(int i = 0; i < losAntylop; i++) swiat.dodajOrganizm(new Antylopa(swiat, losujPustePolozenie(swiat, rand)));

        // Cyberowca: od 1 do 2
        int losCyber = rand.nextInt(2) + 1;
        for(int i = 0; i < losCyber; i++) swiat.dodajOrganizm(new Cyberowca(swiat, losujPustePolozenie(swiat, rand)));

        // --- LOSOWE SPAWNOWANIE ROŚLIN ---
        // Trawa: od 1 do 3
        int losTrawy = rand.nextInt(3) + 1;
        for(int i = 0; i < losTrawy; i++) swiat.dodajOrganizm(new Trawa(swiat, losujPustePolozenie(swiat, rand)));

        // Mlecz: od 1 do 3
        int losMleczy = rand.nextInt(3) + 1;
        for(int i = 0; i < losMleczy; i++) swiat.dodajOrganizm(new Mlecz(swiat, losujPustePolozenie(swiat, rand)));

        // Guarana: od 1 do 3
        int losGuarany = rand.nextInt(3) + 1;
        for(int i = 0; i < losGuarany; i++) swiat.dodajOrganizm(new Guarana(swiat, losujPustePolozenie(swiat, rand)));

        // Wilcze Jagody: od 1 do 3
        int losJagod = rand.nextInt(3) + 1;
        for(int i = 0; i < losJagod; i++) swiat.dodajOrganizm(new WilczeJagody(swiat, losujPustePolozenie(swiat, rand)));

        // Barszcz Sosnowskiego: od 1 do 2
        int losBarszczu = rand.nextInt(2) + 1;
        for(int i = 0; i < losBarszczu; i++) swiat.dodajOrganizm(new BarszczSosnowskiego(swiat, losujPustePolozenie(swiat, rand)));
    }

    private Polozenie losujPustePolozenie(Swiat swiat, Random rand) {
        int x, y;
        do {
            x = rand.nextInt(swiat.getSzerokosc());
            y = rand.nextInt(swiat.getWysokosc());
        } while (swiat.zwrocOrganizm(x, y) != null);
        return new Polozenie(x, y);
    }
}