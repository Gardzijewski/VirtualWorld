package wirtualnyswiat.interfejs;

import javax.swing.*;

import wirtualnyswiat.organizmy.abstrakcja.Organizm;
import wirtualnyswiat.organizmy.rosliny.BarszczSosnowskiego;
import wirtualnyswiat.organizmy.rosliny.Guarana;
import wirtualnyswiat.organizmy.rosliny.Mlecz;
import wirtualnyswiat.organizmy.rosliny.Trawa;
import wirtualnyswiat.organizmy.rosliny.WilczeJagody;
import wirtualnyswiat.organizmy.zwierzeta.Antylopa;
import wirtualnyswiat.organizmy.zwierzeta.Cyberowca;
import wirtualnyswiat.organizmy.zwierzeta.Czlowiek;
import wirtualnyswiat.organizmy.zwierzeta.Lis;
import wirtualnyswiat.organizmy.zwierzeta.Owca;
import wirtualnyswiat.organizmy.zwierzeta.Wilk;
import wirtualnyswiat.organizmy.zwierzeta.Zolw;
import wirtualnyswiat.swiat.Swiat;

import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;

public class SwiatGUI {
    private Swiat swiat;
    private final JFrame frame;
    private final JPanel planszaPanel;
    private final JTextArea logiArea;
    private JButton[][] komorkiPlanszy; // Zmienione z HexButton na JButton, by obsługiwać oba typy!

    public SwiatGUI(Swiat swiat) {
        this.swiat = swiat;
        this.frame = new JFrame("Wirtualny Świat - Projekt PO");
        this.planszaPanel = new JPanel();
        this.logiArea = new JTextArea();
        
        inicjalizujUI();
        odswiezPlansze();
    }

    private void inicjalizujUI() {
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(1200, 750);
        frame.setExtendedState(JFrame.MAXIMIZED_BOTH);
        frame.setLayout(new BorderLayout());

        JMenuBar menuBar = new JMenuBar();
        JMenu menuPlik = new JMenu("Plik");
        JMenuItem itemZapisz = new JMenuItem("Zapisz grę");
        JMenuItem itemWczytaj = new JMenuItem("Wczytaj grę");

        itemZapisz.addActionListener(e -> {
            JFileChooser fileChooser = new JFileChooser();
            if (fileChooser.showSaveDialog(frame) == JFileChooser.APPROVE_OPTION) {
                swiat.zapiszDoPliku(fileChooser.getSelectedFile().getAbsolutePath());
                JOptionPane.showMessageDialog(frame, "Gra została pomyślnie zapisana!");
            }
            frame.requestFocusInWindow();
        });

        itemWczytaj.addActionListener(e -> {
            JFileChooser fileChooser = new JFileChooser();
            if (fileChooser.showOpenDialog(frame) == JFileChooser.APPROVE_OPTION) {
                Swiat loadedSwiat = Swiat.wczytajZPliku(fileChooser.getSelectedFile().getAbsolutePath());
                if (loadedSwiat != null) {
                    zmienSwiat(loadedSwiat);
                    JOptionPane.showMessageDialog(frame, "Gra wczytana pomyślnie!");
                } else {
                    JOptionPane.showMessageDialog(frame, "Błąd wczytywania pliku.", "Błąd", JOptionPane.ERROR_MESSAGE);
                }
            }
            frame.requestFocusInWindow();
        });

        menuPlik.add(itemZapisz);
        menuPlik.add(itemWczytaj);
        menuBar.add(menuPlik);
        frame.setJMenuBar(menuBar);

        frame.add(stworzPanelLegendy(), BorderLayout.WEST);

        budujSiatkePlanszy();
        
        JScrollPane scrollPlansza = new JScrollPane(planszaPanel);
        scrollPlansza.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        scrollPlansza.getViewport().setBackground(frame.getBackground()); 
        frame.add(scrollPlansza, BorderLayout.CENTER);

        // --- PANEL PRAWY (LOGI I STEROWANIE) ---
        JPanel panelBoczny = new JPanel(new BorderLayout());
        panelBoczny.setPreferredSize(new Dimension(300, 0));

        JPanel panelPrzyciskow = new JPanel(new GridLayout(2, 1, 5, 5));
        panelPrzyciskow.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

        JButton btnPowrot = new JButton("Powrót do Menu");
        btnPowrot.setFocusable(false);
        btnPowrot.setFont(new Font("Arial", Font.BOLD, 14));
        btnPowrot.setBackground(new Color(220, 53, 69)); 
        btnPowrot.setForeground(Color.WHITE);
        btnPowrot.addActionListener(e -> {
            frame.dispose(); // Zamykamy obecne okno gry
            new MenuStartowe(); // Odpalamy menu z nowej klasy
        });

        JButton btnNastepnaTura = new JButton("Następna Tura (Spacja)");
        btnNastepnaTura.setFocusable(false);
        btnNastepnaTura.setFont(new Font("Arial", Font.BOLD, 16));
        btnNastepnaTura.addActionListener(e -> {
            swiat.wykonajTure();
            odswiezPlansze();
        });

        panelPrzyciskow.add(btnPowrot);
        panelPrzyciskow.add(btnNastepnaTura);
        panelBoczny.add(panelPrzyciskow, BorderLayout.NORTH);

        logiArea.setEditable(false);
        logiArea.setLineWrap(true);
        logiArea.setWrapStyleWord(true);
        JScrollPane scrollPane = new JScrollPane(logiArea);
        panelBoczny.add(scrollPane, BorderLayout.CENTER);

        JLabel instrukcja = new JLabel("<html><div style='text-align: center;'>"
                + "<b>Sterowanie HEX:</b><br>Q, E (Góra) | A, D (Boki) | Z, C (Dół)<br><br>"
                + "<b>Sterowanie KRATA:</b><br>Strzałki<br><br>"
                + "<b>Pomiń turę:</b> SPACJA<br><br>"
                + "<b>Tarcza Alzura:</b> T</div></html>");
        instrukcja.setFont(new Font("Arial", Font.PLAIN, 15));
        
        instrukcja.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(Color.GRAY), "Klawiszologia", 
                javax.swing.border.TitledBorder.CENTER, 
                javax.swing.border.TitledBorder.TOP, 
                new Font("Arial", Font.BOLD, 14), Color.BLACK));
        
        JPanel instrukcjaPanel = new JPanel(new BorderLayout());
        instrukcjaPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        instrukcjaPanel.add(instrukcja, BorderLayout.CENTER);
        
        panelBoczny.add(instrukcjaPanel, BorderLayout.SOUTH);

        frame.add(panelBoczny, BorderLayout.EAST);

        frame.setFocusable(true);
        frame.requestFocusInWindow();
        frame.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                obsluzKlawiature(e.getKeyCode());
            }
        });

        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    private JPanel stworzPanelLegendy() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createTitledBorder("Legenda"));
        panel.setPreferredSize(new Dimension(150, 0));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        String[] nazwy = {"Człowiek", "Wilk", "Owca", "Lis", "Żółw", "Antylopa", "Cyberowca", 
                          "Trawa", "Mlecz", "Guarana", "Wilcze Jagody", "Barszcz"};
        Color[] kolory = {Color.BLUE, Color.GRAY, Color.LIGHT_GRAY, Color.ORANGE, 
                          new Color(34, 139, 34), new Color(210, 180, 140), Color.CYAN, 
                          Color.GREEN, Color.YELLOW, Color.RED, new Color(128, 0, 128), Color.BLACK};
        
        for (int i = 0; i < nazwy.length; i++) {
            JLabel label = new JLabel(nazwy[i], SwingConstants.CENTER);
            label.setOpaque(true);
            label.setBackground(kolory[i]);
            label.setForeground(czyCiemnyKolor(kolory[i]) ? Color.WHITE : Color.BLACK);
            label.setFont(new Font("Arial", Font.BOLD, 12));
            label.setMinimumSize(new Dimension(130, 30));
            label.setPreferredSize(new Dimension(130, 30));
            label.setMaximumSize(new Dimension(130, 30));
            label.setBorder(BorderFactory.createLineBorder(Color.BLACK, 1));
            
            panel.add(label);
            panel.add(Box.createRigidArea(new Dimension(0, 5)));
        }
        return panel;
    }

    private void budujSiatkePlanszy() {
        planszaPanel.removeAll();
        komorkiPlanszy = new JButton[swiat.getWysokosc()][swiat.getSzerokosc()];
        
        boolean isHex = "HEX".equals(swiat.getTypSwiata());
        
        if (isHex) {
            planszaPanel.setLayout(null); 
            int btnSize = 40;
            int rowHeight = 30; 
            
            int totalWidth = (int) ((swiat.getSzerokosc() + 0.5) * btnSize);
            int totalHeight = (int) ((swiat.getWysokosc() - 1) * rowHeight + btnSize);
            
            planszaPanel.setPreferredSize(new Dimension(totalWidth, totalHeight));
            planszaPanel.setBackground(Color.WHITE); 
            planszaPanel.setBorder(BorderFactory.createLineBorder(Color.BLACK));

            for (int y = 0; y < swiat.getWysokosc(); y++) {
                for (int x = 0; x < swiat.getSzerokosc(); x++) {
                    HexButton btn = new HexButton();
                    konfigurujPrzycisk(btn, x, y);
                    
                    int offsetX = (y % 2 != 0) ? (btnSize / 2) : 0;
                    btn.setBounds(x * btnSize + offsetX, y * rowHeight, btnSize, btnSize);
                    
                    komorkiPlanszy[y][x] = btn;
                    planszaPanel.add(btn);
                }
            }
        } else {
            // --- POPRAWKA: Klasyczny układ dla Świata typu KRATA ---
            planszaPanel.setLayout(new GridLayout(swiat.getWysokosc(), swiat.getSzerokosc()));
            planszaPanel.setPreferredSize(null); // Resetujemy ręczne wymiary HEXa, oddając kontrolę GridLayoutowi
            planszaPanel.setBackground(null);
            planszaPanel.setBorder(null);

            for (int y = 0; y < swiat.getWysokosc(); y++) {
                for (int x = 0; x < swiat.getSzerokosc(); x++) {
                    JButton btn = new JButton();
                    konfigurujPrzycisk(btn, x, y);
                    
                    komorkiPlanszy[y][x] = btn;
                    planszaPanel.add(btn);
                }
            }
        }
    }

    // Pomocnicza metoda, żeby nie dublować kodu słuchaczy i czcionek
    private void konfigurujPrzycisk(JButton btn, int x, int y) {
        btn.setFocusable(false);
        btn.setFont(new Font("Monospaced", Font.BOLD, 14));
        btn.setBackground(Color.WHITE);
        btn.setOpaque(true);
        
        btn.addActionListener(e -> {
            if (swiat.zwrocOrganizm(x, y) == null) {
                pokazMenuDodawania(x, y, btn);
            }
        });
    }

    private void zmienSwiat(Swiat nowySwiat) {
        this.swiat = nowySwiat;
        budujSiatkePlanszy();
        planszaPanel.revalidate();
        planszaPanel.repaint();
        odswiezPlansze();
    }

    private void odswiezPlansze() {
        for (int y = 0; y < swiat.getWysokosc(); y++) {
            for (int x = 0; x < swiat.getSzerokosc(); x++) {
                Organizm org = swiat.zwrocOrganizm(x, y);
                JButton btn = komorkiPlanszy[y][x];
                
                if (org != null && org.getCzyZyje()) {
                    btn.setText(org.getNazwaGatunku().substring(0, 1)); 
                    Color bgColor = dobierzKolor(org);
                    btn.setBackground(bgColor); 
                    btn.setForeground(czyCiemnyKolor(bgColor) ? Color.WHITE : Color.BLACK);
                } else {
                    btn.setText(""); 
                    btn.setBackground(Color.WHITE); 
                }
            }
        }

        StringBuilder logi = new StringBuilder();
        for (String log : swiat.getDziennikZdarzen()) {
            logi.append(log).append("\n");
        }
        logiArea.setText(logi.toString());
        swiat.wyczyscLogi(); 
    }

    private Color dobierzKolor(Organizm org) {
        switch (org.getNazwaGatunku()) {
            case "WILK": return Color.GRAY;
            case "OWCA": return Color.LIGHT_GRAY;
            case "LIS": return Color.ORANGE;
            case "ZOLW": return new Color(34, 139, 34);
            case "ANTYLOPA": return new Color(210, 180, 140);
            case "CYBER": return Color.CYAN;
            case "TRAWA": return Color.GREEN;
            case "MLECZ": return Color.YELLOW;
            case "GUARANA": return Color.RED;
            case "WILCZEJAGODY": return new Color(128, 0, 128);
            case "BARSZCZ": return Color.BLACK;
            case "CZLOWIEK": return Color.BLUE;
            default: return Color.WHITE;
        }
    }

    private boolean czyCiemnyKolor(Color c) {
        return (1 - (0.299 * c.getRed() + 0.587 * c.getGreen() + 0.114 * c.getBlue()) / 255) > 0.5;
    }

    private void obsluzKlawiature(int keyCode) {
        Czlowiek czlowiek = znajdzCzlowieka();
        
        if (czlowiek == null || !czlowiek.getCzyZyje()) {
            if (keyCode == KeyEvent.VK_SPACE) {
                swiat.wykonajTure();
                odswiezPlansze();
            }
            return;
        }

        if (czlowiek.czyRozegralTure()) {
            if (keyCode == KeyEvent.VK_SPACE) {
                swiat.wykonajTure();
                odswiezPlansze();
            } else {
                swiat.dodajLog("Naciśnij spację, aby przepuścić resztę świata.");
                odswiezPlansze();
            }
            return;
        }

        boolean nacisnietoKlawisz = false;
        boolean isHex = "HEX".equals(swiat.getTypSwiata());
        int cy = czlowiek.getPolozenie().getY();
        
        if (isHex) {
            int[][] kierunki = (cy % 2 == 0) ? 
                new int[][]{{-1, -1}, {0, -1}, {-1, 0}, {1, 0}, {-1, 1}, {0, 1}} : 
                new int[][]{{0, -1}, {1, -1}, {-1, 0}, {1, 0}, {0, 1}, {1, 1}};  
                
            switch (keyCode) {
                case KeyEvent.VK_Q: czlowiek.ustawKierunek(kierunki[0][0], kierunki[0][1]); nacisnietoKlawisz = true; break;
                case KeyEvent.VK_E: czlowiek.ustawKierunek(kierunki[1][0], kierunki[1][1]); nacisnietoKlawisz = true; break;
                case KeyEvent.VK_A: czlowiek.ustawKierunek(kierunki[2][0], kierunki[2][1]); nacisnietoKlawisz = true; break;
                case KeyEvent.VK_D: czlowiek.ustawKierunek(kierunki[3][0], kierunki[3][1]); nacisnietoKlawisz = true; break;
                case KeyEvent.VK_Z: czlowiek.ustawKierunek(kierunki[4][0], kierunki[4][1]); nacisnietoKlawisz = true; break;
                case KeyEvent.VK_C: czlowiek.ustawKierunek(kierunki[5][0], kierunki[5][1]); nacisnietoKlawisz = true; break;
            }
        } else {
            // --- POPRAWKA: Ruch strzałkami dla Świata typu KRATA ---
            switch (keyCode) {
                case KeyEvent.VK_UP: czlowiek.ustawKierunek(0, -1); nacisnietoKlawisz = true; break;
                case KeyEvent.VK_DOWN: czlowiek.ustawKierunek(0, 1); nacisnietoKlawisz = true; break;
                case KeyEvent.VK_LEFT: czlowiek.ustawKierunek(-1, 0); nacisnietoKlawisz = true; break;
                case KeyEvent.VK_RIGHT: czlowiek.ustawKierunek(1, 0); nacisnietoKlawisz = true; break;
            }
        }

        if (keyCode == KeyEvent.VK_T) {
            czlowiek.aktywujUmiejetnosc();
            odswiezPlansze();
        }

        if (nacisnietoKlawisz) {
            czlowiek.akcja();
            czlowiek.setTuraRozegrana(true);
            odswiezPlansze();
        }
    }

    private Czlowiek znajdzCzlowieka() {
        for (int y = 0; y < swiat.getWysokosc(); y++) {
            for (int x = 0; x < swiat.getSzerokosc(); x++) {
                Organizm org = swiat.zwrocOrganizm(x, y);
                if (org instanceof Czlowiek) return (Czlowiek) org;
            }
        }
        return null;
    }

    private void pokazMenuDodawania(int x, int y, JButton btn) {
        JPopupMenu popup = new JPopupMenu();
        String[] gatunki = {"Wilk", "Owca", "Lis", "Zółw", "Antylopa", "Cyberowca", 
                            "Trawa", "Mlecz", "Guarana", "Wilcze Jagody", "Barszcz Sosnowskiego"};

        for (String nazwa : gatunki) {
            JMenuItem item = new JMenuItem(nazwa);
            item.addActionListener(e -> dodajNowyOrganizm(nazwa, x, y));
            popup.add(item);
        }
        popup.show(btn, btn.getWidth() / 2, btn.getHeight() / 2);
    }

    private void dodajNowyOrganizm(String nazwa, int x, int y) {
        Organizm.Polozenie pol = new Organizm.Polozenie(x, y);
        Organizm nowy = null;

        switch (nazwa) {
            case "Wilk": nowy = new Wilk(swiat, pol); break;
            case "Owca": nowy = new Owca(swiat, pol); break;
            case "Lis": nowy = new Lis(swiat, pol); break;
            case "Zółw": nowy = new Zolw(swiat, pol); break;
            case "Antylopa": nowy = new Antylopa(swiat, pol); break;
            case "Cyberowca": nowy = new Cyberowca(swiat, pol); break;
            case "Trawa": nowy = new Trawa(swiat, pol); break;
            case "Mlecz": nowy = new Mlecz(swiat, pol); break;
            case "Guarana": nowy = new Guarana(swiat, pol); break;
            case "Wilcze Jagody": nowy = new WilczeJagody(swiat, pol); break;
            case "Barszcz Sosnowskiego": nowy = new BarszczSosnowskiego(swiat, pol); break;
        }

        if (nowy != null) {
            swiat.dodajOrganizm(nowy);
            swiat.dodajLog("Gracz dodał: " + nowy.getNazwaGatunku());
            odswiezPlansze();
            frame.requestFocusInWindow();
        }
    }

    // =========================================================================
    // WEWNĘTRZNA KLASA REPREZENTUJĄCA PRAWDZIWY SZEŚCIOKĄT (HEX)
    // =========================================================================
    class HexButton extends JButton {
        private Polygon hex;

        public HexButton() {
            setContentAreaFilled(false); 
            setFocusPainted(false); 
            setBorderPainted(false); 
            
            // --- TE DWIE LINIJKI NAPRAWIAJĄ ARTEFAKTY ---
            setOpaque(false); // Wymusza całkowitą przezroczystość poza heksagonem
            setRolloverEnabled(false); // Wyłącza domyślne odświeżanie przy najechaniu myszką
        }

        @Override
        protected void paintComponent(Graphics g) {
            if (hex == null || hex.getBounds().width != getWidth() || hex.getBounds().height != getHeight()) {
                int w = getWidth() - 1;
                int h = getHeight() - 1;
                hex = new Polygon();
                hex.addPoint(w / 2, 0);          
                hex.addPoint(w, h / 4);          
                hex.addPoint(w, 3 * h / 4);      
                hex.addPoint(w / 2, h);          
                hex.addPoint(0, 3 * h / 4);      
                hex.addPoint(0, h / 4);          
            }
            
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON); 

            g2.setColor(getBackground()); 
            g2.fillPolygon(hex);

            String text = getText();
            if (text != null && !text.isEmpty()) {
                g2.setFont(getFont());
                g2.setColor(getForeground()); 
                
                FontMetrics fm = g2.getFontMetrics();
                int textW = fm.stringWidth(text);
                int textH = fm.getHeight();
                int textAscent = fm.getAscent();
                
                g2.drawString(text, (getWidth() - textW) / 2, (getHeight() - textH) / 2 + textAscent);
            }

            g2.setColor(Color.BLACK); 
            g2.drawPolygon(hex);
        }

        @Override
        public boolean contains(int x, int y) {
            if (hex == null) return super.contains(x, y);
            return hex.contains(x, y);
        }
    }
}
