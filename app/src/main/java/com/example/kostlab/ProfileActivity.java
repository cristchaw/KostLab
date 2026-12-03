package com.example.kostlab;
import android.os.Bundle;
import android.widget.*;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.*;
import java.util.*;

public class ProfileActivity extends BaseActivity {
    @Override protected void onCreate(Bundle b) {
        super.onCreate(b); setContentView(R.layout.activity_profile);
        EditText name = findViewById(R.id.etPName), phone = findViewById(R.id.etPPhone), room = findViewById(R.id.etPRoom);
        TextView email = findViewById(R.id.tvPEmail), role = findViewById(R.id.tvPRole), avatar = findViewById(R.id.tvAvatar);
        DocumentReference ref = FirebaseFirestore.getInstance().collection("users").document(FirebaseAuth.getInstance().getUid());
        ref.get().addOnSuccessListener(d -> {
            String n = d.getString("name");
            name.setText(n); phone.setText(d.getString("phone")); room.setText(d.getString("roomNo"));
            email.setText(d.getString("email")); role.setText("Admin".equals(d.getString("role")) ? "Administrator" : "Resident");
            avatar.setText(n == null || n.isEmpty() ? "?" : n.substring(0, 1).toUpperCase());
        });
        findViewById(R.id.btnPSave).setOnClickListener(v -> {
            if (name.getText().toString().trim().isEmpty()) { Toast.makeText(this, "Name cannot be empty", Toast.LENGTH_SHORT).show(); return; }
            Map<String, Object> u = new HashMap<>();
            u.put("name", name.getText().toString().trim()); u.put("phone", phone.getText().toString().trim()); u.put("roomNo", room.getText().toString().trim());
            ref.update(u).addOnSuccessListener(x -> { Toast.makeText(this, "Profile saved", Toast.LENGTH_SHORT).show(); finish(); });
        });
    }
}
