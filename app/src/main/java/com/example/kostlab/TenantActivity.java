package com.example.kostlab;
import android.os.Bundle;
import android.widget.*;
import com.google.firebase.firestore.*;
import java.util.*;

public class TenantActivity extends BaseActivity {
    @Override protected void onCreate(Bundle b) {
        super.onCreate(b); setContentView(R.layout.activity_tenant);
        TextView count = findViewById(R.id.tvTenantCount);
        RowList rows = new RowList(findViewById(R.id.lvTenants), "No residents have registered yet.");
        FirebaseFirestore.getInstance().collection("users").whereEqualTo("role", "User").addSnapshotListener((s, e) -> {
            if (s == null) return;
            List<DocumentSnapshot> list = new ArrayList<>(s.getDocuments());
            Collections.sort(list, (x, y) -> {
                String a = Ui.nz(x.getString("roomNo")), c = Ui.nz(y.getString("roomNo"));
                return a.length() != c.length() ? a.length() - c.length() : a.compareTo(c);
            });
            List<Row> out = new ArrayList<>();
            for (DocumentSnapshot d : list)
                out.add(new Row(Ui.nz(d.getString("name"))).sub("Phone: " + Ui.nz(d.getString("phone"))).badge("Room " + Ui.nz(d.getString("roomNo"))));
            count.setText(String.valueOf(list.size()));
            rows.show(out);
        });
    }
}
