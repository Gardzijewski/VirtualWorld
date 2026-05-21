package wirtualnyswiat.organizmy.zwierzeta;

import wirtualnyswiat.organizmy.abstrakcja.Organizm;
import wirtualnyswiat.organizmy.abstrakcja.Organizm.Polozenie;
import wirtualnyswiat.organizmy.abstrakcja.Zwierze;
import wirtualnyswiat.swiat.Swiat;

public class Zolw extends Zwierze {
    public Zolw(Swiat swiat, Polozenie polozenie) {
        super(swiat, 2, 1, polozenie);
    }

    @Override
    public void rysowanie() {
        System.out.print('Z');
    }

    @Override
    public String getNazwaGatunku() {
        return "ZOLW";
    }

    @Override
    protected void wykonajKrok() {
        int szansa = (int) (Math.random() * 100);
        if (szansa > 75) {
            super.wykonajKrok();
        }
    }

    @Override
    public boolean czyOdbilAtak(Organizm atakujacy) {
        return atakujacy.getSila() < 5;
    }

    @Override
    protected Organizm stworzDziecko(Polozenie polozenie) {
        return new Zolw(swiat, polozenie);
    }

    @Override
    protected boolean czyTenSamGatunek(Organizm organizm) {
        return organizm instanceof Zolw;
    }
}
