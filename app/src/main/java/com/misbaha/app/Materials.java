package com.misbaha.app;

import android.graphics.Color;

public class Materials {
    public static final int FINISH_WOOD = 0;
    public static final int FINISH_AGATE = 1;
    public static final int FINISH_METAL = 2;
    public static final int FINISH_STONE = 3;

    public static class Preset {
        public String key;       // localization key
        public int finish;
        public int bead;
        public int accent;
        public int tassel;
        public int collar;

        public Preset(String key, int finish, int bead, int accent, int tassel, int collar) {
            this.key = key; this.finish = finish; this.bead = bead;
            this.accent = accent; this.tassel = tassel; this.collar = collar;
        }
    }

    public static final Preset[] PRESETS = {
            // woods
            new Preset("mat_sandalwood", FINISH_WOOD, 0xFFC9A06B, 0xFFE8D5A8, 0xFFB98C3E, 0xFFD4AF37),
            new Preset("mat_walnut", FINISH_WOOD, 0xFF7A4B2A, 0xFFA97142, 0xFFB98C3E, 0xFFD4AF37),
            new Preset("mat_ebony", FINISH_WOOD, 0xFF2A2420, 0xFF4A413A, 0xFFB98C3E, 0xFFD4AF37),
            // agates
            new Preset("mat_emerald_agate", FINISH_AGATE, 0xFF1F8A5E, 0xFFA7E3C0, 0xFFB98C3E, 0xFFD4AF37),
            new Preset("mat_carnelian", FINISH_AGATE, 0xFFB5452E, 0xFFE8A07E, 0xFFB98C3E, 0xFFD4AF37),
            new Preset("mat_blue_agate", FINISH_AGATE, 0xFF2E5FA3, 0xFFA9C6E8, 0xFFB98C3E, 0xFFD4AF37),
            new Preset("mat_onyx", FINISH_AGATE, 0xFF1C1E22, 0xFF5A6068, 0xFFB98C3E, 0xFFD4AF37),
            // metals
            new Preset("mat_gold", FINISH_METAL, 0xFFD4AF37, 0xFFFFE9A8, 0xFF8C6A1F, 0xFFFFF1C2),
            new Preset("mat_silver", FINISH_METAL, 0xFFC9D1D9, 0xFFFFFFFF, 0xFF7F8C99, 0xFFF0F4F8),
            new Preset("mat_bronze", FINISH_METAL, 0xFFA97142, 0xFFE0B07A, 0xFF6E4524, 0xFFE8C090),
            new Preset("mat_titanium", FINISH_METAL, 0xFF6B7280, 0xFFB7C0CC, 0xFF3F444C, 0xFFCDD5DF),
            // stone
            new Preset("mat_green_jade", FINISH_STONE, 0xFF3AAE8C, 0xFFBFE8D8, 0xFFB98C3E, 0xFFD4AF37),
    };

    public static int lighten(int color, int amount) {
        int a = color >>> 24;
        int r = Math.min(255, ((color >> 16) & 0xFF) + amount);
        int g = Math.min(255, ((color >> 8) & 0xFF) + amount);
        int b = Math.min(255, (color & 0xFF) + amount);
        return (a << 24) | (r << 16) | (g << 8) | b;
    }

    public static int darken(int color, int amount) {
        int a = color >>> 24;
        int r = Math.max(0, ((color >> 16) & 0xFF) - amount);
        int g = Math.max(0, ((color >> 8) & 0xFF) - amount);
        int b = Math.max(0, (color & 0xFF) - amount);
        return (a << 24) | (r << 16) | (g << 8) | b;
    }

    public static int withAlpha(int color, int alpha) {
        return (color & 0x00FFFFFF) | (alpha << 24);
    }

    public static int blend(int a, int b, float t) {
        int ar = (a >> 16) & 0xFF, ag = (a >> 8) & 0xFF, ab = a & 0xFF, aa = a >>> 24;
        int br = (b >> 16) & 0xFF, bg = (b >> 8) & 0xFF, bb = b & 0xFF, ba = b >>> 24;
        int r = (int) (ar + (br - ar) * t), g = (int) (ag + (bg - ag) * t);
        int bl = (int) (ab + (bb - ab) * t), al = (int) (aa + (ba - aa) * t);
        return (al << 24) | (r << 16) | (g << 8) | bl;
    }

    public static int rgb(int r, int g, int b) { return Color.rgb(r, g, b); }
}
