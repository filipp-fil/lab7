package common.model;

import java.io.Serializable;
import java.util.Locale;

public class Coordinates implements Serializable {
    private static final long serialVersionUID = 1L;
    private Float x;
    private Double y;

    public Coordinates(Float x, Double y) {
        this.x = x;
        this.y = y;
    }

    public Float getX() { return x; }
    public Double getY() { return y; }
    public void setX(Float x) { this.x = x; }
    public void setY(Double y) { this.y = y; }

    @Override
    public String toString() {
        return String.format(Locale.US, "Coordinates{x=%f, y=%f}", x, y);
    }
}