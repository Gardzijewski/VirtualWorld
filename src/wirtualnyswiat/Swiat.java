package wirtualnyswiat;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import wirtualnyswiat.Organizm.Polozenie;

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
}
