package com.misbaha.app;

import android.content.Context;
import android.media.AudioAttributes;
import android.os.Bundle;
import android.speech.tts.TextToSpeech;
import android.speech.tts.Voice;

import java.util.Locale;
import java.util.Set;

/** Real spoken recitation using Android's native TextToSpeech engine. */
public class VoiceHelper implements TextToSpeech.OnInitListener {

    private TextToSpeech tts;
    private boolean ready = false;
    private String preferredLang = "ar";

    public VoiceHelper(Context context) {
        tts = new TextToSpeech(context.getApplicationContext(), this);
    }

    @Override
    public void onInit(int status) {
        if (status != TextToSpeech.SUCCESS) { ready = false; return; }
        ready = true;
        applyLocale(preferredLang);
        tts.setSpeechRate(0.82f); // slower, human-paced recitation
        tts.setPitch(0.98f);
        try {
            tts.setAudioAttributes(new AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                    .build());
        } catch (Exception ignored) {}
    }

    public void setPreferredLang(String lang) {
        preferredLang = lang;
        if (ready) applyLocale(lang);
    }

    private void applyLocale(String lang) {
        if (tts == null) return;
        Locale locale;
        if ("ar".equals(lang)) locale = new Locale("ar");
        else if ("fr".equals(lang)) locale = new Locale("fr");
        else locale = Locale.US;
        try {
            int result = tts.setLanguage(locale);
            // pick highest-quality available voice for this language
            Set<Voice> voices = tts.getVoices();
            if (voices != null) {
                Voice best = null;
                int bestScore = Integer.MIN_VALUE;
                for (Voice v : voices) {
                    if (v == null || v.getLocale() == null) continue;
                    if (!v.getLocale().getLanguage().equals(locale.getLanguage())) continue;
                    int score = v.getQuality();
                    if (!v.isNetworkConnectionRequired()) score += 100; // prefer offline voices
                    if (best == null || score > bestScore) { best = v; bestScore = score; }
                }
                if (best != null) tts.setVoice(best);
            }
            // ignore unavailable result, fall back silently
        } catch (Exception ignored) {
        }
    }

    /** Speak a short phrase. */
    public void speak(String text) {
        speak(text, preferredLang);
    }

    public void speak(String text, String lang) {
        if (!ready || tts == null || text == null) return;
        if (text.trim().isEmpty()) return;
        applyLocale(lang);
        Bundle params = new Bundle();
        params.putFloat(TextToSpeech.Engine.KEY_PARAM_VOLUME, 1.0f);
        tts.speak(text, TextToSpeech.QUEUE_FLUSH, params, "misbaha_" + System.nanoTime());
    }

    /** Recite the dhikr words. */
    public void speakDhikr(Dhikr d) {
        if (d == null) return;
        String text = d.text != null ? d.text : "";
        // strip tatweel/diacritics for smoother synthetic pronunciation
        String cleaned = text.replace("ـ", "").trim();
        speak(cleaned, "ar");
    }

    /** Speak the "what do I say" guidance. */
    public void speakGuidance(Dhikr d) {
        if (d == null) return;
        String prompt = (d.guidance != null && !d.guidance.isEmpty())
                ? d.guidance
                : DhikrRepository.buildGuidance(d.text);
        speak(prompt, "ar");
    }

    public void stop() { if (tts != null) tts.stop(); }

    public boolean isReady() { return ready; }

    public void shutdown() {
        if (tts != null) { tts.stop(); tts.shutdown(); tts = null; }
        ready = false;
    }
}
