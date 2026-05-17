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
        this.komorkiPlanszy = new JButton[swiat.getWysokosc()][swiat.getSzerokosc()];
        
        inicjalizujUI();
        odswiezPlansze();
    }

    private void inicjalizujUI() {
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(1000, 700);
        frame.setLayout(new BorderLayout());

        // --- Nowość: GÓRNE MENU (JMenuBar) ---
        JMenuBar menuBar = new JMenuBar();
        JMenu menuPlik = new JMenu("Plik");
        JMenuItem itemZapisz = new JMenuItem("Zapisz grę");
        JMenuItem itemWczytaj = new JMenuItem("Wczytaj grę");

        // Akcja Zapisu
        itemZapisz.addActionListener(e -> {
            JFileChooser fileChooser = new JFileChooser();
            if (fileChooser.showSaveDialog(frame) == JFileChooser.APPROVE_OPTION) {
                swiat.zapiszDoPliku(fileChooser.getSelectedFile().getAbsolutePath());
                JOptionPane.showMessageDialog(frame, "Gra została pomyślnie zapisana!");
            }
            frame.requestFocusInWindow(); // Przywrócenie focusu dla KeyListenera
        });

        // Akcja Odczytu
        itemWczytaj.addActionListener(e -> {
            JFileChooser fileChooser = new JFileChooser();
            if (fileChooser.showOpenDialog(frame) == JFileChooser.APPROVE_OPTION) {
                Swiat loadedSwiat = Swiat.wczytajZPliku(fileChooser.getSelectedFile().getAbsolutePath());
                if (loadedSwiat != null) {
                    zmienSwiat(loadedSwiat);
                    JOptionPane.showMessageDialog(frame, "Gra została pomyślnie wczytana!");
                } else {
                    JOptionPane.showMessageDialog(frame, "Błąd wczytywania pliku lub nieznany typ planszy.", "Błąd", JOptionPane.ERROR_MESSAGE);
                }
            }
            frame.requestFocusInWindow();
        });

        menuPlik.add(itemZapisz);
        menuPlik.add(itemWczytaj);
        menuBar.add(menuPlik);
        frame.setJMenuBar(menuBar);

        // --- PANEL PLANSZY ---
        budujSiatkePlanszy();
        frame.add(planszaPanel, BorderLayout.CENTER);

        // --- PANEL BOCZNY ---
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

// --- NOWE: Menu kontekstowe do dodawania organizmów ---
    private void pokazMenuDodawania(int x, int y, JButton btn) {
        JPopupMenu popup = new JPopupMenu();
        
        // Tablica dostępnych gatunków (bez Człowieka, bo on jest zazwyczaj unikalny dla gracza)
        String[] gatunki = {"Wilk", "Owca", "Lis", "Zółw", "Antylopa", "Cyberowca", 
                            "Trawa", "Mlecz", "Guarana", "Wilcze Jagody", "Barszcz Sosnowskiego"};

        for (String nazwa : gatunki) {
            JMenuItem item = new JMenuItem(nazwa);
            item.addActionListener(e -> dodajNowyOrganizm(nazwa, x, y));
            popup.add(item);
        }
        
        // Wyświetlamy menu na środku klikniętego przycisku
        popup.show(btn, btn.getWidth() / 2, btn.getHeight() / 2);
    }

    // --- NOWE: Fabryka nowych organizmów ---
    private void dodajNowyOrganizm(String nazwa, int x, int y) {
        Organizm.Polozenie pol = new Organizm.Polozenie(x, y);
        Organizm nowyOrganizm = null;

        switch (nazwa) {
            case "Wilk": nowyOrganizm = new Wilk(swiat, pol); break;
            case "Owca": nowyOrganizm = new Owca(swiat, pol); break;
            case "Lis": nowyOrganizm = new Lis(swiat, pol); break;
            case "Zółw": nowyOrganizm = new Zolw(swiat, pol); break;
            case "Antylopa": nowyOrganizm = new Antylopa(swiat, pol); break;
            case "Cyberowca": nowyOrganizm = new Cyberowca(swiat, pol); break;
            case "Trawa": nowyOrganizm = new Trawa(swiat, pol); break;
            case "Mlecz": nowyOrganizm = new Mlecz(swiat, pol); break;
            case "Guarana": nowyOrganizm = new Guarana(swiat, pol); break;
            case "Wilcze Jagody": nowyOrganizm = new WilczeJagody(swiat, pol); break;
            case "Barszcz Sosnowskiego": nowyOrganizm = new BarszczSosnowskiego(swiat, pol); break;
        }

        if (nowyOrganizm != null) {
            swiat.dodajOrganizm(nowyOrganizm);
            swiat.dodajLog("Gracz stworzył z powietrza nowy organizm: " + nowyOrganizm.getNazwaGatunku());
            odswiezPlansze();
            
            // BARDZO WAŻNE: Po kliknięciu w menu Swing potrafi zabrać focus głównemu oknu.
            // Oddajemy go z powrotem, żeby strzałki nadal działały dla Człowieka!
            frame.requestFocusInWindow();
        }
    }

    // Pomocnicza metoda do tworzenia/czyszczenia siatki przycisków
    // Pomocnicza metoda do tworzenia/czyszczenia siatki przycisków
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
                
                // --- NOWE: Nasłuchiwanie kliknięcia ---
                final int currentX = x;
                final int currentY = y;
                btn.addActionListener(e -> {
                    // Sprawdzamy, czy pole jest na pewno puste
                    if (swiat.zwrocOrganizm(currentX, currentY) == null) {
                        pokazMenuDodawania(currentX, currentY, btn);
                    }
                });

                komorkiPlanszy[y][x] = btn;
                planszaPanel.add(btn);
            }
        }
    }

    // Metoda wywoływana przy udanym wczytaniu stanu gry
    private void zmienSwiat(Swiat nowySwiat) {
        this.swiat = nowySwiat;
        budujSiatkePlanszy(); // Przebudowujemy przyciski na wypadek zmiany NxM
        
        // Wymuszenie na Swingu ponownego przeliczenia layoutu i odświeżenia grafiki
        planszaPanel.revalidate();
        planszaPanel.repaint();
        
        odswiezPlansze();
    }

    private void obsluzKlawiature(int keyCode) {
        // Najpierw musimy znaleźć Człowieka na planszy
        Czlowiek czlowiek = znajdzCzlowieka();
        if (czlowiek == null || !czlowiek.getCzyZyje()) {
            return; // Człowiek nie żyje lub go nie ma
        }

        switch (keyCode) {
            case KeyEvent.VK_UP:
                czlowiek.ustawKierunek(0, -1);
                break;
            case KeyEvent.VK_DOWN:
                czlowiek.ustawKierunek(0, 1);
                break;
            case KeyEvent.VK_LEFT:
                czlowiek.ustawKierunek(-1, 0);
                break;
            case KeyEvent.VK_RIGHT:
                czlowiek.ustawKierunek(1, 0);
                break;
            case KeyEvent.VK_T: // Przycisk 'T' odpala Tarczę
                czlowiek.aktywujUmiejetnosc();
                break;
        }
    }

    private Czlowiek znajdzCzlowieka() {
        for (int y = 0; y < swiat.getWysokosc(); y++) {
            for (int x = 0; x < swiat.getSzerokosc(); x++) {
                Organizm org = swiat.zwrocOrganizm(x, y);
                if (org instanceof Czlowiek) {
                    return (Czlowiek) org;
                }
            }
        }
        return null;
    }

    private void odswiezPlansze() {
        // Aktualizacja siatki wizualnej
        for (int y = 0; y < swiat.getWysokosc(); y++) {
            for (int x = 0; x < swiat.getSzerokosc(); x++) {
                Organizm org = swiat.zwrocOrganizm(x, y);
                JButton btn = komorkiPlanszy[y][x];
                
                if (org != null && org.getCzyZyje()) {
                    btn.setText(org.getNazwaGatunku().substring(0, 1)); // Pierwsza litera jako ikona
                    btn.setBackground(dobierzKolor(org));
                } else {
                    btn.setText("");
                    btn.setBackground(Color.WHITE);
                }
            }
        }

        // Aktualizacja logów
        StringBuilder logi = new StringBuilder();
        for (String log : swiat.getDziennikZdarzen()) {
            logi.append(log).append("\n");
        }
        logiArea.setText(logi.toString());
        
        // Czyszczenie logów w logice świata, żeby nie rosły w nieskończoność (opcjonalne, ale wygodne)
        swiat.wyczyscLogi(); 
    }

    private Color dobierzKolor(Organizm org) {
        String gatunek = org.getNazwaGatunku();
        switch (gatunek) {
            case "WILK": return Color.GRAY;
            case "OWCA": return Color.LIGHT_GRAY;
            case "LIS": return Color.ORANGE;
            case "ZOLW": return new Color(34, 139, 34); // Ciemny zielony
            case "ANTYLOPA": return new Color(210, 180, 140); // Beżowy
            case "CYBER": return Color.CYAN;
            case "TRAWA": return Color.GREEN;
            case "MLECZ": return Color.YELLOW;
            case "GUARANA": return Color.RED;
            case "WILCZEJAGODY": return new Color(128, 0, 128); // Fioletowy
            case "BARSZCZ": return Color.BLACK;
            case "CZLOWIEK": return Color.BLUE;
            default: return Color.WHITE;
        }
    }
}