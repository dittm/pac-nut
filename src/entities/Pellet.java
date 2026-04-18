package entities;

import utils.Constants;

public class Pellet {
    private int x;
    private int y;
    private boolean eaten;

    public Pellet(int x, int y) {
        this.x = x;
        this.y = y;
        this.eaten = false;
    }

    public void eat() {
        this.eaten = true;
    }

    public boolean isEaten() {
        return eaten;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }
}