package wirtualnyswiat.organizmy.zwierzeta;

import wirtualnyswiat.organizmy.abstrakcja.Organizm;
import wirtualnyswiat.organizmy.abstrakcja.Organizm.Polozenie;
import wirtualnyswiat.organizmy.abstrakcja.Zwierze;
import wirtualnyswiat.swiat.Swiat;

public class Lis extends Zwierze {
    public Lis(Swiat swiat, Polozenie polozenie) {
        super(swiat, 3, 7, polozenie);
    }

    @Override
    public void rysowanie() {
        System.out.print('L');
    }

    @Override
    public String getNazwaGatunku() {
        return "LIS";
    }

    @Override
    protected void wykonajKrok() {
        Polozenie starePolozenie = getPolozenie();
        super.wykonajKrok();
        granicePolozenia();

        Organizm potencjalnyWrog = swiat.zwrocOrganizm(polozenie);
        if (potencjalnyWrog != null && potencjalnyWrog.getSila() > getSila()) {
            setPolozenie(starePolozenie);
        }
    }

    @Override
    protected Organizm stworzDziecko(Polozenie polozenie) {
        return new Lis(swiat, polozenie);
    }

    @Override
    protected boolean czyTenSamGatunek(Organizm organizm) {
        return organizm instanceof Lis;
    }
}
