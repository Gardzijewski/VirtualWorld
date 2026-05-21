package wirtualnyswiat.organizmy.zwierzeta;

import wirtualnyswiat.organizmy.abstrakcja.Organizm;
import wirtualnyswiat.organizmy.abstrakcja.Organizm.Polozenie;
import wirtualnyswiat.organizmy.abstrakcja.Zwierze;
import wirtualnyswiat.swiat.Swiat;

public class Cyberowca extends Zwierze {
    public Cyberowca(Swiat swiat, Polozenie polozenie) {
        super(swiat, 10, 4, polozenie);
    }

    @Override
    public void rysowanie() {
        System.out.print('Y');
    }

    @Override
    public String getNazwaGatunku() {
        return "CYBER";
    }

    @Override
    public boolean czyJestCyberOwca() {
        return true;
    }

    @Override
    protected void wykonajKrok() {
        Organizm najblizszyBarszcz = null;
        int minimalnyDystans = swiat.getSzerokosc() + swiat.getWysokosc();

        for (int y = 0; y < swiat.getWysokosc(); y++) {
            for (int x = 0; x < swiat.getSzerokosc(); x++) {
                Organizm sprawdzany = swiat.zwrocOrganizm(x, y);
                if (sprawdzany != null && sprawdzany.getCzyZyje()
                        && "BARSZCZ".equals(sprawdzany.getNazwaGatunku())) {
                    int dystansX = Math.abs(x - polozenie.getX());
                    int dystansY = Math.abs(y - polozenie.getY());
                    int dystans = Math.max(dystansX, dystansY);

                    if (dystans < minimalnyDystans) {
                        minimalnyDystans = dystans;
                        najblizszyBarszcz = sprawdzany;
                    }
                }
            }
        }

        if (najblizszyBarszcz == null) {
            super.wykonajKrok();
            return;
        }

        int celX = najblizszyBarszcz.getPolozenie().getX();
        int celY = najblizszyBarszcz.getPolozenie().getY();
        int noweX = polozenie.getX();
        int noweY = polozenie.getY();

        if (noweX < celX) {
            noweX++;
        } else if (noweX > celX) {
            noweX--;
        }

        if (noweY < celY) {
            noweY++;
        } else if (noweY > celY) {
            noweY--;
        }

        setPolozenie(noweX, noweY);
    }

    @Override
    protected Organizm stworzDziecko(Polozenie polozenie) {
        return new Cyberowca(swiat, polozenie);
    }

    @Override
    protected boolean czyTenSamGatunek(Organizm organizm) {
        return organizm instanceof Cyberowca;
    }
}
