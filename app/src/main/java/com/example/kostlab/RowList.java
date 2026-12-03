package com.example.kostlab;
import android.content.Context;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.core.content.ContextCompat;
import java.util.List;

/** Mengisi sebuah LinearLayout dengan kartu-kartu Row. Halaman tetap satu scroll (form + list). */
public class RowList {
    public interface Click { void on(int pos); }
    private final LinearLayout box;
    private final String emptyText;
    private Click click;

    public RowList(LinearLayout box, String emptyText) { this.box = box; this.emptyText = emptyText; }
    public RowList onClick(Click c) { click = c; return this; }

    public void show(List<Row> rows) {
        box.removeAllViews();
        Context c = box.getContext();
        if (rows.isEmpty()) {
            TextView t = new TextView(c);
            t.setText(emptyText); t.setGravity(Gravity.CENTER);
            t.setTextColor(ContextCompat.getColor(c, R.color.text_secondary));
            t.setPadding(0, Ui.dp(c, 32), 0, Ui.dp(c, 32));
            box.addView(t);
            return;
        }
        LayoutInflater inf = LayoutInflater.from(c);
        for (int i = 0; i < rows.size(); i++) {
            Row r = rows.get(i); final int pos = i;
            View v = inf.inflate(R.layout.item_row, box, false);
            txt(v, R.id.rowTitle, r.title); txt(v, R.id.rowSub, r.sub); txt(v, R.id.rowBody, r.body); txt(v, R.id.rowMeta, r.meta);
            Ui.badge((TextView) v.findViewById(R.id.rowBadge), r.badge);
            if (click != null) v.setOnClickListener(x -> click.on(pos));
            box.addView(v);
        }
    }

    private void txt(View root, int id, String s) {
        TextView t = root.findViewById(id);
        if (s == null || s.isEmpty()) t.setVisibility(View.GONE); else { t.setText(s); t.setVisibility(View.VISIBLE); }
    }
}
