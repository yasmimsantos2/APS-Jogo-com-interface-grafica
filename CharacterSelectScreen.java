import javax.imageio.ImageIO;
import javax.swing.AbstractAction;
import javax.swing.ActionMap;
import javax.swing.InputMap;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.JRootPane;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

public class CharacterSelectScreen extends JPanel {

    private final GameWindow window;

    private BufferedImage background;
    private CharacterData[] characters;
    private BufferedImage[] previewImages;

    private int selectedIndex = 0;
    private boolean confirmed = false;

    public CharacterSelectScreen(GameWindow window) {
        this.window = window;

        loadAssets();
        SwingUtilities.invokeLater(this::installKeyBindings);
    }

    private void installKeyBindings() {
        JRootPane root = window.getRootPane();

        InputMap inputMap = root.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
        ActionMap actionMap = root.getActionMap();

        inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_LEFT, 0, false), "char_left");
        inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_A, 0, false), "char_left");
        inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_RIGHT, 0, false), "char_right");
        inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_D, 0, false), "char_right");
        inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, 0, false), "char_confirm");

        actionMap.put("char_left", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (confirmed)
                    return;
                selectedIndex--;
                if (selectedIndex < 0)
                    selectedIndex = characters.length - 1;
                repaint();
            }
        });

        actionMap.put("char_right", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (confirmed)
                    return;
                selectedIndex++;
                if (selectedIndex >= characters.length)
                    selectedIndex = 0;
                repaint();
            }
        });

        actionMap.put("char_confirm", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (confirmed)
                    return;
                confirmed = true;
                window.startGame(characters[selectedIndex]);
            }
        });
    }

    private void loadAssets() {
        try {
            background = ImageIO.read(new File("IMG/Lixo.png"));
        } catch (IOException e) {
            background = null;
        }

        characters = new CharacterData[] {
                new CharacterData(
                        "Personagem 1",
                        "IMG/Personagem 1 Idle.png",
                        "IMG/Personagem 1 Walk.png",
                        "IMG/Personagem 1 Jump.png",
                        "IMG/Personagem 1 Sit.png"),
                new CharacterData(
                        "Personagem 2",
                        "IMG/Personagem 2 idle.png",
                        "IMG/Personagem 2 walk.png",
                        "IMG/Personagem 2 Jump.png",
                        "IMG/Personagem 2 sit.png")
        };

        previewImages = new BufferedImage[characters.length];

        for (int i = 0; i < characters.length; i++) {
            try {
                previewImages[i] = ImageIO.read(new File(characters[i].getIdlePath()));
                System.out.println("Preview carregado: " + characters[i].getIdlePath());
            } catch (IOException e) {
                previewImages[i] = null;
                System.out.println("Erro ao carregar preview: " + characters[i].getIdlePath());
            }
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        Graphics2D g2d = (Graphics2D) g.create();
        g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);

        if (background != null) {
            g2d.drawImage(background.getScaledInstance(getWidth(), getHeight(), Image.SCALE_SMOOTH), 0, 0, null);
        } else {
            g2d.setColor(Color.BLACK);
            g2d.fillRect(0, 0, getWidth(), getHeight());
        }

        g2d.setColor(new Color(0, 0, 0, 170));
        g2d.fillRect(0, 0, getWidth(), getHeight());

        g2d.setColor(Color.WHITE);
        g2d.setFont(new Font("Arial", Font.BOLD, 48));
        drawCenteredString(g2d, "ESCOLHA SEU PERSONAGEM", getWidth(), 80);

        int centerY = getHeight() / 2;
        int cardWidth = 220;
        int cardHeight = 300;
        int spacing = 80;

        int totalWidth = (previewImages.length * cardWidth) + ((previewImages.length - 1) * spacing);
        int startX = (getWidth() - totalWidth) / 2;

        for (int i = 0; i < previewImages.length; i++) {
            int x = startX + i * (cardWidth + spacing);
            int y = centerY - cardHeight / 2;

            if (i == selectedIndex) {
                g2d.setColor(new Color(255, 215, 0));
                g2d.setStroke(new BasicStroke(5));
                g2d.drawRoundRect(x - 10, y - 10, cardWidth + 20, cardHeight + 20, 20, 20);
            }

            g2d.setColor(new Color(255, 255, 255, 25));
            g2d.fillRoundRect(x, y, cardWidth, cardHeight, 20, 20);

            if (previewImages[i] != null) {
                g2d.drawImage(
                        previewImages[i].getScaledInstance(140, 180, Image.SCALE_SMOOTH),
                        x + 40,
                        y + 40,
                        null);
            }

            g2d.setColor(Color.WHITE);
            g2d.setFont(new Font("Arial", Font.BOLD, 22));
            drawCenteredStringAt(g2d, characters[i].getName(), x + cardWidth / 2, y + cardHeight + 35);
        }

        g2d.setFont(new Font("Arial", Font.PLAIN, 22));
        g2d.setColor(new Color(230, 230, 230));
        drawCenteredString(g2d, "Use A/D ou ←/→ para escolher e ENTER para confirmar", getWidth(), getHeight() - 60);

        g2d.dispose();
    }

    private void drawCenteredString(Graphics2D g2d, String text, int width, int y) {
        FontMetrics metrics = g2d.getFontMetrics(g2d.getFont());
        int x = (width - metrics.stringWidth(text)) / 2;
        g2d.drawString(text, x, y);
    }

    private void drawCenteredStringAt(Graphics2D g2d, String text, int centerX, int y) {
        FontMetrics metrics = g2d.getFontMetrics(g2d.getFont());
        int x = centerX - metrics.stringWidth(text) / 2;
        g2d.drawString(text, x, y);
    }
}