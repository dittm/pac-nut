package entities;

import utils.Constants;

public class PacNut {
    private int x;
    private int y;
    private int velocityX = 0;
    private int velocityY = 0;
    private char direction = 'R';
    private int speed;

    public PacNut() {
        this.speed = Constants.PACNUT_SPEED;
    }

    public void move(int dx, int dy) {
        // Move the PacNut
        this.x += this.velocityX;
        this.y += this.velocityY;
    }
}