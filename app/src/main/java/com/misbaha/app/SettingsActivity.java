package com.misbaha.app;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.preference.PreferenceManager;
import android.view.MenuItem;

import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;

import android.widget.SeekBar;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.checkbox.MaterialCheckBox;

public class SettingsActivity extends AppCompatActivity {

    private SharedPreferences prefs;
    private SharedPreferences.Editor editor;

    private MaterialCheckBox cbSound, cbVibration, cbVoice, cbVirtue, cbRepetition, cbTranslit;
    private SeekBar seekSpeed;
    private android.widget.TextView speedLabel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
        WindowInsetsControllerCompat controller = new WindowInsetsControllerCompat(getWindow(), getWindow().getDecorView());
        controller.hide(WindowInsetsCompat.Type.systemBars());
        controller.setSystemBarsBehavior(WindowInsetsControllerCompat.BEHAVIOR_SHOW_BARS_BY_SWIPE);

        ActionBar ab = getSupportActionBar();
        if (ab != null) {
            ab.setDisplayHomeAsUpEnabled(true);
            ab.setTitle("الإعدادات");
        }

        prefs = PreferenceManager.getDefaultSharedPreferences(this);
        editor = prefs.edit();

        cbSound = findViewById(R.id.cb_sound);
        cbVibration = findViewById(R.id.cb_vibration);
        cbVoice = findViewById(R.id.cb_voice);
        cbVirtue = findViewById(R.id.cb_virtue);
        cbRepetition = findViewById(R.id.cb_repetition);
        cbTranslit = findViewById(R.id.cb_translit);
        seekSpeed = findViewById(R.id.seek_speed);
        speedLabel = findViewById(R.id.speed_label);

        cbSound.setChecked(prefs.getBoolean("prefs_sound", true));
        cbVibration.setChecked(prefs.getBoolean("prefs_vibration", true));
        cbVoice.setChecked(prefs.getBoolean("prefs_voice", false));
        cbVirtue.setChecked(prefs.getBoolean("prefs_virtue", true));
        cbRepetition.setChecked(prefs.getBoolean("prefs_repetition", true));
        cbTranslit.setChecked(prefs.getBoolean("prefs_translit", false));

        int speed = prefs.getInt("prefs_speed", 700);
        // map 200..1800 to 0..100
        int progress = (1800 - speed) / 16;
        seekSpeed.setProgress(progress);
        speedLabel.setText(speed + "ms");

        cbSound.setOnCheckedChangeListener((b, checked) -> editor.putBoolean("prefs_sound", checked).apply());
        cbVibration.setOnCheckedChangeListener((b, checked) -> editor.putBoolean("prefs_vibration", checked).apply());
        cbVoice.setOnCheckedChangeListener((b, checked) -> editor.putBoolean("prefs_voice", checked).apply());
        cbVirtue.setOnCheckedChangeListener((b, checked) -> editor.putBoolean("prefs_virtue", checked).apply());
        cbRepetition.setOnCheckedChangeListener((b, checked) -> editor.putBoolean("prefs_repetition", checked).apply());
        cbTranslit.setOnCheckedChangeListener((b, checked) -> editor.putBoolean("prefs_translit", checked).apply());

        seekSpeed.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int position, boolean fromUser) {
                int val = 1800 - (position * 16);
                editor.putInt("prefs_speed", val).apply();
                speedLabel.setText(val + "ms");
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {}

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        MaterialButton btnBg = findViewById(R.id.btn_bg);
        MaterialButton btnMat = findViewById(R.id.btn_material);
        MaterialButton btnReset = findViewById(R.id.btn_reset_stats);

        btnBg.setOnClickListener(v -> showBgDialog());
        btnMat.setOnClickListener(v -> showMaterialDialog());
        btnReset.setOnClickListener(v -> {
            editor.putInt("prefs_count", 0).apply();
            finish();
        });
    }

    private void showBgDialog() {
        String[] items = {"الأرابيسك الزمردي", "الأرابيسك الملكي", "سماء مدارية", "نجمة إسلامية", "داكن ثابت", "صورة مخصصة"};
        new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("اختر الخلفية")
                .setItems(items, (dialog, which) -> {
                    editor.putString("prefs_bg", items[which]).apply();
                    dialog.dismiss();
                })
                .show();
    }

    private void showMaterialDialog() {
        String[] items = {"حبات خضراء", "خشب الصندل", "خشب الجوز", "الأبنوس", "عقيق زمردي", "عقيق أحمر", "عقيق أزرق", "عقيق أسود", "ذهب مصقول", "فضة", "برونز", "تيتانيوم داكن"};
        new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("اختر مادة المسبحة")
                .setItems(items, (dialog, which) -> {
                    editor.putString("prefs_material", items[which]).apply();
                    dialog.dismiss();
                })
                .show();
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull android.view.MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
