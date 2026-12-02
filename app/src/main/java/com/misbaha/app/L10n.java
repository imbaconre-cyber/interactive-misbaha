package com.misbaha.app;

import java.util.HashMap;
import java.util.Map;

public class L10n {
    public static final String AR = "ar";
    public static final String EN = "en";
    public static final String FR = "fr";

    public static String lang = AR;

    private static final Map<String, String> AR_MAP = new HashMap<>();
    private static final Map<String, String> EN_MAP = new HashMap<>();
    private static final Map<String, String> FR_MAP = new HashMap<>();

    static {
        // Arabic
        put("app_name", "المسبحة", "Misbaha", "Misbaha");
        put("current_dhikr", "الذكر الحالي", "Current dhikr", "Dhikr actuel");
        put("repetitions", "عدد المرات", "Repetitions", "Répétitions");
        put("any_count", "أي عدد", "Any count", "Nombre libre");
        put("virtue", "فضل الذكر", "Virtue", "Vertu");
        put("show_virtue", "إظهار الفضل", "Show virtue", "Afficher la vertu");
        put("hide", "إخفاء", "Hide", "Masquer");
        put("show", "إظهار", "Show", "Afficher");
        put("reset", "إعادة", "Reset", "Réinit.");
        put("auto", "تلقائي", "Auto", "Auto");
        put("stop", "إيقاف", "Stop", "Stop");
        put("listen", "استمع", "Listen", "Écouter");
        put("guidance", "ما الذي أقول؟", "What do I say?", "Que dire ?");
        put("say", "قل", "Say", "Dites");
        put("settings", "الإعدادات", "Settings", "Réglages");
        put("hint_count", "اضغط للتسبيح", "Tap to count", "Touchez pour compter");
        put("of", "من", "of", "sur");
        put("choose_dhikr", "اختر الذكر", "Choose dhikr", "Choisir le dhikr");
        put("add_dhikr", "ذكر جديد", "New dhikr", "Nouveau dhikr");
        put("edit_dhikr", "تعديل", "Edit", "Modifier");
        put("delete_dhikr", "حذف", "Delete", "Supprimer");
        put("save", "حفظ", "Save", "Enregistrer");
        put("cancel", "إلغاء", "Cancel", "Annuler");
        put("confirm_delete", "حذف هذا الذكر؟", "Delete this dhikr?", "Supprimer ce dhikr ?");
        put("dhikr_text", "نص الذكر (عربي)", "Dhikr text (Arabic)", "Texte (arabe)");
        put("count_optional", "عدد المرات (اختياري)", "Count (optional)", "Nombre (optionnel)");
        put("count_hint", "مثال: 33 — اتركه فارغًا لأي عدد", "e.g. 33 — leave empty for any", "ex. 33 — vide = libre");
        put("virtue_hint", "الفضل والثواب", "Virtue & reward", "Vertu et récompense");
        put("translit_hint", "النطق اللاتيني", "Transliteration", "Translittération");
        put("translation_hint", "المعنى", "Meaning", "Sens");
        put("target", "عدد الهدف", "Target", "Objectif");
        put("target_dhikr", "حسب الذكر", "By dhikr", "Selon dhikr");
        put("target_any", "أي عدد", "Any", "Libre");
        put("target_custom", "مخصص", "Custom", "Custom");
        put("language", "اللغة", "Language", "Langue");
        put("appearance", "المظهر", "Appearance", "Apparence");
        put("material", "مادة المسبحة", "Misbaha material", "Matériau");
        put("background", "الخلفية", "Background", "Arrière-plan");
        put("bead_color", "لون الحبات", "Bead color", "Couleur des perles");
        put("accent_color", "لون الإبراز", "Accent color", "Couleur d'accent");
        put("tassel_color", "لون الشربات", "Tassel color", "Couleur du tasseau");
        put("custom_image", "صورة من الجهاز", "Custom image", "Image perso.");
        put("sound", "صوت الحبات", "Bead sound", "Son des perles");
        put("vibration", "اهتزاز", "Vibration", "Vibration");
        put("voice", "التلاوة الصوتية", "Voice recitation", "Récitation vocale");
        put("voice_hint", "صوت طبيعي للذكر والإرشاد", "Natural voice for dhikr & guidance", "Voix naturelle");
        put("speed", "سرعة التسبيح التلقائي", "Auto speed", "Vitesse auto");
        put("show_repetition", "إظهار عدد المرات", "Show repetition", "Afficher nombre");
        put("show_translit", "إظهار النطق والمعنى", "Show translit & meaning", "Nom + sens");
        put("completion_title", "تقبل الله منا ومنكم", "May Allah accept it", "Qu'Allah l'accepte");
        put("completion_msg", "أتممت دورة التسبيح", "You completed a full cycle", "Cycle terminé");
        put("new_cycle", "دورة جديدة", "New cycle", "Nouveau cycle");
        put("close", "إغلاق", "Close", "Fermer");
        // materials
        put("mat_sandalwood", "خشب صندل", "Sandalwood", "Bois de santal");
        put("mat_walnut", "خشب جوز", "Walnut", "Noyer");
        put("mat_ebony", "أبنوس", "Ebony", "Ébène");
        put("mat_emerald_agate", "عقيق زمردي", "Emerald agate", "Agate émeraude");
        put("mat_carnelian", "عقيق قرنفلي", "Carnelian", "Cornaline");
        put("mat_blue_agate", "عقيق أزرق", "Blue agate", "Agate bleue");
        put("mat_onyx", "أونيكس", "Onyx", "Onyx");
        put("mat_gold", "ذهب مصقول", "Polished gold", "Or poli");
        put("mat_silver", "فضة", "Silver", "Argent");
        put("mat_bronze", "برونز", "Bronze", "Bronze");
        put("mat_titanium", "تيتانيوم", "Titanium", "Titane");
        put("mat_green_jade", "يشم أخضر", "Green jade", "Jade vert");
        // backgrounds
        put("bg_emerald", "أرابيسك زمردي", "Emerald arabesque", "Arabesque émeraude");
        put("bg_royal", "ليلة ملكية", "Royal night", "Nuit royale");
        put("bg_orbital", "فضاء مداري", "Orbital space", "Espace orbital");
        put("bg_onyx", "أونيكس فاخر", "Onyx luxe", "Onyx luxe");
        put("bg_sand", "رمل ذهبي", "Golden sand", "Sable doré");
        put("bg_custom", "صورة مخصصة", "Custom image", "Image perso.");
    }

    private static void put(String key, String ar, String en, String fr) {
        AR_MAP.put(key, ar);
        EN_MAP.put(key, en);
        FR_MAP.put(key, fr);
    }

    public static boolean isRtl() { return AR.equals(lang); }

    public static String t(String key) {
        Map<String, String> map = AR_MAP;
        if (EN.equals(lang)) map = EN_MAP;
        else if (FR.equals(lang)) map = FR_MAP;
        String v = map.get(key);
        if (v == null) v = AR_MAP.get(key);
        return v == null ? key : v;
    }
}
