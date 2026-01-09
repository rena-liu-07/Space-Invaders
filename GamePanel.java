/* Space Invaders
 * GamePanel.java
 * Rena Liu
 * 
 * Controls main game. 
 */
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import javax.swing.*;
import java.awt.Image;

class GamePanel extends JPanel implements KeyListener, ActionListener, MouseListener {
	Timer timer;

	boolean []keys; // true for keys that are pressed
    ArrayList<Alien> aliens = new ArrayList<Alien>(); // all aliens on screen
    ArrayList<Bullet> alienBullets = new ArrayList<Bullet>(); // all bullets from aliens

    Player player; // player's ship
    Bullet playerBullet ; // bullet from player (can only shoot one at a time)
    Shield[] shields = new Shield[4]; // four shields that protect the player
    UFO ufo; 
    Image intro, playImage, topBar; 
    Font smallFont, largeFont;
    Rectangle playButton, restartButton;
    Color green = new Color(4, 255, 4); // neon green color
    SoundEffect bulletSound = new SoundEffect("sound/shoot.wav"); // sound effect for shooting
    SoundEffect ufoSound = new SoundEffect("sound/ufo.wav"); // sound effect for new ufo and ufo death
    
    String screen = "intro"; // start on the intro screen

    int lvl = 1; // game level, starts at level 1
    int highScore = 0, points = 0; // overall high score and current points
    int[] speeds = {0, 1, 3, 4}; // starting alien speed for each level (speed increases when u kill enough aliens)
    // alienDirect: direction aliens move in (left: -1, right: 1), frame: counter to control the alien's normal animation
    int alienDirect, frame; 
    
    static final int BORDER = 20, WIDTH = 900, HEIGHT = 700; // margin size, width and height of screen

	public GamePanel(){
		setPreferredSize(new Dimension(WIDTH, HEIGHT));

        // loading fonts, 2 different sizes
		smallFont = Util.loadFont("space-invaders-full-version.ttf", 25);
		largeFont = Util.loadFont("space-invaders-full-version.ttf", 65);

        intro = Util.loadImage("images/intro.jpg"); //intro screen background
        playImage = Util.loadImage("images/play.jpg"); // green "PLAY" displayed when mouse hovers over PLAY button
        topBar = Util.loadImage("images/bar.jpg"); // points and high score display
        
        playButton = new Rectangle(388, 185, 88, 25); // "PLAY" button to start game
        restartButton = new Rectangle(350, 350, 195, 25); // "RESTART?" button

        keys = new boolean[1000];
		timer = new Timer(20, this);
		timer.start();

		setFocusable(true);
		requestFocus();
		addKeyListener(this);
		addMouseListener(this);
	}

    /* checking if a new bullet needs to be made (if player fired) 
     * since there can only be one bullet at a time, needs to check if old bullet is still moving across the screen
     * bullet: player's old bullet
     */
    public boolean newBullet(boolean[] keys, Bullet bullet) { 
        // if bullet isn't moving across screen, splatter animation isn't displaying (when it hits top of screen), and player fired
        if (bullet.getOnScreen() == false && bullet.getReachedEnd() == false && keys[KeyEvent.VK_SPACE]) {
            return true;
        }

        return false;
    }

    // making aliens at the beginning of a level
    public ArrayList<Alien> makeAliens() {
        ArrayList<Alien> aliens = new ArrayList<Alien>();

        for (int i=0; i<5; i++) { // make 5 rows, 11 aliens in each row
            for (int j=0; j<11; j++) {
                if (i == 0) { // top row is all squids
                    aliens.add(new Alien(j*50 + BORDER + 12, 160, Alien.SQUID));
                }
                
                else if (i == 1 || i == 2) { // second and third row are crabs
                    aliens.add(new Alien(j*50 + BORDER + 5, 160 + i*50, Alien.CRAB));
                }
                
                else if (i == 3 || i == 4) { // last two rows are octopus
                    aliens.add(new Alien(j*50 + BORDER, 160 + i*50, Alien.OCTOPUS));
                }
            }
        }

        return aliens; // returns ArrayList of new aliens
    }

    // creating a level
    public void makeLevel(int lvl) { // lvl: current level that needs to be made
        player = new Player(); // create new ship for player
        playerBullet = new Bullet(); // create placeholder bullet for player, not fired yet
        ufo = new UFO(false); // create placeholder alien, not moving onto screen
        aliens = makeAliens(); 
        for (int i=0; i<4; i++) {
            shields[i] = new Shield(120 + i*190);
        } 
                  
        alienDirect = 1; // aliens start by moving left to right
        frame = 0; // animation counter starts at frame 0

        // points start at 0 for the first level, accumulate for the other levels
        if (lvl == 1) {
            points = 0;
        }
        
    }

    // move all components on the screen
	public void move(){ 
        player.move(keys); 
        playerBullet.move(); 
        ufo.move(); 
        moveAliens();

        checkPlayerBullet(); // check if player's bullet hit anything or reached the top of the screen
        
        // move every alien bullet and check if they hit something
        for (int b=alienBullets.size()-1; b>=0; b--) {
            Bullet bullet = alienBullets.get(b);
            bullet.move();
            checkAlienBullet(bullet);
        }

        // if a new bullet needs to be made for the player (player hit space and there isn't already a bullet)
        if (newBullet(keys, playerBullet)) {
            // create new bullet based on ships current coordinates
            playerBullet = new Bullet(player.getX() + Player.WIDTH/2, player.getY(), Bullet.PLAYER); 
            bulletSound.play(); // play firing sound effect
        }

        // loop through aliens and randomly choose alien to fire new bullet
        for (Alien alien : aliens) {
            if (Util.randint(1, 5000) == 1) { 
                alienBullets.add(new Bullet(alien.getX()+12, alien.getY()+25, Bullet.ALIEN));
            }
        }

        // if ufo isn't already on the screen, randomly have ufo move across the screen
        if (ufo.getStatus() == false && Util.randint(1, 200) == 1) {
            ufo = new UFO(true);
            ufoSound.play(); // play ufo entering sound effect
        }

        frame++; // increase frame each time
	}

    // moving and checking all the aliens
    public void moveAliens() {
        boolean edgeReached = false; // if the group has reached one edge of the screen
        int speed = speeds[lvl] + (55 - aliens.size()) / 20; // speed is starting speed, +1 for every 20 aliens killed 
        
        // move each alien, then check alien
        for (int i=aliens.size()-1; i>=0; i--) {
            Alien alien = aliens.get(i);  
            
            alien.move(alienDirect, speed);

            // if alien hit screen edge
            if (alien.getX() > WIDTH - BORDER - alien.getWidth() || alien.getX() < BORDER) {
                edgeReached = true;
            }

            // if alien successfully reached the player (reached the shields), game over
            if (alien.getY() + Alien.HEIGHT >= 580) {
                screen = "game over";
            }
            
            // remove alien if it needs to be removed (got hit)
            if (alien.beingRemoved()) {
                aliens.remove(alien);
            }
        }
        
        // if the group has reached the edge, change direction and move each alien down
        if (edgeReached) {
            alienDirect *= -1;
            for (Alien alien : aliens) {
                alien.moveDown();
            }
        }
    }

    // checks if player's bullet hit anything
    public void checkPlayerBullet() {
        if (playerBullet.getOnScreen()) { // if bullet was fired
            // if it hit an alien, add points to current total points, then the bullet is gone
            for (Alien alien : aliens) {
                if (playerBullet.getRect().intersects(alien.getRect())) {
                    alien.getHit();
                    points += alien.getPoints();
                    playerBullet.setOnScreen(false);
                    break;
                }
            }

            // if there's a ufo and bullet hit the ufo, add ufo points and then remove bullet
            if (ufo.getStatus()) {
                if (ufo.getRect().intersects(playerBullet.getRect())) {
                    ufo.getHit();
                    points += ufo.getPoints();
                    playerBullet.setOnScreen(false);
                }
            } 

            // if bullet hit a shield, check if bullet actually hit the green parts, and then remove bullet if it did
            for (Shield shield : shields) {
                if (shield.getRect().intersects(playerBullet.getRect())) {
                    if (shield.hit(playerBullet)) {
                        playerBullet.setOnScreen(false);
                    }
                } 
            }
        }
    }

    // checks if alien bullet hit anything
    public void checkAlienBullet(Bullet bullet) {
        // if it hit the player's ship, player loses a life, alien's bullet is used up
        if (bullet.getRect().intersects(player.getRect())) {
            alienBullets.remove(bullet);
            player.loseLife();
            // change screen to pause all other animations and movement to just animate the ship dying
            screen = "pause"; 
        }

        // if bullet goes off screen, remove bullet
        if (bullet.getY() > HEIGHT) {
            alienBullets.remove(bullet);
        }

        // if bullet hit a sheild and actually hit the green part, remove bullet
        for (Shield shield : shields) {
            if (shield.getRect().intersects(bullet.getRect())) {
                if (shield.hit(bullet)) {
                    alienBullets.remove(bullet);
                }
            }   
        }

        // if bullet hit the player's bullet, remove both bullets
        if (bullet.getRect().intersects(playerBullet.getRect())) {
            alienBullets.remove(bullet);
            playerBullet.setOnScreen(false);
        }
    }

    // updating highscore
    public int setHighScore() {
        return Math.max(highScore, points);
    }

	@Override
	public void actionPerformed(ActionEvent e){
		if (screen == "game") {
            move();  // move all components off the game

            if (aliens.size() == 0) { // if there's no more aliens left, player wins level
                if (lvl < 3) { // if there's more levels, move onto and make next level
                    lvl++;
                    makeLevel(lvl);
                    screen = "game"; // bring player to game
                }
                
                else { // if player reached the end
                    highScore = setHighScore(); // update high scores
                    screen = "end"; // bring player to end screen
                }
            }
        }	
        
        if (screen == "pause") { // when player's ship was hit and dying
            if (player.getStatus() == Player.ALIVE) { // if player recovers, return to game
                screen = "game";
            }
            
            if (player.getStatus() == Player.DEAD) { // if player died, go to game over screen
                screen = "game over";
            }
        }

        if (screen == "game over") { // if game over, update high score
            highScore = setHighScore();
        }

		repaint(); // update display
	}
	
	@Override
	public void	keyPressed(KeyEvent e){
		keys[e.getKeyCode()] = true;
	}

	@Override
	public void	keyReleased(KeyEvent e){
		keys[e.getKeyCode()] = false;
	}

	@Override
	public void	keyTyped(KeyEvent e){}

	@Override
	public void	mouseClicked(MouseEvent e){
        // if player clicks to start/restart game, bring player to level 1, make and start game
        if ((screen == "intro" && playButton.contains(e.getX(), e.getY())) || ((screen == "end" || screen == "game over") && restartButton.contains(e.getX(), e.getY()))) {
            lvl = 1;
            makeLevel(lvl);
            screen = "game";
        }
    }

	@Override
	public void	mouseEntered(MouseEvent e){}

	@Override
	public void	mouseExited(MouseEvent e){}
	
	@Override
	public void	mousePressed(MouseEvent e){}
	
	@Override
	public void	mouseReleased(MouseEvent e){}

	@Override
	public void paint(Graphics g){
        if (screen == "intro") {
            // display background
            g.setColor(Color.BLACK);
            g.fillRect(0,0, WIDTH, HEIGHT); // black background
            g.drawImage(intro, 110, 0, null); // background image

            // display the current points and the highscore
            g.setColor(Color.WHITE);
            g.setFont(smallFont);
            g.drawString(Util.displayInt(points), 255, 90);
            g.drawString(Util.displayInt(highScore), 500, 90);
            
            // if user hovers over "PLAY" button, draw green "PLAY" button
            if (hover(playButton)) {
                g.drawImage(playImage, 388, 185, null);
            }
        }

        if (screen == "game") {
            // display black background
            g.setColor(Color.BLACK);
            g.fillRect(0,0, WIDTH, HEIGHT);

            // display current points and high score
            g.drawImage(topBar, -50, 0, null);
            g.setColor(Color.WHITE);
            g.setFont(smallFont);
            g.drawString(Util.displayInt(points), 95, 90);
            g.drawString(Util.displayInt(highScore), 340, 90);

            // draw all components of the game (characters, bullets, shields, etc.)
            player.draw(g);
            player.drawHearts(g);
            playerBullet.draw(g);
            ufo.draw(g);

            for (Bullet bullet : alienBullets) {
                bullet.draw(g);
            }

            for (Shield shield : shields) {
                shield.draw(g);
            }

            for (Alien alien : aliens) {
                alien.draw(g, frame);
            }
        } 

        if (screen == "pause") { // when player is dying, everything is paused expected for the player's ship's animation
            player.draw(g);
        }

        if (screen == "game over") {
            // display black background
            g.setColor(Color.BLACK);
            g.fillRect(0,0, WIDTH, HEIGHT);

            // display text on the screen, restart button
            g.setColor(Color.WHITE);
            g.setFont(largeFont);
            g.drawString("GAME OVER", 150, 300);
            g.setFont(smallFont);
            g.drawString("RESTART?", 350, 375);

            // display current points and high score
            g.drawImage(topBar, 110, 50, null);
            g.setColor(Color.WHITE);
            g.setFont(smallFont);
            g.drawString(Util.displayInt(points), 255, 140);
            g.drawString(Util.displayInt(highScore), 500, 140);

            // turn "RESTART?" button green if mouse is hovered over it
            if (hover(restartButton)) {
                g.setFont(smallFont);
                g.setColor(green);
                g.drawString("RESTART?", 350, 375);
            }
        }

        if (screen == "end") {
            // display black background
            g.setColor(Color.BLACK);
            g.fillRect(0,0, WIDTH, HEIGHT);

            // display text on the screen, restart button
            g.setColor(Color.WHITE);
            g.setFont(largeFont);
            g.drawString("GAME COMPLETE", 35, 300);
            g.setFont(smallFont);
            g.drawString("REPLAY?", 350, 375);

            // display current points and high score
            g.drawImage(topBar, 110, 50, null);
            g.setColor(Color.WHITE);
            g.setFont(smallFont);
            g.drawString(Util.displayInt(points), 255, 140);
            g.drawString(Util.displayInt(highScore), 500, 140);

            // turn "RESTART?" button green if mouse is hovered over it
            if (hover(restartButton)) {
                g.setColor(green);
                g.setFont(smallFont);
                g.drawString("REPLAY?", 350, 375);
            }
        }
    } 

    // if mouse is hovering over a button
    public boolean hover(Rectangle button) {
        Point mouse = MouseInfo.getPointerInfo().getLocation();
		Point offset = getLocationOnScreen();

        // get location of mouse in the window
		int mx = mouse.x-offset.x;
		int my = mouse.y-offset.y;

        // if mouse is on button, return true
        if (button.contains(mx, my)) {
            return true;
        }
        return false;
    } 
}