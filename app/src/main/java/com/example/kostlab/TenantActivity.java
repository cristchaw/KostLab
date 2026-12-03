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
        ListFilter filter = new ListFilter(rows, findViewById(R.id.filterBar), "No residents have registered yet.");
        FirebaseFirestore.getInstance().collection("users").whereEqualTo("role", "User").addSnapshotListener((s, e) -> {
            if (s == null) return;
            List<DocumentSnapshot> list = new ArrayList<>(s.getDocuments());
            Collections.sort(list, (x, y) -> {
                String a = Ui.nz(x.getString("roomNo")), c = Ui.nz(y.getString("roomNo"));
                return a.length() != c.length() ? a.length() - c.length() : a.compareTo(c);
            });
            List<Row> out = new ArrayList<>();
            for (DocumentSnapshot d : list) {
                String g = d.getString("gender");
                out.add(new Row(Ui.nz(d.getString("name")))
                    .sub("Phone: " + Ui.nz(d.getString("phone")) + (g == null ? "" : " \u00B7 " + g))
                    .badge("Room " + Ui.nz(d.getString("roomNo"))).lead(Ui.initial(d.getString("name"))));
            }
            Ui.animateNumber(count, list.size(), false);
            filter.set(out);
        });
    }
}
