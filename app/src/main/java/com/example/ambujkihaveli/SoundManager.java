package com.example.ambujkihaveli;

import android.content.Context;
import android.media.AudioFormat;
import android.media.AudioManager;
import android.media.AudioTrack;
import android.os.Build;
import android.os.VibrationEffect;
import android.os.Vibrator;

/**
 * SoundManager.java - Handles sound effects and haptic (vibration) feedback.
 *
 * FEATURES:
 *   1. Ambient background drone: A low-frequency hum generated procedurally
 *      using AudioTrack (no external audio files needed).
 *   2. Jump scare vibration: Short sharp vibration patterns for scary moments.
 *   3. Sound toggle: Player can turn ambient sound on/off.
 *
 * TECHNICAL NOTES:
 *   - The ambient sound is a programmatically generated sine wave
 *     (low A note at 55 Hz with a dissonant overtone).
 *   - This runs on a background thread to avoid blocking the UI.
 *   - Vibration uses the Vibrator system service (requires VIBRATE permission).
 *   - For API 26+ (Android 8.0+), VibrationEffect is used for richer haptics.
 */
public class SoundManager {

    private Context context;
    private Vibrator vibrator;
    private boolean soundEnabled;

    // Audio playback members
    private AudioTrack ambientTrack;
    private Thread ambientThread;
    private volatile boolean ambientPlaying; // volatile for thread safety

    // Audio configuration constants
    private static final int SAMPLE_RATE = 44100;       // CD quality sample rate
    private static final float FREQUENCY = 55.0f;       // Low A note = creepy drone
    private static final float VOLUME = 0.12f;           // Keep it subtle/quiet

    /**
     * Creates a new SoundManager.
     *
     * @param context The Activity context (needed for Vibrator service)
     */
    public SoundManager(Context context) {
        this.context = context;
        this.vibrator = (Vibrator) context.getSystemService(Context.VIBRATOR_SERVICE);
        this.soundEnabled = false;  // Sound starts OFF by default
        this.ambientPlaying = false;
    }

    /**
     * Toggle the ambient sound on/off.
     *
     * @return true if sound is now ON, false if OFF
     */
    public boolean toggleSound() {
        soundEnabled = !soundEnabled;
        if (soundEnabled) {
            startAmbientSound();
        } else {
            stopAmbientSound();
        }
        return soundEnabled;
    }

    /**
     * Check if sound is currently enabled.
     */
    public boolean isSoundEnabled() {
        return soundEnabled;
    }

    /**
     * Start the ambient background drone.
     *
     * HOW IT WORKS:
     * 1. Calculate the minimum audio buffer size
     * 2. Create an AudioTrack in streaming mode
     * 3. On a background thread, continuously generate sine wave samples
     * 4. Write samples to AudioTrack in a loop
     *
     * The sine wave uses frequency 55 Hz (low A) with a dissonant overtone
     * at 1.5x the frequency, creating an eerie, unsettling drone.
     */
    @SuppressWarnings("deprecation")
    private void startAmbientSound() {
        if (ambientPlaying) return; // Already playing
        ambientPlaying = true;

        ambientThread = new Thread(() -> {
            try {
                // Calculate the minimum buffer size for our audio format
                int bufferSize = AudioTrack.getMinBufferSize(
                        SAMPLE_RATE,
                        AudioFormat.CHANNEL_OUT_MONO,
                        AudioFormat.ENCODING_PCM_16BIT
                );

                // Create AudioTrack for streaming audio output
                ambientTrack = new AudioTrack(
                        AudioManager.STREAM_MUSIC,
                        SAMPLE_RATE,
                        AudioFormat.CHANNEL_OUT_MONO,
                        AudioFormat.ENCODING_PCM_16BIT,
                        bufferSize,
                        AudioTrack.MODE_STREAM
                );

                // Buffer to hold generated audio samples
                short[] buffer = new short[bufferSize / 2];
                float angle = 0;
                float increment = (float) (2.0 * Math.PI * FREQUENCY / SAMPLE_RATE);

                ambientTrack.play();

                // Continuously generate and write audio samples
                while (ambientPlaying) {
                    for (int i = 0; i < buffer.length; i++) {
                        // Primary sine wave (55 Hz low drone)
                        float sample = (float) Math.sin(angle) * VOLUME;
                        // Add dissonant overtone (82.5 Hz) for eeriness
                        sample += (float) Math.sin(angle * 1.5f) * VOLUME * 0.3f;
                        // Add very subtle high whisper (220 Hz)
                        sample += (float) Math.sin(angle * 4.0f) * VOLUME * 0.05f;
                        // Convert to 16-bit PCM sample
                        buffer[i] = (short) (sample * Short.MAX_VALUE);
                        angle += increment;
                        // Prevent floating point overflow
                        if (angle > 2 * Math.PI) angle -= (float) (2 * Math.PI);
                    }
                    // Write the buffer to the AudioTrack
                    if (ambientPlaying) {
                        ambientTrack.write(buffer, 0, buffer.length);
                    }
                }

                // Clean up when stopped
                ambientTrack.stop();
                ambientTrack.release();
            } catch (Exception e) {
                // Sound is optional — if it fails, the game continues without it
                e.printStackTrace();
            }
        });
        ambientThread.setDaemon(true); // Thread dies when app closes
        ambientThread.start();
    }

    /**
     * Stop the ambient background sound.
     */
    private void stopAmbientSound() {
        ambientPlaying = false;
        if (ambientThread != null) {
            ambientThread.interrupt();
            ambientThread = null;
        }
    }

    /**
     * Trigger a jump scare vibration effect.
     *
     * Creates a dramatic vibration pattern:
     *   - Short burst (100ms) → pause → longer burst (200ms) → pause → short burst
     *
     * This pattern mimics a heartbeat/shock effect.
     */
    @SuppressWarnings("deprecation")
    public void triggerJumpScare() {
        if (vibrator == null || !vibrator.hasVibrator()) return;

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            // Android 8.0+: Use VibrationEffect for precise control
            // Pattern: delay, vibrate, delay, vibrate, delay, vibrate
            long[] pattern = {0, 100, 80, 250, 60, 150};
            int[] amplitudes = {0, 255, 0, 200, 0, 180};
            vibrator.vibrate(VibrationEffect.createWaveform(pattern, amplitudes, -1));
        } else {
            // Older Android: Simple vibration pattern
            long[] pattern = {0, 100, 80, 250, 60, 150};
            vibrator.vibrate(pattern, -1);
        }
    }

    /**
     * Release all resources. Call this in Activity's onDestroy().
     */
    public void release() {
        stopAmbientSound();
    }
}
