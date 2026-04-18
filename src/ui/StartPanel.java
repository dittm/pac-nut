package ui;

import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.UIManager;
import javax.swing.plaf.FontUIResource;
import java.awt.GridBagLayout;
import java.awt.GridBagConstraints;
import java.awt.Insets;
import java.awt.Color;
import java.awt.Font;
import java.awt.event.ActionListener;
import javax.swing.ImageIcon;
import java.awt.Image;

public class StartPanel extends JPanel {
    public StartPanel(ActionListener startGameListener) {
        setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        ImageIcon headerIcon = new ImageIcon(getClass().getResource("/images/head.png"));
        Image scaledImage = headerIcon.getImage().getScaledInstance(330, 90, java.awt.Image.SCALE_SMOOTH);
        headerIcon = new ImageIcon(scaledImage);
        JLabel headerLabel = new JLabel(headerIcon);
        headerLabel.setHorizontalAlignment(JLabel.CENTER);
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 6;
        gbc.fill = GridBagConstraints.NONE;
        add(headerLabel, gbc);

        // Set modern font
        Font modernFont = new Font("SansSerif", Font.BOLD, 20);
        UIManager.put("Label.font", new FontUIResource(modernFont));
        UIManager.put("Button.font", new FontUIResource(modernFont));

        JLabel titleLabel = new JLabel("Play Pac-Nut: The PSI Metal Version of the Popular Pac-Man Arcade Game", JLabel.CENTER);
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setFont(modernFont);
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 2;
        add(titleLabel, gbc);

        JTextArea textArea = new JTextArea("Instructions:\n1. Use the arrow keys to move Pac-Nut\n2. Collect all the metal pellets to win\n3. Avoid the nasty computer bugs\n4. Press 'Start Game' to begin");
        textArea.setAlignmentX(JTextArea.CENTER_ALIGNMENT);
        textArea.setForeground(Color.WHITE);
        textArea.setBackground(Color.BLACK);
        textArea.setFont(new Font("SansSerif", Font.PLAIN, 15));
        textArea.setLineWrap(true);
        textArea.setWrapStyleWord(true);
        textArea.setEditable(false);
        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.BOTH;
        add(textArea, gbc);

        JButton startButton = new JButton("Start Game");
        startButton.setFocusPainted(false);
        startButton.setBackground(new Color(45, 45, 45));
        startButton.setForeground(Color.WHITE);
        startButton.setFont(new Font("SansSerif", Font.BOLD, 25));
        startButton.addActionListener(startGameListener);
        gbc.gridx = 0;
        gbc.gridy = 8;
        gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.NONE;
        add(startButton, gbc);

        setBackground(Color.BLACK);
    }
}