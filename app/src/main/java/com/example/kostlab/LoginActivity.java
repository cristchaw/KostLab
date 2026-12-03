package com.example.kostlab;
import android.content.Intent;
import android.os.Bundle;
import android.widget.*;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

public class LoginActivity extends BaseActivity {
    FirebaseAuth auth; FirebaseFirestore db; Button login;
    @Override protected void onCreate(Bundle b) {
        super.onCreate(b); setContentView(R.layout.activity_login);
        auth = FirebaseAuth.getInstance(); db = FirebaseFirestore.getInstance();
        if (auth.getCurrentUser() != null) { goDashboard(auth.getCurrentUser().getUid()); return; }
        EditText e = findViewById(R.id.etEmail), p = findViewById(R.id.etPassword);
        login = findViewById(R.id.btnLogin);
        login.setOnClickListener(v -> {
            String em = e.getText().toString().trim(), pw = p.getText().toString();
            if (em.isEmpty() || pw.isEmpty()) { Toast.makeText(this, "Enter your email and password", Toast.LENGTH_SHORT).show(); return; }
            login.setEnabled(false); login.setText("Signing in...");
            auth.signInWithEmailAndPassword(em, pw)
                .addOnSuccessListener(r -> goDashboard(r.getUser().getUid()))
                .addOnFailureListener(x -> { resetButton(); Toast.makeText(this, "Sign in failed: " + x.getMessage(), Toast.LENGTH_LONG).show(); });
        });
        findViewById(R.id.tvRegister).setOnClickListener(v -> startActivity(new Intent(this, RegisterActivity.class)));
    }
    void resetButton() { if (login != null) { login.setEnabled(true); login.setText("Sign in"); } }
    void goDashboard(String uid) {
        db.collection("users").document(uid).get().addOnSuccessListener(d -> {
            Intent i = new Intent(this, DashboardActivity.class);
            i.putExtra("role", d.getString("role")); i.putExtra("name", d.getString("name"));
            startActivity(i); finish();
        }).addOnFailureListener(x -> { resetButton(); Toast.makeText(this, "Could not load your account: " + x.getMessage(), Toast.LENGTH_LONG).show(); });
    }
}
