package wirtualnyswiat.swiat;

import java.util.ArrayList;
import java.util.List;

import wirtualnyswiat.organizmy.abstrakcja.Organizm.Polozenie;

public class SwiatKrata extends Swiat {
    
    public SwiatKrata(int szerokosc, int wysokosc) {
        super(szerokosc, wysokosc);
    }

    @Override
    public String getTypSwiata() {
        return "KRATA";
    }

    @Override
    public List<Polozenie> pobierzSasiedniePola(Polozenie p) {
        List<Polozenie> sasiadujace = new ArrayList<>();
        int x = p.getX();
        int y = p.getY();
        
        for (int i = -1; i <= 1; i++) {
            for (int j = -1; j <= 1; j++) {
                if (i == 0 && j == 0) continue;
                int nx = x + i;
                int ny = y + j;
                if (nx >= 0 && nx < szerokosc && ny >= 0 && ny < wysokosc) {
                    sasiadujace.add(new Polozenie(nx, ny));
                }
            }
        }
        return sasiadujace;
    }

    @Override
    public Polozenie losujSasiedniePole(Polozenie p, int zasieg) {
        int kierunek = (int) (Math.random() * 8);
        int[][] kierunki = {{-1, -1}, {0, -1}, {1, -1}, {1, 0}, {1, 1}, {0, 1}, {-1, 1}, {-1, 0}};
        return new Polozenie(
                p.getX() + kierunki[kierunek][0] * zasieg,
                p.getY() + kierunki[kierunek][1] * zasieg);
    }
}
