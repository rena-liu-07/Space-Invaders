/* Space Invaders
 * Shield.java
 * Rena Liu
 * 
 * Controls the green shields that protect the player from alien bullets.
 */
import java.awt.*;
import java.awt.image.BufferedImage;

public class Shield {
    // shield coordinates
    private int x, y;
    
    private Image shieldImage = Util.loadImage("images/blockade.png"); // orignal shield image
    // buffered image so image can be changed when hit by a bullet
    BufferedImage shield  = new BufferedImage(WIDTH, HEIGHT, BufferedImage.TYPE_INT_ARGB); 
    Graphics s = shield.getGraphics();

    Rectangle rect; // shield rectangle
     
    // color code for black, ship width and height
    public static final int BLACK = 0xFF000000, WIDTH = 80, HEIGHT = 42;

    public Shield(int x) {
        // setting position of the shield
        this.x = x;
        this.y = 580;
        s.drawImage(shieldImage, 0, 0, null); // displaying the new shield
        // creating shield rectangle
        rect = new Rectangle(x, y, WIDTH, HEIGHT);
    }

    // returns shield rectangle
    public Rectangle getRect() {
        return rect;
    }

    // if a bullet hit the shield
    public boolean hit(Bullet bullet) {
        boolean didHit = false; // if the bullet actually hit a part of the shield that's green

        // x and y position in the buffered image
        int xx = bullet.getX() - x; 
        int yy = bullet.getY() - y;

        // for each pixel within 3 pixels of the bullet
        for (int i=-3; i<=Bullet.WIDTH+3; i++) {
            for (int j=-3; j<=Bullet.HEIGHT+3; j++) {
                // if it's in the shield rectangle and is green
                if (rect.contains(bullet.getX()+i, bullet.getY()+j)) { 
                    if (shield.getRGB(xx+i, yy+j) != BLACK) {
                        shield.setRGB(xx+i, yy+j, BLACK);
                        didHit = true; // change to black and set to true to signal that the bullet actually hit something
                    } 
                }
            }
        }

        return didHit;
    }

    // displaying the shield
    public void draw(Graphics g) {
        g.drawImage(shield, x, y, null);
    }
}
  