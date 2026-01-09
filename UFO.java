/* Space Invaders
 * UFO.java
 * Rena Liu
 * 
 * Controls the red UFO that appears randomly at the top of the screen.
 */
import java.awt.*;

public class UFO {
    // ufo coordinates, points that ufo is worth (randomized), animation frame
    private int x, y, points, frame;

    // if the ufo is moving across the screen or not, if the ufo was hit or not
    private boolean onScreen, dying;

    private Image ufoImage = Util.loadImage("images/ufo.png");
    private SoundEffect ufoSound = new SoundEffect("sound/ufo.wav");

    private int[] pointOptions = {50, 100, 150, 200, 300}; // options for how many points it can be worth
    public static final int WIDTH = 57, HEIGHT = 25, SPEED = 3; // ufo width, height, and speed it moves at

    public UFO(boolean o) {
        x = -WIDTH; // start ufo off screen so it can move onto screen smoothly
        y = 125;
        points = pointOptions[Util.randint(0, 4)]; // assign it a random value
        onScreen = o; // can start as moving or not
        dying = false;  // starts as not hit
    }

    // returns ufo rectangle
    public Rectangle getRect() {
        return new Rectangle(x, y, WIDTH, HEIGHT);
    }

    // returns ufo's point value
    public int getPoints() {
        return points;
    }

    // returns x position
    public int getX() {
        return x;
    }

    // returns y position
    public int getY() {
        return y;
    }

    // returns if ufo is moving across screen or not
    public boolean getStatus() {
        return onScreen;
    }

    // sets if ufo is moving or not
    public void setStatus(boolean o) {
        onScreen = o;
    }

    // if the ufo is hit by player bullet
    public void getHit() {
        ufoSound.play(); // play sound effect
        onScreen = false; // ufo is gone
        dying = true; // signal start of animation, start animation at frame 0
        frame = 0;
    }

    // moving ufo across screen
    public void move() {
        if (onScreen) {
            x += SPEED; 
            
            if (x >= GamePanel.WIDTH) { // if ufo reaches other end of screen, ufo is gone
                onScreen = false;
            }
        }
    }

    // displaying ufo
    public void draw(Graphics g) {
        if (onScreen) { // displaying normal ufo at coordinates
            g.drawImage(ufoImage, x, y, null);
        }

        if (dying) { // if ufo is hit, display how many points it's worth for 15 frames at its coordinates
            if (frame < 15) {
                g.drawString("" + points, x, y+25);
                frame++; // increase frame each time
            }
            else { // after 15 frames ufo is gone 
                onScreen = false;
            }
        }
    }
}
