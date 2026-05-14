package wirtualnyswiat;

public abstract class Zwierze extends Organizm {
    protected int zasiegRuchu;

    public Zwierze(Swiat swiat, int sila, int inicjatywa, Polozenie polozenie) {
        super(swiat, sila, inicjatywa, polozenie);
        this.zasiegRuchu = 1;
    }

    protected void wykonajKrok() {
        int kierunek = (int) (Math.random() * 8);
        int[][] kierunki = {{-1, -1}, {0, -1}, {1, -1}, {1, 0}, {1, 1}, {0, 1}, {-1, 1}, {-1, 0}};
        Polozenie nowePolozenie = new Polozenie(
                this.polozenie.getX() + kierunki[kierunek][0] * zasiegRuchu,
                this.polozenie.getY() + kierunki[kierunek][1] * zasiegRuchu);
        this.setPolozenie(nowePolozenie);
    }

    protected void rozmnoz(Organizm partner) {
        int x = this.polozenie.getX();
        int y = this.polozenie.getY();

        for (int i = -1; i <= 1; i++) {
            for (int j = -1; j <= 1; j++) {
                if (i == 0 && j == 0) {
                    continue;
                }
                int newX = x + i;
                int newY = y + j;

                if (newX >= 0 && newX < swiat.getSzerokosc() && newY >= 0 && newY < swiat.getWysokosc()) {
                    Polozenie nowePolozenie = new Polozenie(newX, newY);
                    if (swiat.zwrocOrganizm(nowePolozenie) == null) {
                        Organizm dziecko = stworzDziecko(nowePolozenie);
                        if (dziecko != null) {
                            swiat.dodajOrganizm(dziecko);
                            swiat.dodajLog("Narodzil sie nowy " + this.getNazwaGatunku());
                        }
                        return;
                    }
                }
            }
        }
    }

    protected void granicePolozenia() {
        if (polozenie.getX() < 0) {
            setPolozenie(0, polozenie.getY());
        }
        if (polozenie.getX() >= swiat.getSzerokosc()) {
            setPolozenie(swiat.getSzerokosc() - 1, polozenie.getY());
        }
        if (polozenie.getY() < 0) {
            setPolozenie(polozenie.getX(), 0);
        }
        if (polozenie.getY() >= swiat.getWysokosc()) {
            setPolozenie(polozenie.getX(), swiat.getWysokosc() - 1);
        }
    }

    protected void walcz(Organizm wrog) {
        if (this.getSila() >= wrog.getSila()) {
            swiat.dodajLog(this.getNazwaGatunku() + " zabija/zjada " + wrog.getNazwaGatunku());
            wrog.zabij();
        } else {
            swiat.dodajLog(this.getNazwaGatunku() + " ginie w walce z " + wrog.getNazwaGatunku());
            zabij();
        }
    }

    @Override
    public void akcja() {
        Polozenie starePolozenie = getPolozenie();
        wykonajKrok();
        granicePolozenia();

        if (starePolozenie.getX() != polozenie.getX() || starePolozenie.getY() != polozenie.getY()) {
            Organizm napotkany = swiat.zwrocOrganizm(polozenie);

            if (napotkany != null && napotkany != this && napotkany.getCzyZyje()) {
                Polozenie docelowe = getPolozenie();
                setPolozenie(starePolozenie);
                kolizja(napotkany);

                if (getCzyZyje() && (!napotkany.getCzyZyje() || napotkany.czyMoznaNaMnieStanac())) {
                    swiat.zmienPozycjeNaMapie(
                            starePolozenie.getX(),
                            starePolozenie.getY(),
                            docelowe.getX(),
                            docelowe.getY(),
                            this);
                    setPolozenie(docelowe);
                }
            } else if (napotkany == null || !napotkany.getCzyZyje()) {
                swiat.zmienPozycjeNaMapie(
                        starePolozenie.getX(),
                        starePolozenie.getY(),
                        polozenie.getX(),
                        polozenie.getY(),
                        this);
            }
        }
    }

    @Override
    public void kolizja(Organizm wrog) {
        if (wrog.czyMoznaNaMnieStanac()) {
            return;
        }

        if (czyTenSamGatunek(wrog)) {
            swiat.dodajLog(this.getNazwaGatunku() + " spotyka partnera i probuje sie rozmnozyc.");
            rozmnoz(wrog);
        } else {
            if (czyUcieka()) {
                return;
            }
            if (wrog.czyUcieka()) {
                return;
            }
            if (wrog.czyOdbilAtak(this)) {
                swiat.dodajLog(wrog.getNazwaGatunku() + " odbija atak " + this.getNazwaGatunku());
                return;
            }
            walcz(wrog);
        }
    }

    protected abstract Organizm stworzDziecko(Polozenie polozenie);

    protected abstract boolean czyTenSamGatunek(Organizm organizm);
}
