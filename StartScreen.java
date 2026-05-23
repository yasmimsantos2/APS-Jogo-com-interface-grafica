import javax.imageio.ImageIO;
import javax.swing.AbstractAction;
import javax.swing.ActionMap;
import javax.swing.InputMap;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.JRootPane;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Dimension;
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
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

public class StartScreen extends JPanel {

    private final GameWindow window;

    private BufferedImage[] images;
    private int currentIndex = 0;
    private int nextIndex = 1;

    private float fadeAlpha = 0f;
    private boolean transitioning = false;
    private boolean enterPressed = false;

    private float currentZoom = 1.0f;
    private float nextZoom = 1.0f;

    private Timer slideshowTimer;
    private Timer transitionTimer;
    private Timer zoomTimer;
    private Timer blinkTimer;

    private boolean showPressEnter = true;

    private static final int IMAGE_DURATION = 3000;

    // Introdução do jogo
    private final String[] introLines = {
            "A cidade cresceu rápido, mas junto com o progresso vieram o lixo e a poluição.",
            "Agora, para seguir em frente, a personagem precisa saltar pelas barras",
            "e desviar dos resíduos que tomaram conta do caminho.",
            "No caos urbano, sobreviver também é entender o valor do meio ambiente."
    };

    public StartScreen(GameWindow window) {
        this.window = window;

        setPreferredSize(new Dimension(1280, 720));
        setBackground(Color.BLACK);

        loadScenarioImages();
        setupTimers();

        SwingUtilities.invokeLater(this::installKeyBindings);
    }

    private void installKeyBindings() {
        JRootPane root = window.getRootPane();

        InputMap inputMap = root.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
        ActionMap actionMap = root.getActionMap();

        inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, 0, false), "goToCharacterSelect");

        actionMap.put("goToCharacterSelect", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (enterPressed)
                    return;
                enterPressed = true;

                if (slideshowTimer != null)
                    slideshowTimer.stop();
                if (transitionTimer != null)
                    transitionTimer.stop();
                if (zoomTimer != null)
                    zoomTimer.stop();
                if (blinkTimer != null)
                    blinkTimer.stop();

                window.changeToCharacterSelect();
            }
        });
    }

    private void setupTimers() {
        transitionTimer = new Timer(35, e -> {
            fadeAlpha += 0.02f;
            nextZoom += 0.0012f;

            if (fadeAlpha >= 1f) {
                fadeAlpha = 1f;
                currentIndex = nextIndex;
                currentZoom = nextZoom;
                transitioning = false;
                ((Timer) e.getSource()).stop();
            }

            repaint();
        });

        slideshowTimer = new Timer(IMAGE_DURATION, e -> {
            if (images.length > 1 && !transitioning) {
                transitioning = true;
                fadeAlpha = 0f;
                nextIndex = (currentIndex + 1) % images.length;
                nextZoom = 1.0f;
                transitionTimer.start();
            }
        });

        zoomTimer = new Timer(35, e -> {
            currentZoom += 0.0005f;
            repaint();
        });

        blinkTimer = new Timer(500, e -> {
            showPressEnter = !showPressEnter;
            repaint();
        });

        slideshowTimer.start();
        zoomTimer.start();
        blinkTimer.start();
    }

    private void loadScenarioImages() {
        File folder = new File("IMG/Cenarios");

        if (!folder.exists() || !folder.isDirectory()) {
            images = new BufferedImage[] { createFallbackImage("Pasta IMG/Cenarios não encontrada") };
            return;
        }

        File[] files = folder.listFiles((dir, name) -> {
            String lower = name.toLowerCase();
            return lower.endsWith(".png") || lower.endsWith(".jpg") || lower.endsWith(".jpeg");
        });

        if (files == null || files.length == 0) {
            images = new BufferedImage[] { createFallbackImage("Nenhuma imagem encontrada em IMG/Cenarios") };
            return;
        }

        Arrays.sort(files, Comparator.comparing(File::getName));

        List<BufferedImage> loadedImages = new ArrayList<>();

        for (File file : files) {
            try {
                BufferedImage img = ImageIO.read(file);
                if (img != null) {
                    loadedImages.add(img);
                    System.out.println("Imagem carregada: " + file.getPath());
                }
            } catch (IOException e) {
                System.out.println("Erro ao carregar: " + file.getPath());
            }
        }

        if (loadedImages.isEmpty()) {
            images = new BufferedImage[] { createFallbackImage("Erro ao carregar imagens") };
        } else {
            images = loadedImages.toArray(new BufferedImage[0]);
        }
    }

    private BufferedImage createFallbackImage(String text) {
        BufferedImage img = new BufferedImage(1280, 720, BufferedImage.TYPE_INT_RGB);
        Graphics2D g2d = img.createGraphics();

        g2d.setColor(Color.BLACK);
        g2d.fillRect(0, 0, 1280, 720);

        g2d.setColor(Color.WHITE);
        g2d.setFont(new Font("Arial", Font.BOLD, 30));
        FontMetrics fm = g2d.getFontMetrics();

        int x = (1280 - fm.stringWidth(text)) / 2;
        int y = 360;

        g2d.drawString(text, x, y);
        g2d.dispose();

        return img;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        Graphics2D g2d = (Graphics2D) g.create();
        g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);

        if (images != null && images.length > 0) {
            drawZoomedImage(g2d, images[currentIndex], currentZoom, 1f);

            if (transitioning) {
                drawZoomedImage(g2d, images[nextIndex], nextZoom, fadeAlpha);
            }
        }

        g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.45f));
        g2d.setColor(Color.BLACK);
        g2d.fillRect(0, 0, getWidth(), getHeight());

        g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.55f));
        g2d.fillRect(0, 0, getWidth(), 95);
        g2d.fillRect(0, getHeight() - 125, getWidth(), 125);

        g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1f));

        // Título
        g2d.setColor(Color.WHITE);
        g2d.setFont(new Font("Arial", Font.BOLD, 72));
        drawCenteredString(g2d, "SP", getWidth(), getHeight() / 2 - 90);

        // Subtítulo
        g2d.setFont(new Font("Arial", Font.PLAIN, 24));
        g2d.setColor(new Color(220, 220, 220));
        drawCenteredString(g2d, "Suba, desvie e sobreviva", getWidth(), getHeight() / 2 - 40);

        // Introdução narrativa
        g2d.setFont(new Font("Arial", Font.PLAIN, 20));
        g2d.setColor(new Color(235, 235, 235));

        int startY = getHeight() / 2 + 20;
        for (int i = 0; i < introLines.length; i++) {
            drawCenteredString(g2d, introLines[i], getWidth(), startY + (i * 30));
        }

        // Texto piscar ENTER
        if (showPressEnter) {
            g2d.setFont(new Font("Arial", Font.BOLD, 24));
            g2d.setColor(new Color(255, 220, 120));
            drawCenteredString(g2d, "PRESSIONE ENTER", getWidth(), getHeight() - 70);
        }

        g2d.dispose();
    }

    private void drawZoomedImage(Graphics2D g2d, BufferedImage img, float zoom, float alpha) {
        int panelW = getWidth();
        int panelH = getHeight();

        double imgAspect = (double) img.getWidth() / img.getHeight();
        double panelAspect = (double) panelW / panelH;

        int baseW;
        int baseH;

        if (imgAspect > panelAspect) {
            baseH = panelH;
            baseW = (int) (baseH * imgAspect);
        } else {
            baseW = panelW;
            baseH = (int) (baseW / imgAspect);
        }

        int drawW = (int) (baseW * zoom);
        int drawH = (int) (baseH * zoom);

        int drawX = (panelW - drawW) / 2;
        int drawY = (panelH - drawH) / 2;

        g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
        Image scaled = img.getScaledInstance(drawW, drawH, Image.SCALE_SMOOTH);
        g2d.drawImage(scaled, drawX, drawY, null);
    }

    private void drawCenteredString(Graphics2D g2d, String text, int width, int y) {
        FontMetrics metrics = g2d.getFontMetrics(g2d.getFont());
        int x = (width - metrics.stringWidth(text)) / 2;
        g2d.drawString(text, x, y);
    }
}