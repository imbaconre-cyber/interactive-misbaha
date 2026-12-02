package com.misbaha.app;

public class Dhikr {
    public String id;
    public String text;
    public String count;        // e.g. "100" or "أي عدد"
    public int countValue;      // parsed numeric target, 0 = unlimited/custom
    public String virtue;
    public String translit;
    public String translation;
    public String guidance;
    public String audio;        // asset path, optional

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
    }
}
