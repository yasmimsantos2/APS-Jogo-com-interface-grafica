import javax.imageio.ImageIO;
import java.awt.Graphics;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

public class Trash {

    private int x;
    private int y;
    private int width = 42;
    private int height = 42;

    private int speed;
    private int minX;
    private int maxX;

    private BufferedImage image;

    public Trash(int x, int y, int speed, int minX, int maxX, String imagePath) {
        this.x = x;
        this.y = y;
        this.speed = speed;
        this.minX = minX;
        this.maxX = maxX;

        loadImage(imagePath);
    }

    private void loadImage(String path) {
        try {
            BufferedImage original = ImageIO.read(new File(path));
            image = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
            java.awt.Graphics2D g2d = image.createGraphics();
            g2d.drawImage(original, 0, 0, width, height, null);
            g2d.dispose();
        } catch (IOException e) {
            image = null;
            System.out.println("Erro ao carregar lixo: " + path);
        }
    }

    public void update() {
        x += speed;

        if (x <= minX || x + width >= maxX) {
            speed *= -1;
        }
    }

    public void draw(Graphics g) {
        if (image != null) {
            g.drawImage(image, x, y, null);
        } else {
            g.setColor(java.awt.Color.RED);
            g.fillRect(x, y, width, height);
        }
    }

    public Rectangle getBounds() {
        return new Rectangle(x + 4, y + 4, width - 8, height - 8);
    }
}