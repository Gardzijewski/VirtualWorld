package wirtualnyswiat;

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

        int x = polozenie.getX();
        int y = polozenie.getY();

        for (int i = -1; i <= 1; i++) {
            for (int j = -1; j <= 1; j++) {
                if (i == 0 && j == 0) {
                    continue;
                }

                int noweX = x + i;
                int noweY = y + j;

                if (noweX >= 0 && noweX < swiat.getSzerokosc()
                        && noweY >= 0 && noweY < swiat.getWysokosc()
                        && swiat.zwrocOrganizm(noweX, noweY) == null) {
                    swiat.zmienPozycjeNaMapie(x, y, noweX, noweY, this);
                    setPolozenie(noweX, noweY);
                    swiat.dodajLog(getNazwaGatunku() + " ucieka z pola walki na pole (" + noweX + "," + noweY + ")");
                    return true;
                }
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
