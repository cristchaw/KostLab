package com.example.kostlab;
import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.widget.*;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.*;

public class RoomActivity extends BaseActivity {
    static final String[] STATUS = {"Available", "Occupied", "Maintenance"};
    List<DocumentSnapshot> rooms = new ArrayList<>();
    FirebaseFirestore db;

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b); setContentView(R.layout.activity_room);
        boolean admin = "Admin".equals(getIntent().getStringExtra("role"));
        EditText num = findViewById(R.id.etNumber), price = findViewById(R.id.etPrice);
        Spinner st = findViewById(R.id.spStatus);
        RowList list = new RowList(findViewById(R.id.lvRooms), "No rooms yet. Add the first one above.");
        ListFilter filter = new ListFilter(list, findViewById(R.id.filterBar), "No rooms yet. Add the first one above.", "All", "Available", "Occupied", "Maintenance");
        st.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, STATUS));
        if (admin) Ui.formToggle(this); else findViewById(R.id.formCard).setVisibility(View.GONE);
        db = FirebaseFirestore.getInstance();
        db.collection("rooms").addSnapshotListener((s, e) -> {
            if (s == null) return; rooms.clear(); rooms.addAll(s.getDocuments());
            Collections.sort(rooms, (x, y) -> {
                String a = String.valueOf(x.getString("number")), c = String.valueOf(y.getString("number"));
                return a.length() != c.length() ? a.length() - c.length() : a.compareTo(c);
            });
            List<Row> out = new ArrayList<>();
            for (DocumentSnapshot d : rooms) {
                Long p = d.getLong("price");
                out.add(new Row("Room " + Ui.nz(d.getString("number"))).sub(Ui.rp(p == null ? 0 : p) + " / month").badge(d.getString("status")).lead(Ui.nz(d.getString("number"))));
            }
            filter.set(out);
        });
        findViewById(R.id.btnAdd).setOnClickListener(v -> {
            String n = num.getText().toString().trim(), p = price.getText().toString().trim();
            if (n.isEmpty() || p.isEmpty()) { Toast.makeText(this, "Enter the room number and price", Toast.LENGTH_SHORT).show(); return; }
            long pr;
            try { pr = Long.parseLong(p); } catch (NumberFormatException ex) { Toast.makeText(this, "Invalid price", Toast.LENGTH_SHORT).show(); return; }
            Map<String, Object> r = new HashMap<>();
            r.put("number", n); r.put("price", pr); r.put("status", st.getSelectedItem().toString());
            db.collection("rooms").add(r).addOnSuccessListener(x -> {
                num.setText(""); price.setText(""); Ui.formClose(this);
                Toast.makeText(this, "Room added", Toast.LENGTH_SHORT).show();
            });
        });
        list.onClick(pos -> {
            if (!admin) return;
            DocumentSnapshot r = rooms.get(pos);
            new MaterialAlertDialogBuilder(this).setTitle("Room " + r.getString("number"))
                .setItems(new String[]{"Edit", "Delete"}, (dd, w) -> { if (w == 0) showEdit(r); else confirmDelete(r); }).show();
        });
    }

    void showEdit(DocumentSnapshot r) {
        String oldNum = String.valueOf(r.getString("number"));
        LinearLayout l = Ui.column(this);
        TextInputLayout n = Ui.field(this, "Room number", InputType.TYPE_CLASS_TEXT, oldNum);
        TextInputLayout p = Ui.field(this, "Monthly price (Rp)", InputType.TYPE_CLASS_NUMBER, String.valueOf(r.getLong("price") == null ? 0 : r.getLong("price")));
        Spinner s = Ui.spinner(this, STATUS);
        s.setSelection(Math.max(0, Arrays.asList(STATUS).indexOf(r.getString("status"))));
        Ui.add(l, n); Ui.add(l, p); Ui.add(l, s);
        new MaterialAlertDialogBuilder(this).setTitle("Edit room").setView(l).setPositiveButton("Save", (dd, w) -> {
            String nn = Ui.text(n), pp = Ui.text(p);
            if (nn.isEmpty() || pp.isEmpty()) { Toast.makeText(this, "Enter the room number and price", Toast.LENGTH_SHORT).show(); return; }
            long price;
            try { price = Long.parseLong(pp); } catch (NumberFormatException ex) { Toast.makeText(this, "Invalid price", Toast.LENGTH_SHORT).show(); return; }
            Map<String, Object> u = new HashMap<>();
            u.put("number", nn); u.put("price", price); u.put("status", s.getSelectedItem().toString());
            Runnable save = () -> r.getReference().update(u).addOnSuccessListener(x -> Toast.makeText(this, "Room updated", Toast.LENGTH_SHORT).show());
            // the room number is referenced by residents (users.roomNo), so it cannot change while occupied
            if (nn.equals(oldNum)) save.run(); else ifNoTenant(oldNum, "Cannot change the number", save);
        }).setNegativeButton("Cancel", null).show();
    }

    void confirmDelete(DocumentSnapshot r) {
        String num = String.valueOf(r.getString("number"));
        new MaterialAlertDialogBuilder(this).setTitle("Delete room " + num + "?").setMessage("This room will be permanently deleted.")
            .setPositiveButton("Delete", (dd, w) -> ifNoTenant(num, "Cannot delete the room",
                () -> {
                    Map<String, Object> backup = r.getData();
                    r.getReference().delete().addOnSuccessListener(x -> Ui.undo(this, "Room " + num + " deleted", () -> { if (backup != null) r.getReference().set(backup); }));
                }))
            .setNegativeButton("Cancel", null).show();
    }

    void ifNoTenant(String roomNo, String blockedMsg, Runnable action) {
        db.collection("users").whereEqualTo("roomNo", roomNo).get().addOnSuccessListener(s -> {
            if (s.isEmpty()) action.run();
            else Toast.makeText(this, blockedMsg + ": Room " + roomNo + " still has " + s.size() + " resident(s)", Toast.LENGTH_LONG).show();
        }).addOnFailureListener(x -> Toast.makeText(this, "Could not check residents: " + x.getMessage(), Toast.LENGTH_LONG).show());
    }
}
