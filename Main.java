/* Space Invaders
 * Main.java
 * Rena Liu
 */
import javax.swing.*;

public class Main extends JFrame {
    GamePanel game = new GamePanel();

    public Main() {
		super("Space Invaders");
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		add(game);
		pack(); 
		setVisible(true);
    }    
    public static void main(String[] arguments) {
		new Main();		
    }

}