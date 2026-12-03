package com.example.kostlab;
import android.os.Bundle;
import android.view.View;
import android.widget.*;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.firebase.firestore.*;
import java.text.SimpleDateFormat;
import java.util.*;

public class AnnouncementActivity extends BaseActivity {
    List<DocumentSnapshot> items = new ArrayList<>();
    @Override protected void onCreate(Bundle b) {
        super.onCreate(b); setContentView(R.layout.activity_announcement);
        boolean admin = "Admin".equals(getIntent().getStringExtra("role"));
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        Spinner type = findViewById(R.id.spAnnType);
        EditText title = findViewById(R.id.etAnnTitle), msg = findViewById(R.id.etAnnMsg);
        RowList list = new RowList(findViewById(R.id.lvAnn), "No announcements yet.");
        type.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item,
            new String[]{"Routine Cleaning", "AC Service", "Electricity / Water", "House Rules", "General Info"}));
        if (admin) Ui.formToggle(this); else findViewById(R.id.formCard).setVisibility(View.GONE);
        SimpleDateFormat f = Ui.dateFormat();
        db.collection("announcements").addSnapshotListener((s, e) -> {
            if (s == null) return; items.clear(); items.addAll(s.getDocuments());
            Collections.sort(items, (x, y) -> { Date a = x.getDate("date"), c = y.getDate("date"); return a == null || c == null ? 0 : c.compareTo(a); });
            List<Row> out = new ArrayList<>();
            for (DocumentSnapshot d : items) {
                Date dt = d.getDate("date");
                out.add(new Row(Ui.nz(d.getString("title"))).sub(d.getString("type")).body(d.getString("message")).meta(dt == null ? null : f.format(dt)));
            }
            list.show(out);
        });
        findViewById(R.id.btnAnnAdd).setOnClickListener(v -> {
            String t = title.getText().toString().trim(), m = msg.getText().toString().trim(), tp = type.getSelectedItem().toString();
            if (t.isEmpty() || m.isEmpty()) { Toast.makeText(this, "Enter a title and a message", Toast.LENGTH_SHORT).show(); return; }
            Map<String, Object> d = new HashMap<>(); d.put("type", tp); d.put("title", t); d.put("message", m); d.put("date", new Date());
            db.collection("announcements").add(d).addOnSuccessListener(x -> {
                // notify every resident
                db.collection("users").whereEqualTo("role", "User").get().addOnSuccessListener(us -> {
                    for (DocumentSnapshot u : us) Notif.send(u.getId(), "Kost update: " + tp, t + " - " + m);
                });
                title.setText(""); msg.setText(""); Ui.formClose(this);
                Toast.makeText(this, "Announcement sent to all residents", Toast.LENGTH_SHORT).show();
            });
        });
        list.onClick(pos -> {
            if (!admin) return;
            DocumentSnapshot d = items.get(pos);
            new MaterialAlertDialogBuilder(this).setTitle("Delete announcement?").setMessage(d.getString("title"))
                .setPositiveButton("Delete", (dd, w) -> {
                    Map<String, Object> backup = d.getData();
                    d.getReference().delete().addOnSuccessListener(x -> Ui.undo(this, "Announcement deleted", () -> { if (backup != null) d.getReference().set(backup); }));
                }).setNegativeButton("Cancel", null).show();
        });
    }
}
