package wirtualnyswiat.organizmy.abstrakcja;

import java.util.List;

import wirtualnyswiat.swiat.Swiat;

public abstract class Zwierze extends Organizm {
    protected int zasiegRuchu;

    public Zwierze(Swiat swiat, int sila, int inicjatywa, Polozenie polozenie) {
        super(swiat, sila, inicjatywa, polozenie);
        this.zasiegRuchu = 1;
    }

    protected void wykonajKrok() {
        // Teraz Świat sam wylicza prawidłowe położenie w zależności od swojego układu
        Polozenie nowePolozenie = swiat.losujSasiedniePole(this.polozenie, zasiegRuchu);
        this.setPolozenie(nowePolozenie);
    }

    protected void rozmnoz(Organizm partner) {
        List<Polozenie> sasiedzi = swiat.pobierzSasiedniePola(this.polozenie);
        
        for (Polozenie nowePolozenie : sasiedzi) {
            if (swiat.zwrocOrganizm(nowePolozenie) == null) {
                Organizm dziecko = stworzDziecko(nowePolozenie);
                if (dziecko != null) {
                    swiat.dodajOrganizm(dziecko);
                    swiat.dodajLog("Narodził się nowy " + this.getNazwaGatunku());
                }
                return;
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
                    swiat.zmienPozycjeNaMapie(starePolozenie.getX(), starePolozenie.getY(), docelowe.getX(), docelowe.getY(), this);
                    setPolozenie(docelowe);
                }
            } else if (napotkany == null || !napotkany.getCzyZyje()) {
                swiat.zmienPozycjeNaMapie(starePolozenie.getX(), starePolozenie.getY(), polozenie.getX(), polozenie.getY(), this);
            }
        }
    }

    @Override
    public void kolizja(Organizm wrog) {
        if (wrog.czyMoznaNaMnieStanac()) return;

        if (czyTenSamGatunek(wrog)) {
            swiat.dodajLog(this.getNazwaGatunku() + " spotyka partnera i próbuje się rozmnożyć.");
            rozmnoz(wrog);
        } else {
            if (czyUcieka()) return;
            if (wrog.czyUcieka()) return;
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
