package com.example.kostlab;
import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.widget.*;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.*;
import java.util.*;

public class ServiceRequestActivity extends BaseActivity {
    List<DocumentSnapshot> reqs = new ArrayList<>();
    @Override protected void onCreate(Bundle b) {
        super.onCreate(b); setContentView(R.layout.activity_service);
        boolean admin = "Admin".equals(getIntent().getStringExtra("role"));
        Spinner sp = findViewById(R.id.spType);
        EditText sched = findViewById(R.id.etSchedule), note = findViewById(R.id.etNote);
        RowList list = new RowList(findViewById(R.id.lvReq), admin ? "No service requests." : "You have not made any requests.");
        ListFilter filter = new ListFilter(list, findViewById(R.id.filterBar), admin ? "No service requests." : "You have not made any requests.", "All", "Pending", "Approved", "Rejected");
        sp.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, new String[]{"Cleaning Service", "Laundry", "AC Service"}));
        if (admin) findViewById(R.id.formCard).setVisibility(View.GONE); else Ui.formToggle(this);
        Ui.dateField(this, sched, true);
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        String uid = FirebaseAuth.getInstance().getUid();
        String[] info = {"", ""};
        db.collection("users").document(uid).get().addOnSuccessListener(d -> { info[0] = String.valueOf(d.getString("roomNo")); info[1] = String.valueOf(d.getString("name")); });
        Query q = admin ? db.collection("service_requests") : db.collection("service_requests").whereEqualTo("userId", uid);
        q.addSnapshotListener((s, e) -> {
            if (s == null) return; reqs.clear(); reqs.addAll(s.getDocuments());
            Collections.sort(reqs, (x, y) -> { Date a = x.getDate("date"), c = y.getDate("date"); return a == null || c == null ? 0 : c.compareTo(a); });
            List<Row> out = new ArrayList<>();
            for (DocumentSnapshot d : reqs) {
                String nt = d.getString("note");
                out.add(new Row(Ui.nz(d.getString("type"))).sub("Room " + Ui.nz(d.getString("roomNo")) + " \u00B7 " + Ui.clean(d.getString("userName")))
                    .body("Schedule: " + Ui.nz(d.getString("schedule")) + (nt == null || nt.isEmpty() ? "" : "\n" + nt)).badge(d.getString("status")).lead(Ui.nz(d.getString("roomNo"))));
            }
            filter.set(out);
        });
        findViewById(R.id.btnSend).setOnClickListener(v -> {
            if (sched.getText().toString().trim().isEmpty()) { Toast.makeText(this, "Enter your preferred schedule", Toast.LENGTH_SHORT).show(); return; }
            Map<String, Object> m = new HashMap<>();
            m.put("userId", uid); m.put("userName", info[1]); m.put("roomNo", info[0]); m.put("type", sp.getSelectedItem().toString());
            m.put("schedule", sched.getText().toString().trim()); m.put("note", note.getText().toString().trim()); m.put("status", "Pending"); m.put("date", new Date());
            db.collection("service_requests").add(m).addOnSuccessListener(x -> { sched.setText(""); note.setText(""); Ui.formClose(this); Toast.makeText(this, "Request sent, waiting for the owner's approval", Toast.LENGTH_LONG).show(); });
        });
        list.onClick(pos -> {
            if (!admin) return;
            DocumentSnapshot r = reqs.get(pos);
            if (!"Pending".equals(r.getString("status"))) { Toast.makeText(this, "Status: " + r.getString("status"), Toast.LENGTH_SHORT).show(); return; }
            new MaterialAlertDialogBuilder(this).setTitle(r.getString("type") + " - Room " + r.getString("roomNo")).setMessage("Schedule: " + r.getString("schedule") + "\n" + Ui.nz(r.getString("note")))
                .setPositiveButton("Approve", (dd, w) -> askFee(r))
                .setNegativeButton("Reject", (dd, w) -> { r.getReference().update("status", "Rejected"); Notif.send(r.getString("userId"), "Request rejected", r.getString("type") + " (" + r.getString("schedule") + ") was rejected by the owner"); })
                .setNeutralButton("Cancel", null).show();
        });
    }
    void askFee(DocumentSnapshot r) {
        LinearLayout l = Ui.column(this);
        TextInputLayout fee = Ui.field(this, "Service fee (Rp), leave empty if free", InputType.TYPE_CLASS_NUMBER, null);
        Ui.add(l, fee);
        new MaterialAlertDialogBuilder(this).setTitle("Service fee").setView(l).setPositiveButton("Approve", (dd, w) -> {
            String f = Ui.text(fee); long amount;
            try { amount = f.isEmpty() ? 0 : Long.parseLong(f); } catch (NumberFormatException ex) { Toast.makeText(this, "Invalid amount", Toast.LENGTH_SHORT).show(); return; }
            r.getReference().update("status", "Approved");
            String msg = r.getString("type") + " approved for " + r.getString("schedule");
            if (amount > 0) {
                Map<String, Object> p = new HashMap<>();
                p.put("userId", r.getString("userId")); p.put("userName", r.getString("userName")); p.put("roomNo", r.getString("roomNo"));
                p.put("category", r.getString("type")); p.put("month", "Schedule: " + r.getString("schedule")); p.put("amount", amount); p.put("paidAmount", 0L);
                p.put("dueDate", r.getString("schedule")); p.put("status", "Unpaid"); p.put("proof", "");
                FirebaseFirestore.getInstance().collection("payments").add(p);
                msg += ". A bill of " + Ui.rp(amount) + " has been created.";
            }
            Notif.send(r.getString("userId"), "Request approved", msg);
        }).setNegativeButton("Cancel", null).show();
    }
}
