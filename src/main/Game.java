package main;

import ui.GameFrame;

public class Game {
    public void start() {
        javax.swing.SwingUtilities.invokeLater(GameFrame::new);
    }
}
