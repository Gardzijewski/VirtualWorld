package wirtualnyswiat;

import javax.swing.SwingUtilities;

import wirtualnyswiat.interfejs.MenuStartowe;

public class Main {
    public static void main(String[] args) {
        // Jedyna odpowiedzialność klasy Main: uruchomienie menu startowego
        SwingUtilities.invokeLater(() -> new MenuStartowe());
    }
}
