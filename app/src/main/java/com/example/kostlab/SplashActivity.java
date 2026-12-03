package com.example.kostlab;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

/** Layar pembuka beranimasi; sekaligus memutuskan ke Dashboard (sudah login) atau Login. */
public class SplashActivity extends BaseActivity {
    @Override protected void onCreate(Bundle b) {
        super.onCreate(b); setContentView(R.layout.activity_splash);
        View logo = findViewById(R.id.splashLogo), name = findViewById(R.id.splashName), tag = findViewById(R.id.splashTag);
        logo.setScaleX(0.5f); logo.setScaleY(0.5f); logo.setAlpha(0f);
        logo.animate().scaleX(1f).scaleY(1f).alpha(1f).setDuration(600).start();
        Ui.fadeSlideIn(name, 350); Ui.fadeSlideIn(tag, 550);
        new Handler(Looper.getMainLooper()).postDelayed(this::route, 1500);
    }

    void route() {
        if (isFinishing()) return;
        FirebaseUser u = FirebaseAuth.getInstance().getCurrentUser();
        if (u == null) { openLogin(); return; }
        FirebaseFirestore.getInstance().collection("users").document(u.getUid()).get().addOnSuccessListener(d -> {
            Intent i = new Intent(this, DashboardActivity.class);
            i.putExtra("role", d.getString("role")); i.putExtra("name", d.getString("name")); i.putExtra("open_notif", getIntent().getBooleanExtra("open_notif", false));
            startActivity(i); finish();
        }).addOnFailureListener(x -> openLogin());
    }
    void openLogin() { startActivity(new Intent(this, LoginActivity.class)); finish(); }
}
