package ui;

import javax.swing.JPanel;
import java.awt.Graphics;
import java.awt.Color;
import java.awt.Image;
import java.io.IOException;
import javax.imageio.ImageIO;
import entities.PacNut;
import entities.Bug;
import entities.Pellet;
import entities.Board;
import utils.Constants;

public class GamePanel extends JPanel {
    private PacNut pacNut;
    private Bug[] bugs;
    private Board board;
    private Image pacNutImage;
    private Image redBugImage;
    private Image greenBugImage;
    private Image pinkBugImage;
    private Image blueBugImage;

    public GamePanel() {
        this.board = new Board();

        try {
            pacNutImage = ImageIO.read(getClass().getResource("/images/pacnut.png"));
        } catch (IOException e) {
            e.printStackTrace();
        }

        try {
            redBugImage = ImageIO.read(getClass().getResource("/images/redBug.png"));
        } catch (IOException e) {
            e.printStackTrace();
        }

        try {
            greenBugImage = ImageIO.read(getClass().getResource("/images/greenBug.png"));
        } catch (IOException e) {
            e.printStackTrace();
        }

        try {
            pinkBugImage = ImageIO.read(getClass().getResource("/images/pinkBug.png"));
        } catch (IOException e) {
            e.printStackTrace();
        }

        try {
            blueBugImage = ImageIO.read(getClass().getResource("/images/blueBug.png"));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        g.setColor(Color.BLACK);
        g.fillRect(0, 0, Constants.SCREEN_WIDTH, Constants.SCREEN_HEIGHT);

        char[][] layout = board.getLayout();
        Pellet[][] pellets = board.getPellets();

        for (int i = 0; i < layout.length; i++) {
            for (int j = 0; j < layout[i].length; j++) {
                if (layout[i][j] == '#') {
                    g.setColor(Color.BLUE);

                    // Determine the neighbors
                    boolean hasTopNeighbor = i > 0 && layout[i - 1][j] == '#';
                    boolean hasBottomNeighbor = i < layout.length - 1 && layout[i + 1][j] == '#';
                    boolean hasLeftNeighbor = j > 0 && layout[i][j - 1] == '#';
                    boolean hasRightNeighbor = j < layout[i].length - 1 && layout[i][j + 1] == '#';

                    // Draw the base rectangle (non-rounded walls)
                    if (!hasTopNeighbor) {
                        g.fillRect(
                            j * Constants.TILE_SIZE, 
                            i * Constants.TILE_SIZE, 
                            Constants.TILE_SIZE, 
                            2
                        );
                    }
                    if (!hasBottomNeighbor) {
                        g.fillRect(
                            j * Constants.TILE_SIZE, 
                            (i + 1) * Constants.TILE_SIZE - 2, 
                            Constants.TILE_SIZE, 
                            2
                        );
                    }
                    if (!hasLeftNeighbor) {
                        g.fillRect(
                            j * Constants.TILE_SIZE, 
                            i * Constants.TILE_SIZE, 
                            2, 
                            Constants.TILE_SIZE
                        );
                    }
                    if (!hasRightNeighbor) {
                        g.fillRect(
                            (j + 1) * Constants.TILE_SIZE - 2, 
                            i * Constants.TILE_SIZE, 
                            2, 
                            Constants.TILE_SIZE
                        );
                    }

                    // Draw the inner black rectangle to create the frame effect
                    g.setColor(Color.BLACK);
                    g.fillRect(
                        j * Constants.TILE_SIZE + 2, 
                        i * Constants.TILE_SIZE + 2, 
                        Constants.TILE_SIZE - 4, 
                        Constants.TILE_SIZE - 4
                    );

                    // Draw rounded corners selectively
                    int arcSize = Constants.TILE_SIZE;

                    // Top-left corner
                    if (!hasTopNeighbor && !hasLeftNeighbor) {
                        g.setColor(Color.BLACK);
                        g.fillRect(j * Constants.TILE_SIZE, i * Constants.TILE_SIZE, arcSize / 2, arcSize / 2);
                        g.setColor(Color.BLUE);
                        g.fillArc(
                            j * Constants.TILE_SIZE, 
                            i * Constants.TILE_SIZE, 
                            arcSize, 
                            arcSize, 
                            90, 
                            90
                        );
                    }

                    // Top-right corner
                    if (!hasTopNeighbor && !hasRightNeighbor) {
                        g.setColor(Color.BLACK);
                        g.fillRect((j + 1) * Constants.TILE_SIZE - arcSize / 2, i * Constants.TILE_SIZE, arcSize / 2, arcSize / 2);
                        g.setColor(Color.BLUE);
                        g.fillArc(
                            (j + 1) * Constants.TILE_SIZE - arcSize, 
                            i * Constants.TILE_SIZE, 
                            arcSize, 
                            arcSize, 
                            0, 
                            90
                        );
                    }

                    // Bottom-left corner
                    if (!hasBottomNeighbor && !hasLeftNeighbor) {
                        g.setColor(Color.BLACK);
                        g.fillRect(j * Constants.TILE_SIZE, (i + 1) * Constants.TILE_SIZE - arcSize / 2, arcSize / 2, arcSize / 2);
                        g.setColor(Color.BLUE);
                        g.fillArc(
                            j * Constants.TILE_SIZE, 
                            (i + 1) * Constants.TILE_SIZE - arcSize, 
                            arcSize, 
                            arcSize, 
                            180, 
                            90
                        );
                    }

                    // Bottom-right corner
                    if (!hasBottomNeighbor && !hasRightNeighbor) {
                        g.setColor(Color.BLACK);
                        g.fillRect((j + 1) * Constants.TILE_SIZE - arcSize / 2, (i + 1) * Constants.TILE_SIZE - arcSize / 2, arcSize / 2, arcSize / 2);
                        g.setColor(Color.BLUE);
                        g.fillArc(
                            (j + 1) * Constants.TILE_SIZE - arcSize, 
                            (i + 1) * Constants.TILE_SIZE - arcSize, 
                            arcSize, 
                            arcSize, 
                            270, 
                            90
                        );
                    }
                } else if (layout[i][j] == '.') {
                    if (!pellets[i][j].isEaten()) {
                        g.setColor(Color.WHITE);
                        int pelletX = j * Constants.TILE_SIZE + (Constants.TILE_SIZE - Constants.PELLET_SIZE) / 2;
                        int pelletY = i * Constants.TILE_SIZE + (Constants.TILE_SIZE - Constants.PELLET_SIZE) / 2;
                        g.fillOval(pelletX, pelletY, Constants.PELLET_SIZE, Constants.PELLET_SIZE);
                    }
                } else if (layout[i][j] == 't') {
                    g.setColor(Color.BLACK);
                    g.fillRect(j * Constants.TILE_SIZE, i * Constants.TILE_SIZE, Constants.TILE_SIZE, Constants.TILE_SIZE);
                } else if (layout[i][j] == 'P') {
                    if (pacNutImage != null) {
                        g.drawImage(pacNutImage, j * Constants.TILE_SIZE, i * Constants.TILE_SIZE, Constants.TILE_SIZE, Constants.TILE_SIZE, this);
                    } else {
                        g.setColor(Color.YELLOW);
                        g.fillOval(j * Constants.TILE_SIZE, i * Constants.TILE_SIZE, Constants.TILE_SIZE, Constants.TILE_SIZE);
                    }
                } else if (layout[i][j] == 'r') {
                    if (redBugImage != null) {
                        g.drawImage(redBugImage, j * Constants.TILE_SIZE, i * Constants.TILE_SIZE, Constants.TILE_SIZE, Constants.TILE_SIZE, this);
                    } else {
                        g.setColor(Color.RED);
                        g.fillOval(j * Constants.TILE_SIZE, i * Constants.TILE_SIZE, Constants.TILE_SIZE, Constants.TILE_SIZE);
                    }
                } else if (layout[i][j] == 'g') {
                    if (greenBugImage != null) {
                        g.drawImage(greenBugImage, j * Constants.TILE_SIZE, i * Constants.TILE_SIZE, Constants.TILE_SIZE, Constants.TILE_SIZE, this);
                    } else {
                        g.setColor(Color.GREEN);
                        g.fillOval(j * Constants.TILE_SIZE, i * Constants.TILE_SIZE, Constants.TILE_SIZE, Constants.TILE_SIZE);
                    }
                } else if (layout[i][j] == 'p') {
                    if (pinkBugImage != null) {
                        g.drawImage(pinkBugImage, j * Constants.TILE_SIZE, i * Constants.TILE_SIZE, Constants.TILE_SIZE, Constants.TILE_SIZE, this);
                    } else {
                        g.setColor(Color.PINK);
                        g.fillOval(j * Constants.TILE_SIZE, i * Constants.TILE_SIZE, Constants.TILE_SIZE, Constants.TILE_SIZE);
                    }
                } else if (layout[i][j] == 'b') {
                    if (blueBugImage != null) {
                        g.drawImage(blueBugImage, j * Constants.TILE_SIZE, i * Constants.TILE_SIZE, Constants.TILE_SIZE, Constants.TILE_SIZE, this);
                    } else {
                        g.setColor(Color.BLUE);
                        g.fillOval(j * Constants.TILE_SIZE, i * Constants.TILE_SIZE, Constants.TILE_SIZE, Constants.TILE_SIZE);
                    }
                }
            }
        }
    }
}