package wirtualnyswiat.organizmy.rosliny;

import java.util.List;

import wirtualnyswiat.organizmy.abstrakcja.Organizm;
import wirtualnyswiat.organizmy.abstrakcja.Organizm.Polozenie;
import wirtualnyswiat.organizmy.abstrakcja.Roslina;
import wirtualnyswiat.swiat.Swiat;

public class BarszczSosnowskiego extends Roslina {
    public BarszczSosnowskiego(Swiat swiat, Polozenie polozenie) {
        super(swiat, 10, polozenie);
    }

    @Override
    public void akcja() {
        super.akcja();

        List<Polozenie> sasiedzi = swiat.pobierzSasiedniePola(polozenie);
        
        for (Polozenie p : sasiedzi) {
            Organizm ofiara = swiat.zwrocOrganizm(p);
            if (ofiara != null && ofiara.getCzyZyje() && ofiara.getInicjatywa() > 0 && !ofiara.czyJestCyberOwca()) {
                swiat.dodajLog(getNazwaGatunku() + " zabija toksynami " + ofiara.getNazwaGatunku());
                ofiara.zabij();
            }
        }
    }

    @Override
    public void rysowanie() {
        System.out.print('B');
    }

    @Override
    public void kolizja(Organizm wrog) {
        if (wrog.czyJestCyberOwca()) {
            zabij();
        } else {
            wrog.zabij();
            zabij();
        }
    }

    @Override
    public String getNazwaGatunku() {
        return "BARSZCZ";
    }

    @Override
    protected Organizm stworzPotomka(Polozenie polozenie) {
        return new BarszczSosnowskiego(swiat, polozenie);
    }
}
