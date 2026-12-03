package com.example.kostlab;
import android.os.Bundle;
import android.view.View;
import android.widget.*;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.*;
import java.text.SimpleDateFormat;
import java.util.*;

public class MaintenanceActivity extends BaseActivity {
    List<DocumentSnapshot> reports = new ArrayList<>();
    @Override protected void onCreate(Bundle b) {
        super.onCreate(b); setContentView(R.layout.activity_maintenance);
        boolean admin = "Admin".equals(getIntent().getStringExtra("role"));
        Spinner cat = findViewById(R.id.spCategory);
        EditText loc = findViewById(R.id.etLocation), desc = findViewById(R.id.etDesc);
        RowList list = new RowList(findViewById(R.id.lvReports), admin ? "No damage reports." : "You have not reported any issues.");
        ListFilter filter = new ListFilter(list, findViewById(R.id.filterBar), admin ? "No damage reports." : "You have not reported any issues.", "All", "Pending", "In Progress", "Completed");
        cat.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, new String[]{"AC", "Lamp", "Faucet", "Wi-Fi", "Door"}));
        if (admin) findViewById(R.id.formCard).setVisibility(View.GONE); else Ui.formToggle(this);
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        String uid = FirebaseAuth.getInstance().getUid();
        String[] roomNo = {""};
        db.collection("users").document(uid).get().addOnSuccessListener(d -> roomNo[0] = String.valueOf(d.getString("roomNo")));
        SimpleDateFormat f = Ui.dateFormat();
        Query q = admin ? db.collection("maintenance") : db.collection("maintenance").whereEqualTo("userId", uid);
        q.addSnapshotListener((s, e) -> {
            if (s == null) return; reports.clear(); reports.addAll(s.getDocuments());
            Collections.sort(reports, (x, y) -> String.valueOf(x.getString("roomNo")).compareTo(String.valueOf(y.getString("roomNo"))));
            List<Row> out = new ArrayList<>();
            for (DocumentSnapshot d : reports) {
                String lc = d.getString("location"); Date dt = d.getDate("date");
                out.add(new Row(Ui.nz(d.getString("category")) + (lc == null || lc.isEmpty() ? "" : " \u00B7 " + lc))
                    .sub("Room " + Ui.nz(d.getString("roomNo"))).body(d.getString("description")).meta(dt == null ? null : f.format(dt)).badge(d.getString("status")).lead(Ui.nz(d.getString("roomNo"))));
            }
            filter.set(out);
        });
        findViewById(R.id.btnSend).setOnClickListener(v -> {
            if (desc.getText().toString().trim().isEmpty()) { Toast.makeText(this, "Please describe the problem", Toast.LENGTH_SHORT).show(); return; }
            Map<String, Object> m = new HashMap<>();
            m.put("userId", uid); m.put("roomNo", roomNo[0]); m.put("category", cat.getSelectedItem().toString()); m.put("location", loc.getText().toString().trim());
            m.put("description", desc.getText().toString().trim()); m.put("status", "Pending"); m.put("date", new Date());
            db.collection("maintenance").add(m).addOnSuccessListener(x -> { desc.setText(""); loc.setText(""); Ui.formClose(this); Toast.makeText(this, "Report sent", Toast.LENGTH_SHORT).show(); });
        });
        list.onClick(pos -> {
            if (!admin) return;
            String[] st = {"Pending", "In Progress", "Completed"};
            new MaterialAlertDialogBuilder(this).setTitle("Update status").setItems(st, (dd, w) -> reports.get(pos).getReference().update("status", st[w])).show();
        });
    }
}
