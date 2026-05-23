import javax.imageio.ImageIO;
import java.awt.Graphics;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

public class Player {

    private int x;
    private int y;
    private int width = 70;
    private int height = 95;

    private double velX = 0;
    private double velY = 0;

    private final double gravity = 0.70;
    private final double moveSpeed = 4.0;
    private final double jumpStrength = -13.5;

    private boolean onGround = false;
    private boolean facingRight = true;
    private boolean moving = false;

    private BufferedImage idleImage;
    private BufferedImage walkImage;
    private BufferedImage jumpImage;
    private BufferedImage sitImage;
    private BufferedImage currentImage;

    public Player(int x, int y, CharacterData data) {
        this.x = x;
        this.y = y;
        loadImages(data);
        currentImage = idleImage;
    }

    private void loadImages(CharacterData data) {
        idleImage = loadAndScale(data.getIdlePath(), width, height);
        walkImage = loadAndScale(data.getWalkPath(), width, height);
        jumpImage = loadAndScale(data.getJumpPath(), width, height);
        sitImage = loadAndScale(data.getSitPath(), width, height);

        if (idleImage == null)
            idleImage = createFallback();
        if (walkImage == null)
            walkImage = idleImage;
        if (jumpImage == null)
            jumpImage = idleImage;
        if (sitImage == null)
            sitImage = idleImage;
    }

    private BufferedImage loadAndScale(String path, int targetW, int targetH) {
        try {
            BufferedImage img = ImageIO.read(new File(path));
            if (img == null)
                return null;

            BufferedImage out = new BufferedImage(targetW, targetH, BufferedImage.TYPE_INT_ARGB);
            java.awt.Graphics2D g2d = out.createGraphics();
            g2d.setRenderingHint(
                    java.awt.RenderingHints.KEY_INTERPOLATION,
                    java.awt.RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            g2d.drawImage(img, 0, 0, targetW, targetH, null);
            g2d.dispose();

            return out;
        } catch (IOException e) {
            System.out.println("Erro ao carregar imagem: " + path);
            return null;
        }
    }

    private BufferedImage createFallback() {
        BufferedImage img = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        java.awt.Graphics2D g2d = img.createGraphics();
        g2d.setColor(java.awt.Color.RED);
        g2d.fillRect(0, 0, width, height);
        g2d.dispose();
        return img;
    }

    public void update(boolean left, boolean right, boolean jump) {
        moving = false;

        if (left) {
            velX = -moveSpeed;
            facingRight = false;
            moving = true;
        } else if (right) {
            velX = moveSpeed;
            facingRight = true;
            moving = true;
        } else {
            velX = 0;
        }

        if (jump && onGround) {
            velY = jumpStrength;
            onGround = false;
        }

        velY += gravity;

        x += velX;
        y += velY;

        if (!onGround) {
            currentImage = jumpImage;
        } else if (moving) {
            currentImage = walkImage;
        } else {
            currentImage = idleImage;
        }
    }

    public void draw(Graphics g) {
        if (facingRight) {
            g.drawImage(currentImage, x, y, null);
        } else {
            g.drawImage(currentImage, x + width, y, -width, height, null);
        }
    }

    public Rectangle getBounds() {
        return new Rectangle(x + 12, y + 8, width - 24, height - 8);
    }

    public Rectangle getFeetBounds() {
        return new Rectangle(x + 14, y + height - 8, width - 28, 10);
    }

    public void landOn(int platformY) {
        y = platformY - height;
        velY = 0;
        onGround = true;
    }

    public void setOnGround(boolean value) {
        onGround = value;
    }

    public void resetPosition(int startX, int startY) {
        x = startX;
        y = startY;
        velX = 0;
        velY = 0;
        onGround = false;
        currentImage = idleImage;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public double getVelY() {
        return velY;
    }
}