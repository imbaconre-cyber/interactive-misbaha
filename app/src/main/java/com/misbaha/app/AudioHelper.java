package com.misbaha.app;

import android.content.Context;
import android.content.res.AssetFileDescriptor;
import android.media.AudioAttributes;
import android.media.SoundPool;

public class AudioHelper {
    private final SoundPool soundPool;
    private int clickSoundId = 0;
    private int milestoneSoundId = 0;

    public AudioHelper(Context context) {
        AudioAttributes attrs = new AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build();
        soundPool = new SoundPool.Builder()
                .setMaxStreams(4)
                .setAudioAttributes(attrs)
                .build();

        try {
            AssetFileDescriptor afd = context.getAssets().openFd("audio/click.mp3");
            clickSoundId = soundPool.load(afd, 1);
        } catch (Exception ignored) {
            clickSoundId = 0;
        }
        try {
            AssetFileDescriptor afd = context.getAssets().openFd("audio/milestone.mp3");
            milestoneSoundId = soundPool.load(afd, 1);
        } catch (Exception ignored) {
            milestoneSoundId = 0;
        }
    }

    public void playClick() {
        if (clickSoundId != 0) soundPool.play(clickSoundId, 0.6f, 0.6f, 1, 0, 1f);
    }

    public void playMilestone() {
        if (milestoneSoundId != 0) soundPool.play(milestoneSoundId, 0.8f, 0.8f, 1, 0, 1f);
        else playClick();
    }

    public void release() {
        if (soundPool != null) soundPool.release();
    }
}
