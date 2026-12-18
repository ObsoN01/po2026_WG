package agh.po.symulator;

public class Pozycja {
    private double x;
    private double y;

    public Pozycja(double x, double y) {
        this.x = x;
        this.y = y;
    }



    public void przemiesc(double dt, double v, Pozycja cel) {
        if (cel == null || dt <= 0 || v <= 0) {
            return;
        }
        double dx = cel.getX() - this.x;
        double dy = cel.getY() - this.y;
        double odleglosc = Math.sqrt(dx * dx + dy * dy);
        double krok = v * dt;

        if (krok >= odleglosc) {
            this.x = cel.getX();
            this.y = cel.getY();
        } else {
            this.x += krok * (dx / odleglosc);
            this.y += krok * (dy / odleglosc);
        }
    }


    public boolean rowna(Pozycja inna) {
        if (inna == null) {
            return false;
        }
        return Math.abs(this.x - inna.x) < 1e-6 && Math.abs(this.y - inna.y) < 1e-6;
    }

    public String getPozycja() {
        return "(" + x + ", " + y + ")";
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    @Override
    public String toString() {
        return getPozycja();
    }
}
