package com.example.kostlab;
import android.os.Bundle;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.*;
import java.text.SimpleDateFormat;
import java.util.*;

public class NotificationActivity extends BaseActivity {
    List<DocumentSnapshot> items = new ArrayList<>();
    @Override protected void onCreate(Bundle b) {
        super.onCreate(b); setContentView(R.layout.activity_notification);
        RowList list = new RowList(findViewById(R.id.lvNotif), "You have no notifications.");
        SimpleDateFormat f = Ui.dateFormat();
        FirebaseFirestore.getInstance().collection("notifications").whereEqualTo("userId", FirebaseAuth.getInstance().getUid())
            .addSnapshotListener((s, e) -> {
                if (s == null) return; items.clear(); items.addAll(s.getDocuments());
                Collections.sort(items, (x, y) -> { Date a = x.getDate("date"), c = y.getDate("date"); return a == null || c == null ? 0 : c.compareTo(a); });
                List<Row> out = new ArrayList<>();
                for (DocumentSnapshot d : items) {
                    Date dt = d.getDate("date");
                    out.add(new Row(Ui.nz(d.getString("title"))).body(d.getString("message")).meta(dt == null ? null : f.format(dt))
                        .badge(Boolean.TRUE.equals(d.getBoolean("read")) ? null : "New"));
                }
                list.show(out);
            });
        list.onClick(pos -> items.get(pos).getReference().update("read", true));
    }
}
