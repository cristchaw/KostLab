package com.example.kostlab;
import android.os.Bundle;
import android.widget.*;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.firebase.firestore.*;
import java.util.*;

public class CategoryActivity extends BaseActivity {
    List<DocumentSnapshot> cats = new ArrayList<>();
    @Override protected void onCreate(Bundle b) {
        super.onCreate(b); setContentView(R.layout.activity_category);
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        EditText et = findViewById(R.id.etCat);
        RowList rows = new RowList(findViewById(R.id.lvCat), "No categories yet.");
        Ui.formToggle(this);
        db.collection("categories").addSnapshotListener((s, e) -> {
            if (s == null) return; cats.clear(); List<Row> out = new ArrayList<>();
            for (DocumentSnapshot d : s) { cats.add(d); out.add(new Row(Ui.nz(d.getString("name")))); }
            rows.show(out);
        });
        findViewById(R.id.btnAddCat).setOnClickListener(v -> {
            String n = et.getText().toString().trim();
            if (n.isEmpty()) { Toast.makeText(this, "Enter a category name", Toast.LENGTH_SHORT).show(); return; }
            Map<String, Object> m = new HashMap<>(); m.put("name", n);
            db.collection("categories").add(m).addOnSuccessListener(x -> { et.setText(""); Ui.formClose(this); });
        });
        rows.onClick(pos -> {
            DocumentSnapshot c = cats.get(pos);
            new MaterialAlertDialogBuilder(this).setTitle("Delete category?").setMessage(c.getString("name"))
                .setPositiveButton("Delete", (dd, w) -> {
                    Map<String, Object> backup = c.getData();
                    c.getReference().delete().addOnSuccessListener(x -> Ui.undo(this, "Category deleted", () -> { if (backup != null) c.getReference().set(backup); }));
                }).setNegativeButton("Cancel", null).show();
        });
    }
}
