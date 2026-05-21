package wirtualnyswiat.swiat;

import java.util.ArrayList;
import java.util.List;

import wirtualnyswiat.organizmy.abstrakcja.Organizm.Polozenie;

public class SwiatHex extends Swiat {

    public SwiatHex(int szerokosc, int wysokosc) {
        super(szerokosc, wysokosc);
    }

    @Override
    public String getTypSwiata() {
        return "HEX";
    }

    @Override
    public List<Polozenie> pobierzSasiedniePola(Polozenie p) {
        List<Polozenie> sasiadujace = new ArrayList<>();
        int x = p.getX();
        int y = p.getY();
        
        int[][] kierunki = (y % 2 == 0) ? 
            new int[][]{{-1, 0}, {1, 0}, {-1, -1}, {0, -1}, {-1, 1}, {0, 1}} :
            new int[][]{{-1, 0}, {1, 0}, {0, -1}, {1, -1}, {0, 1}, {1, 1}};
            
        for (int[] k : kierunki) {
            int nx = x + k[0];
            int ny = y + k[1];
            if (nx >= 0 && nx < szerokosc && ny >= 0 && ny < wysokosc) {
                sasiadujace.add(new Polozenie(nx, ny));
            }
        }
        return sasiadujace;
    }

    @Override
    public Polozenie losujSasiedniePole(Polozenie p, int zasieg) {
        int kierunek = (int) (Math.random() * 6);
        int aktualnyX = p.getX();
        int aktualnyY = p.getY();
        
        for (int i = 0; i < zasieg; i++) {
            int[][] kierunki = (aktualnyY % 2 == 0) ? 
                new int[][]{{-1, 0}, {1, 0}, {-1, -1}, {0, -1}, {-1, 1}, {0, 1}} :
                new int[][]{{-1, 0}, {1, 0}, {0, -1}, {1, -1}, {0, 1}, {1, 1}};
            
            aktualnyX += kierunki[kierunek][0];
            aktualnyY += kierunki[kierunek][1];
        }
        
        return new Polozenie(aktualnyX, aktualnyY);
    }
}
