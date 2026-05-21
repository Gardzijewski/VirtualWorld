package wirtualnyswiat.organizmy.abstrakcja;

import wirtualnyswiat.swiat.Swiat;

public abstract class Organizm {
    public static class Polozenie {
        private final int x;
        private final int y;

        public Polozenie(int x, int y) {
            this.x = x;
            this.y = y;
        }

        public int getX() {
            return x;
        }

        public int getY() {
            return y;
        }
    }

    protected int sila;
    protected int inicjatywa;
    protected int wiek;
    protected boolean czyZyje;
    protected Polozenie polozenie;
    protected Swiat swiat;

    public Organizm(Swiat swiat, int sila, int inicjatywa, Polozenie polozenie) {
        this(swiat, sila, inicjatywa, polozenie, 0);
    }

    public Organizm(Swiat swiat, int sila, int inicjatywa, Polozenie polozenie, int wiek) {
        this.swiat = swiat;
        this.sila = sila;
        this.inicjatywa = inicjatywa;
        this.polozenie = new Polozenie(polozenie.getX(), polozenie.getY());
        this.wiek = wiek;
        this.czyZyje = true;
    }
    
    public abstract void akcja();

    public abstract void kolizja(Organizm wrog);

    public abstract void rysowanie();

    public abstract String getNazwaGatunku();

    public boolean czyOdbilAtak(Organizm atakujacy) {
        return false;
    }

    public boolean czyUcieka() {
        return false;
    }

    public boolean czyJestCyberOwca() {
        return false;
    }

    public boolean czyMoznaNaMnieStanac() {
        return false;
    }

    public int getSila() {
        return sila;
    }

    public int getInicjatywa() {
        return inicjatywa;
    }

    public int getWiek() {
        return wiek;
    }

    public boolean getCzyZyje() {
        return czyZyje;
    }

    public Polozenie getPolozenie() {
        return new Polozenie(polozenie.getX(), polozenie.getY());
    }

    public void setSila(int sila) {
        this.sila = sila;
    }

    public void setPolozenie(Polozenie polozenie) {
        this.polozenie = new Polozenie(polozenie.getX(), polozenie.getY());
    }

    public void setPolozenie(int x, int y) {
        this.polozenie = new Polozenie(x, y);
    }

    public void setWiek(int wiek) {
        this.wiek = wiek;
    }

    public void zabij() {
        this.czyZyje = false;
    }
}
