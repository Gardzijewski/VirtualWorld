package wirtualnyswiat.organizmy.abstrakcja;

import java.util.Collections;
import java.util.List;

import wirtualnyswiat.swiat.Swiat;

public abstract class Roslina extends Organizm {
    protected static final int PRAWDOPODOBIENSTWO_ROZSIEWU = 5;

    protected Roslina(Swiat swiat, int sila, Polozenie polozenie) {
        super(swiat, sila, 0, polozenie);
    }

    @Override
    public void akcja() {
        int szansa = (int) (Math.random() * 100);
        if (szansa < PRAWDOPODOBIENSTWO_ROZSIEWU) {
            rozsiejSie();
        }
    }

    @Override
    public void kolizja(Organizm wrog) {
        zabij();
    }

    protected void rozsiejSie() {
        List<Polozenie> sasiedzi = swiat.pobierzSasiedniePola(this.polozenie);
        Collections.shuffle(sasiedzi); // Losowa kolejność sprawdzania pól

        for (Polozenie nowePolozenie : sasiedzi) {
            if (swiat.zwrocOrganizm(nowePolozenie) == null) {
                Organizm nowaRoslina = stworzPotomka(nowePolozenie);
                swiat.dodajOrganizm(nowaRoslina);
                return; // Rozsiewa się tylko raz w turze
            }
        }
    }

    protected abstract Organizm stworzPotomka(Polozenie polozenie);
}
