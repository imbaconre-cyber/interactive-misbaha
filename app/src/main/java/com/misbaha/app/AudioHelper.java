package com.misbaha.app;

import android.content.Context;
import android.media.AudioAttributes;
import android.media.SoundPool;

import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.Random;

/** Plays a soft bead "click" and a completion chime, synthesized at runtime. */
public class AudioHelper {
    private static final int SAMPLE_RATE = 44100;

    private final SoundPool soundPool;
    private int clickSoundId = 0;
    private int milestoneSoundId = 0;

    public AudioHelper(Context context) {
        AudioAttributes attrs = new AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build();
        soundPool = new SoundPool.Builder()
                .setMaxStreams(5)
                .setAudioAttributes(attrs)
                .build();

        try {
            File dir = new File(context.getCacheDir(), "sfx");
            //noinspection ResultOfMethodCallIgnored
            dir.mkdirs();
            File click = new File(dir, "bead_click.wav");
            File chime = new File(dir, "milestone.wav");
            writeWav(click, synthClick(), SAMPLE_RATE);
            writeWav(chime, synthChime(), SAMPLE_RATE);
            clickSoundId = soundPool.load(click.getAbsolutePath(), 1);
            milestoneSoundId = soundPool.load(chime.getAbsolutePath(), 1);
        } catch (Exception e) {
            clickSoundId = 0;
            milestoneSoundId = 0;
        }
    }

    private float[] synthClick() {
        // short wooden "clack": noise burst + resonant body, fast decay
        int n = (int) (SAMPLE_RATE * 0.055f);
        float[] out = new float[n];
        Random rnd = new Random(7);
        float prev = 0f;
        for (int i = 0; i < n; i++) {
            float t = i / (float) SAMPLE_RATE;
            float env = (float) Math.exp(-t * 95f);
            float noise = (rnd.nextFloat() * 2f - 1f);
            float body = 0.55f * (float) Math.sin(2 * Math.PI * 1450 * t)
                    + 0.30f * (float) Math.sin(2 * Math.PI * 920 * t + 0.4);
            float v = env * (0.55f * noise + body);
            // slight smoothing
            float s = v + 0.15f * prev; prev = v;
            out[i] = clamp(s * 0.9f);
        }
        // tiny fade-in to avoid click
        int fade = 24;
        for (int i = 0; i < fade && i < n; i++) out[i] *= i / (float) fade;
        return out;
    }

    private float[] synthChime() {
        // warm two-note chime with shimmer
        int n = (int) (SAMPLE_RATE * 0.55f);
        float[] out = new float[n];
        float[] freqs = {880f, 1320f, 1760f, 2640f};
        float[] amps = {1.0f, 0.5f, 0.3f, 0.15f};
        for (int i = 0; i < n; i++) {
            float t = i / (float) SAMPLE_RATE;
            float env = (float) Math.exp(-t * 4.5f);
            float v = 0f;
            for (int k = 0; k < freqs.length; k++) {
                v += amps[k] * (float) Math.sin(2 * Math.PI * freqs[k] * t + k * 0.3);
            }
            float shimmer = 0.06f * (float) Math.sin(2 * Math.PI * 6 * t);
            out[i] = clamp(env * v * 0.28f * (1f + shimmer));
        }
        int fade = 200;
        for (int i = 0; i < fade && i < n; i++) out[i] *= i / (float) fade;
        return out;
    }

    private float clamp(float v) { return Math.max(-1f, Math.min(1f, v)); }

    private void writeWav(File file, float[] samples, int sampleRate) throws IOException {
        int dataLen = samples.length * 2;
        ByteBuffer buf = ByteBuffer.allocate(44 + dataLen).order(ByteOrder.LITTLE_ENDIAN);
        buf.put("RIFF".getBytes("US-ASCII"));
        buf.putInt(36 + dataLen);
        buf.put("WAVE".getBytes("US-ASCII"));
        buf.put("fmt ".getBytes("US-ASCII"));
        buf.putInt(16);
        buf.putShort((short) 1); // PCM
        buf.putShort((short) 1); // mono
        buf.putInt(sampleRate);
        buf.putInt(sampleRate * 2); // byte rate
        buf.putShort((short) 2); // block align
        buf.putShort((short) 16); // bits
        buf.put("data".getBytes("US-ASCII"));
        buf.putInt(dataLen);
        for (float s : samples) {
            short v = (short) (clamp(s) * 32767);
            buf.putShort(v);
        }
        OutputStream os = new BufferedOutputStream(new FileOutputStream(file));
        os.write(buf.array());
        os.flush();
        os.close();
    }

    public void playClick() {
        if (clickSoundId != 0) soundPool.play(clickSoundId, 0.55f, 0.55f, 1, 0, 1f);
    }

    public void playMilestone() {
        if (milestoneSoundId != 0) soundPool.play(milestoneSoundId, 0.85f, 0.85f, 1, 0, 1f);
        else playClick();
    }

    public void release() {
        if (soundPool != null) soundPool.release();
    }
}
