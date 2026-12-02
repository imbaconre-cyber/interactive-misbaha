package com.misbaha.app;

import android.annotation.SuppressLint;
import android.content.ContentResolver;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.view.View;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.activity.OnBackPressedCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    // views
    private android.widget.FrameLayout root;
    private AuroraBackgroundView bg;
    private View content;
    private TextView title, dhikrLabel, dhikrText, repValue, translitText, virtueText, hint;
    private MaterialButton btnVirtueToggle;
    private ImageButton btnLang, btnDhikrs, btnSettings, btnListen, btnGuidance, btnReset, btnAuto;
    private MisbahaView misbaha;
    private ProgressRingView ring;
    private MaterialCardView dhikrCard;

    // data
    private DhikrRepository repo;
    private SharedPreferences prefs;
    private List<Dhikr> dhikrs;
    private int activeIndex = 0;
    private int count = 0;
    private int target = 100;
    private boolean autoRunning = false;
    private boolean virtueExpanded = false;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private Runnable autoRunnable;

    private AudioHelper audio;
    private VoiceHelper voice;
    private Vibrator vibrator;

    private ActivityResultLauncher<String> pickImageLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
        WindowInsetsControllerCompat controller = new WindowInsetsControllerCompat(getWindow(), getWindow().getDecorView());
        controller.setSystemBarsBehavior(WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);

        root = findViewById(R.id.root);
        bg = findViewById(R.id.bg);
        content = findViewById(R.id.content);
        title = findViewById(R.id.title);
        dhikrLabel = findViewById(R.id.dhikr_label);
        dhikrText = findViewById(R.id.dhikr_text);
        repValue = findViewById(R.id.rep_value);
        translitText = findViewById(R.id.translit_text);
        virtueText = findViewById(R.id.virtue_text);
        hint = findViewById(R.id.hint);
        btnVirtueToggle = findViewById(R.id.btn_virtue_toggle);
        btnLang = findViewById(R.id.btn_lang);
        btnDhikrs = findViewById(R.id.btn_dhikrs);
        btnSettings = findViewById(R.id.btn_settings);
        btnListen = findViewById(R.id.btn_listen);
        btnGuidance = findViewById(R.id.btn_guidance);
        btnReset = findViewById(R.id.btn_reset);
        btnAuto = findViewById(R.id.btn_auto);
        misbaha = findViewById(R.id.misbaha);
        ring = findViewById(R.id.ring);
        dhikrCard = findViewById(R.id.dhikr_card);

        // insets
        ViewCompat.setOnApplyWindowInsetsListener(content, (v, insets) -> {
            int top = insets.getInsets(WindowInsetsCompat.Type.systemBars()).top;
            int bottom = insets.getInsets(WindowInsetsCompat.Type.systemBars()).bottom;
            v.setPadding(v.getPaddingLeft(), top + dp(4), v.getPaddingRight(), bottom + dp(10));
            return insets;
        });

        repo = new DhikrRepository(this);
        prefs = repo.prefs();
        L10n.lang = prefs.getString(SettingsSheet.P_LANGUAGE, L10n.AR);

        audio = new AudioHelper(this);
        voice = new VoiceHelper(this);
        voice.setPreferredLang(voiceLang());
        vibrator = getSystemService(Vibrator.class);

        // image picker for custom background
        pickImageLauncher = registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> onPickedBackgroundImage(uri));

        restoreState();
        reloadDhikrs();

        // listeners
        misbaha.setOnClickListener(v -> increment());
        ring.setOnClickListener(v -> increment());
        btnReset.setOnClickListener(v -> resetCounter());
        btnAuto.setOnClickListener(v -> toggleAuto());
        btnListen.setOnClickListener(v -> { haptic(18); voice.speakDhikr(current()); });
        btnGuidance.setOnClickListener(v -> { haptic(18); voice.speakGuidance(current()); });
        btnVirtueToggle.setOnClickListener(v -> toggleVirtue());
        btnSettings.setOnClickListener(v -> SettingsSheet.show(this, prefs, new SettingsSheet.Host() {
            @Override public void onSettingsChanged() { MainActivity.this.onSettingsChanged(); }
            @Override public void onLanguageChanged() { MainActivity.this.onLanguageChanged(); }
            @Override public void pickBackgroundImage() { pickImageLauncher.launch("image/*"); }
        }));
        btnDhikrs.setOnClickListener(v -> DhikrSheet.show(this, repo, activeIndex, (index, dhikr) -> {
            // find index in reloaded list
            reloadDhikrs();
            for (int i = 0; i < dhikrs.size(); i++) if (dhikrs.get(i).id.equals(dhikr.id)) { activeIndex = i; break; }
            selectDhikr(activeIndex);
        }, this::reloadDhikrs));
        btnLang.setOnClickListener(v -> cycleLanguage());
        dhikrCard.setOnClickListener(v -> btnDhikrs.performClick());

        applyLocalization();
        applyAppearance();
        updateDhikrCard();
        updateCounterUI();
        misbaha.setCountImmediate(count);

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override public void handleOnBackPressed() { moveTaskToBack(true); }
        });
    }

    // ---------------- lifecycle ----------------

    @Override
    protected void onResume() {
        super.onResume();
        applyAppearance();
        updateDhikrCard();
        updateCounterUI();
        misbaha.setCountImmediate(count);
    }

    @Override
    protected void onDestroy() {
        stopAuto();
        if (audio != null) audio.release();
        if (voice != null) voice.shutdown();
        super.onDestroy();
    }

    // ---------------- data ----------------

    private void restoreState() {
        count = prefs.getInt(SettingsSheet.P_COUNT, 0);
    }

    private void reloadDhikrs() {
        String activeId = prefs.getString(SettingsSheet.P_ACTIVE, null);
        dhikrs = repo.loadAll();
        if (dhikrs.isEmpty()) { // safety
            dhikrs = repo.loadDefaults();
        }
        if (activeId != null) {
            for (int i = 0; i < dhikrs.size(); i++) {
                if (dhikrs.get(i).id.equals(activeId)) { activeIndex = i; break; }
            }
        }
        if (activeIndex < 0 || activeIndex >= dhikrs.size()) activeIndex = 0;
        applyTarget();
    }

    private Dhikr current() { return dhikrs.get(activeIndex); }

    // ---------------- target ----------------

    private void applyTarget() {
        String mode = prefs.getString(SettingsSheet.P_TARGET_MODE, "dhikr");
        int custom = prefs.getInt(SettingsSheet.P_CUSTOM_TARGET, 100);
        Dhikr d = current();
        switch (mode) {
            case "33": target = 33; break;
            case "99": target = 99; break;
            case "100": target = 100; break;
            case "1000": target = 1000; break;
            case "custom": target = Math.max(1, custom); break;
            case "dhikr":
            default:
                target = d != null && d.countValue > 0 ? d.countValue : 100;
                break;
        }
        if (count > target) count = target;
    }

    // ---------------- counter ----------------

    private void increment() {
        if (count >= target) { onCompletion(); return; }
        count++;
        misbaha.setCount(count);
        boolean sound = prefs.getBoolean(SettingsSheet.P_SOUND, true);
        boolean vib = prefs.getBoolean(SettingsSheet.P_VIBRATION, true);
        boolean isMarker = count % 30 == 0;
        boolean isDone = count >= target;
        if (sound) { if (isDone || isMarker) audio.playMilestone(); else audio.playClick(); }
        if (vib) {
            if (isDone) hapticPattern(new long[]{40, 60, 40, 80, 120});
            else if (isMarker) hapticPattern(new long[]{30, 40, 60});
            else haptic(18);
        }
        persist();
        updateCounterUI();
        if (isDone) {
            handler.postDelayed(this::onCompletion, 350);
        }
    }

    private void resetCounter() {
        stopAuto();
        count = 0;
        misbaha.setCount(0);
        persist();
        updateCounterUI();
    }

    private void onCompletion() {
        stopAuto();
        hapticPattern(new long[]{40, 60, 40, 80, 120});
        // confetti from ring center
        int[] loc = new int[2];
        ring.getLocationInWindow(loc);
        int[] rootLoc = new int[2];
        root.getLocationInWindow(rootLoc);
        ConfettiView confetti = new ConfettiView(this, () -> {
            // remove self
        });
        android.widget.FrameLayout.LayoutParams lp = new android.widget.FrameLayout.LayoutParams(
                android.view.ViewGroup.LayoutParams.MATCH_PARENT, android.view.ViewGroup.LayoutParams.MATCH_PARENT);
        root.addView(confetti, lp);
        float ox = loc[0] - rootLoc[0] + ring.getWidth() / 2f;
        float oy = loc[1] - rootLoc[1] + ring.getHeight() / 2f;
        confetti.start(ox, oy, 70);
        handler.postDelayed(() -> { try { root.removeView(confetti); } catch (Exception ignored) {} }, 1800);

        if (prefs.getBoolean(SettingsSheet.P_VOICE, true)) {
            voice.speak(L10n.t("completion_msg"), voiceLang());
        }

        new MaterialAlertDialogBuilder(this)
                .setTitle(L10n.t("completion_title"))
                .setMessage(L10n.t("completion_msg") + "\n" + current().text + " · " + target)
                .setPositiveButton(L10n.t("new_cycle"), (d, w) -> resetCounter())
                .setNegativeButton(L10n.t("close"), null)
                .setCancelable(true)
                .show();
    }

    // ---------------- auto ----------------

    private void toggleAuto() { if (autoRunning) stopAuto(); else startAuto(); }

    private void startAuto() {
        autoRunning = true;
        btnAuto.setImageResource(R.drawable.ic_pause);
        int speed = prefs.getInt(SettingsSheet.P_SPEED, 800);
        autoRunnable = new Runnable() {
            @Override public void run() {
                if (count >= target) { stopAuto(); onCompletion(); return; }
                increment();
                handler.postDelayed(this, speed);
            }
        };
        handler.postDelayed(autoRunnable, speed);
    }

    private void stopAuto() {
        autoRunning = false;
        btnAuto.setImageResource(R.drawable.ic_play);
        if (autoRunnable != null) handler.removeCallbacks(autoRunnable);
    }

    // ---------------- selection ----------------

    private void selectDhikr(int index) {
        activeIndex = index;
        count = 0;
        applyTarget();
        persist();
        updateDhikrCard();
        updateCounterUI();
        misbaha.setCount(0);
        if (prefs.getBoolean(SettingsSheet.P_VOICE, true)) voice.speakDhikr(current());
    }

    // ---------------- UI updates ----------------

    private void updateDhikrCard() {
        Dhikr d = current();
        boolean showRep = prefs.getBoolean(SettingsSheet.P_SHOW_REPETITION, true);
        boolean showVirtue = prefs.getBoolean(SettingsSheet.P_SHOW_VIRTUE, true);
        boolean showTranslit = prefs.getBoolean(SettingsSheet.P_SHOW_TRANSLIT, false);
        dhikrText.setText(d.text);
        repValue.setText(d.countValue > 0 ? String.valueOf(d.countValue) : L10n.t("any_count"));
        repValue.setVisibility(showRep ? View.VISIBLE : View.GONE);
        // translit + translation
        if (showTranslit && ((d.translit != null && !d.translit.isEmpty()) || (d.translation != null && !d.translation.isEmpty()))) {
            String t = (d.translit != null ? d.translit : "");
            if (d.translation != null && !d.translation.isEmpty()) t = t.isEmpty() ? d.translation : t + " · " + d.translation;
            translitText.setText(t);
            translitText.setVisibility(View.VISIBLE);
        } else translitText.setVisibility(View.GONE);
        // virtue
        boolean hasVirtue = d.virtue != null && !d.virtue.isEmpty();
        if (hasVirtue && showVirtue) {
            virtueText.setText(d.virtue);
            btnVirtueToggle.setVisibility(View.VISIBLE);
            btnVirtueToggle.setText((virtueExpanded ? L10n.t("hide") : L10n.t("virtue")) + "  ▾");
            virtueText.setVisibility(virtueExpanded ? View.VISIBLE : View.GONE);
        } else {
            btnVirtueToggle.setVisibility(View.GONE);
            virtueText.setVisibility(View.GONE);
        }
    }

    private void toggleVirtue() {
        virtueExpanded = !virtueExpanded;
        updateDhikrCard();
    }

    private void updateCounterUI() {
        ring.setValues(count, target);
        hint.setText(L10n.t("hint_count"));
    }

    private void persist() {
        prefs.edit()
                .putInt(SettingsSheet.P_COUNT, count)
                .putString(SettingsSheet.P_ACTIVE, current().id)
                .apply();
    }

    // ---------------- appearance ----------------

    private void applyAppearance() {
        int matIndex = prefs.getInt(SettingsSheet.P_MATERIAL, 0);
        if (matIndex < 0 || matIndex >= Materials.PRESETS.length) matIndex = 0;
        Materials.Preset preset = Materials.PRESETS[matIndex];
        int bead = prefs.getInt(SettingsSheet.P_CUSTOM_BEAD, -1); if (bead == -1) bead = preset.bead;
        int accent = prefs.getInt(SettingsSheet.P_CUSTOM_ACCENT, -1); if (accent == -1) accent = preset.accent;
        int tassel = prefs.getInt(SettingsSheet.P_CUSTOM_TASSEL, -1); if (tassel == -1) tassel = preset.tassel;
        misbaha.setMaterial(preset.finish, bead, accent, tassel, preset.collar);
        ring.setColors(0xFFE9C873, accent);
        // background
        int style = prefs.getInt(SettingsSheet.P_BACKGROUND, AuroraBackgroundView.STYLE_EMERALD);
        bg.setStyle(style);
        bg.setAccent(accent);
        if (style == AuroraBackgroundView.STYLE_CUSTOM) {
            bg.setCustomImage(loadCustomBg());
        }
    }

    @Nullable
    private Bitmap loadCustomBg() {
        String path = prefs.getString(SettingsSheet.P_CUSTOM_BG_PATH, null);
        if (path == null) return null;
        File f = new File(path);
        if (!f.exists()) return null;
        try {
            BitmapFactory.Options opts = new BitmapFactory.Options();
            opts.inSampleSize = 2;
            return BitmapFactory.decodeFile(path, opts);
        } catch (Exception e) { return null; }
    }

    private void onPickedBackgroundImage(@Nullable Uri uri) {
        if (uri == null) return;
        try {
            ContentResolver cr = getContentResolver();
            File outFile = new File(getFilesDir(), "custom_background.jpg");
            InputStream in = cr.openInputStream(uri);
            if (in == null) return;
            OutputStream out = new FileOutputStream(outFile);
            byte[] buf = new byte[8192];
            int n;
            while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
            out.flush(); out.close(); in.close();
            prefs.edit()
                    .putString(SettingsSheet.P_CUSTOM_BG_PATH, outFile.getAbsolutePath())
                    .putInt(SettingsSheet.P_BACKGROUND, AuroraBackgroundView.STYLE_CUSTOM)
                    .apply();
            applyAppearance();
        } catch (Exception ignored) {}
    }

    // ---------------- localization ----------------

    private void applyLocalization() {
        View decor = getWindow().getDecorView();
        decor.setLayoutDirection(L10n.isRtl() ? View.LAYOUT_DIRECTION_RTL : View.LAYOUT_DIRECTION_LTR);
        title.setText(L10n.t("app_name"));
        dhikrLabel.setText(L10n.t("current_dhikr"));
        hint.setText(L10n.t("hint_count"));
        updateDhikrCard();
    }

    private void cycleLanguage() {
        String next = L10n.AR.equals(L10n.lang) ? L10n.EN : (L10n.EN.equals(L10n.lang) ? L10n.FR : L10n.AR);
        prefs.edit().putString(SettingsSheet.P_LANGUAGE, next).apply();
        L10n.lang = next;
        voice.setPreferredLang(voiceLang());
        onLanguageChanged();
    }

    private void onLanguageChanged() {
        L10n.lang = prefs.getString(SettingsSheet.P_LANGUAGE, L10n.AR);
        voice.setPreferredLang(voiceLang());
        recreate();
    }

    private String voiceLang() {
        // recitation is Arabic; guidance follows app language for spoken labels
        return "ar";
    }

    // ---------------- settings callback ----------------

    private void onSettingsChanged() {
        applyTarget();
        applyAppearance();
        updateDhikrCard();
        updateCounterUI();
        if (autoRunning) { stopAuto(); startAuto(); }
    }

    // ---------------- haptics ----------------

    @SuppressLint("MissingPermission")
    private void haptic(long ms) {
        if (vibrator == null) return;
        try {
            if (Build.VERSION.SDK_INT >= 26) vibrator.vibrate(VibrationEffect.createOneShot(ms, VibrationEffect.DEFAULT_AMPLITUDE));
            else vibrator.vibrate(ms);
        } catch (Exception ignored) {}
    }

    @SuppressLint("MissingPermission")
    private void hapticPattern(long[] pattern) {
        if (vibrator == null) return;
        try {
            if (Build.VERSION.SDK_INT >= 26) {
                // build a waveform
                long[] timings = pattern;
                int[] amps = new int[timings.length];
                for (int i = 0; i < timings.length; i++) amps[i] = (i % 2 == 1) ? VibrationEffect.DEFAULT_AMPLITUDE : 0;
                vibrator.vibrate(VibrationEffect.createWaveform(timings, amps, -1));
            } else vibrator.vibrate(pattern, -1);
        } catch (Exception ignored) {}
    }

    private int dp(int v) { return Math.round(v * getResources().getDisplayMetrics().density); }
}
