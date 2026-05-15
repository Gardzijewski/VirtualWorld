package wirtualnyswiat;

public class BarszczSosnowskiego extends Roslina {
    public BarszczSosnowskiego(Swiat swiat, Polozenie polozenie) {
        super(swiat, 10, polozenie);
    }

    @Override
    public void akcja() {
        super.akcja();

        int x = polozenie.getX();
        int y = polozenie.getY();

        for (int i = -1; i <= 1; i++) {
            for (int j = -1; j <= 1; j++) {
                if (i == 0 && j == 0) {
                    continue;
                }

                int sasiadX = x + i;
                int sasiadY = y + j;

                if (sasiadX >= Swiat.POCZ_MAPY_SZEROKOSC && sasiadX < swiat.getSzerokosc()
                        && sasiadY >= Swiat.POCZ_MAPY_WYSOKOSC && sasiadY < swiat.getWysokosc()) {
                    Organizm ofiara = swiat.zwrocOrganizm(sasiadX, sasiadY);
                    if (ofiara != null && ofiara.getCzyZyje() && ofiara.getInicjatywa() > 0
                            && !ofiara.czyJestCyberOwca()) {
                        swiat.dodajLog(getNazwaGatunku() + " zabija toksynami " + ofiara.getNazwaGatunku());
                        ofiara.zabij();
                    }
                }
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
