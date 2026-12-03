package com.example.kostlab;
import android.app.Activity;
import android.content.Context;
import android.graphics.drawable.GradientDrawable;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import androidx.core.content.ContextCompat;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import java.text.SimpleDateFormat;
import java.util.Locale;

/** Helper kecil untuk tampilan: format uang/tanggal, badge status, field untuk dialog, form yang bisa dilipat. */
public class Ui {
    public static int dp(Context c, int v) { return Math.round(v * c.getResources().getDisplayMetrics().density); }
    public static String rp(long v) { return String.format(Locale.US, "Rp %,d", v); }
    public static SimpleDateFormat dateFormat() { return new SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.ENGLISH); }
    public static String nz(String s) { return s == null || s.isEmpty() ? "-" : s; }
    /** Data lama menyimpan nama sebagai "Kamar 101 - Budi"; tampilkan hanya "Budi". */
    public static String clean(String s) { return s == null ? "-" : s.replaceFirst("^(Kamar|Room)\\s+\\S+\\s+-\\s+", ""); }

    public static void badge(TextView t, String text) {
        if (text == null || text.isEmpty()) { t.setVisibility(View.GONE); return; }
        Context c = t.getContext();
        int bg, fg;
        switch (text) {
            case "Paid": case "Completed": case "Approved": case "Available":
                bg = R.color.green_bg; fg = R.color.green_fg; break;
            case "Unpaid": case "Rejected":
                bg = R.color.red_bg; fg = R.color.red_fg; break;
            case "Pending": case "Pending Verification": case "Maintenance": case "Requested":
                bg = R.color.amber_bg; fg = R.color.amber_fg; break;
            case "In Progress": case "Occupied": case "New":
                bg = R.color.blue_bg; fg = R.color.blue_fg; break;
            default:
                bg = R.color.gray_bg; fg = R.color.gray_fg;
        }
        GradientDrawable g = new GradientDrawable();
        g.setCornerRadius(dp(c, 12)); g.setColor(ContextCompat.getColor(c, bg));
        t.setBackground(g); t.setTextColor(ContextCompat.getColor(c, fg));
        t.setText(text); t.setVisibility(View.VISIBLE);
    }

    // ---- dialog helpers ----
    public static LinearLayout column(Context c) {
        LinearLayout l = new LinearLayout(c); l.setOrientation(LinearLayout.VERTICAL);
        l.setPadding(dp(c, 24), dp(c, 8), dp(c, 24), 0);
        return l;
    }
    public static TextInputLayout field(Context c, String hint, int inputType, String value) {
        TextInputLayout til = new TextInputLayout(c);
        til.setHint(hint);
        TextInputEditText et = new TextInputEditText(til.getContext());
        et.setInputType(inputType);
        if (value != null) et.setText(value);
        til.addView(et, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));
        return til;
    }
    public static String text(TextInputLayout til) { return til.getEditText() == null ? "" : til.getEditText().getText().toString().trim(); }
    public static Spinner spinner(Context c, String[] items) {
        Spinner s = new Spinner(c);
        s.setAdapter(new ArrayAdapter<>(c, android.R.layout.simple_spinner_dropdown_item, items));
        s.setBackgroundResource(R.drawable.bg_spinner);
        s.setPadding(dp(c, 12), 0, dp(c, 40), 0);
        s.setMinimumHeight(dp(c, 52));
        return s;
    }
    public static void add(LinearLayout l, View v) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.topMargin = dp(l.getContext(), 12);
        l.addView(v, lp);
    }

    // ---- form yang bisa dilipat (id: formHeader, formBody, formArrow) ----
    public static void formToggle(Activity a) {
        View header = a.findViewById(R.id.formHeader), body = a.findViewById(R.id.formBody), arrow = a.findViewById(R.id.formArrow);
        header.setOnClickListener(v -> {
            boolean open = body.getVisibility() == View.VISIBLE;
            body.setVisibility(open ? View.GONE : View.VISIBLE);
            arrow.animate().rotation(open ? 0 : 180).setDuration(150).start();
        });
    }
    public static void formClose(Activity a) {
        a.findViewById(R.id.formBody).setVisibility(View.GONE);
        a.findViewById(R.id.formArrow).setRotation(0);
    }
}
