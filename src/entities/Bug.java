package entities;

import utils.Constants;

public class Bug {
    private int x;
    private int y;
    private int speed;

    public Bug(int startX, int startY) {
        this.x = startX;
        this.y = startY;
        this.speed = Constants.BUG_SPEED;
    }

    public void move(int dx, int dy) {
        // Move the Bug
        this.x += dx * speed;
        this.y += dy * speed;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }
}
