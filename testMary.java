import marytts.LocalMaryInterface;
import marytts.MaryInterface;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import java.io.File;

public class testMary {
    public static void main(String[] args) throws Exception {
        System.setProperty("mary.base", new File("marytts").getAbsolutePath());
        System.setProperty("mary.log", "console");

        MaryInterface marytts = new LocalMaryInterface();
        Clip clip = AudioSystem.getClip();
        clip.open(marytts.generateAudio("Hello world"));
        clip.start();

        System.out.println("MaryTTS initialized successfully!");
    }
}