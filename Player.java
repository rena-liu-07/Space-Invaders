/* Space Invaders
 * Player.java
 * Rena Liu
 * 
 * Controls the player's ship.
 */
import java.awt.*;
import java.awt.event.*;

public class Player {
    // player's coordinates, how many lives player has left, what frame the animation is on
    private int x, y, lives, frame;
    // if the player's alive, dying (display animation), or dead (end game)
    private int status;

    private Image ship = Util.loadImage("images/cannon.png");  // ship image
    private Image life = Util.loadImage("images/biggercannon.png"); // image for player's lives
    // animation for player getting hit
    private Image[] playerDying = {Util.loadImage("images/dying0.png"), Util.loadImage("images/dying1.png")}; 
    private SoundEffect dyingSound = new SoundEffect("sound/explosion.wav");

    public static final int WIDTH = 40, HEIGHT = 25; // player ship's width and height
    public static final int ALIVE = 0, DEAD = 1, DYING = 2; // three options for 'status'

    public Player() {
        x = (GamePanel.WIDTH/2)-(WIDTH/2); // start in middle of the screen
        y = 650;
        lives = 3; // start with 3 lives
        status = ALIVE;
    }

    // returns player's ship rectangle
    public Rectangle getRect() {
        return new Rectangle(x, y, WIDTH, HEIGHT);
    }

    // returns x position
    public int getX() {
        return x;
    }

    // returns y position
    public int getY() {
        return y;
    }

    // returns state of ship (ALIVE, DYING, or DEAD)
    public int getStatus() {
        return status;
    }
    
    // if player is hit by alien bullet
    public void loseLife() {
        dyingSound.play(); // play dying sound effect
        lives--; // subtract a life
        status = DYING; // change to dying to start animation
        frame = 0; 
    }

    // displaying the ship
    public void draw(Graphics g) {
        if (status == ALIVE) { // draw normal ship
            g.drawImage(ship, x, y, null);
        }

        if (status == DYING) { // display ship dying animation for 20 frames
            if (frame < 20) {
                 //          alternate between 2 images
                g.drawImage(playerDying[frame/10%2], x-3, y-3, null); 
            }
            else { // after 20 frames, if player has more lives, player goes back to normal, otherwise player dies
                if (lives > 0) {
                    status = ALIVE;
                }
                else {
                    status = DEAD;
                }
            }

            frame++; // increase frame each time
        }
    } 

    // displaying lives player has left in top right corner of the screen
    public void drawHearts(Graphics g) {
        for (int i=0; i<lives; i++) {
            g.drawImage(life, 585+i*80, 35, null);
        }
    }

    // moving players ship
    public void move(boolean[] keys){
        if (status == ALIVE) { // if the player is alive, user presses arrow keys, and ship is within bounds, move left or right
            if (keys[KeyEvent.VK_RIGHT] && x < GamePanel.WIDTH - GamePanel.BORDER - WIDTH) {
                x += 10;
            }

            if (keys[KeyEvent.VK_LEFT] && x > GamePanel.BORDER) {
                x -= 10;
            }
        }
        
    }
    
}
