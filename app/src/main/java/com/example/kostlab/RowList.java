package com.example.kostlab;
import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.util.List;

/** Mengisi LinearLayout dengan kartu Row: skeleton saat memuat, empty state, dan animasi muncul. */
public class RowList {
    public interface Click { void on(int pos); }
    private final LinearLayout box;
    private final String emptyText;
    private Click click;
    private boolean animated = false;
    private ObjectAnimator pulse;

    public RowList(LinearLayout box, String emptyText) {
        this.box = box; this.emptyText = emptyText;
        box.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
            @Override public void onViewAttachedToWindow(View v) {}
            @Override public void onViewDetachedFromWindow(View v) { stopPulse(); }
        });
        loading();
    }
    public RowList onClick(Click c) { click = c; return this; }

    /** Tiga kartu abu-abu berdenyut selama data pertama belum datang. */
    public void loading() {
        box.removeAllViews();
        LayoutInflater inf = LayoutInflater.from(box.getContext());
        for (int i = 0; i < 3; i++) box.addView(inf.inflate(R.layout.item_skeleton, box, false));
        stopPulse();
        pulse = ObjectAnimator.ofFloat(box, "alpha", 1f, 0.4f);
        pulse.setDuration(700); pulse.setRepeatCount(ValueAnimator.INFINITE); pulse.setRepeatMode(ValueAnimator.REVERSE);
        pulse.start();
    }
    private void stopPulse() {
        if (pulse != null) { pulse.cancel(); pulse = null; }
        box.setAlpha(1f);
    }

    public void show(List<Row> rows) { show(rows, emptyText); }

    public void show(List<Row> rows, String emptyMsg) {
        stopPulse(); box.removeAllViews();
        Context c = box.getContext();
        LayoutInflater inf = LayoutInflater.from(c);
        if (rows.isEmpty()) {
            View e = inf.inflate(R.layout.view_empty, box, false);
            ((TextView) e.findViewById(R.id.emptyText)).setText(emptyMsg);
            box.addView(e);
            return;
        }
        for (int i = 0; i < rows.size(); i++) {
            Row r = rows.get(i); final int pos = i;
            View v = inf.inflate(R.layout.item_row, box, false);
            txt(v, R.id.rowTitle, r.title); txt(v, R.id.rowSub, r.sub); txt(v, R.id.rowBody, r.body); txt(v, R.id.rowMeta, r.meta);
            Ui.badge((TextView) v.findViewById(R.id.rowBadge), r.badge);
            View stripe = v.findViewById(R.id.rowStripe);
            if (r.badge == null || r.badge.isEmpty()) stripe.setVisibility(View.INVISIBLE);
            else stripe.setBackgroundColor(Ui.statusColors(c, r.badge)[1]);
            TextView lead = v.findViewById(R.id.rowLead);
            if (r.lead == null || r.lead.isEmpty()) lead.setVisibility(View.GONE);
            else { lead.setText(r.lead); lead.setTextSize(r.lead.length() > 3 ? 11 : 15); lead.setVisibility(View.VISIBLE); }
            if (click != null) { v.setOnClickListener(x -> click.on(r.ref >= 0 ? r.ref : pos)); Ui.pressable(v); }
            box.addView(v);
            if (!animated) Ui.fadeSlideIn(v, Math.min(i, 8) * 45L);
        }
        animated = true;
    }

    private void txt(View root, int id, String s) {
        TextView t = root.findViewById(id);
        if (s == null || s.isEmpty()) t.setVisibility(View.GONE); else { t.setText(s); t.setVisibility(View.VISIBLE); }
    }
}
