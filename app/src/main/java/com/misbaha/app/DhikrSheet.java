package com.misbaha.app;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.ArrayList;
import java.util.List;

/** Bottom sheet listing 19 default adhkar + custom, with add/edit/delete. */
public class DhikrSheet {

    public interface OnSelected { void onSelected(int index, Dhikr dhikr); }
    public interface OnChanged { void onChanged(); }

    public static void show(MainActivity activity, DhikrRepository repo, int currentIndex,
                            OnSelected onSelected, OnChanged onChanged) {
        BottomSheetDialog dialog = new BottomSheetDialog(activity);
        View root = LayoutInflater.from(activity).inflate(R.layout.sheet_dhikr, null);
        dialog.setContentView(root);

        TextView title = root.findViewById(R.id.sheet_title);
        title.setText(L10n.t("choose_dhikr"));
        MaterialButton addBtn = root.findViewById(R.id.sheet_add);
        addBtn.setText(L10n.t("add_dhikr"));
        addBtn.setIconResource(R.drawable.ic_add);
        RecyclerView recycler = root.findViewById(R.id.sheet_list);
        recycler.setLayoutManager(new LinearLayoutManager(activity));

        Adapter adapter = new Adapter(activity, repo, onSelected, onChanged, () -> {
            // refresh list
            dialog.dismiss();
            show(activity, repo, -1, onSelected, onChanged);
        }, dialog);
        recycler.setAdapter(adapter);

        addBtn.setOnClickListener(v -> showEditDialog(activity, repo, null, onChanged, () -> {
            dialog.dismiss();
            show(activity, repo, -1, onSelected, onChanged);
        }));

        dialog.show();
    }

    private static class Adapter extends RecyclerView.Adapter<Adapter.VH> {
        private final MainActivity activity;
        private final DhikrRepository repo;
        private final OnSelected onSelected;
        private final OnChanged onChanged;
        private final Runnable refresh;
        private final BottomSheetDialog dialog;
        private List<Dhikr> items = new ArrayList<>();

        Adapter(MainActivity activity, DhikrRepository repo, OnSelected onSelected,
                OnChanged onChanged, Runnable refresh, BottomSheetDialog dialog) {
            this.activity = activity; this.repo = repo; this.onSelected = onSelected;
            this.onChanged = onChanged; this.refresh = refresh; this.dialog = dialog;
            this.items = repo.loadAll();
        }

        @NonNull
        @Override
        public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_dhikr, parent, false);
            return new VH(v);
        }

        @Override
        public void onBindViewHolder(@NonNull VH h, int position) {
            Dhikr d = items.get(position);
            h.text.setText(d.text);
            String sub = d.virtue != null && !d.virtue.isEmpty() ? d.virtue : (d.translation != null ? d.translation : "");
            h.sub.setText(sub);
            h.count.setText(d.countValue > 0 ? String.valueOf(d.countValue) : L10n.t("any_count"));
            h.edit.setVisibility(d.custom ? View.VISIBLE : View.GONE);
            h.itemView.setOnClickListener(v -> {
                onSelected.onSelected(position, d);
                dialog.dismiss();
            });
            h.edit.setOnClickListener(v -> showEditDialog(activity, repo, d, onChanged, refresh));
        }

        @Override
        public int getItemCount() { return items.size(); }

        static class VH extends RecyclerView.ViewHolder {
            TextView text, sub, count;
            android.widget.ImageButton edit;
            VH(@NonNull View itemView) {
                super(itemView);
                text = itemView.findViewById(R.id.item_text);
                sub = itemView.findViewById(R.id.item_sub);
                count = itemView.findViewById(R.id.item_count);
                edit = itemView.findViewById(R.id.item_edit);
            }
        }
    }

    public static void showEditDialog(MainActivity activity, DhikrRepository repo, Dhikr existing,
                                      OnChanged onChanged, Runnable refresh) {
        Context ctx = activity;
        View view = LayoutInflater.from(ctx).inflate(R.layout.dialog_dhikr_edit, null);
        TextInputEditText etText = view.findViewById(R.id.et_text);
        TextInputEditText etCount = view.findViewById(R.id.et_count);
        TextInputEditText etVirtue = view.findViewById(R.id.et_virtue);
        TextInputEditText etTranslit = view.findViewById(R.id.et_translit);
        TextInputEditText etTranslation = view.findViewById(R.id.et_translation);
        ((TextInputLayout) view.findViewById(R.id.til_text)).setHint(L10n.t("dhikr_text"));
        ((TextInputLayout) view.findViewById(R.id.til_count)).setHint(L10n.t("count_optional"));
        ((TextInputLayout) view.findViewById(R.id.til_virtue)).setHint(L10n.t("virtue_hint"));
        ((TextInputLayout) view.findViewById(R.id.til_translit)).setHint(L10n.t("translit_hint"));
        ((TextInputLayout) view.findViewById(R.id.til_translation)).setHint(L10n.t("translation_hint"));
        ((TextView) view.findViewById(R.id.til_count_helper)).setText(L10n.t("count_hint"));

        boolean editing = existing != null && existing.custom;
        if (editing) {
            etText.setText(existing.text);
            etCount.setText(existing.countValue > 0 ? String.valueOf(existing.countValue) : "");
            etVirtue.setText(existing.virtue);
            etTranslit.setText(existing.translit);
            etTranslation.setText(existing.translation);
        }

        MaterialAlertDialogBuilder builder = new MaterialAlertDialogBuilder(ctx)
                .setTitle(editing ? L10n.t("edit_dhikr") : L10n.t("add_dhikr"))
                .setView(view)
                .setNegativeButton(L10n.t("cancel"), null)
                .setPositiveButton(L10n.t("save"), (dialog, which) -> {
                    String text = s(etText);
                    if (text.isEmpty()) return;
                    int countValue = parseInt(s(etCount));
                    if (editing) {
                        Dhikr d = existing;
                        d.text = text;
                        d.countValue = countValue;
                        d.count = countValue > 0 ? String.valueOf(countValue) : L10n.t("any_count");
                        d.virtue = s(etVirtue);
                        d.translit = s(etTranslit);
                        d.translation = s(etTranslation);
                        d.guidance = DhikrRepository.buildGuidance(text);
                        repo.updateCustom(d);
                    } else {
                        repo.addCustom(text, countValue, s(etVirtue), s(etTranslit), s(etTranslation));
                    }
                    if (onChanged != null) onChanged.onChanged();
                    if (refresh != null) refresh.run();
                });

        androidx.appcompat.app.AlertDialog dialog = builder.create();
        if (editing) {
            dialog.setButton(android.content.DialogInterface.BUTTON_NEUTRAL, L10n.t("delete_dhikr"),
                    (d, which) -> {
                        new MaterialAlertDialogBuilder(ctx)
                                .setTitle(L10n.t("confirm_delete"))
                                .setNegativeButton(L10n.t("cancel"), null)
                                .setPositiveButton(L10n.t("delete_dhikr"), (dd, w) -> {
                                    repo.deleteCustom(existing.id);
                                    if (onChanged != null) onChanged.onChanged();
                                    if (refresh != null) refresh.run();
                                }).show();
                    });
        }
        dialog.show();
    }

    private static String s(TextInputEditText e) { return e.getText() != null ? e.getText().toString().trim() : ""; }

    private static int parseInt(String s) {
        if (s == null) return 0;
        s = s.trim();
        if (s.isEmpty()) return 0;
        try { return Integer.parseInt(s.replaceAll("[^0-9]", "")); } catch (Exception e) { return 0; }
    }
}
