package com.example.kostlab;
import android.Manifest;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.widget.*;
import androidx.core.content.ContextCompat;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.snackbar.Snackbar;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.*;
import java.text.SimpleDateFormat;
import java.util.*;

public class DashboardActivity extends BaseActivity {
    List<ListenerRegistration> regs = new ArrayList<>();
    LinearLayout grid, curRow; int tiles = 0;
    String role;

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b); setContentView(R.layout.activity_dashboard);
        role = getIntent().getStringExtra("role");
        String name = getIntent().getStringExtra("name");
        boolean admin = "Admin".equals(role);
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        String uid = FirebaseAuth.getInstance().getUid();
        grid = findViewById(R.id.tileGrid);

        // ---- header ----
        ((TextView) findViewById(R.id.tvAvatar)).setText(Ui.initial(name));
        ((TextView) findViewById(R.id.tvGreeting)).setText(Ui.greeting());
        ((TextView) findViewById(R.id.tvWelcome)).setText(name == null ? "Welcome" : name);
        ((TextView) findViewById(R.id.tvRole)).setText(admin ? "Administrator" : "Resident");
        ((TextView) findViewById(R.id.tvDate)).setText(new SimpleDateFormat("EEE, d MMM yyyy", Locale.ENGLISH).format(new Date()));
        findViewById(R.id.btnLogout).setOnClickListener(v -> new MaterialAlertDialogBuilder(this)
                .setTitle("Log out?").setMessage("You will need to sign in again.")
                .setPositiveButton("Log out", (dd, w) -> {
                    NotifWatcher.stop(); NotifWorker.cancel(this); NotificationHelper.clear(this);
                    FirebaseAuth.getInstance().signOut();
                    startActivity(new Intent(this, LoginActivity.class)); finish();
                }).setNegativeButton("Cancel", null).show());

        Intent rooms = new Intent(this, RoomActivity.class).putExtra("role", role);
        Intent bills = new Intent(this, admin ? PaymentAdminActivity.class : MyPaymentActivity.class);
        Intent reports = new Intent(this, MaintenanceActivity.class).putExtra("role", role);
        Intent service = new Intent(this, ServiceRequestActivity.class).putExtra("role", role);
        Intent news = new Intent(this, AnnouncementActivity.class).putExtra("role", role);
        Intent profile = new Intent(this, ProfileActivity.class);

        if (admin) {
            findViewById(R.id.adminBox).setVisibility(View.VISIBLE);
            TextView tOcc = stat(R.id.statOccupied, "Occupied rooms", R.drawable.ic_bed, R.color.green_bg, R.color.green_fg, rooms);
            TextView tVac = stat(R.id.statVacant, "Vacant rooms", R.drawable.ic_bed, R.color.blue_bg, R.color.blue_fg, rooms);
            TextView tUnp = stat(R.id.statUnpaid, "Unpaid bills", R.drawable.ic_payments, R.color.red_bg, R.color.red_fg, bills);
            TextView tDmg = stat(R.id.statDamage, "Open damage reports", R.drawable.ic_report, R.color.amber_bg, R.color.amber_fg, reports);
            TextView tReq = stat(R.id.statRequests, "Pending requests", R.drawable.ic_room_service, R.color.purple_bg, R.color.purple_fg, service);
            TextView tRes = stat(R.id.statResidents, "Total residents", R.drawable.ic_people, R.color.green_bg, R.color.green_fg, new Intent(this, TenantActivity.class));

            View tRooms = addTile("Rooms", "Add, edit and remove rooms", R.drawable.ic_bed, R.color.blue_bg, R.color.blue_fg, rooms);
            addTile("Residents", "Who lives in which room", R.drawable.ic_people, R.color.green_bg, R.color.green_fg, new Intent(this, TenantActivity.class));
            addTile("Bills", "Create bills, verify payments", R.drawable.ic_payments, R.color.amber_bg, R.color.amber_fg, bills);
            View tService = addTile("Services", "Review resident requests", R.drawable.ic_room_service, R.color.purple_bg, R.color.purple_fg, service);
            addTile("Damage Reports", "Track and update issues", R.drawable.ic_report, R.color.red_bg, R.color.red_fg, reports);
            addTile("Announcements", "Post news to residents", R.drawable.ic_description, R.color.blue_bg, R.color.blue_fg, news);
            addTile("Categories", "Manage bill categories", R.drawable.ic_label, R.color.gray_bg, R.color.gray_fg, new Intent(this, CategoryActivity.class));
            addTile("Profile", "Edit your details", R.drawable.ic_person, R.color.gray_bg, R.color.gray_fg, profile);

            regs.add(db.collection("rooms").addSnapshotListener((s, e) -> {
                if (s == null) return; int occ = 0, vac = 0;
                for (DocumentSnapshot d : s) { String st = d.getString("status"); if ("Occupied".equals(st)) occ++; else if ("Available".equals(st)) vac++; }
                Ui.animateNumber(tOcc, occ, false); Ui.animateNumber(tVac, vac, false);
            }));
            // unpaid = every bill whose status is not Paid (Unpaid, Pending Verification, Rejected)
            regs.add(db.collection("payments").whereNotEqualTo("status", "Paid").addSnapshotListener((s, e) -> { if (s != null) Ui.animateNumber(tUnp, s.size(), false); }));
            regs.add(db.collection("maintenance").whereNotEqualTo("status", "Completed").addSnapshotListener((s, e) -> { if (s != null) Ui.animateNumber(tDmg, s.size(), false); }));
            regs.add(db.collection("users").whereEqualTo("role", "User").addSnapshotListener((s, e) -> { if (s != null) Ui.animateNumber(tRes, s.size(), false); }));
            regs.add(db.collection("service_requests").whereEqualTo("status", "Pending").addSnapshotListener((s, e) -> {
                if (s == null) return;
                Ui.animateNumber(tReq, s.size(), false); badge(tService, s.size());
            }));
        } else {
            findViewById(R.id.userBox).setVisibility(View.VISIBLE);
            click(R.id.cardBalance, bills); click(R.id.cardRoom, profile); click(R.id.cardReports, reports); click(R.id.cardAnnouncement, news);

            addTile("Bills & History", "Pay bills, see history", R.drawable.ic_payments, R.color.amber_bg, R.color.amber_fg, bills);
            addTile("Services", "Cleaning, laundry, AC", R.drawable.ic_room_service, R.color.purple_bg, R.color.purple_fg, service);
            addTile("Damage Reports", "Report broken facilities", R.drawable.ic_report, R.color.red_bg, R.color.red_fg, reports);
            addTile("Announcements", "News from the owner", R.drawable.ic_description, R.color.blue_bg, R.color.blue_fg, news);
            View tNotif = addTile("Notifications", "Bills and request updates", R.drawable.ic_notifications, R.color.green_bg, R.color.green_fg, new Intent(this, NotificationActivity.class));
            addTile("Profile", "Edit your details", R.drawable.ic_person, R.color.gray_bg, R.color.gray_fg, profile);

            TextView tBalance = findViewById(R.id.tvBalance), tBalanceSub = findViewById(R.id.tvBalanceSub), tRoom = findViewById(R.id.tvMyRoom),
                    tRep = findViewById(R.id.tvMyReports), tAnnTitle = findViewById(R.id.tvAnnTitle), tAnnBody = findViewById(R.id.tvAnnBody);
            db.collection("users").document(uid).get().addOnSuccessListener(d -> tRoom.setText("Room " + Ui.nz(d.getString("roomNo"))));
            regs.add(db.collection("payments").whereEqualTo("userId", uid).addSnapshotListener((s, e) -> {
                if (s == null) return; long owed = 0; int open = 0;
                for (DocumentSnapshot d : s) {
                    if ("Paid".equals(d.getString("status"))) continue;
                    long am = d.getLong("amount") == null ? 0 : d.getLong("amount"), pd = d.getLong("paidAmount") == null ? 0 : d.getLong("paidAmount");
                    owed += Math.max(0, am - pd); open++;
                }
                Ui.animateNumber(tBalance, owed, true);
                tBalanceSub.setText(open == 0 ? "You are all paid up" : open + " unpaid bill(s) \u00B7 tap to view");
            }));
            regs.add(db.collection("maintenance").whereEqualTo("userId", uid).addSnapshotListener((s, e) -> {
                if (s == null) return; int open = 0;
                for (DocumentSnapshot d : s) if (!"Completed".equals(d.getString("status"))) open++;
                tRep.setText(String.valueOf(open));
            }));
            regs.add(db.collection("announcements").addSnapshotListener((s, e) -> {
                if (s == null || s.isEmpty()) return;
                DocumentSnapshot latest = null;
                for (DocumentSnapshot d : s) {
                    Date a = d.getDate("date");
                    if (latest == null || (a != null && latest.getDate("date") != null && a.after(latest.getDate("date")))) latest = d;
                }
                if (latest != null) { tAnnTitle.setText(Ui.nz(latest.getString("title"))); tAnnBody.setText(latest.getString("message")); }
            }));
            regs.add(db.collection("notifications").whereEqualTo("userId", uid).whereEqualTo("read", false).addSnapshotListener((s, e) -> { if (s != null) badge(tNotif, s.size()); }));
        }
        finishGrid();

        // ---- notifikasi HP ----
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !NotificationHelper.canPost(this))
            requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, 100);
        NotifWatcher.start(this, uid);
        NotifWorker.schedule(this);
        // ---- banner di dalam aplikasi (alternatif kalau notifikasi sistem tidak terlihat) ----
        boolean[] first = {true};
        regs.add(db.collection("notifications").whereEqualTo("userId", uid).whereEqualTo("read", false).addSnapshotListener((s, e) -> {
            if (s == null) return;
            View root = findViewById(android.R.id.content);
            if (first[0]) {
                if (s.getMetadata().isFromCache()) return;
                first[0] = false;
                if (s.size() > 0) showBanner(root, s.size() + " notifikasi belum dibaca");
                return;
            }
            for (DocumentChange ch : s.getDocumentChanges()) {
                if (ch.getType() != DocumentChange.Type.ADDED) continue;
                DocumentSnapshot d = ch.getDocument();
                showBanner(root, Ui.nz(d.getString("title")) + ": " + Ui.nz(d.getString("message")));
            }
        }));
        if (getIntent().getBooleanExtra("open_notif", false)) startActivity(new Intent(this, NotificationActivity.class));
    }

    // ---- helpers ----
    TextView stat(int id, String label, int icon, int bg, int fg, Intent target) {
        View v = findViewById(id);
        ((TextView) v.findViewById(R.id.statLabel)).setText(label);
        Ui.tile(v.findViewById(R.id.statIconWrap), (ImageView) v.findViewById(R.id.statIcon), icon, bg, fg);
        TextView value = v.findViewById(R.id.statValue);
        value.setTextColor(ContextCompat.getColor(this, fg));
        v.setOnClickListener(x -> startActivity(target)); Ui.pressable(v);
        return value;
    }
    void click(int id, Intent target) { View v = findViewById(id); v.setOnClickListener(x -> startActivity(target)); Ui.pressable(v); }

    View addTile(String title, String sub, int icon, int bg, int fg, Intent target) {
        if (tiles % 2 == 0) {
            curRow = new LinearLayout(this); curRow.setOrientation(LinearLayout.HORIZONTAL);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            lp.topMargin = tiles == 0 ? 0 : Ui.dp(this, 12);
            grid.addView(curRow, lp);
        }
        View t = getLayoutInflater().inflate(R.layout.item_tile, curRow, false);
        LinearLayout.LayoutParams p = (LinearLayout.LayoutParams) t.getLayoutParams();
        if (tiles % 2 == 0) p.setMarginEnd(Ui.dp(this, 6)); else p.setMarginStart(Ui.dp(this, 6));
        ((TextView) t.findViewById(R.id.tileTitle)).setText(title);
        ((TextView) t.findViewById(R.id.tileSub)).setText(sub);
        Ui.tile(t.findViewById(R.id.tileIconWrap), (ImageView) t.findViewById(R.id.tileIcon), icon, bg, fg);
        t.setOnClickListener(x -> startActivity(target)); Ui.pressable(t);
        curRow.addView(t);
        Ui.fadeSlideIn(t, 200 + tiles * 55L);
        tiles++;
        return t;
    }
    void finishGrid() {
        if (tiles % 2 == 1) {
            LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, 1, 1f);
            p.setMarginStart(Ui.dp(this, 6));
            curRow.addView(new View(this), p);
        }
    }
    void badge(View tile, int n) {
        TextView t = tile.findViewById(R.id.tileBadge);
        t.setVisibility(n > 0 ? View.VISIBLE : View.GONE); t.setText(n + " new");
    }

    void showBanner(View root, String text) {
        Snackbar.make(root, text, 8000).setAction("Lihat", v -> startActivity(new Intent(this, NotificationActivity.class))).show();
    }

    @Override protected void onDestroy() {
        super.onDestroy();
        for (ListenerRegistration r : regs) r.remove();
    }
}