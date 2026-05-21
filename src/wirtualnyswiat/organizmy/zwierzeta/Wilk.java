package wirtualnyswiat.organizmy.zwierzeta;

import wirtualnyswiat.organizmy.abstrakcja.Organizm;
import wirtualnyswiat.organizmy.abstrakcja.Organizm.Polozenie;
import wirtualnyswiat.organizmy.abstrakcja.Zwierze;
import wirtualnyswiat.swiat.Swiat;

public class Wilk extends Zwierze {
    public Wilk(Swiat swiat, Polozenie polozenie) {
        super(swiat, 9, 5, polozenie);
    }

    @Override
    public void rysowanie() {
        System.out.print('W');
    }

    @Override
    public String getNazwaGatunku() {
        return "WILK";
    }

    @Override
    protected Organizm stworzDziecko(Polozenie polozenie) {
        return new Wilk(swiat, polozenie);
    }

    @Override
    protected boolean czyTenSamGatunek(Organizm organizm) {
        return organizm instanceof Wilk;
    }
}
