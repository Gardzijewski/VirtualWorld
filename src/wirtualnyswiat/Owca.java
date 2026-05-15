package wirtualnyswiat;

public class Owca extends Zwierze {
    public Owca(Swiat swiat, Polozenie polozenie) {
        super(swiat, 4, 4, polozenie);
    }

    @Override
    public void rysowanie() {
        System.out.print('O');
    }

    @Override
    public String getNazwaGatunku() {
        return "OWCA";
    }

    @Override
    protected Organizm stworzDziecko(Polozenie polozenie) {
        return new Owca(swiat, polozenie);
    }

    @Override
    protected boolean czyTenSamGatunek(Organizm organizm) {
        return organizm instanceof Owca;
    }
}
