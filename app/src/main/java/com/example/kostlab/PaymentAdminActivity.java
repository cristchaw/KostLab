package com.example.kostlab;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.util.Base64;
import android.widget.*;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.firebase.firestore.*;
import java.util.*;

public class PaymentAdminActivity extends BaseActivity {
    List<String> ids = new ArrayList<>(), names = new ArrayList<>(), plain = new ArrayList<>(), rooms = new ArrayList<>(), catNames = new ArrayList<>();
    List<DocumentSnapshot> pays = new ArrayList<>();
    long num(String s) { try { return Long.parseLong(s); } catch (NumberFormatException e) { return -1; } }
    long n(DocumentSnapshot d, String k) { Long l = d.getLong(k); return l == null ? 0 : l; }
    @Override protected void onCreate(Bundle b) {
        super.onCreate(b); setContentView(R.layout.activity_payment_admin);
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        Spinner sp = findViewById(R.id.spTenant), sc = findViewById(R.id.spCategory);
        EditText desc = findViewById(R.id.etMonth), amount = findViewById(R.id.etAmount), paid = findViewById(R.id.etPaid), due = findViewById(R.id.etDue);
        RowList list = new RowList(findViewById(R.id.lvPayments), "No bills yet.");
        ListFilter filter = new ListFilter(list, findViewById(R.id.filterBar), "No bills yet.", "All", "Unpaid", "Pending Verification", "Paid", "Rejected");
        Ui.formToggle(this);
        Ui.dateField(this, due, false);
        ArrayAdapter<String> spAd = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, names);
        ArrayAdapter<String> scAd = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, catNames);
        sp.setAdapter(spAd); sc.setAdapter(scAd);
        db.collection("users").whereEqualTo("role", "User").get().addOnSuccessListener(s -> {
            for (DocumentSnapshot x : s) {
                ids.add(x.getId()); rooms.add(String.valueOf(x.getString("roomNo"))); plain.add(String.valueOf(x.getString("name")));
                names.add("Room " + x.getString("roomNo") + " - " + x.getString("name"));
            }
            spAd.notifyDataSetChanged();
        });
        db.collection("categories").addSnapshotListener((s, e) -> {
            if (s == null) return; catNames.clear();
            for (DocumentSnapshot x : s) catNames.add(x.getString("name"));
            scAd.notifyDataSetChanged();
        });
        db.collection("payments").addSnapshotListener((s, e) -> {
            if (s == null) return; pays.clear(); List<Row> out = new ArrayList<>();
            for (DocumentSnapshot x : s) {
                pays.add(x);
                long am = n(x, "amount"), pd = n(x, "paidAmount");
                boolean ext = "Requested".equals(x.getString("extStatus"));
                out.add(new Row(Ui.nz(x.getString("category")) + " \u00B7 " + Ui.nz(x.getString("month")))
                    .sub("Room " + Ui.nz(x.getString("roomNo")) + " \u00B7 " + Ui.clean(x.getString("userName")))
                    .body("Billed " + Ui.rp(am) + "  \u00B7  Paid " + Ui.rp(pd) + "  \u00B7  Balance " + Ui.rp(am - pd))
                    .meta("Due " + Ui.nz(x.getString("dueDate")) + (ext ? "  \u00B7  Extension requested" : ""))
                    .badge(x.getString("status")).lead(Ui.nz(x.getString("roomNo"))));
            }
            filter.set(out);
        });
        findViewById(R.id.btnCreate).setOnClickListener(v -> {
            String m = desc.getText().toString().trim(), a = amount.getText().toString().trim(), pd = paid.getText().toString().trim(), d = due.getText().toString().trim();
            if (catNames.isEmpty()) { Toast.makeText(this, "Create a bill category first", Toast.LENGTH_SHORT).show(); return; }
            if (ids.isEmpty() || m.isEmpty() || a.isEmpty() || d.isEmpty()) { Toast.makeText(this, "Please complete the bill details", Toast.LENGTH_SHORT).show(); return; }
            long am = num(a), pa = pd.isEmpty() ? 0 : num(pd);
            if (am < 0 || pa < 0) { Toast.makeText(this, "Invalid amount", Toast.LENGTH_SHORT).show(); return; }
            int i = sp.getSelectedItemPosition(); String cat = sc.getSelectedItem().toString();
            Map<String, Object> p = new HashMap<>();
            p.put("userId", ids.get(i)); p.put("userName", plain.get(i)); p.put("roomNo", rooms.get(i)); p.put("category", cat); p.put("month", m);
            p.put("amount", am); p.put("paidAmount", pa); p.put("dueDate", d); p.put("status", pa >= am ? "Paid" : "Unpaid"); p.put("proof", "");
            db.collection("payments").add(p).addOnSuccessListener(x -> {
                Map<String, Object> nt = new HashMap<>();
                nt.put("userId", ids.get(i)); nt.put("title", "New bill: " + cat);
                nt.put("message", m + " - " + Ui.rp(am - pa) + ", due " + d); nt.put("date", new Date()); nt.put("read", false);
                db.collection("notifications").add(nt);
                desc.setText(""); amount.setText(""); paid.setText(""); due.setText(""); Ui.formClose(this);
                Toast.makeText(this, "Bill created", Toast.LENGTH_SHORT).show();
            });
        });
        list.onClick(pos -> {
            DocumentSnapshot p = pays.get(pos); String uid = p.getString("userId"); String who = Ui.clean(p.getString("userName"));
            if ("Requested".equals(p.getString("extStatus"))) {
                new MaterialAlertDialogBuilder(this).setTitle("Extension request from " + who)
                    .setMessage("New due date: " + p.getString("extDate") + "\nReason: " + Ui.nz(p.getString("extReason")))
                    .setPositiveButton("Approve", (dd, w) -> {
                        Map<String, Object> u = new HashMap<>(); u.put("dueDate", p.getString("extDate")); u.put("extStatus", "Approved");
                        p.getReference().update(u); Notif.send(uid, "Extension approved", "New due date: " + p.getString("extDate"));
                    })
                    .setNegativeButton("Reject", (dd, w) -> { p.getReference().update("extStatus", "Rejected"); Notif.send(uid, "Extension rejected", "Please pay before " + p.getString("dueDate")); })
                    .setNeutralButton("Cancel", null).show();
                return;
            }
            if (!"Pending Verification".equals(p.getString("status"))) { Toast.makeText(this, "Status: " + p.getString("status"), Toast.LENGTH_SHORT).show(); return; }
            ImageView iv = new ImageView(this); iv.setAdjustViewBounds(true);
            byte[] bytes = Base64.decode(p.getString("proof"), Base64.DEFAULT);
            iv.setImageBitmap(BitmapFactory.decodeByteArray(bytes, 0, bytes.length));
            new MaterialAlertDialogBuilder(this).setTitle("Verify payment from " + who).setView(iv)
                .setPositiveButton("Approve (Paid)", (dd, w) -> {
                    Map<String, Object> u = new HashMap<>(); u.put("status", "Paid"); u.put("paidAmount", p.getLong("amount")); p.getReference().update(u);
                    Notif.send(uid, "Payment received", p.getString("category") + " - " + p.getString("month") + " has been paid in full");
                })
                .setNegativeButton("Reject", (dd, w) -> { p.getReference().update("status", "Rejected"); Notif.send(uid, "Payment proof rejected", "Please upload a new proof for " + p.getString("category")); })
                .setNeutralButton("Cancel", null).show();
        });
    }
}
