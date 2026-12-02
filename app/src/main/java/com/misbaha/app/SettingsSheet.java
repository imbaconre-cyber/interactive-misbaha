package com.misbaha.app;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.switchmaterial.SwitchMaterial;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

/** Full creative settings bottom sheet. */
public class SettingsSheet {

    public interface Host {
        void onSettingsChanged();
        void onLanguageChanged();
        void pickBackgroundImage();
    }

    // pref keys
    public static final String P_TARGET_MODE = "target_mode";
    public static final String P_CUSTOM_TARGET = "custom_target";
    public static final String P_SOUND = "sound";
    public static final String P_VIBRATION = "vibration";
    public static final String P_VOICE = "voice";
    public static final String P_SPEED = "speed";
    public static final String P_MATERIAL = "material_index";
    public static final String P_CUSTOM_BEAD = "custom_bead";
    public static final String P_CUSTOM_ACCENT = "custom_accent";
    public static final String P_CUSTOM_TASSEL = "custom_tassel";
    public static final String P_BACKGROUND = "background";
    public static final String P_CUSTOM_BG_PATH = "custom_bg_path";
    public static final String P_LANGUAGE = "language";
    public static final String P_SHOW_VIRTUE = "show_virtue";
    public static final String P_SHOW_REPETITION = "show_repetition";
    public static final String P_SHOW_TRANSLIT = "show_translit";
    public static final String P_COUNT = "count";
    public static final String P_ACTIVE = "active";

    public static final int[] SWATCHES = {
            0xFFE9C873, 0xFFD4AF37, 0xFFB98C3E, 0xFFF3EFE4, 0xFFFFFFFF, 0xFF2FA876, 0xFF3BD18A, 0xFFA7E3C0,
            0xFF1F8A5E, 0xFF2E5FA3, 0xFF9DB8FF, 0xFFB5452E, 0xFFE8A07E, 0xFF1C1E22, 0xFF2A2420, 0xFF7A4B2A,
            0xFFC9A06B, 0xFF6B7280, 0xFFC9D1D9, 0xFFA97142, 0xFFD4A853, 0xFF8C6A1F, 0xFF4A6CFF, 0xFFE57373
    };

    public static void show(Context context, SharedPreferences prefs, Host host) {
        BottomSheetDialog dialog = new BottomSheetDialog(context);
        int pad = dp(context, 16);

        ScrollView scroll = new ScrollView(context);
        scroll.setBackgroundColor(0xFF0E1622);
        LinearLayout root = new LinearLayout(context);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(pad, pad, pad, pad * 2);
        root.setBackgroundColor(0xFF0E1622);
        scroll.addView(root);

        // Title with ornament
        LinearLayout titleRow = new LinearLayout(context);
        titleRow.setOrientation(LinearLayout.HORIZONTAL);
        titleRow.setGravity(Gravity.CENTER_VERTICAL);
        android.widget.ImageView ornament = new android.widget.ImageView(context);
        ornament.setImageResource(R.drawable.ic_misbaha_star);
        ornament.setColorFilter(0xFFE9C873, android.graphics.PorterDuff.Mode.SRC_IN);
        int osz = dp(context, 26);
        ornament.setLayoutParams(new LinearLayout.LayoutParams(osz, osz));
        titleRow.addView(ornament);
        TextView title = text(context, "  " + L10n.t("settings"), 22, 0xFFE9C873);
        try { title.setTypeface(androidx.core.content.res.ResourcesCompat.getFont(context, R.font.amiri_bold)); } catch (Exception e) { title.setTypeface(android.graphics.Typeface.SERIF, android.graphics.Typeface.BOLD); }
        titleRow.addView(title);
        root.addView(titleRow);

        // ---------- Target ----------
        root.addView(section(context, L10n.t("target")));
        ChipGroup targetGroup = new ChipGroup(context);
        targetGroup.setSingleSelection(true);
        String mode = prefs.getString(P_TARGET_MODE, "dhikr");
        addTargetChip(context, targetGroup, prefs, host, "dhikr", L10n.t("target_dhikr"), mode);
        addTargetChip(context, targetGroup, prefs, host, "33", "33", mode);
        addTargetChip(context, targetGroup, prefs, host, "99", "99", mode);
        addTargetChip(context, targetGroup, prefs, host, "100", "100", mode);
        addTargetChip(context, targetGroup, prefs, host, "1000", "1000", mode);
        addTargetChip(context, targetGroup, prefs, host, "custom", L10n.t("target_custom"), mode);
        root.addView(targetGroup);
        // custom target input
        TextInputLayout til = new TextInputLayout(context);
        TextInputEditText etCustom = new TextInputEditText(context);
        etCustom.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        etCustom.setText(String.valueOf(prefs.getInt(P_CUSTOM_TARGET, 100)));
        til.addView(etCustom);
        til.setHint(L10n.t("target_custom"));
        etCustom.addTextChangedListener(new SimpleWatcher(s -> {
            try {
                int v = Integer.parseInt(s.trim());
                if (v > 0) { prefs.edit().putInt(P_CUSTOM_TARGET, v).apply(); host.onSettingsChanged(); }
            } catch (Exception ignored) {}
        }));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = dp(context, 8);
        til.setLayoutParams(lp);
        root.addView(til);

        // ---------- Appearance: material ----------
        root.addView(section(context, L10n.t("appearance")));
        root.addView(section(context, L10n.t("material")));
        int currentMat = prefs.getInt(P_MATERIAL, 0);
        LinearLayout matGrid = new LinearLayout(context);
        matGrid.setOrientation(LinearLayout.VERTICAL);
        int perRow = 3;
        LinearLayout row = null;
        for (int i = 0; i < Materials.PRESETS.length; i++) {
            if (i % perRow == 0) { row = new LinearLayout(context); row.setOrientation(LinearLayout.HORIZONTAL); matGrid.addView(row); }
            Materials.Preset preset = Materials.PRESETS[i];
            final int idx = i;
            MaterialButton btn = new MaterialButton(context);
            btn.setText(L10n.t(preset.key));
            btn.setTextSize(11);
            btn.setCheckable(true);
            btn.setChecked(i == currentMat);
            btn.setCornerRadius(dp(context, 12));
            LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            blp.setMargins(dp(context, 3), dp(context, 3), dp(context, 3), dp(context, 3));
            btn.setLayoutParams(blp);
            btn.setOnClickListener(v -> {
                prefs.edit().putInt(P_MATERIAL, idx).apply();
                // clear custom colors to use preset
                prefs.edit().putInt(P_CUSTOM_BEAD, -1).putInt(P_CUSTOM_ACCENT, -1).putInt(P_CUSTOM_TASSEL, -1).apply();
                host.onSettingsChanged();
                dialog.dismiss();
                show(context, prefs, host);
            });
            row.addView(btn);
        }
        root.addView(matGrid);

        // custom colors
        root.addView(colorRow(context, prefs, host, L10n.t("bead_color"), P_CUSTOM_BEAD));
        root.addView(colorRow(context, prefs, host, L10n.t("accent_color"), P_CUSTOM_ACCENT));
        root.addView(colorRow(context, prefs, host, L10n.t("tassel_color"), P_CUSTOM_TASSEL));

        // ---------- Background ----------
        root.addView(section(context, L10n.t("background")));
        ChipGroup bgGroup = new ChipGroup(context);
        bgGroup.setSingleSelection(true);
        String[] bgKeys = {"bg_emerald", "bg_royal", "bg_orbital", "bg_onyx", "bg_sand", "bg_custom"};
        int curBg = prefs.getInt(P_BACKGROUND, AuroraBackgroundView.STYLE_EMERALD);
        for (int i = 0; i < bgKeys.length; i++) {
            final int idx = i;
            Chip chip = new Chip(context);
            chip.setText(L10n.t(bgKeys[i]));
            chip.setCheckable(true);
            chip.setChecked(i == curBg);
            chip.setOnClickListener(v -> {
                prefs.edit().putInt(P_BACKGROUND, idx).apply();
                host.onSettingsChanged();
            });
            bgGroup.addView(chip);
        }
        root.addView(bgGroup);
        MaterialButton pickImage = new MaterialButton(context);
        pickImage.setText(L10n.t("custom_image"));
        pickImage.setIconResource(R.drawable.ic_image);
        LinearLayout.LayoutParams pip = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        pip.topMargin = dp(context, 8);
        pickImage.setLayoutParams(pip);
        pickImage.setOnClickListener(v -> { host.pickBackgroundImage(); });
        root.addView(pickImage);

        // ---------- Sound / haptics / voice ----------
        root.addView(section(context, L10n.t("sound")));
        root.addView(switchRow(context, prefs, host, L10n.t("sound"), P_SOUND, true));
        root.addView(switchRow(context, prefs, host, L10n.t("vibration"), P_VIBRATION, true));
        root.addView(switchRow(context, prefs, host, L10n.t("voice") + " · " + L10n.t("voice_hint"), P_VOICE, true));

        // speed
        TextView speedLabel = text(context, L10n.t("speed"), 14, 0xFFF3EFE4);
        root.addView(speedLabel);
        android.widget.SeekBar slider = new android.widget.SeekBar(context);
        slider.setMax(1600); // 200..1800 ms
        int speed = prefs.getInt(P_SPEED, 800);
        slider.setProgress(Math.max(0, Math.min(1600, speed - 200)));
        slider.setOnSeekBarChangeListener(new android.widget.SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(android.widget.SeekBar sb, int progress, boolean fromUser) {
                if (!fromUser) return;
                prefs.edit().putInt(P_SPEED, 200 + progress).apply();
                host.onSettingsChanged();
            }
            @Override public void onStartTrackingTouch(android.widget.SeekBar sb) {}
            @Override public void onStopTrackingTouch(android.widget.SeekBar sb) {}
        });
        root.addView(slider);

        // ---------- Display ----------
        root.addView(section(context, L10n.t("show")));
        root.addView(switchRow(context, prefs, host, L10n.t("show_virtue"), P_SHOW_VIRTUE, true));
        root.addView(switchRow(context, prefs, host, L10n.t("show_repetition"), P_SHOW_REPETITION, true));
        root.addView(switchRow(context, prefs, host, L10n.t("show_translit"), P_SHOW_TRANSLIT, false));

        // ---------- Language ----------
        root.addView(section(context, L10n.t("language")));
        ChipGroup langGroup = new ChipGroup(context);
        langGroup.setSingleSelection(true);
        String[][] langs = {{"ar", "العربية"}, {"en", "English"}, {"fr", "Français"}};
        for (String[] l : langs) {
            Chip chip = new Chip(context);
            chip.setText(l[1]);
            chip.setCheckable(true);
            chip.setChecked(L10n.lang.equals(l[0]));
            final String code = l[0];
            chip.setOnClickListener(v -> {
                prefs.edit().putString(P_LANGUAGE, code).apply();
                L10n.lang = code;
                host.onLanguageChanged();
                dialog.dismiss();
            });
            langGroup.addView(chip);
        }
        root.addView(langGroup);

        dialog.setContentView(scroll);
        try {
            dialog.getBehavior().setState(com.google.android.material.bottomsheet.BottomSheetBehavior.STATE_EXPANDED);
            dialog.getBehavior().setSkipCollapsed(true);
            dialog.getBehavior().setPeekHeight(0);
        } catch (Exception ignored) {}
        dialog.show();
    }

    private static void addTargetChip(Context ctx, ChipGroup group, SharedPreferences prefs, Host host,
                                      String key, String label, String current) {
        Chip chip = new Chip(ctx);
        chip.setText(label);
        chip.setCheckable(true);
        chip.setChecked(key.equals(current));
        chip.setOnClickListener(v -> { prefs.edit().putString(P_TARGET_MODE, key).apply(); host.onSettingsChanged(); });
        group.addView(chip);
    }

    private static View switchRow(Context ctx, SharedPreferences prefs, Host host, String label, String key, boolean def) {
        SwitchMaterial sw = new SwitchMaterial(ctx);
        sw.setText(label);
        sw.setChecked(prefs.getBoolean(key, def));
        sw.setPadding(0, dp(ctx, 6), 0, dp(ctx, 6));
        sw.setOnCheckedChangeListener((b, checked) -> { prefs.edit().putBoolean(key, checked).apply(); host.onSettingsChanged(); });
        return sw;
    }

    private static View colorRow(Context ctx, SharedPreferences prefs, Host host, String label, String key) {
        LinearLayout container = new LinearLayout(ctx);
        container.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = dp(ctx, 10);
        container.setLayoutParams(lp);
        container.addView(text(ctx, label, 13, 0xFFF3EFE4));

        android.widget.HorizontalScrollView hsv = new android.widget.HorizontalScrollView(ctx);
        LinearLayout row = new LinearLayout(ctx);
        row.setOrientation(LinearLayout.HORIZONTAL);
        hsv.addView(row);

        int current = prefs.getInt(key, -1);
        // swatches
        for (int color : SWATCHES) {
            View sw = swatch(ctx, color, current == color);
            sw.setOnClickListener(v -> { prefs.edit().putInt(key, color).apply(); host.onSettingsChanged(); });
            row.addView(sw);
        }
        // clear -> use preset
        View clear = swatch(ctx, 0x00000000, current == -1);
        clear.setOnClickListener(v -> { prefs.edit().putInt(key, -1).apply(); host.onSettingsChanged(); });
        row.addView(clear);
        container.addView(hsv);
        return container;
    }

    private static View swatch(Context ctx, int color, boolean selected) {
        int size = dp(ctx, 30);
        View v = new View(ctx);
        GradientDrawable g = new GradientDrawable();
        g.setShape(GradientDrawable.OVAL);
        if (color == 0) { g.setColor(Color.TRANSPARENT); g.setStroke(dp(ctx, 1), 0x88FFFFFF); }
        else g.setColor(color);
        if (selected) g.setStroke(dp(ctx, 3), 0xFFE9C873);
        v.setBackground(g);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(size, size);
        lp.setMargins(dp(ctx, 4), dp(ctx, 4), dp(ctx, 4), dp(ctx, 4));
        v.setLayoutParams(lp);
        return v;
    }

    private static TextView section(Context ctx, String label) {
        TextView tv = text(ctx, label, 15, 0xFFE9C873);
        tv.setTypeface(android.graphics.Typeface.DEFAULT, android.graphics.Typeface.BOLD);
        tv.setPadding(0, dp(ctx, 14), 0, dp(ctx, 6));
        return tv;
    }

    private static TextView text(Context ctx, String s, int sizeSp, int color) {
        TextView tv = new TextView(ctx);
        tv.setText(s);
        tv.setTextSize(sizeSp);
        tv.setTextColor(color);
        tv.setGravity(Gravity.START);
        return tv;
    }

    private static int dp(Context ctx, int v) { return Math.round(v * ctx.getResources().getDisplayMetrics().density); }

    private static class SimpleWatcher implements TextWatcher {
        interface Cb { void on(String s); }
        final Cb cb;
        SimpleWatcher(Cb cb) { this.cb = cb; }
        public void beforeTextChanged(CharSequence s, int a, int b, int c) {}
        public void onTextChanged(CharSequence s, int a, int b, int c) {}
        public void afterTextChanged(Editable s) { cb.on(s.toString()); }
    }
}
