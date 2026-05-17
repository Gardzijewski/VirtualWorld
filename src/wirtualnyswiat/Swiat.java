package wirtualnyswiat;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import wirtualnyswiat.Organizm.Polozenie;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;

public class Swiat {
    public static final int POCZ_MAPY_SZEROKOSC = 0;
    public static final int POCZ_MAPY_WYSOKOSC = 0;

    private int szerokosc;
    private int wysokosc;
    private final List<Organizm> organizmy;
    private Organizm[][] plansza;
    private final List<String> dziennikZdarzen;

    public Swiat() {
        this(20, 20);
    }

    public Swiat(int szerokosc, int wysokosc) {
        this.szerokosc = szerokosc;
        this.wysokosc = wysokosc;
        this.organizmy = new ArrayList<>();
        this.plansza = new Organizm[wysokosc][szerokosc];
        this.dziennikZdarzen = new ArrayList<>();
    }

    public int getSzerokosc() {
        return szerokosc;
    }

    public int getWysokosc() {
        return wysokosc;
    }

    public void wykonajTure() {
        organizmy.sort(Comparator
                .comparingInt(Organizm::getInicjatywa)
                .thenComparingInt(Organizm::getWiek)
                .reversed());

        int liczbaOrganizmowNaPoczatku = organizmy.size();
        for (int i = 0; i < liczbaOrganizmowNaPoczatku; i++) {
            Organizm organizm = organizmy.get(i);
            if (organizm.getCzyZyje()) {
                organizm.akcja();
            }
        }

        for (int i = organizmy.size() - 1; i >= 0; i--) {
            Organizm organizm = organizmy.get(i);
            if (!organizm.getCzyZyje()) {
                usunOrganizm(organizm);
                organizmy.remove(i);
            } else {
                organizm.setWiek(organizm.getWiek() + 1);
            }
        }
    }

    public void rysujSwiat() {
    }

    public Organizm zwrocOrganizm(Polozenie polozenie) {
        return zwrocOrganizm(polozenie.getX(), polozenie.getY());
    }

    public Organizm zwrocOrganizm(int x, int y) {
        if (x >= 0 && x < szerokosc && y >= 0 && y < wysokosc) {
            return plansza[y][x];
        }
        return null;
    }

    public void dodajOrganizm(Organizm organizm) {
        organizmy.add(organizm);
        Polozenie polozenie = organizm.getPolozenie();
        plansza[polozenie.getY()][polozenie.getX()] = organizm;
    }

    public void usunOrganizm(Organizm organizm) {
        Polozenie polozenie = organizm.getPolozenie();
        if (plansza[polozenie.getY()][polozenie.getX()] == organizm) {
            plansza[polozenie.getY()][polozenie.getX()] = null;
        }
    }

    public void zmienPozycjeNaMapie(int stareX, int stareY, int noweX, int noweY, Organizm organizm) {
        if (stareX >= 0 && stareX < szerokosc && stareY >= 0 && stareY < wysokosc) {
            Organizm ukryty = null;
            for (Organizm org : organizmy) {
                if (org != organizm && org.getCzyZyje()
                        && org.getPolozenie().getX() == stareX
                        && org.getPolozenie().getY() == stareY) {
                    ukryty = org;
                    break;
                }
            }
            plansza[stareY][stareX] = ukryty;
        }

        if (noweX >= 0 && noweX < szerokosc && noweY >= 0 && noweY < wysokosc) {
            plansza[noweY][noweX] = organizm;
        }
    }

    public void dodajLog(String log) {
        dziennikZdarzen.add(log);
    }

    public void wyczyscLogi() {
        dziennikZdarzen.clear();
    }

    public List<String> getDziennikZdarzen() {
        return new ArrayList<>(dziennikZdarzen);
    }

    public void setSzerokosc(int szerokosc) {
        this.szerokosc = szerokosc;
        this.plansza = new Organizm[wysokosc][szerokosc];
    }

    public void setWysokosc(int wysokosc) {
        this.wysokosc = wysokosc;
        this.plansza = new Organizm[wysokosc][szerokosc];
    }

    // --- METODA ZAPISU STANU GRY ---
    public void zapiszDoPliku(String sciezka) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(sciezka))) {
            // 1. Zapisujemy typ świata jako nagłówek (bardzo ważne dla rozróżnienia KRATA vs HEX)
            writer.println("KRATA"); 
            
            // 2. Zapisujemy wymiary planszy
            writer.println(szerokosc + " " + wysokosc);
            
            // 3. Zapisujemy każdy żywy organizm
            for (Organizm org : organizmy) {
                if (org.getCzyZyje()) {
                    writer.print(org.getNazwaGatunku() + " " +
                                 org.getPolozenie().getX() + " " +
                                 org.getPolozenie().getY() + " " +
                                 org.getSila() + " " +
                                 org.getWiek());
                    
                    // Człowiek ma dodatkowe parametry (umiejętność), które też musimy zachować
                    if (org instanceof Czlowiek) {
                        Czlowiek czl = (Czlowiek) org;
                        writer.print(" " + czl.getCzasTrwania() + " " + czl.getCzasOdnowienia());
                    }
                    writer.println(); // nowa linia dla kolejnego organizmu
                }
            }
        } catch (IOException e) {
            System.err.println("Błąd podczas zapisu do pliku: " + e.getMessage());
        }
    }

    // --- STATYCZNA METODA WCZYTYWANIA (FABRYKA) ---
    public static Swiat wczytajZPliku(String sciezka) {
        try (BufferedReader reader = new BufferedReader(new FileReader(sciezka))) {
            // 1. Odczytujemy typ świata z nagłówka
            String typSwiata = reader.readLine();
            
            if (!"KRATA".equals(typSwiata)) {
                // Miejsce na przyszłą obsługę HEX: else if ("HEX".equals(typSwiata)) { ... }
                throw new IllegalArgumentException("Nieobsługiwany lub nieznany typ świata: " + typSwiata);
            }

            // 2. Odczytujemy wymiary
            String[] wymiary = reader.readLine().split(" ");
            int szer = Integer.parseInt(wymiary[0]);
            int wys = Integer.parseInt(wymiary[1]);

            Swiat nowySwiat = new Swiat(szer, wys);

            // 3. Odczytujemy organizmy linia po linii
            String linia;
            while ((linia = reader.readLine()) != null) {
                if (linia.trim().isEmpty()) continue;
                
                String[] tokeny = linia.split(" ");
                String gatunek = tokeny[0];
                int x = Integer.parseInt(tokeny[1]);
                int y = Integer.parseInt(tokeny[2]);
                int sila = Integer.parseInt(tokeny[3]);
                int wiek = Integer.parseInt(tokeny[4]);

                Organizm org = null;
                Polozenie pol = new Polozenie(x, y);

                // Odtwarzanie konkretnego obiektu na podstawie nazwy gatunku
                switch (gatunek) {
                    case "WILK": org = new Wilk(nowySwiat, pol); break;
                    case "OWCA": org = new Owca(nowySwiat, pol); break;
                    case "LIS": org = new Lis(nowySwiat, pol); break;
                    case "ZOLW": org = new Zolw(nowySwiat, pol); break;
                    case "ANTYLOPA": org = new Antylopa(nowySwiat, pol); break;
                    case "CYBER": org = new Cyberowca(nowySwiat, pol); break;
                    case "TRAWA": org = new Trawa(nowySwiat, pol); break;
                    case "MLECZ": org = new Mlecz(nowySwiat, pol); break;
                    case "GUARANA": org = new Guarana(nowySwiat, pol); break;
                    case "WILCZEJAGODY": org = new WilczeJagody(nowySwiat, pol); break;
                    case "BARSZCZ": org = new BarszczSosnowskiego(nowySwiat, pol); break;
                    case "CZLOWIEK": 
                        Czlowiek czl = new Czlowiek(nowySwiat, pol);
                        if (tokeny.length >= 7) {
                            czl.setCzasTrwania(Integer.parseInt(tokeny[5]));
                            czl.setCzasOdnowienia(Integer.parseInt(tokeny[6]));
                        }
                        org = czl;
                        break;
                }

                if (org != null) {
                    org.setSila(sila);
                    org.setWiek(wiek);
                    nowySwiat.dodajOrganizm(org);
                }
            }
            return nowySwiat;
            
        } catch (IOException | IllegalArgumentException e) {
            System.err.println("Błąd podczas odczytu z pliku: " + e.getMessage());
            return null;
        }
    }
}
