import javax.imageio.ImageIO;
import javax.swing.JPanel;
import javax.swing.Timer;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class GameScreen extends JPanel {

    private final GameWindow window;
    private final CharacterData selectedCharacter;
    private final Player player;

    private BufferedImage originalBackground;
    private BufferedImage scaledBackground;

    private final List<Platform> platforms = new ArrayList<>();
    private final List<Trash> trashes = new ArrayList<>();

    private boolean leftPressed = false;
    private boolean rightPressed = false;
    private boolean jumpPressed = false;

    private boolean won = false;

    private int currentLevel = 1;
    private Rectangle goal = new Rectangle(1090, 60, 80, 80);

    private int spawnX = 80;
    private int spawnY = 560;

    public GameScreen(GameWindow window, CharacterData selectedCharacter) {
        this.window = window;
        this.selectedCharacter = selectedCharacter;

        setFocusable(true);
        setBackground(Color.BLACK);

        loadLevel(currentLevel);

        player = new Player(spawnX, spawnY, selectedCharacter);

        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                switch (e.getKeyCode()) {
                    case KeyEvent.VK_A:
                    case KeyEvent.VK_LEFT:
                        leftPressed = true;
                        break;
                    case KeyEvent.VK_D:
                    case KeyEvent.VK_RIGHT:
                        rightPressed = true;
                        break;
                    case KeyEvent.VK_SPACE:
                    case KeyEvent.VK_W:
                    case KeyEvent.VK_UP:
                        jumpPressed = true;
                        break;
                    case KeyEvent.VK_R:
                        resetCurrentLevel();
                        break;
                    case KeyEvent.VK_ENTER:
                        if (won) {
                            window.changeToCharacterSelect();
                        }
                        break;
                }
            }

            @Override
            public void keyReleased(KeyEvent e) {
                switch (e.getKeyCode()) {
                    case KeyEvent.VK_A:
                    case KeyEvent.VK_LEFT:
                        leftPressed = false;
                        break;
                    case KeyEvent.VK_D:
                    case KeyEvent.VK_RIGHT:
                        rightPressed = false;
                        break;
                    case KeyEvent.VK_SPACE:
                    case KeyEvent.VK_W:
                    case KeyEvent.VK_UP:
                        jumpPressed = false;
                        break;
                }
            }
        });

        Timer timer = new Timer(16, e -> {
            updateGame();
            repaint();
        });
        timer.start();
    }

    private void loadLevel(int level) {
        loadBackground(level);
        createLevel(level);
    }

    private void loadBackground(int level) {
        String path;

        switch (level) {
            case 1:
                path = "IMG/Cenarios/Inicio.jpeg";
                break;
            case 2:
                path = "IMG/Cenarios/Meio.jpeg";
                break;
            case 3:
                path = "IMG/Cenarios/Final.jpeg";
                break;
            default:
                path = "IMG/Cenarios/Inicio.jpeg";
        }

        try {
            originalBackground = ImageIO.read(new File(path));
            scaledBackground = new BufferedImage(1280, 720, BufferedImage.TYPE_INT_RGB);

            Graphics2D g2d = scaledBackground.createGraphics();
            g2d.setRenderingHint(
                    RenderingHints.KEY_INTERPOLATION,
                    RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            g2d.drawImage(originalBackground, 0, 0, 1280, 720, null);
            g2d.dispose();

            System.out.println("Cenário carregado: " + path);
        } catch (IOException e) {
            originalBackground = null;
            scaledBackground = null;
            System.out.println("Erro ao carregar cenário: " + path);
        }
    }

    private void createLevel(int level) {
        platforms.clear();
        trashes.clear();

        if (level == 1) {
            // spawn mais seguro
            spawnX = 90;
            spawnY = 555;

            // barras mais próximas e mais fáceis
            platforms.add(new Platform(40, 650, 320, 12));

            platforms.add(new Platform(300, 600, 220, 12));
            platforms.add(new Platform(540, 550, 220, 12));
            platforms.add(new Platform(780, 500, 220, 12));
            platforms.add(new Platform(980, 450, 180, 12));

            platforms.add(new Platform(760, 390, 180, 12));
            platforms.add(new Platform(540, 330, 180, 12));
            platforms.add(new Platform(320, 270, 180, 12));

            platforms.add(new Platform(540, 200, 180, 12));
            platforms.add(new Platform(820, 140, 180, 12));

            goal = new Rectangle(1080, 70, 80, 80);

            // menos lixos e mais lentos
            trashes.add(new Trash(600, 508, 1, 560, 740, "IMG/Lixo.png"));
            trashes.add(new Trash(1010, 408, 1, 990, 1140, "IMG/Lixo2.png"));
        }

        if (level == 2) {
            spawnX = 70;
            spawnY = 560;

            platforms.add(new Platform(30, 650, 260, 12));
            platforms.add(new Platform(340, 600, 200, 12));
            platforms.add(new Platform(610, 540, 220, 12));
            platforms.add(new Platform(930, 480, 220, 12));

            platforms.add(new Platform(760, 390, 180, 12));
            platforms.add(new Platform(470, 320, 180, 12));
            platforms.add(new Platform(180, 260, 180, 12));

            platforms.add(new Platform(430, 180, 180, 12));
            platforms.add(new Platform(760, 120, 220, 12));

            goal = new Rectangle(1040, 55, 80, 80);

            trashes.add(new Trash(390, 558, 3, 350, 520, "IMG/Lixo2.png"));
            trashes.add(new Trash(680, 498, 2, 630, 810, "IMG/Lixo3.png"));
            trashes.add(new Trash(980, 438, 2, 940, 1140, "IMG/Lixo4.png"));
            trashes.add(new Trash(510, 278, 3, 480, 630, "IMG/Lixo.png"));
            trashes.add(new Trash(790, 78, 2, 770, 960, "IMG/Lixo2.png"));
        }

        if (level == 3) {
            spawnX = 80;
            spawnY = 560;

            platforms.add(new Platform(40, 650, 260, 12));
            platforms.add(new Platform(350, 590, 180, 12));
            platforms.add(new Platform(580, 530, 180, 12));
            platforms.add(new Platform(840, 470, 180, 12));
            platforms.add(new Platform(1010, 400, 150, 12));

            platforms.add(new Platform(760, 310, 180, 12));
            platforms.add(new Platform(500, 250, 180, 12));
            platforms.add(new Platform(220, 190, 180, 12));

            platforms.add(new Platform(470, 120, 180, 12));
            platforms.add(new Platform(780, 70, 180, 12));

            goal = new Rectangle(1040, 20, 90, 70);

            trashes.add(new Trash(410, 548, 3, 360, 510, "IMG/Lixo.png"));
            trashes.add(new Trash(620, 488, 3, 590, 740, "IMG/Lixo2.png"));
            trashes.add(new Trash(880, 428, 3, 850, 1000, "IMG/Lixo3.png"));
            trashes.add(new Trash(780, 268, 2, 770, 920, "IMG/Lixo4.png"));
            trashes.add(new Trash(250, 148, 3, 230, 390, "IMG/Lixo2.png"));
        }
    }

    private void updateGame() {
        if (won)
            return;

        player.update(leftPressed, rightPressed, jumpPressed);

        for (Trash trash : trashes) {
            trash.update();
        }

        player.setOnGround(false);
        Rectangle feet = player.getFeetBounds();

        for (Platform platform : platforms) {
            Rectangle platformRect = platform.getBounds();

            if (feet.intersects(platformRect) && player.getVelY() >= 0) {
                player.landOn(platform.getY());
                break;
            }
        }

        for (Trash trash : trashes) {
            if (player.getBounds().intersects(trash.getBounds())) {
                resetCurrentLevel();
                return;
            }
        }

        if (player.getX() < 0) {
            player.resetPosition(0, player.getY());
        }

        if (player.getX() > 1210) {
            player.resetPosition(1210, player.getY());
        }

        if (player.getY() > 760) {
            resetCurrentLevel();
            return;
        }

        if (player.getBounds().intersects(goal)) {
            nextLevel();
        }
    }

    private void nextLevel() {
        if (currentLevel < 3) {
            currentLevel++;
            loadLevel(currentLevel);
            player.resetPosition(spawnX, spawnY);
        } else {
            won = true;
        }
    }

    private void resetCurrentLevel() {
        player.resetPosition(spawnX, spawnY);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        requestFocusInWindow();

        Graphics2D g2d = (Graphics2D) g.create();
        g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);

        if (scaledBackground != null) {
            g2d.drawImage(scaledBackground, 0, 0, null);
        } else {
            g2d.setColor(new Color(40, 40, 40));
            g2d.fillRect(0, 0, getWidth(), getHeight());
        }

        g2d.setColor(new Color(0, 0, 0, 30));
        g2d.fillRect(0, 0, getWidth(), getHeight());

        for (Platform platform : platforms) {
            drawIronBar(g2d, platform);
        }

        g2d.setColor(Color.GREEN);
        g2d.fillRect(goal.x, goal.y, goal.width, goal.height);
        g2d.setColor(Color.WHITE);
        g2d.setFont(new Font("Arial", Font.BOLD, 18));
        g2d.drawString("TOPO", goal.x + 12, goal.y + 40);

        for (Trash trash : trashes) {
            trash.draw(g2d);
        }

        player.draw(g2d);

        g2d.setColor(Color.WHITE);
        g2d.setFont(new Font("Arial", Font.BOLD, 18));
        g2d.drawString("Personagem: " + selectedCharacter.getName(), 20, 30);
        g2d.drawString("Fase: " + currentLevel + "/3", 20, 55);
        g2d.drawString("A/D mover | SPACE pular | R reiniciar", 20, 80);

        if (won) {
            g2d.setColor(new Color(0, 0, 0, 190));
            g2d.fillRect(0, 0, getWidth(), getHeight());

            g2d.setColor(Color.WHITE);
            g2d.setFont(new Font("Arial", Font.BOLD, 54));
            drawCenteredString(g2d, "VOCÊ ZEROU O JOGO!", getWidth(), getHeight() / 2 - 20);

            g2d.setFont(new Font("Arial", Font.PLAIN, 24));
            drawCenteredString(g2d, "Pressione ENTER para voltar", getWidth(), getHeight() / 2 + 28);
        }

        g2d.dispose();
    }

    private void drawIronBar(Graphics2D g2d, Platform platform) {
        int x = platform.getX();
        int y = platform.getY();
        int w = platform.getWidth();
        int h = platform.getHeight();

        g2d.setColor(new Color(85, 95, 110));
        g2d.fillRect(x, y, w, h);

        g2d.setColor(new Color(145, 155, 170));
        g2d.drawRect(x, y, w, h);

        g2d.setColor(new Color(180, 190, 205));
        g2d.drawLine(x, y + 2, x + w, y + 2);

        g2d.setColor(new Color(110, 120, 135));
        for (int i = x + 20; i < x + w - 10; i += 30) {
            g2d.drawLine(i, y, i + 6, y + h);
        }
    }

    private void drawCenteredString(Graphics2D g2d, String text, int width, int y) {
        java.awt.FontMetrics metrics = g2d.getFontMetrics(g2d.getFont());
        int x = (width - metrics.stringWidth(text)) / 2;
        g2d.drawString(text, x, y);
    }
}