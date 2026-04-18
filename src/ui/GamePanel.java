package ui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import javax.imageio.ImageIO;
import entities.*;
import utils.Constants;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public class GamePanel extends JPanel implements KeyListener, ActionListener {

    private PacNut pacNut;
    private Bug[] bugs;
    private Board board;

    private Image pacNutImage;
    private Image[] bugImages = new Image[4];

    private Timer gameTimer;
    private int pacTick = 0;
    private int bugTick = 0;
    private static final int PAC_INTERVAL = 8;
    private static final int BUG_INTERVAL = 12;

    private int score = 0;
    private int lives = 3;
    private boolean gameOver = false;
    private boolean gameWon = false;

    private static final Random random = new Random();
    private static final char[] BUG_TYPES = {'r', 'g', 'p', 'b'};

    // Board centering
    private static final int BOARD_W = 20 * Constants.TILE_SIZE;
    private static final int BOARD_H = 19 * Constants.TILE_SIZE;
    private static final int BOARD_X = (Constants.SCREEN_WIDTH - BOARD_W) / 2;
    private static final int BOARD_Y = (Constants.SCREEN_HEIGHT - BOARD_H) / 2;

    // Colour palette
    private static final Color BG          = new Color(8, 8, 20);
    private static final Color PANEL_BG    = new Color(14, 14, 32);
    private static final Color PANEL_EDGE  = new Color(35, 35, 70);
    private static final Color WALL_FILL   = new Color(12, 22, 58);   // solid wall body
    private static final Color WALL_BORDER = new Color(30, 140, 255); // bright exposed-edge highlight
    private static final Color PELLET_CLR  = new Color(255, 240, 195);
    private static final Color YELLOW      = new Color(255, 220, 0);
    private static final Color HUD_LABEL   = new Color(140, 140, 180);
    private static final Color HUD_VALUE   = new Color(220, 220, 240);
    private static final Color DIVIDER     = new Color(35, 35, 70);

    private static final Color[] BUG_COLORS = {
        new Color(240, 60,  60),
        new Color(60,  210, 60),
        new Color(255, 140, 200),
        new Color(100, 150, 255)
    };
    private static final String[] BUG_NAMES = {"Overflow", "Glitch", "Phantom", "Blocker"};

    public GamePanel() {
        setBackground(BG);
        setFocusable(true);
        addKeyListener(this);
        loadImages();
        board = new Board();
        initEntities();
        gameTimer = new Timer(Constants.GAME_SPEED, this);
    }

    public void startGame() {
        board = new Board();
        score = 0;
        lives = 3;
        gameOver = false;
        gameWon = false;
        pacTick = 0;
        bugTick = 0;
        initEntities();
        requestFocusInWindow();
        if (!gameTimer.isRunning()) gameTimer.start();
    }

    private void initEntities() {
        pacNut = new PacNut(Board.PACNUT_START_ROW, Board.PACNUT_START_COL);
        bugs = new Bug[Board.BUG_STARTS.length];
        for (int i = 0; i < bugs.length; i++) {
            bugs[i] = new Bug(Board.BUG_STARTS[i][0], Board.BUG_STARTS[i][1], BUG_TYPES[i]);
        }
    }

    private void loadImages() {
        pacNutImage = loadImg("/images/pacnut.png");
        String[] names = {"redBug", "greenBug", "pinkBug", "blueBug"};
        for (int i = 0; i < 4; i++) bugImages[i] = loadImg("/images/" + names[i] + ".png");
    }

    private Image loadImg(String path) {
        try { return ImageIO.read(getClass().getResource(path)); } catch (Exception e) { return null; }
    }

    // ── Game loop ────────────────────────────────────────────────────────────

    @Override
    public void actionPerformed(ActionEvent e) {
        if (!gameOver && !gameWon) update();
        repaint();
    }

    private void update() {
        pacTick++;
        bugTick++;
        if (pacTick  >= PAC_INTERVAL)  { pacTick  = 0; movePacNut(); }
        if (bugTick  >= BUG_INTERVAL)  { bugTick  = 0; moveBugs();   }
        checkBugCollision();
    }

    // ── Movement ─────────────────────────────────────────────────────────────

    private void movePacNut() {
        if (!pacNut.isStarted()) return;
        int row = pacNut.getRow(), col = pacNut.getCol();
        char pending = pacNut.getPendingDirection();
        char current = pacNut.getDirection();
        char[] toTry = (current == 'N') ? new char[]{pending} : new char[]{pending, current};
        for (char dir : toTry) {
            int[] next = wrapTunnel(applyDir(row, col, dir));
            if (!board.isWall(next[0], next[1])) {
                pacNut.setRow(next[0]);
                pacNut.setCol(next[1]);
                if (dir == pending) pacNut.commitDirection();
                break;
            }
        }
        eatPellet();
        checkWin();
    }

    private void eatPellet() {
        Pellet[][] pellets = board.getPellets();
        int r = pacNut.getRow(), c = pacNut.getCol();
        if (pellets[r][c] != null && !pellets[r][c].isEaten()) {
            pellets[r][c].eat();
            score += 10;
        }
    }

    private void checkWin() {
        if (board.getEatenPellets() >= board.getTotalPellets()) gameWon = true;
    }

    private void moveBugs() {
        for (Bug bug : bugs) moveBug(bug);
    }

    private void moveBug(Bug bug) {
        char reverse = reverseDir(bug.getDirection());
        List<Character> options = new ArrayList<>();
        for (char d : new char[]{'U', 'D', 'L', 'R'}) {
            if (d == reverse) continue;
            int[] next = wrapTunnel(applyDir(bug.getRow(), bug.getCol(), d));
            if (!board.isWall(next[0], next[1])) options.add(d);
        }
        char chosen;
        if      (options.isEmpty())    chosen = reverse;
        else if (options.size() == 1)  chosen = options.get(0);
        else { Collections.shuffle(options, random); chosen = options.get(0); }

        int[] next = wrapTunnel(applyDir(bug.getRow(), bug.getCol(), chosen));
        if (!board.isWall(next[0], next[1])) {
            bug.setRow(next[0]); bug.setCol(next[1]); bug.setDirection(chosen);
        }
    }

    private int[] applyDir(int row, int col, char dir) {
        int[] p = {row, col};
        switch (dir) { case 'U': p[0]--; break; case 'D': p[0]++; break;
                        case 'L': p[1]--; break; case 'R': p[1]++; break; }
        return p;
    }

    private int[] wrapTunnel(int[] pos) {
        int cols = board.getLayout()[0].length;
        if (pos[1] < 0) pos[1] = cols - 1; else if (pos[1] >= cols) pos[1] = 0;
        return pos;
    }

    private char reverseDir(char d) {
        switch (d) { case 'U': return 'D'; case 'D': return 'U';
                     case 'L': return 'R'; case 'R': return 'L'; }
        return d;
    }

    private void checkBugCollision() {
        for (Bug bug : bugs) {
            if (bug.getRow() == pacNut.getRow() && bug.getCol() == pacNut.getCol()) {
                if (--lives <= 0) gameOver = true;
                else resetPositions();
                return;
            }
        }
    }

    private void resetPositions() {
        pacNut.reset(Board.PACNUT_START_ROW, Board.PACNUT_START_COL);
        for (int i = 0; i < bugs.length; i++) {
            bugs[i].setRow(Board.BUG_STARTS[i][0]);
            bugs[i].setCol(Board.BUG_STARTS[i][1]);
        }
    }

    // ── Input ────────────────────────────────────────────────────────────────

    @Override
    public void keyPressed(KeyEvent e) {
        switch (e.getKeyCode()) {
            case KeyEvent.VK_UP:    pacNut.setDirection('U'); break;
            case KeyEvent.VK_DOWN:  pacNut.setDirection('D'); break;
            case KeyEvent.VK_LEFT:  pacNut.setDirection('L'); break;
            case KeyEvent.VK_RIGHT: pacNut.setDirection('R'); break;
            case KeyEvent.VK_R: if (gameOver || gameWon) startGame(); break;
        }
    }

    @Override public void keyReleased(KeyEvent e) {}
    @Override public void keyTyped(KeyEvent e) {}

    // ── Rendering ────────────────────────────────────────────────────────────

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,      RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        g2.setColor(BG);
        g2.fillRect(0, 0, getWidth(), getHeight());

        drawSidePanels(g2);

        Graphics2D bg = (Graphics2D) g2.create();
        bg.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        bg.translate(BOARD_X, BOARD_Y);
        drawBoard(bg);
        drawEntities(bg);
        bg.dispose();

        drawHUD(g2);

        if (gameOver)      drawOverlay(g2, "GAME OVER", new Color(220, 50, 50));
        else if (gameWon)  drawOverlay(g2, "YOU WIN!",  YELLOW);
    }

    private void drawSidePanels(Graphics2D g2) {
        int pad = 8;
        // Left panel
        g2.setColor(PANEL_BG);
        g2.fillRoundRect(pad, pad, BOARD_X - pad * 2, getHeight() - pad * 2, 14, 14);
        g2.setColor(PANEL_EDGE);
        g2.setStroke(new BasicStroke(1f));
        g2.drawRoundRect(pad, pad, BOARD_X - pad * 2, getHeight() - pad * 2, 14, 14);

        // Right panel
        int rx = BOARD_X + BOARD_W + pad;
        int rw = getWidth() - rx - pad;
        g2.setColor(PANEL_BG);
        g2.fillRoundRect(rx, pad, rw, getHeight() - pad * 2, 14, 14);
        g2.setColor(PANEL_EDGE);
        g2.drawRoundRect(rx, pad, rw, getHeight() - pad * 2, 14, 14);

        // Thin accent line around the board area
        g2.setColor(new Color(30, 30, 65));
        g2.setStroke(new BasicStroke(1.5f));
        g2.drawRect(BOARD_X, BOARD_Y, BOARD_W, BOARD_H);
    }

    private void drawHUD(Graphics2D g2) {
        int lx  = 8, lw = BOARD_X - 16, cx = lx + lw / 2;

        // ── Left panel: score + lives ─────────────────────────────────
        hudLabel(g2, "SCORE", cx, 45);
        g2.setFont(new Font("Arial", Font.BOLD, 30));
        g2.setColor(YELLOW);
        String sv = String.valueOf(score);
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(sv, cx - fm.stringWidth(sv) / 2, 82);

        divider(g2, lx + 12, lx + lw - 12, 96);

        hudLabel(g2, "LIVES", cx, 114);
        int iconSz = 18, totalW = Math.max(lives, 0) * (iconSz + 5) - 5;
        int ix = cx - totalW / 2;
        for (int i = 0; i < lives; i++) {
            g2.setColor(YELLOW);
            g2.fillArc(ix, 120, iconSz, iconSz, 30, 300);
            ix += iconSz + 5;
        }

        divider(g2, lx + 12, lx + lw - 12, 155);

        // Arrow key hint at bottom
        g2.setFont(new Font("Arial", Font.PLAIN, 11));
        g2.setColor(HUD_LABEL);
        fm = g2.getFontMetrics();
        for (String t : new String[]{"ARROW KEYS", "TO MOVE", "", "R  TO  RESTART"}) {
            if (!t.isEmpty()) g2.drawString(t, cx - fm.stringWidth(t) / 2, getHeight() - 60 + 14 * List.of("ARROW KEYS", "TO MOVE", "", "R  TO  RESTART").indexOf(t));
        }

        // ── Right panel: objectives + bug legend ─────────────────────
        int rx  = BOARD_X + BOARD_W + 8, rw = getWidth() - rx - 8, rcx = rx + rw / 2;

        hudLabel(g2, "OBJECTIVE", rcx, 45);
        g2.setFont(new Font("Arial", Font.PLAIN, 11));
        g2.setColor(new Color(160, 160, 200));
        fm = g2.getFontMetrics();
        String[] obj = {"Eat all the pellets", "Avoid the bugs", "3 lives total"};
        int oy = 62;
        for (String o : obj) { g2.drawString(o, rcx - fm.stringWidth(o) / 2, oy); oy += 15; }

        divider(g2, rx + 12, rx + rw - 12, 111);

        hudLabel(g2, "BUGS", rcx, 128);
        int by = 145;
        for (int i = 0; i < 4; i++) {
            g2.setColor(BUG_COLORS[i]);
            g2.fillOval(rx + 16, by - 10, 11, 11);
            g2.setFont(new Font("Arial", Font.PLAIN, 11));
            g2.setColor(new Color(180, 180, 210));
            g2.drawString(BUG_NAMES[i], rx + 33, by);
            by += 18;
        }

        divider(g2, rx + 12, rx + rw - 12, by + 4);
        by += 20;

        hudLabel(g2, "PELLETS", rcx, by);
        by += 16;
        g2.setColor(PELLET_CLR);
        g2.fillOval(rx + 16, by - 9, 8, 8);
        g2.setFont(new Font("Arial", Font.PLAIN, 11));
        g2.setColor(new Color(180, 180, 210));
        g2.drawString("= 10 pts", rx + 30, by);
    }

    private void hudLabel(Graphics2D g2, String text, int cx, int y) {
        g2.setFont(new Font("Arial", Font.BOLD, 12));
        g2.setColor(HUD_LABEL);
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(text, cx - fm.stringWidth(text) / 2, y);
    }

    private void divider(Graphics2D g2, int x1, int x2, int y) {
        g2.setColor(DIVIDER);
        g2.setStroke(new BasicStroke(1f));
        g2.drawLine(x1, y, x2, y);
    }

    // ── Board drawing ────────────────────────────────────────────────────────

    private void drawBoard(Graphics2D g2) {
        char[][] layout   = board.getLayout();
        Pellet[][] pellets = board.getPellets();
        for (int i = 0; i < layout.length; i++) {
            for (int j = 0; j < layout[i].length; j++) {
                int px = j * Constants.TILE_SIZE, py = i * Constants.TILE_SIZE;
                if      (layout[i][j] == '#') drawWall(g2, layout, i, j, px, py);
                else if (layout[i][j] == '.') {
                    if (pellets[i][j] != null && !pellets[i][j].isEaten()) drawPellet(g2, px, py);
                }
                // 't' tunnel tiles stay black
            }
        }
    }

    private void drawPellet(Graphics2D g2, int px, int py) {
        int sz = Constants.PELLET_SIZE + 2;
        int ox = px + (Constants.TILE_SIZE - sz) / 2, oy = py + (Constants.TILE_SIZE - sz) / 2;
        g2.setColor(new Color(255, 240, 195, 55));
        g2.fillOval(ox - 2, oy - 2, sz + 4, sz + 4);
        g2.setColor(PELLET_CLR);
        g2.fillOval(ox, oy, sz, sz);
    }

    private void drawWall(Graphics2D g2, char[][] layout, int i, int j, int px, int py) {
        final int T  = Constants.TILE_SIZE;
        final int bw = 3; // border width
        final int r  = 7; // outer corner radius
        final int ri = r - bw; // inner corner radius (creates the border ring thickness)

        boolean top    = i > 0           && layout[i-1][j] == '#';
        boolean bottom = i < layout.length-1    && layout[i+1][j] == '#';
        boolean left   = j > 0                  && layout[i][j-1] == '#';
        boolean right  = j < layout[i].length-1 && layout[i][j+1] == '#';

        // 1. Solid fill – walls are filled blocks, not hollow outlines
        g2.setColor(WALL_FILL);
        g2.fillRect(px, py, T, T);

        // 2. Bright border on every exposed (passage-facing) edge
        g2.setColor(WALL_BORDER);
        if (!top)    g2.fillRect(px,       py,       T,  bw);
        if (!bottom) g2.fillRect(px,       py+T-bw,  T,  bw);
        if (!left)   g2.fillRect(px,       py,       bw, T);
        if (!right)  g2.fillRect(px+T-bw,  py,       bw, T);

        // 3. Round every convex outer corner where two exposed edges meet.
        //    Order: cut corner with BG → fill outer arc with WALL_BORDER →
        //           fill inner arc with WALL_FILL (leaves a bw-wide border ring).
        if (!top && !left) {
            g2.setColor(BG);         g2.fillRect(px,       py,       r, r);
            g2.setColor(WALL_BORDER);g2.fillArc (px,       py,       2*r,  2*r,   90, 90);
            g2.setColor(WALL_FILL);  g2.fillArc (px+bw,    py+bw,    2*ri, 2*ri,  90, 90);
        }
        if (!top && !right) {
            g2.setColor(BG);         g2.fillRect(px+T-r,   py,       r, r);
            g2.setColor(WALL_BORDER);g2.fillArc (px+T-2*r, py,       2*r,  2*r,    0, 90);
            g2.setColor(WALL_FILL);  g2.fillArc (px+T-2*r+bw, py+bw, 2*ri, 2*ri,   0, 90);
        }
        if (!bottom && !left) {
            g2.setColor(BG);         g2.fillRect(px,       py+T-r,   r, r);
            g2.setColor(WALL_BORDER);g2.fillArc (px,       py+T-2*r, 2*r,  2*r,  180, 90);
            g2.setColor(WALL_FILL);  g2.fillArc (px+bw,    py+T-2*r+bw, 2*ri, 2*ri, 180, 90);
        }
        if (!bottom && !right) {
            g2.setColor(BG);         g2.fillRect(px+T-r,   py+T-r,   r, r);
            g2.setColor(WALL_BORDER);g2.fillArc (px+T-2*r, py+T-2*r, 2*r,  2*r,  270, 90);
            g2.setColor(WALL_FILL);  g2.fillArc (px+T-2*r+bw, py+T-2*r+bw, 2*ri, 2*ri, 270, 90);
        }
    }

    // ── Entity drawing ───────────────────────────────────────────────────────

    private void drawEntities(Graphics2D g2) {
        for (int i = 0; i < bugs.length; i++) {
            int px = bugs[i].getCol() * Constants.TILE_SIZE;
            int py = bugs[i].getRow() * Constants.TILE_SIZE;
            if (bugImages[i] != null)
                g2.drawImage(bugImages[i], px, py, Constants.TILE_SIZE, Constants.TILE_SIZE, this);
            else
                drawBug(g2, px, py, BUG_COLORS[i]);
        }
        int px = pacNut.getCol() * Constants.TILE_SIZE;
        int py = pacNut.getRow() * Constants.TILE_SIZE;
        if (pacNutImage != null)
            g2.drawImage(pacNutImage, px, py, Constants.TILE_SIZE, Constants.TILE_SIZE, this);
        else
            drawPacNut(g2, px, py);
    }

    private void drawPacNut(Graphics2D g2, int px, int py) {
        g2.setColor(YELLOW);
        int startAngle;
        switch (pacNut.getDirection()) {
            case 'U': startAngle = 120; break;
            case 'D': startAngle = 300; break;
            case 'L': startAngle = 210; break;
            default:  startAngle = 30;  break; // R and N (static open-right)
        }
        g2.fillArc(px+1, py+1, Constants.TILE_SIZE-2, Constants.TILE_SIZE-2, startAngle, 300);
    }

    private void drawBug(Graphics2D g2, int px, int py, Color color) {
        int s = Constants.TILE_SIZE - 2;
        g2.setColor(color);
        g2.fillRoundRect(px+1, py+4, s, s-2, 8, 8);
        // Eyes
        g2.setColor(Color.WHITE);
        g2.fillOval(px+4,   py+6, 6, 6);
        g2.fillOval(px+s-8, py+6, 6, 6);
        g2.setColor(new Color(20, 20, 180));
        g2.fillOval(px+5,   py+7, 3, 3);
        g2.fillOval(px+s-7, py+7, 3, 3);
    }

    // ── Overlay ──────────────────────────────────────────────────────────────

    private void drawOverlay(Graphics2D g2, String text, Color color) {
        g2.setColor(new Color(0, 0, 0, 195));
        g2.fillRect(0, 0, getWidth(), getHeight());

        g2.setFont(new Font("Arial", Font.BOLD, 52));
        FontMetrics fm = g2.getFontMetrics();
        int x = (getWidth() - fm.stringWidth(text)) / 2;
        int y = getHeight() / 2 - 10;

        g2.setColor(new Color(0, 0, 0, 120));
        g2.drawString(text, x+3, y+3);
        g2.setColor(color);
        g2.drawString(text, x, y);

        g2.setFont(new Font("Arial", Font.BOLD, 18));
        g2.setColor(new Color(255, 220, 0));
        fm = g2.getFontMetrics();
        String sc = "Score: " + score;
        g2.drawString(sc, (getWidth() - fm.stringWidth(sc)) / 2, y + 42);

        g2.setFont(new Font("Arial", Font.PLAIN, 16));
        g2.setColor(new Color(180, 180, 200));
        fm = g2.getFontMetrics();
        String sub = "Press  R  to play again";
        g2.drawString(sub, (getWidth() - fm.stringWidth(sub)) / 2, y + 70);
    }
}
