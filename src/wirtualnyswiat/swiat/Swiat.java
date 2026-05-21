package wirtualnyswiat.swiat;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import wirtualnyswiat.organizmy.abstrakcja.Organizm;
import wirtualnyswiat.organizmy.abstrakcja.Organizm.Polozenie;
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

public abstract class Swiat {
    public static final int POCZ_MAPY_SZEROKOSC = 0;
    public static final int POCZ_MAPY_WYSOKOSC = 0;

    protected int szerokosc;
    protected int wysokosc;
    protected final List<Organizm> organizmy;
    protected Organizm[][] plansza;
    protected final List<String> dziennikZdarzen;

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

    // --- NOWE METODY ABSTRAKCYJNE DLA TOPOLOGII PLANSZY ---
    public abstract String getTypSwiata(); // Zwróci "KRATA" lub "HEX"
    public abstract List<Polozenie> pobierzSasiedniePola(Polozenie p); // Pobierze listę współrzędnych wokół pola
    public abstract Polozenie losujSasiedniePole(Polozenie p, int zasieg); // Wylosuje ruch z uwzględnieniem zasięgu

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

    // Polimorficzny zapis do pliku korzystający z getTypSwiata()
    public void zapiszDoPliku(String sciezka) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(sciezka))) {
            writer.println(getTypSwiata()); 
            writer.println(szerokosc + " " + wysokosc);
            
            for (Organizm org : organizmy) {
                if (org.getCzyZyje()) {
                    writer.print(org.getNazwaGatunku() + " " +
                                 org.getPolozenie().getX() + " " +
                                 org.getPolozenie().getY() + " " +
                                 org.getSila() + " " +
                                 org.getWiek());
                    
                    if (org instanceof Czlowiek) {
                        Czlowiek czl = (Czlowiek) org;
                        writer.print(" " + czl.getCzasTrwania() + " " + czl.getCzasOdnowienia());
                    }
                    writer.println();
                }
            }
        } catch (IOException e) {
            System.err.println("Błąd podczas zapisu: " + e.getMessage());
        }
    }

    // Fabryka obiektowa wczytywania gry (tworzy odpowiednią podklasę świata)
    public static Swiat wczytajZPliku(String sciezka) {
        try (BufferedReader reader = new BufferedReader(new FileReader(sciezka))) {
            String typSwiata = reader.readLine();
            
            String[] wymiary = reader.readLine().split(" ");
            int szer = Integer.parseInt(wymiary[0]);
            int wys = Integer.parseInt(wymiary[1]);

            Swiat nowySwiat;
            if ("KRATA".equals(typSwiata)) {
                nowySwiat = new SwiatKrata(szer, wys);
            } else if ("HEX".equals(typSwiata)) {
                nowySwiat = new SwiatHex(szer, wys);
            } else {
                throw new IllegalArgumentException("Nieobsługiwany typ świata: " + typSwiata);
            }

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
            System.err.println("Błąd podczas odczytu: " + e.getMessage());
            return null;
        }
    }
}
