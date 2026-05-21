package wirtualnyswiat;

import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;

public class SwiatGUI {
    private Swiat swiat;
    private final JFrame frame;
    private final JPanel planszaPanel;
    private final JTextArea logiArea;
    private JButton[][] komorkiPlanszy;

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
        frame.setSize(1200, 750); // Trochę poszerzyłem okno, żeby zmieścić legendę
        frame.setLayout(new BorderLayout());

        // --- GÓRNE MENU ---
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

        // --- PANEL LEWY (LEGENDA) ---
        frame.add(stworzPanelLegendy(), BorderLayout.WEST);

        // --- PANEL ŚRODKOWY (PLANSZA) ---
        budujSiatkePlanszy();
        frame.add(planszaPanel, BorderLayout.CENTER);

        // --- PANEL PRAWY (LOGI I STEROWANIE) ---
        JPanel panelBoczny = new JPanel(new BorderLayout());
        panelBoczny.setPreferredSize(new Dimension(300, 0));

        JButton btnNastepnaTura = new JButton("Następna Tura");
        btnNastepnaTura.setFocusable(false);
        btnNastepnaTura.setFont(new Font("Arial", Font.BOLD, 16));
        btnNastepnaTura.addActionListener(e -> {
            swiat.wykonajTure();
            odswiezPlansze();
        });
        panelBoczny.add(btnNastepnaTura, BorderLayout.NORTH);

        logiArea.setEditable(false);
        logiArea.setLineWrap(true);
        logiArea.setWrapStyleWord(true);
        JScrollPane scrollPane = new JScrollPane(logiArea);
        panelBoczny.add(scrollPane, BorderLayout.CENTER);

        JLabel instrukcja = new JLabel("<html>Sterowanie Człowiekiem:<br>Strzałki - Ruch<br>T - Tarcza Alzura</html>");
        instrukcja.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        panelBoczny.add(instrukcja, BorderLayout.SOUTH);

        frame.add(panelBoczny, BorderLayout.EAST);

        // --- OBSŁUGA KLAWIATURY ---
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
        panel.setBorder(BorderFactory.createTitledBorder("Legenda (Zwierzęta i Rośliny)"));
        panel.setPreferredSize(new Dimension(200, 0));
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
            
            // Wymuszamy stały rozmiar etykiet dla estetyki
            label.setMinimumSize(new Dimension(170, 35));
            label.setPreferredSize(new Dimension(170, 35));
            label.setMaximumSize(new Dimension(170, 35));
            label.setBorder(BorderFactory.createLineBorder(Color.BLACK, 1));
            
            panel.add(label);
            panel.add(Box.createRigidArea(new Dimension(0, 5)));
        }
        return panel;
    }

    private void budujSiatkePlanszy() {
        planszaPanel.removeAll();
        planszaPanel.setLayout(new GridLayout(swiat.getWysokosc(), swiat.getSzerokosc()));
        komorkiPlanszy = new JButton[swiat.getWysokosc()][swiat.getSzerokosc()];
        
        for (int y = 0; y < swiat.getWysokosc(); y++) {
            for (int x = 0; x < swiat.getSzerokosc(); x++) {
                JButton btn = new JButton();
                btn.setFocusable(false);
                btn.setFont(new Font("Monospaced", Font.BOLD, 14));
                btn.setBackground(Color.WHITE);
                btn.setOpaque(true);
                
                final int currentX = x;
                final int currentY = y;
                btn.addActionListener(e -> {
                    if (swiat.zwrocOrganizm(currentX, currentY) == null) {
                        pokazMenuDodawania(currentX, currentY, btn);
                    }
                });

                komorkiPlanszy[y][x] = btn;
                planszaPanel.add(btn);
            }
        }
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
                    // Pobieramy jedną literę jako ikonę gatunku
                    btn.setText(org.getNazwaGatunku().substring(0, 1)); 
                    Color bgColor = dobierzKolor(org);
                    btn.setBackground(bgColor);
                    
                    // Inteligentny kolor czcionki!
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
        String gatunek = org.getNazwaGatunku();
        switch (gatunek) {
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
        // Obliczamy jasność koloru (prostym wzorem luminancji), by czcionka była zawsze czytelna
        double jasnosc = 1 - (0.299 * c.getRed() + 0.587 * c.getGreen() + 0.114 * c.getBlue()) / 255;
        return jasnosc > 0.5;
    }

    private void obsluzKlawiature(int keyCode) {
        Czlowiek czlowiek = znajdzCzlowieka();
        if (czlowiek == null || !czlowiek.getCzyZyje()) return;

        // Jeśli ruszyłeś się strzałką, czekamy na "Następną Turę"
        if (czlowiek.czyRozegralTure()) {
            swiat.dodajLog("Człowiek już wykonał ruch! Kliknij 'Następna Tura', aby reszta świata odpowiedziała.");
            odswiezPlansze();
            return; 
        }

        boolean nacisnietoStrzalke = false;

        switch (keyCode) {
            case KeyEvent.VK_UP: czlowiek.ustawKierunek(0, -1); nacisnietoStrzalke = true; break;
            case KeyEvent.VK_DOWN: czlowiek.ustawKierunek(0, 1); nacisnietoStrzalke = true; break;
            case KeyEvent.VK_LEFT: czlowiek.ustawKierunek(-1, 0); nacisnietoStrzalke = true; break;
            case KeyEvent.VK_RIGHT: czlowiek.ustawKierunek(1, 0); nacisnietoStrzalke = true; break;
            case KeyEvent.VK_T: 
                czlowiek.aktywujUmiejetnosc(); 
                odswiezPlansze(); 
                break;
        }

        if (nacisnietoStrzalke) {
            czlowiek.akcja(); // Wykonujemy fizyczny ruch i interakcje od razu
            czlowiek.setTuraRozegrana(true); // Zabezpieczamy przed bieganiem w nieskończoność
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
}