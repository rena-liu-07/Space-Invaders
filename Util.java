/* Space Invaders
 * Util.java
 * Rena Liu
 * 
 * Contains helper methods.
 */
import javax.swing.ImageIcon;
import java.awt.*;
import java.io.*;


public class Util {
    // getting random number between a and b
    public static int randint(int a, int b) {
        return (int) (Math.random() * (b - a + 1) + a);
    }

    // loading an image
    public static Image loadImage(String img){
		return new ImageIcon(img).getImage();
	}

    // getting points but with leading 0s if needed so that there's always 4 digits, and returned as a string 
    public static String displayInt(int points) {
        String score = "" + points;

        while (score.length() < 4) {
            score = "0" + score;
        }

        return score;
    }

    // loading fonts from a file
    public static Font loadFont(String name, int size){
		Font font=null;
    	try{
			File fntFile = new File(name);
    		font = Font.createFont(Font.TRUETYPE_FONT, fntFile).deriveFont((float)size);
    	}
    	catch(IOException ex){
    		System.out.println(ex);	
    	}
    	catch(FontFormatException ex){
    		System.out.println(ex);	
    	}
		return font;
    }
}
