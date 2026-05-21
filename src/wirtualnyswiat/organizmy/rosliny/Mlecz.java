package wirtualnyswiat.organizmy.rosliny;

import wirtualnyswiat.organizmy.abstrakcja.Organizm;
import wirtualnyswiat.organizmy.abstrakcja.Organizm.Polozenie;
import wirtualnyswiat.organizmy.abstrakcja.Roslina;
import wirtualnyswiat.swiat.Swiat;

public class Mlecz extends Roslina {
    public Mlecz(Swiat swiat, Polozenie polozenie) {
        super(swiat, 0, polozenie);
    }

    @Override
    public void akcja() {
        for (int i = 0; i < 3; i++) {
            super.akcja();
        }
    }

    @Override
    public void rysowanie() {
        System.out.print('M');
    }

    @Override
    public void kolizja(Organizm wrog) {
    }

    @Override
    public boolean czyMoznaNaMnieStanac() {
        return true;
    }

    @Override
    public String getNazwaGatunku() {
        return "MLECZ";
    }

    @Override
    protected Organizm stworzPotomka(Polozenie polozenie) {
        return new Mlecz(swiat, polozenie);
    }
}
