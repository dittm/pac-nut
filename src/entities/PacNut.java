package entities;

public class PacNut {
    private int row;
    private int col;
    private char direction = 'N';
    private char pendingDirection = 'N';
    private boolean started = false;

    public PacNut(int startRow, int startCol) {
        this.row = startRow;
        this.col = startCol;
    }

    public void setDirection(char dir) {
        this.pendingDirection = dir;
        this.started = true;
    }

    public boolean isStarted() { return started; }

    public char getDirection() {
        return direction;
    }

    public char getPendingDirection() {
        return pendingDirection;
    }

    public void commitDirection() {
        this.direction = this.pendingDirection;
    }

    public int getRow() { return row; }
    public int getCol() { return col; }
    public void setRow(int row) { this.row = row; }
    public void setCol(int col) { this.col = col; }

    public void reset(int newRow, int newCol) {
        this.row = newRow;
        this.col = newCol;
        this.direction = 'N';
        this.pendingDirection = 'N';
        this.started = false;
    }
}
