package wirtualnyswiat;

import javax.swing.SwingUtilities;

import wirtualnyswiat.interfejs.MenuStartowe;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MenuStartowe());
    }
}
