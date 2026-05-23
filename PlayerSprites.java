import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import javax.imageio.ImageIO;

public class PlayerSprites {

    public BufferedImage idle;
    public BufferedImage walk;
    public BufferedImage sit;

    public PlayerSprites(CharacterData data) {
        try {
            idle = ImageIO.read(new File(data.getIdlePath()));
            walk = ImageIO.read(new File(data.getWalkPath()));
            sit = ImageIO.read(new File(data.getSitPath()));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}