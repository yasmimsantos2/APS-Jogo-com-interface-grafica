import javax.swing.JFrame;

public class GameWindow extends JFrame {

    private CharacterData selectedCharacter;

    public GameWindow() {
        setTitle("JOGO APS");
        setSize(1280, 720);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        setContentPane(new StartScreen(this));
    }

    public void changeToCharacterSelect() {
        setContentPane(new CharacterSelectScreen(this));
        revalidate();
        repaint();
    }

    public void startGame(CharacterData character) {
        this.selectedCharacter = character;
        setContentPane(new GameScreen(this, selectedCharacter));
        revalidate();
        repaint();
    }

    public CharacterData getSelectedCharacter() {
        return selectedCharacter;
    }
}