package wirtualnyswiat;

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
        int kierunekX = (int) (Math.random() * 3) - 1;
        int kierunekY = (int) (Math.random() * 3) - 1;

        if (kierunekX == 0 && kierunekY == 0) {
            return;
        }

        int noweX = polozenie.getX() + kierunekX;
        int noweY = polozenie.getY() + kierunekY;

        if (noweX >= Swiat.POCZ_MAPY_SZEROKOSC && noweX < swiat.getSzerokosc()
                && noweY >= Swiat.POCZ_MAPY_WYSOKOSC && noweY < swiat.getWysokosc()
                && swiat.zwrocOrganizm(noweX, noweY) == null) {
            Organizm nowaRoslina = stworzPotomka(new Polozenie(noweX, noweY));
            swiat.dodajOrganizm(nowaRoslina);
        }
    }

    protected abstract Organizm stworzPotomka(Polozenie polozenie);
}
