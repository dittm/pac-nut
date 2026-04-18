package ui;

import javax.swing.JFrame;
import javax.swing.JPanel;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import utils.Constants;

public class GameFrame extends JFrame {
    private CardLayout cardLayout;
    private JPanel mainPanel;
    private GamePanel gamePanel;

    public GameFrame() {
        setTitle("Pac-Nut");
        setSize(Constants.SCREEN_WIDTH, Constants.SCREEN_HEIGHT);
        setBackground(Color.BLACK);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);

        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);

        StartPanel startPanel = new StartPanel(new StartGameListener());
        gamePanel = new GamePanel();

        mainPanel.add(startPanel, "StartPanel");
        mainPanel.add(gamePanel, "GamePanel");

        add(mainPanel);
        setLocationRelativeTo(null);
        setVisible(true);
    }

    private class StartGameListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            cardLayout.show(mainPanel, "GamePanel");
            gamePanel.startGame();
        }
    }
}
