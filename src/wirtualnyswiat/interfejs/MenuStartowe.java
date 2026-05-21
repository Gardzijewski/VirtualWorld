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

        swiat.dodajOrganizm(new Czlowiek(swiat, losujPustePolozenie(swiat, rand)));

        for(int i=0; i<3; i++) swiat.dodajOrganizm(new Wilk(swiat, losujPustePolozenie(swiat, rand)));
        for(int i=0; i<3; i++) swiat.dodajOrganizm(new Owca(swiat, losujPustePolozenie(swiat, rand)));
        for(int i=0; i<2; i++) swiat.dodajOrganizm(new Lis(swiat, losujPustePolozenie(swiat, rand)));
        for(int i=0; i<2; i++) swiat.dodajOrganizm(new Zolw(swiat, losujPustePolozenie(swiat, rand)));
        for(int i=0; i<2; i++) swiat.dodajOrganizm(new Antylopa(swiat, losujPustePolozenie(swiat, rand)));
        swiat.dodajOrganizm(new Cyberowca(swiat, losujPustePolozenie(swiat, rand)));

        for(int i=0; i<2; i++) swiat.dodajOrganizm(new Trawa(swiat, losujPustePolozenie(swiat, rand)));
        for(int i=0; i<2; i++) swiat.dodajOrganizm(new Mlecz(swiat, losujPustePolozenie(swiat, rand)));
        for(int i=0; i<2; i++) swiat.dodajOrganizm(new Guarana(swiat, losujPustePolozenie(swiat, rand)));
        for(int i=0; i<2; i++) swiat.dodajOrganizm(new WilczeJagody(swiat, losujPustePolozenie(swiat, rand)));
        for(int i=0; i<2; i++) swiat.dodajOrganizm(new BarszczSosnowskiego(swiat, losujPustePolozenie(swiat, rand)));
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