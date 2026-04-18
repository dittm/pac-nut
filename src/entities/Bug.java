package entities;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public class Bug {
    private int row;
    private int col;
    private char type;
    private char direction;
    private static final Random random = new Random();
    private static final char[] ALL_DIRS = {'U', 'D', 'L', 'R'};

    public Bug(int startRow, int startCol, char type) {
        this.row = startRow;
        this.col = startCol;
        this.type = type;
        this.direction = ALL_DIRS[random.nextInt(4)];
    }

    public char getType() { return type; }
    public int getRow() { return row; }
    public int getCol() { return col; }
    public void setRow(int row) { this.row = row; }
    public void setCol(int col) { this.col = col; }
    public char getDirection() { return direction; }
    public void setDirection(char dir) { this.direction = dir; }

    /** Returns ordered move candidates: current dir first, then shuffled others, reverse last. */
    public char[] getMoveCandidates() {
        char reverse = reverseDir(direction);
        List<Character> others = new ArrayList<>();
        for (char d : ALL_DIRS) {
            if (d != direction && d != reverse) others.add(d);
        }
        Collections.shuffle(others, random);
        char[] result = new char[4];
        result[0] = direction;
        result[1] = others.get(0);
        result[2] = others.get(1);
        result[3] = reverse;
        return result;
    }

    public int[] nextPosition(char dir) {
        int[] pos = {row, col};
        switch (dir) {
            case 'U': pos[0]--; break;
            case 'D': pos[0]++; break;
            case 'L': pos[1]--; break;
            case 'R': pos[1]++; break;
        }
        return pos;
    }

    private static char reverseDir(char dir) {
        switch (dir) {
            case 'U': return 'D';
            case 'D': return 'U';
            case 'L': return 'R';
            case 'R': return 'L';
        }
        return dir;
    }
}
