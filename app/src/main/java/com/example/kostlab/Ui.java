package com.example.kostlab;
import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.drawable.GradientDrawable;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.animation.DecelerateInterpolator;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.transition.TransitionManager;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import com.google.android.material.datepicker.MaterialDatePicker;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.android.material.timepicker.MaterialTimePicker;
import com.google.android.material.timepicker.TimeFormat;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;

/** Helper tampilan: format, badge status, animasi, validasi, picker, dialog field, form yang bisa dilipat. */
public class Ui {
    public static int dp(Context c, int v) { return Math.round(v * c.getResources().getDisplayMetrics().density); }
    public static String rp(long v) { return String.format(Locale.US, "Rp %,d", v); }
    public static SimpleDateFormat dateFormat() { return new SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.ENGLISH); }
    public static String nz(String s) { return s == null || s.isEmpty() ? "-" : s; }
    /** Data lama menyimpan nama sebagai "Kamar 101 - Budi"; tampilkan hanya "Budi". */
    public static String clean(String s) { return s == null ? "-" : s.replaceFirst("^(Kamar|Room)\\s+\\S+\\s+-\\s+", ""); }
    public static String initial(String s) { return s == null || s.trim().isEmpty() ? "?" : s.trim().substring(0, 1).toUpperCase(Locale.ROOT); }
    public static String greeting() {
        int h = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
        return h < 12 ? "Good morning" : h < 17 ? "Good afternoon" : "Good evening";
    }

    // ---------- status ----------
    /** @return {warna latar, warna teks} untuk sebuah status */
    public static int[] statusColors(Context c, String text) {
        int bg, fg;
        if (text == null) text = "";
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
        return new int[]{ContextCompat.getColor(c, bg), ContextCompat.getColor(c, fg)};
    }

    public static void badge(TextView t, String text) {
        if (text == null || text.isEmpty()) { t.setVisibility(View.GONE); return; }
        Context c = t.getContext();
        int[] col = statusColors(c, text);
        GradientDrawable g = new GradientDrawable();
        g.setCornerRadius(dp(c, 12)); g.setColor(col[0]);
        t.setBackground(g); t.setTextColor(col[1]);
        t.setText(text); t.setVisibility(View.VISIBLE);
    }

    /** Beri ikon + warna pada kotak ikon (tile menu / kartu statistik). */
    public static void tile(View wrap, ImageView icon, int iconRes, int bgColorRes, int fgColorRes) {
        Context c = wrap.getContext();
        wrap.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(c, bgColorRes)));
        icon.setImageResource(iconRes);
        icon.setImageTintList(ColorStateList.valueOf(ContextCompat.getColor(c, fgColorRes)));
    }

    // ---------- animasi ----------
    /** Efek tekan: kartu mengecil sedikit saat disentuh. */
    @SuppressLint("ClickableViewAccessibility")
    public static void pressable(View v) {
        v.setOnTouchListener((view, e) -> {
            switch (e.getAction()) {
                case MotionEvent.ACTION_DOWN: view.animate().scaleX(0.97f).scaleY(0.97f).setDuration(90).start(); break;
                case MotionEvent.ACTION_UP: case MotionEvent.ACTION_CANCEL: view.animate().scaleX(1f).scaleY(1f).setDuration(120).start(); break;
                default: break;
            }
            return false;
        });
    }
    public static void shake(View v) {
        ObjectAnimator.ofFloat(v, "translationX", 0f, 22f, -22f, 14f, -14f, 6f, -6f, 0f).setDuration(450).start();
    }
    /** Angka berjalan naik/turun ke nilai baru (dipakai di kartu statistik dan saldo). */
    public static void animateNumber(TextView t, long to, boolean asRupiah) {
        Object tag = t.getTag();
        long from = tag instanceof Long ? (Long) tag : 0L;
        t.setTag(to);
        if (from == to) { t.setText(asRupiah ? rp(to) : String.valueOf(to)); return; }
        ValueAnimator a = ValueAnimator.ofFloat(0f, 1f);
        a.setDuration(650); a.setInterpolator(new DecelerateInterpolator());
        a.addUpdateListener(an -> {
            long v = from + (long) ((to - from) * an.getAnimatedFraction());
            t.setText(asRupiah ? rp(v) : String.valueOf(v));
        });
        a.start();
    }
    public static void fadeSlideIn(View v, long delay) {
        v.setAlpha(0f); v.setTranslationY(dp(v.getContext(), 18));
        v.animate().alpha(1f).translationY(0f).setStartDelay(delay).setDuration(280).start();
    }

    // ---------- validasi ----------
    public static TextInputLayout til(View v) {
        ViewParent p = v.getParent();
        while (p != null && !(p instanceof TextInputLayout)) p = p.getParent();
        return (TextInputLayout) p;
    }
    /** Tampilkan pesan error merah di bawah field dan fokuskan. */
    public static void error(EditText et, String msg) {
        TextInputLayout t = til(et);
        if (t != null) t.setError(msg); else et.setError(msg);
        et.requestFocus();
    }
    /** Hapus pesan error otomatis begitu pengguna mengetik lagi. */
    public static void clearOnType(EditText... ets) {
        for (EditText et : ets) et.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) {}
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) {}
            @Override public void afterTextChanged(Editable s) {
                TextInputLayout t = til(et);
                if (t != null && t.getError() != null) t.setError(null);
            }
        });
    }

    // ---------- snackbar & picker ----------
    public static void undo(Activity a, String msg, Runnable onUndo) {
        Snackbar.make(a.findViewById(android.R.id.content), msg, Snackbar.LENGTH_LONG).setAction("Undo", v -> onUndo.run()).show();
    }
    /** Ubah EditText jadi field pemilih tanggal (dan jam, kalau withTime). */
    public static void dateField(AppCompatActivity a, EditText et, boolean withTime) {
        et.setInputType(InputType.TYPE_NULL); et.setFocusable(false); et.setClickable(true);
        et.setOnClickListener(v -> {
            MaterialDatePicker<Long> picker = MaterialDatePicker.Builder.datePicker().setTitleText("Select date").build();
            picker.addOnPositiveButtonClickListener(sel -> {
                SimpleDateFormat f = new SimpleDateFormat("MMM d, yyyy", Locale.ENGLISH);
                f.setTimeZone(TimeZone.getTimeZone("UTC"));
                String day = f.format(new Date(sel));
                if (!withTime) { et.setText(day); return; }
                MaterialTimePicker tp = new MaterialTimePicker.Builder().setTimeFormat(TimeFormat.CLOCK_24H).setHour(10).setMinute(0).setTitleText("Select time").build();
                tp.addOnPositiveButtonClickListener(x -> et.setText(String.format(Locale.ENGLISH, "%s, %02d:%02d", day, tp.getHour(), tp.getMinute())));
                tp.show(a.getSupportFragmentManager(), "time");
            });
            picker.show(a.getSupportFragmentManager(), "date");
        });
    }

    // ---------- dialog helpers ----------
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

    // ---------- form yang bisa dilipat (id: formCard, formHeader, formBody, formArrow) ----------
    public static void formToggle(Activity a) {
        View header = a.findViewById(R.id.formHeader), body = a.findViewById(R.id.formBody), arrow = a.findViewById(R.id.formArrow);
        ViewGroup page = (ViewGroup) a.findViewById(R.id.formCard).getParent();
        header.setOnClickListener(v -> {
            TransitionManager.beginDelayedTransition(page);
            boolean open = body.getVisibility() == View.VISIBLE;
            body.setVisibility(open ? View.GONE : View.VISIBLE);
            arrow.animate().rotation(open ? 0 : 180).setDuration(180).start();
        });
    }
    public static void formClose(Activity a) {
        TransitionManager.beginDelayedTransition((ViewGroup) a.findViewById(R.id.formCard).getParent());
        a.findViewById(R.id.formBody).setVisibility(View.GONE);
        a.findViewById(R.id.formArrow).animate().rotation(0).setDuration(180).start();
    }
}
