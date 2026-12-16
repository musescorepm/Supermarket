import javax.sound.sampled.*;
import java.io.File;
import java.io.IOException;

public class Music {
    private Clip music;

    public Music(String f) {
        try {
            File file = new File(f);
            AudioInputStream audio = AudioSystem.getAudioInputStream(file);
            music = AudioSystem.getClip();
            music.open(audio);
        } catch (UnsupportedAudioFileException | LineUnavailableException | IOException e) {
            System.out.println(e);
        }
    }

    public void loop() {
        music.loop(Clip.LOOP_CONTINUOUSLY);
    }

    public void stop() {
        music.stop();
    }

    public void start() {
        music.setFramePosition(0);
        music.start();
    }
}
