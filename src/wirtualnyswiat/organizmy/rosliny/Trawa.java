package wirtualnyswiat.organizmy.rosliny;

import wirtualnyswiat.organizmy.abstrakcja.Organizm;
import wirtualnyswiat.organizmy.abstrakcja.Organizm.Polozenie;
import wirtualnyswiat.organizmy.abstrakcja.Roslina;
import wirtualnyswiat.swiat.Swiat;

public class Trawa extends Roslina {
    public Trawa(Swiat swiat, Polozenie polozenie) {
        super(swiat, 0, polozenie);
    }

    @Override
    public void rysowanie() {
        System.out.print('T');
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
        return "TRAWA";
    }

    @Override
    protected Organizm stworzPotomka(Polozenie polozenie) {
        return new Trawa(swiat, polozenie);
    }
}
