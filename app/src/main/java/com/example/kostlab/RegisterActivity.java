package com.example.kostlab;
import android.os.Bundle;
import android.util.Patterns;
import android.widget.*;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.*;

public class RegisterActivity extends BaseActivity {
    @Override protected void onCreate(Bundle b) {
        super.onCreate(b); setContentView(R.layout.activity_register);
        EditText name = findViewById(R.id.etName), email = findViewById(R.id.etEmail), phone = findViewById(R.id.etPhone), room = findViewById(R.id.etRoom),
                 pass = findViewById(R.id.etPassword), conf = findViewById(R.id.etConfirm);
        RadioGroup gender = findViewById(R.id.rgGender);
        CheckBox agree = findViewById(R.id.cbAgree);
        Button register = findViewById(R.id.btnRegister);
        Ui.clearOnType(name, email, phone, room, pass, conf);
        register.setOnClickListener(v -> {
            String n = name.getText().toString().trim(), em = email.getText().toString().trim(), ph = phone.getText().toString().trim(), rm = room.getText().toString().trim(), pw = pass.getText().toString();
            String r = "User"; // admin dibuat manual lewat Firebase Console
            if (n.isEmpty()) { Ui.error(name, "Enter your full name"); Ui.shake(register); return; }
            if (!Patterns.EMAIL_ADDRESS.matcher(em).matches()) { Ui.error(email, "Enter a valid email address"); Ui.shake(register); return; }
            if (ph.isEmpty()) { Ui.error(phone, "Enter your phone number"); Ui.shake(register); return; }
            if (rm.isEmpty()) { Ui.error(room, "Enter your room number"); Ui.shake(register); return; }
            if (gender.getCheckedRadioButtonId() == -1) { toast("Please select a gender"); Ui.shake(gender); return; }
            if (pw.length() < 6) { Ui.error(pass, "Password must be at least 6 characters"); Ui.shake(register); return; }
            if (!pw.equals(conf.getText().toString())) { Ui.error(conf, "Passwords do not match"); Ui.shake(register); return; }
            if (!agree.isChecked()) { toast("Please accept the boarding house rules first"); Ui.shake(agree); return; }
            String g = gender.getCheckedRadioButtonId() == R.id.rbMale ? "Male" : "Female";
            register.setEnabled(false); register.setText("Creating account...");
            FirebaseAuth.getInstance().createUserWithEmailAndPassword(em, pw).addOnSuccessListener(res -> {
                Map<String, Object> u = new HashMap<>();
                u.put("name", n); u.put("email", em); u.put("phone", ph); u.put("gender", g); u.put("roomNo", rm); u.put("role", r);
                FirebaseFirestore.getInstance().collection("users").document(res.getUser().getUid()).set(u)
                    .addOnSuccessListener(x -> { toast("Account created successfully"); finish(); });
            }).addOnFailureListener(x -> {
                register.setEnabled(true); register.setText("Create account");
                toast("Registration failed: " + x.getMessage());
            });
        });
    }
    void toast(String s) { Toast.makeText(this, s, Toast.LENGTH_SHORT).show(); }
}
