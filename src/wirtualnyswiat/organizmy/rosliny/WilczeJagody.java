package wirtualnyswiat.organizmy.rosliny;

import wirtualnyswiat.organizmy.abstrakcja.Organizm;
import wirtualnyswiat.organizmy.abstrakcja.Organizm.Polozenie;
import wirtualnyswiat.organizmy.abstrakcja.Roslina;
import wirtualnyswiat.swiat.Swiat;

public class WilczeJagody extends Roslina {
    public WilczeJagody(Swiat swiat, Polozenie polozenie) {
        super(swiat, 99, polozenie);
    }

    @Override
    public void rysowanie() {
        System.out.print('J');
    }

    @Override
    public void kolizja(Organizm wrog) {
        wrog.zabij();
        zabij();
    }

    @Override
    public String getNazwaGatunku() {
        return "WILCZEJAGODY";
    }

    @Override
    protected Organizm stworzPotomka(Polozenie polozenie) {
        return new WilczeJagody(swiat, polozenie);
    }
}
