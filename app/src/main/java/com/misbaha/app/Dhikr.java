package com.misbaha.app;

public class Dhikr {
    public String id;
    public String text;        // Arabic
    public String count;       // display label, e.g. "100" or "أي عدد"
    public int countValue;     // parsed numeric target, 0 = any number
    public String virtue;      // Arabic virtue
    public String translit;    // transliteration
    public String translation; // translation
    public String guidance;    // "what do I say" spoken prompt
    public String audio;       // optional asset path
    public boolean custom;     // user-added

    public Dhikr() {}

    public Dhikr(String id, String text, String count, int countValue,
                 String virtue, String translit, String translation,
                 String guidance, String audio) {
        this.id = id;
        this.text = text;
        this.count = count;
        this.countValue = countValue;
        this.virtue = virtue;
        this.translit = translit;
        this.translation = translation;
        this.guidance = guidance;
        this.audio = audio;
        this.custom = false;
    }
}
