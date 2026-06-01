import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.FloatControl;
import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;

public class SoundManager
{
    private HashMap<String, String[]> soundFiles;
    private HashMap<String, Float> volumeMap;
    private HashMap<String, ArrayList<Clip>> clipPool;
    private HashMap<String, String> bgmFiles;
    private HashMap<String, Float> bgmVolumeMap;
    private Clip currentBgm;
    private String currentBgmName;
    private boolean enabled;

    public SoundManager()
    {
        enabled = true;
        soundFiles = new HashMap<String, String[]>();
        volumeMap = new HashMap<String, Float>();
        clipPool = new HashMap<String, ArrayList<Clip>>();
        bgmFiles = new HashMap<String, String>();
        bgmVolumeMap = new HashMap<String, Float>();
        currentBgm = null;
        currentBgmName = "";

        soundFiles.put("drink", new String[] {"sounds/drink.wav"});
        soundFiles.put("key", new String[] {"sounds/key.wav"});
        soundFiles.put("shock", new String[] {"sounds/shock.wav"});
        soundFiles.put("heartbeat", new String[] {"sounds/heartbeat.wav"});
        soundFiles.put("footstep", new String[] {"sounds/footstep.wav"});
        soundFiles.put("sneak", new String[] {"sounds/footstep.wav"});
        soundFiles.put("whisper", new String[] {"sounds/whisper1.wav", "sounds/whisper2.wav"});
        soundFiles.put("click", new String[] {"sounds/click.wav"});
        soundFiles.put("sonar", new String[] {"sounds/sonar.wav"});
        soundFiles.put("pickup", new String[] {"sounds/pickup.wav"});
        soundFiles.put("beingHit", new String[] {"sounds/beingHit.wav"});
        soundFiles.put("flicker", new String[] {"sounds/flickerlight.wav", "sounds/flickeringlight.wav"});
        soundFiles.put("flashlightFlicker", new String[] {"sounds/flickerlight.wav", "sounds/flickeringlight.wav"});
        soundFiles.put("pull", new String[] {"sounds/pull.wav"});

        bgmFiles.put("menu", "bgm/menuBGM.wav");
        bgmFiles.put("game", "bgm/gameBGM.wav");
        bgmVolumeMap.put("menu", -12.0f); // V24: stronger main menu atmosphere
        bgmVolumeMap.put("game", -10.0f); // V21: clearly audible gameplay BGM, still below hit/sonar danger sounds

        volumeMap.put("drink", -5.0f); // V27: louder potion feedback
        volumeMap.put("key", -4.0f); // V27: louder key pickup feedback
        volumeMap.put("shock", -11.0f);
        volumeMap.put("heartbeat", -7.0f); // stronger heartbeat danger feedback
        volumeMap.put("footstep", -14.0f);
        volumeMap.put("sneak", -25.0f);
        volumeMap.put("whisper", -18.0f);
        volumeMap.put("click", -6.0f);
        volumeMap.put("sonar", 1.0f); // V27: very loud sonar pulse feedback
        volumeMap.put("pickup", -6.0f); // V27: louder general pickup feedback
        volumeMap.put("beingHit", -5.0f); // V27: stronger damage feedback
        volumeMap.put("flicker", -8.0f); // V22: louder broken-light flicker
        volumeMap.put("flashlightFlicker", -5.0f); // V22: close flashlight flicker is louder
        volumeMap.put("pull", 1.0f); // V27: dramatic electrical switch pull

        preloadAllSounds();
    }

    private void preloadAllSounds()
    {
        for (String soundName : soundFiles.keySet())
        {
            String[] choices = soundFiles.get(soundName);
            ArrayList<Clip> clips = new ArrayList<Clip>();
            for (String path : choices)
            {
                Clip clip = createClip(path, soundName);
                if (clip != null) clips.add(clip);
            }
            clipPool.put(soundName, clips);
        }
    }

    private Clip createClip(String path, String soundName)
    {
        File file = new File(path);
        if (!file.exists()) return null;
        try
        {
            Clip clip = AudioSystem.getClip();
            clip.open(AudioSystem.getAudioInputStream(file));
            float volume = volumeMap.containsKey(soundName) ? volumeMap.get(soundName) : -14.0f;
            setVolume(clip, volume);
            return clip;
        }
        catch (Exception e)
        {
            return null;
        }
    }

    public void play(String soundName)
    {
        if (!enabled || !soundFiles.containsKey(soundName)) return;
        try
        {
            Clip clip = getAvailableClip(soundName);
            if (clip == null) return;
            clip.stop();
            clip.setFramePosition(0);
            clip.start();
        }
        catch (Exception e)
        {
        }
    }

    public void loopBgm(String bgmName)
    {
        if (!enabled || !bgmFiles.containsKey(bgmName)) return;

        // If the correct BGM is already loaded, make sure it is still looping.
        // This extra check prevents the music from stopping after one playthrough on
        // systems where Java Clip looping can behave differently.
        if (currentBgm != null && bgmName.equals(currentBgmName))
        {
            if (!currentBgm.isRunning())
            {
                currentBgm.setFramePosition(0);
                currentBgm.loop(Clip.LOOP_CONTINUOUSLY);
                currentBgm.start();
            }
            return;
        }

        stopBgm();
        try
        {
            File file = new File(bgmFiles.get(bgmName));
            if (!file.exists()) return;
            currentBgm = AudioSystem.getClip();
            currentBgm.open(AudioSystem.getAudioInputStream(file));
            float volume = bgmVolumeMap.containsKey(bgmName) ? bgmVolumeMap.get(bgmName) : -22.0f;
            setVolume(currentBgm, volume);
            currentBgm.setFramePosition(0);
            currentBgm.loop(Clip.LOOP_CONTINUOUSLY);
            currentBgm.start();
            currentBgmName = bgmName;
        }
        catch (Exception e)
        {
            currentBgm = null;
            currentBgmName = "";
        }
    }

    public void stopBgm()
    {
        try
        {
            if (currentBgm != null)
            {
                currentBgm.stop();
                currentBgm.close();
            }
        }
        catch (Exception e)
        {
        }
        currentBgm = null;
        currentBgmName = "";
    }

    private Clip getAvailableClip(String soundName)
    {
        ArrayList<Clip> clips = clipPool.get(soundName);
        if (clips == null) return null;

        for (Clip c : clips)
        {
            if (!c.isRunning()) return c;
        }

        String[] choices = soundFiles.get(soundName);
        if (choices.length == 0) return null;
        String path = choices[(int)(Math.random() * choices.length)];
        Clip extra = createClip(path, soundName);
        if (extra != null)
        {
            clips.add(extra);
            return extra;
        }
        return null;
    }

    private void setVolume(Clip clip, float decibels)
    {
        try
        {
            FloatControl gain = (FloatControl)clip.getControl(FloatControl.Type.MASTER_GAIN);
            float min = gain.getMinimum();
            float max = gain.getMaximum();
            if (decibels < min) decibels = min;
            if (decibels > max) decibels = max;
            gain.setValue(decibels);
        }
        catch (Exception e)
        {
        }
    }
}
