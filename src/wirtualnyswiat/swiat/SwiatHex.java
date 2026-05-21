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
        
        // Zależnie od parzystości wiersza Y, sąsiedzi w układzie offsetowym leżą gdzie indziej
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
        int kierunek = (int) (Math.random() * 6); // Tylko 6 kierunków w świecie HEX!
        int currX = p.getX();
        int currY = p.getY();
        
        // Poruszamy się o 'zasieg' kroków krok po kroku, bo przesunięcie rzędów 
        // uniemożliwia proste mnożenie wektorów kierunkowych.
        for (int i = 0; i < zasieg; i++) {
            int[][] kierunki = (currY % 2 == 0) ? 
                new int[][]{{-1, 0}, {1, 0}, {-1, -1}, {0, -1}, {-1, 1}, {0, 1}} :
                new int[][]{{-1, 0}, {1, 0}, {0, -1}, {1, -1}, {0, 1}, {1, 1}};
            
            currX += kierunki[kierunek][0];
            currY += kierunki[kierunek][1];
        }
        
        return new Polozenie(currX, currY);
    }
}
