package com.misbaha.app;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.preference.PreferenceManager;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private MisbahaView misbahaView;
    private TextView dhikrText;
    private TextView repValue;
    private TextView guidanceText;
    private TextView countValue;
    private TextView targetValue;
    private TextView percentText;
    private MaterialButton btnIncrement;
    private MaterialButton btnReset;
    private MaterialButton btnAuto;
    private Button btnListen;
    private Button btnGuidance;

    private List<Dhikr> dhikrs = new ArrayList<>();
    private int activeIndex = 0;
    private int count = 0;
    private int target = 100;
    private boolean autoRunning = false;
    private Handler autoHandler = new Handler(Looper.getMainLooper());
    private Runnable autoRunnable;
    private AudioHelper audio;
    private SharedPreferences prefs;

    private static final String PREFS_COUNT = "prefs_count";
    private static final String PREFS_ACTIVE = "prefs_active";
    private static final String PREFS_TARGET = "prefs_target";
    private static final String PREFS_VIBRATION = "prefs_vibration";
    private static final String PREFS_SOUND = "prefs_sound";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Edge-to-edge
        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
        WindowInsetsControllerCompat controller = new WindowInsetsControllerCompat(getWindow(), getWindow().getDecorView());
        controller.hide(WindowInsetsCompat.Type.systemBars());
        controller.setSystemBarsBehavior(WindowInsetsControllerCompat.BEHAVIOR_SHOW_BARS_BY_SWIPE);

        prefs = PreferenceManager.getDefaultSharedPreferences(this);
        audio = new AudioHelper(this);

        loadDhikrs();
        restoreState();

        misbahaView = findViewById(R.id.misbaha_view);
        dhikrText = findViewById(R.id.dhikr_text);
        repValue = findViewById(R.id.rep_value);
        guidanceText = findViewById(R.id.guidance_text);
        countValue = findViewById(R.id.count_value);
        targetValue = findViewById(R.id.target_value);
        percentText = findViewById(R.id.percent_text);
        btnIncrement = findViewById(R.id.btn_increment);
        btnReset = findViewById(R.id.btn_reset);
        btnAuto = findViewById(R.id.btn_auto);
        btnListen = findViewById(R.id.btn_listen);
        btnGuidance = findViewById(R.id.btn_guidance);

        misbahaView.setOnBeadChangedListener(index -> {
            // visual only; count is driven by taps
        });

        btnIncrement.setOnClickListener(v -> increment());
        btnReset.setOnClickListener(v -> resetCounter());
        btnAuto.setOnClickListener(v -> toggleAuto());
        btnListen.setOnClickListener(v -> playCurrentDhikr());
        btnGuidance.setOnClickListener(v -> speakGuidance());

        ImageButton btnSettings = findViewById(R.id.btn_settings);
        btnSettings.setOnClickListener(v -> {
            startActivity(new Intent(MainActivity.this, SettingsActivity.class));
        });

        updateDhikrDisplay();
        updateCounterUI();

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                moveTaskToBack(true);
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Re-apply settings that may have changed
        String activeId = prefs.getString(PREFS_ACTIVE, null);
        if (activeId != null) {
            for (int i = 0; i < dhikrs.size(); i++) {
                if (dhikrs.get(i).id.equals(activeId)) {
                    activeIndex = i;
                    break;
                }
            }
        }
        updateDhikrDisplay();
        updateCounterUI();
    }

    @Override
    protected void onDestroy() {
        stopAuto();
        audio.release();
        super.onDestroy();
    }

    private void loadDhikrs() {
        dhikrs.clear();
        dhikrs.add(new Dhikr("d1", "سُبْحَانَ اللَّهِ", "100", 100,
                "يُكْتَبُ لَهُ أَلْفُ حَسَنَةٍ أَوْ يُحَطَّ عَنْهُ أَلْفُ خَطِيئَةٍ.",
                "Subhan Allah", "Glory be to Allah.", "قل: سبحان الله", "audio/d1.mp3"));
        dhikrs.add(new Dhikr("d2", "اللَّهُ أَكْبَرُ", "100", 100,
                "مَنْ قَالَ اللَّهُ أَكْبَرُ كُتِبَتْ لَهُ عِشْرِينَ حَسَنَةً وَحُطَّتْ عَنْهُ عِشْرِينَ سَيِّئَةً.",
                "Allahu Akbar", "Allah is the Greatest.", "قل: الله أكبر", "audio/d2.mp3"));
        dhikrs.add(new Dhikr("d3", "أَسْتَغْفِرُ اللَّهَ", "100", 100,
                "لِفِعْلِ الرَّسُولِ صَلَّى اللَّهُ عَلَيْهِ وَسَلَّمَ.",
                "Astaghfirullah", "I seek forgiveness from Allah.", "قل: استغفر الله", "audio/d3.mp3"));
        dhikrs.add(new Dhikr("d4", "لَا إِلَهَ إِلَّا اللَّهُ", "100", 100,
                "أَفْضَلُ الذِّكْرِ لَا إِلَهَ إِلَّا اللَّهُ.",
                "La ilaha illallah", "There is no deity except Allah.", "قل: لا إله إلا الله", "audio/d4.mp3"));
        dhikrs.add(new Dhikr("d5", "سُبْحَانَ اللَّهِ وَبِحَمْدِهِ", "100", 100,
                "مَنْ قَالَهَا مِائَةَ مَرَّةٍ فِي يَوْمٍ حُطَّتْ خَطَايَاهُ.",
                "Subhan Allahi wa bihamdihi", "Glory and praise be to Allah.", "قل: سبحان الله وبحمده", "audio/d5.mp3"));
        dhikrs.add(new Dhikr("d6", "الْحَمْدُ لِلَّهِ رَبِّ الْعَالَمِينَ", "100", 100,
                "تَمْلَأُ مِيزَانَ الْعَبْدِ بِالْحَسَنَاتِ.",
                "Alhamdu lillahi rabbil alamin", "All praise is due to Allah, Lord of the worlds.", "قل: الحمد لله رب العالمين", "audio/d6.mp3"));
        dhikrs.add(new Dhikr("d7", "سُبْحَانَ اللَّه وَالْحَمْدُ لِلَّهِ", "100", 100,
                "تَمْلَانِ مَا بَيْنَ السَّمَاوَاتِ وَالْأَرْضِ.",
                "Subhan Allah walhamdulillah", "Glory be to Allah and all praise is due to Allah.", "قل: سبحان الله والحمد لله", "audio/d7.mp3"));
        dhikrs.add(new Dhikr("d8", "لَا حَوْلَ وَلَا قُوَّةَ إِلَّا بِاللَّهِ", "أي عدد", 0,
                "كَنْزٌ مِنْ كُنُوزِ الْجَنَّةِ (أَيُّ عَدَدٍ).",
                "La hawla wa la quwwata illa billah", "There is no power nor strength except through Allah.", "قل: لا حول ولا قوة إلا بالله", "audio/d8.mp3"));
        dhikrs.add(new Dhikr("d9", "سُبْحَانَ اللَّهُ الْعَظِيمِ وَبِحَمْدِهِ", "أي عدد", 0,
                "غُرِسَتْ لَهُ نَخْلَةٌ فِي الْجَنَّةِ (أَيُّ عَدَدٍ).",
                "Subhan Allahil azeem wa bihamdihi", "Glory be to Allah, the Magnificent.", "قل: سبحان الله العظيم وبحمده", "audio/d9.mp3"));
        dhikrs.add(new Dhikr("d10", "اللَّهُمَّ صَلِّ وَسَلِّمْ وَبَارِكْ عَلَى سَيِّدِنَا مُحَمَّدٍ", "أي عدد", 0,
                "مَنْ صَلَّى عَلَى النَّبِيِّ ﷺ مَرَّةً صَلَّى اللَّهُ عَلَيْهِ بِهَا عَشْرًا.",
                "Allahumma salli...", "Send prayers upon Muhammad.", "صل على النبي", "audio/d10.mp3"));
        dhikrs.add(new Dhikr("d11", "سُبْحَانَ اللَّه وَبِحَمْدِهِ ، سُبْحَانَ اللَّه الْعَظِيمِ", "أي عدد", 0,
                "ثَقِيلَتَانِ فِي الْمِيزَانِ.",
                "Subhan Allahi wa bihamdihi...", "Two phrases heavy on the scales.", "قل: سبحان الله وبحمده، سبحان الله العظيم", "audio/d11.mp3"));
        dhikrs.add(new Dhikr("d12", "الْحَمْدُ لِلَّهِ حَمْدًا كَثِيرًا طَيِّبًا مُبَارَكًا فِيهِ.", "أي عدد", 0,
                "رَأَى النَّبِيُّ اثْنَى عَشَرَ مَلَكًا يَبْتَدِرُونَهَا.",
                "Alhamdu lillahi hamdan kathiran...", "Abundant, good, blessed praise.", "قل: الحمد لله حمدًا كثيرًا طيبًا مباركًا فيه", "audio/d12.mp3"));
        dhikrs.add(new Dhikr("d13", "سُبْحَانَ اللَّهِ، وَالْحَمْدُ لِلَّهِ، وَلَا إِلَهَ إِلَّا اللَّهُ، وَاللَّهُ أَكْبَرُ", "أي عدد", 0,
                "أَحَبُّ الْكَلَامِ إِلَى اللَّهِ.",
                "Subhan Allah, walhamdulillah...", "Most beloved words to Allah.", "قل: سبحان الله، والحمد لله، ولا إله إلا الله، والله أكبر", "audio/d13.mp3"));
        dhikrs.add(new Dhikr("d14", "اللَّهُ أَكْبَرُ كَبِيرًا ، وَالْحَمْدُ لِلَّهِ كَثِيرًا ، وَسُبْحَانَ اللَّه بُكْرَةً وَأَصِيلًا.", "أي عدد", 0,
                "فُتِحَتْ لَهَا أَبْوَابُ السَّمَاءِ.",
                "Allahu akbar kabira...", "Allah is Most Great, abundant praise.", "قل: الله أكبر كبيرًا والحمد لله كثيرًا وسبحان الله بكرة وأصيلا", "audio/d14.mp3"));
        dhikrs.add(new Dhikr("d15", "لَا إِلَهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ وَهُوَ عَلَى كُلِّ شَيْءٍ قَدِيرٌ.", "100", 100,
                "عَدْلَ عَشْرِ رِقَابٍ، وَمِئَةُ حَسَنَةٍ، وَمُحِيَتْ مِئَةُ سَيِّئَةٍ.",
                "La ilaha illallahu wahdahu...", "None has the right to be worshipped but Allah alone.", "قل: لا إله إلا الله وحده لا شريك له", "audio/d15.mp3"));
        dhikrs.add(new Dhikr("d16", "سُبْحَانَ اللهِ، وَالْحَمْدُ لِلَّهِ ، وَلَا إِلَهَ إِلَّا اللَّه، وَاللَّهُ أَكْبَرُ، وَلَا حَوْلَ وَلَا قُوَّةَ إِلَّا بِاللَّهِ.", "أي عدد", 0,
                "الْبَاقِيَاتِ الصَّالِحَاتِ، وَكَنْزٌ مِنْ كُنُوزِ الْجَنَّةِ.",
                "Subhan Allah, walhamdulillah...", "Enduring good deeds, treasure of Paradise.", "قل الكلمات الخمس", "audio/d16.mp3"));
        dhikrs.add(new Dhikr("d17", "سُبْحَانَ اللَّهُ ، وَالْحَمْدُ لِلَّهِ ، وَلَا إِلَهَ إِلَّا اللَّه ، وَاللَّهُ أَكْبَرُ ، اللَّهُمَّ اغْفِرْ لِي ، اللَّهُمَّ ارْحَمْنِي ، اللَّهُمَّ ارْزُقْنِي.", "أي عدد", 0,
                "خَيْرُ الدُّنْيَا وَالْآخِرَةِ.",
                "Subhan Allah... Allahumma-ghfir li...", "Goodness of this world and Hereafter.", "قل: سبحان الله، والحمد لله، ولا إله إلا الله، والله أكبر، اللهم اغفر لي، اللهم ارحمني، اللهم ارزقني", "audio/d17.mp3"));
        dhikrs.add(new Dhikr("d18", "اللَّهُمَّ صَلِّ عَلَى مُحَمَّدٍ وَعَلَى آلِ مُحَمَّدٍ كَمَا صَلَّيْتَ عَلَى إِبْرَاهِيمَ...", "أي عدد", 0,
                "تُحَطُّ عَنْهُ عَشْرُ خَطَايَا وَيُرْفَعُ لَهُ عَشْرُ دَرَجَاتٍ.",
                "Allahumma salli ala Muhammad...", "Salat Ibrahimiyyah.", "صل على النبي وآل النبي", "audio/d18.mp3"));
        dhikrs.add(new Dhikr("d19", "أَسْتَغْفِرُ اللَّهَ وَأَتُوبُ إِلَيْهِ", "70+", 70,
                "يَسْتَغْفِرُ اللَّهَ وَيَتُوبُ إِلَيْهِ أَكْثَرَ مِنْ سَبْعِينَ مَرَّةً.",
                "Astaghfirullaha wa atubu ilayh", "I seek forgiveness and repent.", "قل: استغفر الله وأتوب إليه", "audio/d19.mp3"));
    }

    private void restoreState() {
        count = prefs.getInt(PREFS_COUNT, 0);
        target = prefs.getInt(PREFS_TARGET, 100);
    }

    private void saveState() {
        SharedPreferences.Editor editor = prefs.edit();
        editor.putInt(PREFS_COUNT, count);
        editor.putInt(PREFS_TARGET, target);
        editor.putString(PREFS_ACTIVE, dhikrs.get(activeIndex).id);
        editor.apply();
    }

    private void updateDhikrDisplay() {
        Dhikr d = dhikrs.get(activeIndex);
        dhikrText.setText(d.text);
        repValue.setText(d.count);
        guidanceText.setText(d.guidance);
        misbahaView.setCount(count);
    }

    private void updateCounterUI() {
        countValue.setText(String.valueOf(count));
        targetValue.setText(String.valueOf(target));
        int pct = target > 0 ? (int) ((count * 100f) / target) : 0;
        percentText.setText(pct + "%");
        btnIncrement.setEnabled(count < target);
    }

    private void increment() {
        if (count >= target) {
            showCompletion();
            return;
        }
        count++;
        misbahaView.setCount(count);
        boolean prefsVib = prefs.getBoolean(PREFS_VIBRATION, true);
        boolean prefsSound = prefs.getBoolean(PREFS_SOUND, true);
        if (prefsSound) {
            if (count % 30 == 0 || count == target) audio.playMilestone();
            else audio.playClick();
        }
        if (prefsVib) {
            long[] pattern;
            if (count == target) pattern = new long[]{40, 60, 40, 80, 120};
            else if (count % 30 == 0) pattern = new long[]{30, 40, 60};
            else pattern = new long[]{18};
            android.os.Vibrator vibrator = getSystemService(android.os.Vibrator.class);
            if (vibrator != null && vibrator.hasVibrator()) {
                vibrator.vibrate(pattern, -1);
            }
        }
        saveState();
        updateCounterUI();
        if (count >= target) {
            new Handler(Looper.getMainLooper()).postDelayed(this::showCompletion, 300);
        }
    }

    private void resetCounter() {
        count = 0;
        misbahaView.setCount(0);
        saveState();
        updateCounterUI();
    }

    private void toggleAuto() {
        if (autoRunning) {
            stopAuto();
        } else {
            startAuto();
        }
    }

    private void startAuto() {
        autoRunning = true;
        btnAuto.setText("إيقاف");
        autoRunnable = new Runnable() {
            @Override
            public void run() {
                if (count >= target) {
                    stopAuto();
                    showCompletion();
                    return;
                }
                increment();
                autoHandler.postDelayed(this, 700);
            }
        };
        autoHandler.postDelayed(autoRunnable, 700);
    }

    private void stopAuto() {
        autoRunning = false;
        btnAuto.setText("تلقائي");
        autoHandler.removeCallbacks(autoRunnable);
    }

    private void playCurrentDhikr() {
        // fallback tone since no real MP3 assets
        audio.playClick();
        Toast.makeText(this, dhikrs.get(activeIndex).text, Toast.LENGTH_SHORT).show();
    }

    private void speakGuidance() {
        Toast.makeText(this, dhikrs.get(activeIndex).guidance, Toast.LENGTH_LONG).show();
    }

    private void showCompletion() {
        stopAuto();
        new MaterialAlertDialogBuilder(this)
                .setTitle("تَقَبَّلَ اللَّهُ مِنَّا وَمِنْكُمْ")
                .setMessage("أتممت دورة التسبيح")
                .setPositiveButton("متابعة", (dialog, which) -> {
                    resetCounter();
                })
                .setCancelable(false)
                .show();
    }
}
