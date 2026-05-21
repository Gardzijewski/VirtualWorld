package wirtualnyswiat.organizmy.zwierzeta;

import java.util.List;

import wirtualnyswiat.organizmy.abstrakcja.Organizm;
import wirtualnyswiat.organizmy.abstrakcja.Organizm.Polozenie;
import wirtualnyswiat.organizmy.abstrakcja.Zwierze;
import wirtualnyswiat.swiat.Swiat;

public class Antylopa extends Zwierze {
    public Antylopa(Swiat swiat, Polozenie polozenie) {
        super(swiat, 4, 4, polozenie);
        this.zasiegRuchu = 2;
    }

    @Override
    public void rysowanie() {
        System.out.print('A');
    }

    @Override
    public String getNazwaGatunku() {
        return "ANTYLOPA";
    }

    @Override
    public boolean czyUcieka() {
        int szansa = (int) (Math.random() * 100);
        if (szansa < 50) {
            return false;
        }

        List<Polozenie> sasiedzi = swiat.pobierzSasiedniePola(polozenie);
        
        for (Polozenie p : sasiedzi) {
            if (swiat.zwrocOrganizm(p) == null) {
                swiat.zmienPozycjeNaMapie(polozenie.getX(), polozenie.getY(), p.getX(), p.getY(), this);
                setPolozenie(p.getX(), p.getY());
                swiat.dodajLog(getNazwaGatunku() + " ucieka z pola walki na pole (" + p.getX() + "," + p.getY() + ")");
                return true;
            }
        }

        return false;
    }

    @Override
    protected Organizm stworzDziecko(Polozenie polozenie) {
        return new Antylopa(swiat, polozenie);
    }

    @Override
    protected boolean czyTenSamGatunek(Organizm organizm) {
        return organizm instanceof Antylopa;
    }
}
