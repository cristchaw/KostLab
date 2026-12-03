package com.example.kostlab;
import android.graphics.*;
import android.os.Bundle;
import android.text.InputType;
import android.util.Base64;
import android.widget.*;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.*;
import java.io.*;
import java.util.*;

public class MyPaymentActivity extends BaseActivity {
    String pendingId;
    List<DocumentSnapshot> pays = new ArrayList<>();
    ActivityResultLauncher<String> picker = registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
        if (uri == null || pendingId == null) return;
        try {
            BitmapFactory.Options op = new BitmapFactory.Options(); op.inSampleSize = 2;
            Bitmap bm = BitmapFactory.decodeStream(getContentResolver().openInputStream(uri), null, op);
            int w = Math.min(800, bm.getWidth()), h = bm.getHeight() * w / bm.getWidth();
            bm = Bitmap.createScaledBitmap(bm, w, h, true);
            ByteArrayOutputStream o = new ByteArrayOutputStream();
            bm.compress(Bitmap.CompressFormat.JPEG, 60, o);
            Map<String, Object> u = new HashMap<>();
            u.put("proof", Base64.encodeToString(o.toByteArray(), Base64.NO_WRAP)); u.put("status", "Pending Verification");
            FirebaseFirestore.getInstance().collection("payments").document(pendingId).update(u)
                .addOnSuccessListener(x -> Toast.makeText(this, "Proof sent, waiting for verification", Toast.LENGTH_SHORT).show());
        } catch (Exception e) { Toast.makeText(this, "Could not process the image", Toast.LENGTH_SHORT).show(); }
    });

    void askExtension(DocumentSnapshot p) {
        LinearLayout l = Ui.column(this);
        TextInputLayout d = Ui.field(this, "New due date (e.g. Dec 20, 2026)", InputType.TYPE_CLASS_TEXT, null);
        TextInputLayout r = Ui.field(this, "Reason", InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES, null);
        Ui.add(l, d); Ui.add(l, r);
        Ui.dateField(this, d.getEditText(), false);
        new MaterialAlertDialogBuilder(this).setTitle("Request an extension").setView(l).setPositiveButton("Send", (dd, w) -> {
            if (Ui.text(d).isEmpty()) { Toast.makeText(this, "Enter the new due date", Toast.LENGTH_SHORT).show(); return; }
            Map<String, Object> u = new HashMap<>();
            u.put("extStatus", "Requested"); u.put("extDate", Ui.text(d)); u.put("extReason", Ui.text(r));
            p.getReference().update(u).addOnSuccessListener(x -> Toast.makeText(this, "Request sent to the owner", Toast.LENGTH_SHORT).show());
        }).setNegativeButton("Cancel", null).show();
    }

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b); setContentView(R.layout.activity_my_payment);
        RowList list = new RowList(findViewById(R.id.lvPayments), "You have no bills yet.");
        ListFilter filter = new ListFilter(list, findViewById(R.id.filterBar), "You have no bills yet.", "All", "Unpaid", "Pending Verification", "Paid", "Rejected");
        TextView outstanding = findViewById(R.id.tvOutstanding), outSub = findViewById(R.id.tvOutstandingSub);
        FirebaseFirestore.getInstance().collection("payments").whereEqualTo("userId", FirebaseAuth.getInstance().getUid())
            .addSnapshotListener((s, e) -> {
                if (s == null) return; pays.clear(); List<Row> out = new ArrayList<>();
                long owed = 0; int open = 0;
                for (DocumentSnapshot x : s) {
                    pays.add(x);
                    long am = x.getLong("amount") == null ? 0 : x.getLong("amount"), pd = x.getLong("paidAmount") == null ? 0 : x.getLong("paidAmount");
                    String cat = x.getString("category") == null ? "Room Rent" : x.getString("category"), st = x.getString("status"), ext = x.getString("extStatus");
                    if (!"Paid".equals(st)) { owed += Math.max(0, am - pd); open++; }
                    out.add(new Row(cat + " \u00B7 " + Ui.nz(x.getString("month")))
                        .body("Billed " + Ui.rp(am) + "  \u00B7  Paid " + Ui.rp(pd) + "  \u00B7  Balance " + Ui.rp(am - pd))
                        .meta("Due " + Ui.nz(x.getString("dueDate")) + (ext == null ? "" : "  \u00B7  Extension: " + ext))
                        .badge(st));
                }
                outstanding.setText(Ui.rp(owed));
                outSub.setText(open == 0 ? "You are all paid up" : open + " unpaid bill(s)");
                filter.set(out);
            });
        list.onClick(pos -> {
            DocumentSnapshot p = pays.get(pos); String st = p.getString("status");
            if ("Unpaid".equals(st) || "Rejected".equals(st))
                new MaterialAlertDialogBuilder(this).setTitle("Bill: " + Ui.nz(p.getString("month"))).setItems(new String[]{"Pay now (upload proof)", "Request an extension"}, (dd, w) -> {
                    if (w == 0) { pendingId = p.getId(); picker.launch("image/*"); } else askExtension(p);
                }).show();
            else Toast.makeText(this, "Status: " + st, Toast.LENGTH_SHORT).show();
        });
    }
}
