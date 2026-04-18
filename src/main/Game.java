package main;

import ui.GameFrame;

public class Game {
    private boolean running = true;

    public void start() {
        initialize();
        while (running) {
            try {
                Thread.sleep(16);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
    }

    private void initialize() {
        new GameFrame();
        System.out.println("Game initialized");
    }
}