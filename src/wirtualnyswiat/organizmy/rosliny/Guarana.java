package wirtualnyswiat.organizmy.rosliny;

import wirtualnyswiat.organizmy.abstrakcja.Organizm;
import wirtualnyswiat.organizmy.abstrakcja.Organizm.Polozenie;
import wirtualnyswiat.organizmy.abstrakcja.Roslina;
import wirtualnyswiat.swiat.Swiat;

public class Guarana extends Roslina {
    public Guarana(Swiat swiat, Polozenie polozenie) {
        super(swiat, 0, polozenie);
    }

    @Override
    public void rysowanie() {
        System.out.print('G');
    }

    @Override
    public void kolizja(Organizm wrog) {
        wrog.setSila(wrog.getSila() + 3);
        zabij();
    }

    @Override
    public String getNazwaGatunku() {
        return "GUARANA";
    }

    @Override
    protected Organizm stworzPotomka(Polozenie polozenie) {
        return new Guarana(swiat, polozenie);
    }
}
