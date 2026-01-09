/* Space Invaders
 * SoundEffect.java
 * 
 * Controls all sound effects in this game.
 */
import javax.sound.sampled.Clip;
import java.io.*;
import javax.sound.sampled.AudioSystem;

public class SoundEffect {
    private Clip clip; 

    public SoundEffect(String file) {
        setClip(file);
    }

    public void setClip(String filename){
        try {
            File file = new File(filename);
            clip = AudioSystem.getClip();
            clip.open(AudioSystem.getAudioInputStream(file));
        } 
        catch(Exception e) { 
            System.out.println("ERROR"); 
        }
    }

    public void play() {
        clip.setFramePosition(0);
        clip.start();
    }

    public void stop() {
        clip.stop();
    }
}
