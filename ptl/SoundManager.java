package ptl;

import javax.sound.sampled.*;
import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import engine.support.Vec2d;

/**
 * Manages all game audio including background music and positional sound effects
 */
public class SoundManager {

  private Map<String, String> soundPaths; // Map sound names to file paths
  private Clip backgroundMusic;
  private Vec2d listenerPosition; // Camera/viewport center

  public SoundManager() {
    this.soundPaths = new HashMap<>();
    this.listenerPosition = new Vec2d(960, 540); // Default viewport center
  }

  /**
   * Register a sound file path for later use
   */
  public void registerSound(String name, String filepath) {
    soundPaths.put(name, filepath);
    System.out.println("Registered sound: " + name + " -> " + filepath);
  }

  /**
   * Play background music on loop
   */
  public void playBackgroundMusic(String filepath) {
    try {
      // Stop existing background music if any
      if (backgroundMusic != null && backgroundMusic.isRunning()) {
        backgroundMusic.stop();
        backgroundMusic.close();
      }

      File musicFile = new File(filepath);
      AudioInputStream stream = AudioSystem.getAudioInputStream(musicFile);
      backgroundMusic = AudioSystem.getClip();
      backgroundMusic.open(stream);

      // Lower volume to 50%
      if (backgroundMusic.isControlSupported(FloatControl.Type.MASTER_GAIN)) {
        FloatControl volumeControl = (FloatControl) backgroundMusic.getControl(FloatControl.Type.MASTER_GAIN);
        float gainDB = (float) (Math.log10(0.1) * 20.0); // 0.5 = 50% volume
        volumeControl.setValue(gainDB);
      }

      backgroundMusic.loop(Clip.LOOP_CONTINUOUSLY);
      backgroundMusic.start();
      System.out.println("Playing background music: " + filepath);
    } catch (UnsupportedAudioFileException | IOException | LineUnavailableException e) {
      System.err.println("Failed to play background music: " + filepath);
      e.printStackTrace();
    }
  }

  /**
   * Stop background music
   */
  public void stopBackgroundMusic() {
    if (backgroundMusic != null && backgroundMusic.isRunning()) {
      backgroundMusic.stop();
    }
  }

  /**
   * Play a sound effect (non-positional)
   */
  public void playSound(String name) {
    String filepath = soundPaths.get(name);
    if (filepath == null) {
      System.err.println("Sound not registered: " + name);
      return;
    }

    try {
      File soundFile = new File(filepath);
      AudioInputStream stream = AudioSystem.getAudioInputStream(soundFile);
      Clip clip = AudioSystem.getClip();
      clip.open(stream);
      clip.start();

      // Clean up after playing
      clip.addLineListener(event -> {
        if (event.getType() == LineEvent.Type.STOP) {
          clip.close();
        }
      });

    } catch (UnsupportedAudioFileException | IOException | LineUnavailableException e) {
      System.err.println("Failed to play sound: " + name);
      e.printStackTrace();
    }
  }

  /**
   * Play a positional sound effect (stereo panning based on position)
   */
  public void playPositionalSound(String name, Vec2d soundPosition) {
    String filepath = soundPaths.get(name);
    if (filepath == null) {
      System.err.println("Sound not registered: " + name);
      return;
    }

    try {
      File soundFile = new File(filepath);
      AudioInputStream stream = AudioSystem.getAudioInputStream(soundFile);
      Clip clip = AudioSystem.getClip();
      clip.open(stream);

      // Apply stereo panning and volume attenuation
      applyPositionalAudio(clip, soundPosition);

      // Play the sound
      clip.start();

      // Clean up after playing
      clip.addLineListener(event -> {
        if (event.getType() == LineEvent.Type.STOP) {
          clip.close();
        }
      });

    } catch (UnsupportedAudioFileException | IOException | LineUnavailableException e) {
      System.err.println("Failed to play positional sound: " + name);
      e.printStackTrace();
    }
  }

  /**
   * Apply stereo panning based on sound position relative to listener
   */
  private void applyPositionalAudio(Clip clip, Vec2d soundPosition) {
    // Calculate horizontal distance from listener (viewport center)
    double dx = soundPosition.x - listenerPosition.x;

    // Normalize to [-1, 1] range
    // Max distance for full pan is ~960 pixels (half screen width)
    double maxDistance = 960.0;
    double pan = Math.max(-1.0, Math.min(1.0, dx / maxDistance));

    // Apply pan using FloatControl
    if (clip.isControlSupported(FloatControl.Type.PAN)) {
      FloatControl panControl = (FloatControl) clip.getControl(FloatControl.Type.PAN);
      panControl.setValue((float) pan);
    }

    // Apply volume attenuation based on distance
    double distance = soundPosition.dist(listenerPosition);
    double maxHearingDistance = 1500.0; // Max distance to hear sound
    double volumeAttenuation = 1.0 - Math.min(1.0, distance / maxHearingDistance);

    if (clip.isControlSupported(FloatControl.Type.MASTER_GAIN)) {
      FloatControl volumeControl = (FloatControl) clip.getControl(FloatControl.Type.MASTER_GAIN);
      // Convert linear attenuation to decibels (logarithmic scale)
      float gainDB = (float) (Math.log10(Math.max(0.01, volumeAttenuation)) * 20.0);
      float minGain = volumeControl.getMinimum();
      float maxGain = volumeControl.getMaximum();
      volumeControl.setValue(Math.max(minGain, Math.min(maxGain, gainDB)));
    }
  }

  /**
   * Update listener position (viewport center)
   */
  public void setListenerPosition(Vec2d position) {
    this.listenerPosition = position;
  }

  /**
   * Clean up all resources
   */
  public void cleanup() {
    if (backgroundMusic != null) {
      backgroundMusic.stop();
      backgroundMusic.close();
    }
  }
}