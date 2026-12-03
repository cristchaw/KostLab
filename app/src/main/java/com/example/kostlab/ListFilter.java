package com.example.kostlab;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.textfield.TextInputEditText;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Kotak pencarian + chip filter status untuk sebuah RowList. Panggil set(rows) sebagai ganti list.show(rows). */
public class ListFilter {
    private final RowList list;
    private final String emptyAll;
    private List<Row> all = new ArrayList<>();
    private String status = null, query = "";

    /** @param chips label chip; yang pertama harus "All". Kosongkan untuk pencarian saja. */
    public ListFilter(RowList list, View bar, String emptyAll, String... chips) {
        this.list = list; this.emptyAll = emptyAll;
        TextInputEditText search = bar.findViewById(R.id.filterSearch);
        ChipGroup group = bar.findViewById(R.id.filterChips);
        View scroll = bar.findViewById(R.id.filterScroll);
        search.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) {}
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) {}
            @Override public void afterTextChanged(Editable s) { query = s.toString().trim().toLowerCase(Locale.ROOT); apply(); }
        });
        if (chips.length == 0) { scroll.setVisibility(View.GONE); return; }
        LayoutInflater inf = LayoutInflater.from(bar.getContext());
        for (String label : chips) {
            Chip chip = (Chip) inf.inflate(R.layout.item_chip, group, false);
            chip.setId(View.generateViewId()); chip.setText(label); group.addView(chip);
        }
        group.check(group.getChildAt(0).getId());
        group.setOnCheckedStateChangeListener((g, ids) -> {
            if (ids.isEmpty()) status = null;
            else {
                Chip sel = g.findViewById(ids.get(0));
                String t = sel.getText().toString();
                status = "All".equals(t) ? null : t;
            }
            apply();
        });
    }

    public void set(List<Row> rows) {
        for (int i = 0; i < rows.size(); i++) rows.get(i).ref = i;
        all = rows; apply();
    }

    private String n(String s) { return s == null ? "" : s; }

    private void apply() {
        List<Row> out = new ArrayList<>();
        for (Row r : all) {
            if (status != null && !status.equals(r.badge)) continue;
            if (!query.isEmpty()) {
                String h = (n(r.title) + " " + n(r.sub) + " " + n(r.body) + " " + n(r.badge) + " " + n(r.lead)).toLowerCase(Locale.ROOT);
                if (!h.contains(query)) continue;
            }
            out.add(r);
        }
        list.show(out, all.isEmpty() ? emptyAll : "No results found");
    }
}
