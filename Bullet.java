/* Space Invaders
 * Bullet.java
 * Rena Liu
 * 
 * Controls both the player's bullets and the alien's bullets.
 */
import java.awt.*;

public class Bullet {
    // bullet's coordinates in pixels, whether it's the alien's or player's bullet, bullet's speed
    private int x, y, type, speed;
    private int frame; // how many frames the image has been displayed for (only for player's bullet, when it hits the top of the screen)

    // if the bullet is fired and hasn't hit anything
    private boolean onScreen;
    // if the bullet has reached the top of the screen and the splatter image is being displayed (only for player's bullets)
    private boolean reachedEnd;
    
    private Image alienBullet = Util.loadImage("images/bullet.png");
    private Image hitEndImage = Util.loadImage("images/hitend.png"); // splatter image for when player's bullet reaches the top of the screen

    public static final int WIDTH = 5, HEIGHT = 8; // bullet width and height
    public static final int PLAYER = 0, ALIEN = 1; // two types of bullets
    
    // creating a placeholder bullet, not actually a bullet that's being fired
    public Bullet() {
        onScreen = false; // bullet is not fired, not moving
    }

    // creating bullet that's being fired
    public Bullet(int x, int y, int type) {
        this.x = x;
        this.y = y;
        this.type = type;
        
        onScreen = true; // new bullet is created when player or alien fires, so onScreen is true by default

        if (type == PLAYER) {
            speed = 15; // setting bullet speed 
            reachedEnd = false; // player's bullet starts at bottom, hasn't reached end
        }
        else { // setting alien bullet speed
            speed = 10;
        }
    }

    // returns bullet rectangle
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

    // returns ALIEN or PLAYER
    public int getType() {
        return type;
    }
    
    // returns true if bullet is fired and hasn't hit anything
    public boolean getOnScreen() {
        return onScreen;
    }

    // returns whether it reached the top of the screen or not
    public boolean getReachedEnd() {
        return reachedEnd;
    }

    // change onScreen to given boolean
    public void setOnScreen(boolean s) { 
        onScreen = s;
    }

    // displaying bullet
    public void draw(Graphics g) {
        if (type == PLAYER) { 
            if (onScreen) { // if player's bullet is fired, draw white rectangle for bullet
                g.setColor(Color.WHITE);
                g.fillRect(x, y, WIDTH, HEIGHT);
            }

            if (reachedEnd) { // if player's bullet reached the top of the screen, display the splatter image for 5 frames, then stop displaying entirely
                if (frame < 5) {
                    g.drawImage(hitEndImage, x-10, y, null);
                }
                else {
                    reachedEnd = false; // 
                }
                frame++; // increase frame each time
            }
        }
        else if (type == ALIEN) { // if alien bullet is fired, display alien bullet image at given coordinates
            g.drawImage(alienBullet, x, y, null);
        }
    }

    // moving the bullet
    public void move() {
        if (onScreen) { // if bullets are fired and haven't hit anything
            if (type == PLAYER) { // for player bullets, move up (decrease y position)
                y -= speed;
                if (y <= 100) { // if bullet has reached the top of the screen 
                    reachedEnd = true; // start splatter animation
                    onScreen = false; // bullet itself is no longer onScreen
                    frame = 0; // start animation frame at 0
                }
            }
            else { // for alien bullets, move down (increase y position)
                y += speed;
            }
        }  
    }
    
}
