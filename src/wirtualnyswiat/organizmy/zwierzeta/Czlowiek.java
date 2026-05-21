package wirtualnyswiat.organizmy.zwierzeta;

import java.util.Collections;
import java.util.List;

import wirtualnyswiat.organizmy.abstrakcja.Organizm;
import wirtualnyswiat.organizmy.abstrakcja.Organizm.Polozenie;
import wirtualnyswiat.organizmy.abstrakcja.Zwierze;
import wirtualnyswiat.swiat.Swiat;

public class Czlowiek extends Zwierze {
    private int kierunekX;
    private int kierunekY;
    private int czasTrwaniaUmiejetnosci;
    private int czasOdnowienia;
    private boolean turaRozegrana = false; // NOWA ZMIENNA

    public Czlowiek(Swiat swiat, Polozenie polozenie) {
        super(swiat, 5, 4, polozenie);
        this.kierunekX = 0;
        this.kierunekY = 0;
        this.czasTrwaniaUmiejetnosci = 0;
        this.czasOdnowienia = 0;
    }

    public boolean czyRozegralTure() {
        return turaRozegrana;
    }

    public void setTuraRozegrana(boolean turaRozegrana) {
        this.turaRozegrana = turaRozegrana;
    }

    @Override
    public void rysowanie() {
        System.out.print('C');
    }

    @Override
    public String getNazwaGatunku() {
        return "CZLOWIEK";
    }

    public void ustawKierunek(int dx, int dy) {
        this.kierunekX = dx;
        this.kierunekY = dy;
    }

    public void aktywujUmiejetnosc() {
        if (czasTrwaniaUmiejetnosci == 0 && czasOdnowienia == 0) {
            czasTrwaniaUmiejetnosci = 5;
            swiat.dodajLog("Aktywowano Tarcze Alzura!");
        } else if (czasTrwaniaUmiejetnosci > 0) {
            swiat.dodajLog("Tarcza jest juz aktywna, pozostało: " + czasTrwaniaUmiejetnosci + " tur");
        } else {
            swiat.dodajLog("Umiejetnosc sie odnawia, pozostało: " + czasOdnowienia + " tur");
        }
    }

    @Override
    protected void wykonajKrok() {
        setPolozenie(polozenie.getX() + kierunekX, polozenie.getY() + kierunekY);
        kierunekX = 0;
        kierunekY = 0;
    }

    @Override
    public void akcja() {
        if (turaRozegrana) {
            turaRozegrana = false;
            return;
        }

        if (czasTrwaniaUmiejetnosci > 0) {
            czasTrwaniaUmiejetnosci--;
            if (czasTrwaniaUmiejetnosci == 0) {
                czasOdnowienia = 5;
                swiat.dodajLog("Tarcza wygasła");
            }
        } else if (czasOdnowienia > 0) {
            czasOdnowienia--;
            if (czasOdnowienia == 0) {
                swiat.dodajLog("Tarcza Alzura jest gotowa do uzycia");
            }
        }

        super.akcja();
    }

    @Override
    public boolean czyOdbilAtak(Organizm atakujacy) {
        if (czasTrwaniaUmiejetnosci <= 0) {
            return false;
        }

        List<Polozenie> sasiedzi = swiat.pobierzSasiedniePola(polozenie);
        Collections.shuffle(sasiedzi);
        
        boolean znalezionoPole = false;
        int probaX = polozenie.getX(), probaY = polozenie.getY();

        for (Polozenie p : sasiedzi) {
            if (swiat.zwrocOrganizm(p) == null) {
                znalezionoPole = true;
                probaX = p.getX();
                probaY = p.getY();
                break;
            }
        }

        if (znalezionoPole) {
            int stareAtakX = atakujacy.getPolozenie().getX();
            int stareAtakY = atakujacy.getPolozenie().getY();
            swiat.zmienPozycjeNaMapie(stareAtakX, stareAtakY, probaX, probaY, atakujacy);
            atakujacy.setPolozenie(probaX, probaY);
            swiat.dodajLog("Tarcza odrzuciła " + atakujacy.getNazwaGatunku() + " na pole (" + probaX + "," + probaY + ")");
        } else {
            swiat.dodajLog("Tarcza obiła atak, ale nie ma miejsca na odrzut - napastnik zostaje na swoim polu");
        }

        return true;
    }

    public int getCzasTrwania() {
        return czasTrwaniaUmiejetnosci;
    }

    public int getCzasOdnowienia() {
        return czasOdnowienia;
    }

    public void setCzasTrwania(int czasTrwaniaUmiejetnosci) {
        this.czasTrwaniaUmiejetnosci = czasTrwaniaUmiejetnosci;
    }

    public void setCzasOdnowienia(int czasOdnowienia) {
        this.czasOdnowienia = czasOdnowienia;
    }

    @Override
    protected Organizm stworzDziecko(Polozenie polozenie) {
        return null;
    }

    @Override
    protected boolean czyTenSamGatunek(Organizm organizm) {
        return false;
    }
}
