package com.misbaha.app;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class DhikrRepository {
    public static final String PREFS = "misbaha_prefs";
    public static final String KEY_CUSTOM = "custom_dhikrs";

    private final SharedPreferences prefs;

    public DhikrRepository(Context context) {
        prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    public SharedPreferences prefs() { return prefs; }

    public List<Dhikr> loadDefaults() {
        List<Dhikr> list = new ArrayList<>();
        list.add(new Dhikr("d1", "سُبْحَانَ اللَّهِ", "100", 100,
                "يُكْتَبُ لَهُ أَلْفُ حَسَنَةٍ أَوْ يُحَطَّ عَنْهُ أَلْفُ خَطِيئَةٍ.",
                "Subhan Allah", "Glory be to Allah.", "قل: سبحان الله", "audio/d1.mp3"));
        list.add(new Dhikr("d2", "اللَّهُ أَكْبَرُ", "100", 100,
                "مَنْ قَالَ اللَّهُ أَكْبَرُ كُتِبَتْ لَهُ عِشْرِينَ حَسَنَةً وَحُطَّتْ عَنْهُ عِشْرِينَ سَيِّئَةً.",
                "Allahu Akbar", "Allah is the Greatest.", "قل: الله أكبر", "audio/d2.mp3"));
        list.add(new Dhikr("d3", "أَسْتَغْفِرُ اللَّهَ", "100", 100,
                "لِفِعْلِ الرَّسُولِ صَلَّى اللَّهُ عَلَيْهِ وَسَلَّمَ.",
                "Astaghfirullah", "I seek forgiveness from Allah.", "قل: استغفر الله", "audio/d3.mp3"));
        list.add(new Dhikr("d4", "لَا إِلَهَ إِلَّا اللَّهُ", "100", 100,
                "أَفْضَلُ الذِّكْرِ لَا إِلَهَ إِلَّا اللَّهُ.",
                "La ilaha illallah", "There is no deity except Allah.", "قل: لا إله إلا الله", "audio/d4.mp3"));
        list.add(new Dhikr("d5", "سُبْحَانَ اللَّهِ وَبِحَمْدِهِ", "100", 100,
                "مَنْ قَالَهَا مِائَةَ مَرَّةٍ فِي يَوْمٍ حُطَّتْ خَطَايَاهُ.",
                "Subhan Allahi wa bihamdihi", "Glory and praise be to Allah.", "قل: سبحان الله وبحمده", "audio/d5.mp3"));
        list.add(new Dhikr("d6", "الْحَمْدُ لِلَّهِ رَبِّ الْعَالَمِينَ", "100", 100,
                "تَمْلَأُ مِيزَانَ الْعَبْدِ بِالْحَسَنَاتِ.",
                "Alhamdu lillahi rabbil alamin", "All praise is due to Allah, Lord of the worlds.", "قل: الحمد لله رب العالمين", "audio/d6.mp3"));
        list.add(new Dhikr("d7", "سُبْحَانَ اللَّه وَالْحَمْدُ لِلَّهِ", "100", 100,
                "تَمْلَانِ مَا بَيْنَ السَّمَاوَاتِ وَالْأَرْضِ.",
                "Subhan Allah walhamdulillah", "Glory be to Allah and all praise is due to Allah.", "قل: سبحان الله والحمد لله", "audio/d7.mp3"));
        list.add(new Dhikr("d8", "لَا حَوْلَ وَلَا قُوَّةَ إِلَّا بِاللَّهِ", "أي عدد", 0,
                "كَنْزٌ مِنْ كُنُوزِ الْجَنَّةِ (أَيُّ عَدَدٍ).",
                "La hawla wa la quwwata illa billah", "There is no power nor strength except through Allah.", "قل: لا حول ولا قوة إلا بالله", "audio/d8.mp3"));
        list.add(new Dhikr("d9", "سُبْحَانَ اللَّهُ الْعَظِيمِ وَبِحَمْدِهِ", "أي عدد", 0,
                "غُرِسَتْ لَهُ نَخْلَةٌ فِي الْجَنَّةِ (أَيُّ عَدَدٍ).",
                "Subhan Allahil azeem wa bihamdihi", "Glory be to Allah, the Magnificent.", "قل: سبحان الله العظيم وبحمده", "audio/d9.mp3"));
        list.add(new Dhikr("d10", "اللَّهُمَّ صَلِّ وَسَلِّمْ وَبَارِكْ عَلَى سَيِّدِنَا مُحَمَّدٍ", "أي عدد", 0,
                "مَنْ صَلَّى عَلَى النَّبِيِّ ﷺ مَرَّةً صَلَّى اللَّهُ عَلَيْهِ بِهَا عَشْرًا.",
                "Allahumma salli...", "Send prayers upon Muhammad.", "صل على النبي", "audio/d10.mp3"));
        list.add(new Dhikr("d11", "سُبْحَانَ اللَّه وَبِحَمْدِهِ ، سُبْحَانَ اللَّه الْعَظِيمِ", "أي عدد", 0,
                "ثَقِيلَتَانِ فِي الْمِيزَانِ.",
                "Subhan Allahi wa bihamdihi...", "Two phrases heavy on the scales.", "قل: سبحان الله وبحمده، سبحان الله العظيم", "audio/d11.mp3"));
        list.add(new Dhikr("d12", "الْحَمْدُ لِلَّهِ حَمْدًا كَثِيرًا طَيِّبًا مُبَارَكًا فِيهِ.", "أي عدد", 0,
                "رَأَى النَّبِيُّ اثْنَى عَشَرَ مَلَكًا يَبْتَدِرُونَهَا.",
                "Alhamdu lillahi hamdan kathiran...", "Abundant, good, blessed praise.", "قل: الحمد لله حمدًا كثيرًا طيبًا مباركًا فيه", "audio/d12.mp3"));
        list.add(new Dhikr("d13", "سُبْحَانَ اللَّهِ، وَالْحَمْدُ لِلَّهِ، وَلَا إِلَهَ إِلَّا اللَّهُ، وَاللَّهُ أَكْبَرُ", "أي عدد", 0,
                "أَحَبُّ الْكَلَامِ إِلَى اللَّهِ.",
                "Subhan Allah, walhamdulillah...", "Most beloved words to Allah.", "قل: سبحان الله، والحمد لله، ولا إله إلا الله، والله أكبر", "audio/d13.mp3"));
        list.add(new Dhikr("d14", "اللَّهُ أَكْبَرُ كَبِيرًا ، وَالْحَمْدُ لِلَّهِ كَثِيرًا ، وَسُبْحَانَ اللَّه بُكْرَةً وَأَصِيلًا.", "أي عدد", 0,
                "فُتِحَتْ لَهَا أَبْوَابُ السَّمَاءِ.",
                "Allahu akbar kabira...", "Allah is Most Great, abundant praise.", "قل: الله أكبر كبيرًا والحمد لله كثيرًا وسبحان الله بكرة وأصيلا", "audio/d14.mp3"));
        list.add(new Dhikr("d15", "لَا إِلَهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ وَهُوَ عَلَى كُلِّ شَيْءٍ قَدِيرٌ.", "100", 100,
                "عَدْلَ عَشْرِ رِقَابٍ، وَمِئَةُ حَسَنَةٍ، وَمُحِيَتْ مِئَةُ سَيِّئَةٍ.",
                "La ilaha illallahu wahdahu...", "None has the right to be worshipped but Allah alone.", "قل: لا إله إلا الله وحده لا شريك له", "audio/d15.mp3"));
        list.add(new Dhikr("d16", "سُبْحَانَ اللهِ، وَالْحَمْدُ لِلَّهِ ، وَلَا إِلَهَ إِلَّا اللَّه، وَاللَّهُ أَكْبَرُ، وَلَا حَوْلَ وَلَا قُوَّةَ إِلَّا بِاللَّهِ.", "أي عدد", 0,
                "الْبَاقِيَاتِ الصَّالِحَاتِ، وَكَنْزٌ مِنْ كُنُوزِ الْجَنَّةِ.",
                "Subhan Allah, walhamdulillah...", "Enduring good deeds, treasure of Paradise.", "قل الكلمات الخمس", "audio/d16.mp3"));
        list.add(new Dhikr("d17", "سُبْحَانَ اللَّهُ ، وَالْحَمْدُ لِلَّهِ ، وَلَا إِلَهَ إِلَّا اللَّه ، وَاللَّهُ أَكْبَرُ ، اللَّهُمَّ اغْفِرْ لِي ، اللَّهُمَّ ارْحَمْنِي ، اللَّهُمَّ ارْزُقْنِي.", "أي عدد", 0,
                "خَيْرُ الدُّنْيَا وَالْآخِرَةِ.",
                "Subhan Allah... Allahumma-ghfir li...", "Goodness of this world and Hereafter.", "قل: سبحان الله، والحمد لله، ولا إله إلا الله، والله أكبر، اللهم اغفر لي، اللهم ارحمني، اللهم ارزقني", "audio/d17.mp3"));
        list.add(new Dhikr("d18", "اللَّهُمَّ صَلِّ عَلَى مُحَمَّدٍ وَعَلَى آلِ مُحَمَّدٍ كَمَا صَلَّيْتَ عَلَى إِبْرَاهِيمَ...", "أي عدد", 0,
                "تُحَطُّ عَنْهُ عَشْرُ خَطَايَا وَيُرْفَعُ لَهُ عَشْرُ دَرَجَاتٍ.",
                "Allahumma salli ala Muhammad...", "Salat Ibrahimiyyah.", "صل على النبي وآل النبي", "audio/d18.mp3"));
        list.add(new Dhikr("d19", "أَسْتَغْفِرُ اللَّهَ وَأَتُوبُ إِلَيْهِ", "70+", 70,
                "يَسْتَغْفِرُ اللَّهَ وَيَتُوبُ إِلَيْهِ أَكْثَرُ مِنْ سَبْعِينَ مَرَّةً.",
                "Astaghfirullaha wa atubu ilayh", "I seek forgiveness and repent.", "قل: استغفر الله وأتوب إليه", "audio/d19.mp3"));
        return list;
    }

    public List<Dhikr> loadAll() {
        List<Dhikr> list = loadDefaults();
        list.addAll(loadCustom());
        return list;
    }

    public List<Dhikr> loadCustom() {
        List<Dhikr> out = new ArrayList<>();
        String json = prefs.getString(KEY_CUSTOM, "[]");
        try {
            JSONArray arr = new JSONArray(json);
            for (int i = 0; i < arr.length(); i++) {
                JSONObject o = arr.getJSONObject(i);
                Dhikr d = new Dhikr();
                d.id = o.optString("id", UUID.randomUUID().toString());
                d.text = o.optString("text", "");
                d.countValue = o.optInt("countValue", 0);
                d.count = d.countValue > 0 ? String.valueOf(d.countValue) : L10n.t("any_count");
                d.virtue = o.optString("virtue", "");
                d.translit = o.optString("translit", "");
                d.translation = o.optString("translation", "");
                d.guidance = o.optString("guidance", buildGuidance(d.text));
                d.custom = true;
                out.add(d);
            }
        } catch (Exception ignored) {
        }
        return out;
    }

    private void saveCustom(List<Dhikr> customs) {
        JSONArray arr = new JSONArray();
        for (Dhikr d : customs) {
            try {
                JSONObject o = new JSONObject();
                o.put("id", d.id);
                o.put("text", d.text);
                o.put("countValue", d.countValue);
                o.put("virtue", d.virtue);
                o.put("translit", d.translit);
                o.put("translation", d.translation);
                o.put("guidance", d.guidance);
                arr.put(o);
            } catch (Exception ignored) {
            }
        }
        prefs.edit().putString(KEY_CUSTOM, arr.toString()).apply();
    }

    public Dhikr addCustom(String text, int countValue, String virtue, String translit, String translation) {
        List<Dhikr> customs = loadCustom();
        Dhikr d = new Dhikr();
        d.id = "c_" + UUID.randomUUID().toString();
        d.text = text;
        d.countValue = countValue;
        d.count = countValue > 0 ? String.valueOf(countValue) : L10n.t("any_count");
        d.virtue = virtue;
        d.translit = translit;
        d.translation = translation;
        d.guidance = buildGuidance(text);
        d.custom = true;
        customs.add(d);
        saveCustom(customs);
        return d;
    }

    public void updateCustom(Dhikr d) {
        List<Dhikr> customs = loadCustom();
        for (int i = 0; i < customs.size(); i++) {
            if (customs.get(i).id.equals(d.id)) {
                customs.set(i, d);
                break;
            }
        }
        saveCustom(customs);
    }

    public void deleteCustom(String id) {
        List<Dhikr> customs = loadCustom();
        for (int i = 0; i < customs.size(); i++) {
            if (customs.get(i).id.equals(id)) { customs.remove(i); break; }
        }
        saveCustom(customs);
    }

    public static String buildGuidance(String text) {
        if (text == null) return "";
        return L10n.t("say") + ": " + text;
    }
}
