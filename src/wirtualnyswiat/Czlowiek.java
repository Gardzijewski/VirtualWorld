package wirtualnyswiat;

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
            swiat.dodajLog("Aktywowano tarcze");
        } else if (czasTrwaniaUmiejetnosci > 0) {
            swiat.dodajLog("Tarcza jest juz aktywna pozostalo: " + czasTrwaniaUmiejetnosci + " tur");
        } else {
            swiat.dodajLog("Umiejetnosc sie odnawia pozostalo: " + czasOdnowienia + " tur");
        }
    }

    @Override
    protected void wykonajKrok() {
        setPolozenie(polozenie.getX() + kierunekX, polozenie.getY() + kierunekY);

        if (kierunekX != 0 || kierunekY != 0) {
            swiat.dodajLog("Czlowiek ruszyl sie na pole (" + polozenie.getX() + ", " + polozenie.getY() + ")");
        }

        kierunekX = 0;
        kierunekY = 0;
    }

    @Override
    public void akcja() {
        // Blokada: jeśli człowiek już ruszył się z klawiatury, przy kliknięciu 
        // "Następna tura" gra po prostu skonsumuje tę flagę i go pominie.
        if (turaRozegrana) {
            turaRozegrana = false; 
            return;
        }

        if (czasTrwaniaUmiejetnosci > 0) {
            czasTrwaniaUmiejetnosci--;
            if (czasTrwaniaUmiejetnosci == 0) {
                czasOdnowienia = 5;
                swiat.dodajLog("Tarcza wygasla");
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

        int probaX = polozenie.getX();
        int probaY = polozenie.getY();
        boolean znalezionoPole = false;

        for (int i = 0; i < 8; i++) {
            int dX = (int) (Math.random() * 3) - 1;
            int dY = (int) (Math.random() * 3) - 1;

            if (dX == 0 && dY == 0) {
                continue;
            }

            probaX = polozenie.getX() + dX;
            probaY = polozenie.getY() + dY;

            if (probaX >= Swiat.POCZ_MAPY_SZEROKOSC && probaX < swiat.getSzerokosc()
                    && probaY >= Swiat.POCZ_MAPY_WYSOKOSC && probaY < swiat.getWysokosc()
                    && swiat.zwrocOrganizm(probaX, probaY) == null) {
                znalezionoPole = true;
                break;
            }
        }

        if (znalezionoPole) {
            int stareAtakX = atakujacy.getPolozenie().getX();
            int stareAtakY = atakujacy.getPolozenie().getY();
            swiat.zmienPozycjeNaMapie(stareAtakX, stareAtakY, probaX, probaY, atakujacy);
            atakujacy.setPolozenie(probaX, probaY);
            swiat.dodajLog("Tarcza odrzucila " + atakujacy.getNazwaGatunku()
                    + " na pole (" + probaX + "," + probaY + ")");
        } else {
            swiat.dodajLog("Tarcza odbila atak, ale nie ma miejsca na odrzut");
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
