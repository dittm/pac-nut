package ui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import javax.imageio.ImageIO;

public class StartPanel extends JPanel {

    private static final Color BG         = new Color(8,  8,  20);
    private static final Color PANEL_BG   = new Color(14, 14, 34);
    private static final Color PANEL_EDGE = new Color(35, 35, 75);
    private static final Color ACCENT     = new Color(30, 140, 255);
    private static final Color YELLOW     = new Color(255, 220, 0);
    private static final Color TEXT_MAIN  = new Color(220, 220, 240);
    private static final Color TEXT_DIM   = new Color(120, 120, 160);

    // Decorative pellet positions (static scatter)
    private static final int[][] PELLETS = {
        {45,45},{115,190},{800,95},{855,295},{28,390},{868,490},
        {95,525},{778,48},{748,528},{192,568},{678,18},{48,148},
        {828,198},{148,98},{728,448},{18,295},{880,398},{398,18},
        {500,565},{260,30},{640,570},{55,570},{845,570}
    };

    private Image headerImage;

    public StartPanel(ActionListener startGameListener) {
        setLayout(new BorderLayout());
        setBackground(BG);

        try {
            headerImage = ImageIO.read(getClass().getResource("/images/head.png"));
        } catch (Exception ignored) {}

        JPanel south = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 18));
        south.setBackground(BG);
        StyledButton btn = new StyledButton("  START GAME  ");
        btn.addActionListener(startGameListener);
        south.add(btn);
        add(south, BorderLayout.SOUTH);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,      RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        g2.setColor(BG);
        g2.fillRect(0, 0, getWidth(), getHeight());

        drawDecorativePellets(g2);
        drawHeader(g2);
        drawInstructionsPanel(g2);
        drawFooter(g2);
    }

    private void drawDecorativePellets(Graphics2D g2) {
        for (int[] p : PELLETS) {
            g2.setColor(new Color(255, 240, 195, 70));
            g2.fillOval(p[0], p[1], 7, 7);
            g2.setColor(new Color(255, 240, 195, 25));
            g2.fillOval(p[0]-3, p[1]-3, 13, 13);
        }
    }

    private void drawHeader(Graphics2D g2) {
        int w = getWidth();
        if (headerImage != null) {
            int iw = 340, ih = 94;
            g2.drawImage(headerImage, (w - iw) / 2, 32, iw, ih, this);
        } else {
            g2.setFont(new Font("Arial", Font.BOLD, 62));
            g2.setColor(new Color(0, 0, 0, 100));
            FontMetrics fm = g2.getFontMetrics();
            String t = "PAC-NUT";
            int tx = (w - fm.stringWidth(t)) / 2;
            g2.drawString(t, tx+3, 103);
            g2.setColor(YELLOW);
            g2.drawString(t, tx, 100);
        }

        // Accent line under header
        g2.setColor(ACCENT);
        g2.setStroke(new BasicStroke(1.5f));
        int lineW = 320;
        g2.drawLine((w - lineW) / 2, 138, (w + lineW) / 2, 138);

        // Subtitle
        g2.setFont(new Font("Arial", Font.BOLD, 13));
        g2.setColor(ACCENT);
        FontMetrics fm = g2.getFontMetrics();
        String sub = "THE PSIMETALS VERSION OF THE POPULAR PAC-MAN ARCADE GAME";
        g2.drawString(sub, (w - fm.stringWidth(sub)) / 2, 158);
    }

    private void drawInstructionsPanel(Graphics2D g2) {
        int pw = 580, ph = 220, px = (getWidth() - pw) / 2, py = 178;

        // Shadow
        g2.setColor(new Color(0, 0, 0, 60));
        g2.fillRoundRect(px+4, py+4, pw, ph, 18, 18);

        // Panel
        g2.setColor(PANEL_BG);
        g2.fillRoundRect(px, py, pw, ph, 18, 18);
        g2.setColor(PANEL_EDGE);
        g2.setStroke(new BasicStroke(1.5f));
        g2.drawRoundRect(px, py, pw, ph, 18, 18);

        // Title
        g2.setFont(new Font("Arial", Font.BOLD, 13));
        g2.setColor(ACCENT);
        FontMetrics fm = g2.getFontMetrics();
        String title = "HOW  TO  PLAY";
        g2.drawString(title, px + (pw - fm.stringWidth(title)) / 2, py + 30);

        // Divider
        g2.setColor(PANEL_EDGE);
        g2.setStroke(new BasicStroke(1f));
        g2.drawLine(px+20, py+40, px+pw-20, py+40);

        // Rows: icon | description
        Object[][] rows = {
            {"\u2191\u2193\u2190\u2192", YELLOW,        "   Arrow keys to move Pac-Nut"},
            {"\u25CF",                   new Color(255,240,195), "   Collect all metal pellets to win"},
            {"\u26A0",                   new Color(240,80,80),   "   Avoid the nasty computer bugs"},
            {"\u2665",                   new Color(80,200,100),  "   You have 3 lives \u2014 use them wisely"}
        };

        int iy = py + 64;
        for (Object[] row : rows) {
            g2.setFont(new Font("Arial", Font.BOLD, 16));
            g2.setColor((Color) row[1]);
            g2.drawString((String) row[0], px + 28, iy);

            g2.setFont(new Font("Arial", Font.PLAIN, 14));
            g2.setColor(TEXT_MAIN);
            g2.drawString((String) row[2], px + 72, iy);
            iy += 38;
        }
    }

    private void drawFooter(Graphics2D g2) {
        g2.setFont(new Font("Arial", Font.PLAIN, 12));
        g2.setColor(TEXT_DIM);
        FontMetrics fm = g2.getFontMetrics();
        String f = "\u00A9 Pac-Nut \u2014 A PSI Metal Production";
        g2.drawString(f, (getWidth() - fm.stringWidth(f)) / 2, getHeight() - 8);
    }

    // ── Custom button ─────────────────────────────────────────────────────────

    private static class StyledButton extends JButton {
        private static final Color NORMAL = new Color(255, 220, 0);
        private static final Color HOVER  = new Color(255, 240, 80);
        private static final Color PRESS  = new Color(200, 160, 0);

        StyledButton(String text) {
            super(text);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setFont(new Font("Arial", Font.BOLD, 18));
            setForeground(new Color(15, 15, 30));
            setCursor(new Cursor(Cursor.HAND_CURSOR));
            setPreferredSize(new Dimension(220, 52));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            Color c = getModel().isPressed() ? PRESS : getModel().isRollover() ? HOVER : NORMAL;
            g2.setColor(c);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 26, 26);
            // Subtle inner highlight
            g2.setColor(new Color(255, 255, 255, 40));
            g2.fillRoundRect(3, 3, getWidth()-6, getHeight()/2, 20, 20);
            g2.dispose();
            super.paintComponent(g);
        }
    }
}
