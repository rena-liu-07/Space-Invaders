/* Space Invaders
 * Alien.java
 * Rena Liu
 * 
 * Controls the white invading aliens. 
 */
import java.awt.*;

public class Alien {
    // alien coordinates in pixels, which kind of alien (squid, crab, octopus), which frame its animation's on, width, and how many points it's worth
    private int x, y, type, frame, width, points;

    // if it needs to display dying picture instead, if alien doesn't exist and needs to be removed
    private boolean dying, remove; 

    // animation images
    private Image[] squid = {Util.loadImage("images/squid0.png"), Util.loadImage("images/squid1.png")};
    private Image[] crab = {Util.loadImage("images/crab0.png"), Util.loadImage("images/crab1.png")};
    private Image[] octopus = {Util.loadImage("images/octopus0.png"), Util.loadImage("images/octopus1.png")};
    private Image[][] images = {squid, crab, octopus};

    private Image alienDying = Util.loadImage("images/aliendying.png"); 
    private SoundEffect dyingSound = new SoundEffect("sound/invaderkilled.wav");

    public static final int SQUID = 0, CRAB = 1, OCTOPUS = 2; // different types of aliens
    public static final int HEIGHT = 25; // height for all aliens
    
    public Alien(int x, int y, int type) {
        this.x = x;
        this.y = y;
        this.type = type;
        // not dying, doesn't need to be removed
        dying = false; 
        remove = false;

        // setting width and how many points it's worth based on alien type
        if (type == SQUID) {
            width = 25;
            points = 30;
        }
        else if (type == CRAB) {
            width = 35;
            points = 20;
        }
        else if (type == OCTOPUS) {
            width = 37;
            points = 10;
        }
    }

    // return alien rectangle
    public Rectangle getRect() {
        return new Rectangle(x, y, width, HEIGHT);
    }

    // return x position
    public int getX() {
        return x;
    }

    // return y position
    public int getY() {
        return y;
    }

    // return alien width
    public int getWidth() {
        return width;
    }

    // return how many points alien is worth
    public int getPoints() {
        return points;
    }

    // returns if the alien needs to be removed or not (if the alien was hit, return true; if alien's alive, false)
    public boolean beingRemoved() {
        return remove;
    }

    // if alien's hit by player's bullet
    public void getHit() { 
        dyingSound.play(); // play dying sound effect
        dying = true; // signal to start displaying the dying image
        frame = 0; // start animation at 0
    }

    // displaying alien
    public void draw(Graphics g, int normalFrame) { // normalFrame: frame number that controls normal animation (when alien's alive)
        if (dying) { // if the alien's dying, display dying image for 5 frames, then remove alien
            if (frame < 5) { 
                g.drawImage(alienDying, x, y, null);
            }
            else {
                remove = true;
            }
            frame++; // increase frame each time
        }

        else { // if the alien's alive, alternate slowly between the appropriate 2 images (arms in and arms out)
           g.drawImage(images[type][normalFrame/20 % 2], x, y, null); 
        }
    }

    // moving the alien
    public void move(int direct, int speed) { // direct: left (-1) or right (1), speed: how many pixels to move in that direction
        x += direct * speed;
    }

    // shifting the alien down when they reach the edge of the screen
    public void moveDown() {
        y += 10;
    }
}
