package com.example.kostlab;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.*;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.*;
import java.util.*;

public class DashboardActivity extends BaseActivity {
    List<ListenerRegistration> regs = new ArrayList<>();

    void menu(int id, String title, String sub, Intent target) {
        View v = findViewById(id);
        ((TextView) v.findViewById(R.id.tvMenuTitle)).setText(title);
        ((TextView) v.findViewById(R.id.tvMenuSub)).setText(sub);
        v.setOnClickListener(x -> startActivity(target));
    }
    void badge(int id, int n) {
        TextView t = findViewById(id).findViewById(R.id.tvMenuBadge);
        t.setVisibility(n > 0 ? View.VISIBLE : View.GONE); t.setText(n + " new");
    }

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b); setContentView(R.layout.activity_dashboard);
        String role = getIntent().getStringExtra("role"), name = getIntent().getStringExtra("name");
        boolean admin = "Admin".equals(role);
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        String uid = FirebaseAuth.getInstance().getUid();
        ((TextView) findViewById(R.id.tvWelcome)).setText("Hello, " + (name == null ? "" : name));
        ((TextView) findViewById(R.id.tvRole)).setText(admin ? "Administrator" : "Resident");

        menu(R.id.btnRooms, admin ? "Manage Rooms" : "Announcements", admin ? "Add, edit and remove rooms" : "News and updates from the owner",
            admin ? new Intent(this, RoomActivity.class).putExtra("role", role) : new Intent(this, AnnouncementActivity.class).putExtra("role", role));
        menu(R.id.btnTenants, "Residents", "See who lives in which room", new Intent(this, TenantActivity.class));
        menu(R.id.btnAnnounce, "Announcements", "Post updates to all residents", new Intent(this, AnnouncementActivity.class).putExtra("role", role));
        menu(R.id.btnService, "Service Requests", admin ? "Review resident requests" : "Request cleaning, laundry or AC service", new Intent(this, ServiceRequestActivity.class).putExtra("role", role));
        menu(R.id.btnPayment, admin ? "Manage Bills" : "Bills & History", admin ? "Create bills and verify payments" : "Pay bills and view your payment history",
            new Intent(this, admin ? PaymentAdminActivity.class : MyPaymentActivity.class));
        menu(R.id.btnCategory, "Bill Categories", "Manage billing categories", new Intent(this, CategoryActivity.class));
        menu(R.id.btnNotif, "Notifications", "Updates about your bills and requests", new Intent(this, NotificationActivity.class));
        menu(R.id.btnReport, "Damage Reports", admin ? "Track and update reported issues" : "Report broken facilities", new Intent(this, MaintenanceActivity.class).putExtra("role", role));
        menu(R.id.btnProfile, "Profile", "Edit your personal details", new Intent(this, ProfileActivity.class));

        findViewById(R.id.btnCategory).setVisibility(admin ? View.VISIBLE : View.GONE);
        findViewById(R.id.btnTenants).setVisibility(admin ? View.VISIBLE : View.GONE);
        findViewById(R.id.btnAnnounce).setVisibility(admin ? View.VISIBLE : View.GONE);
        findViewById(R.id.btnNotif).setVisibility(admin ? View.GONE : View.VISIBLE);

        findViewById(R.id.btnLogout).setOnClickListener(v -> {
            FirebaseAuth.getInstance().signOut();
            startActivity(new Intent(this, LoginActivity.class)); finish();
        });

        if (admin) {
            findViewById(R.id.statsBox).setVisibility(View.VISIBLE);
            TextView tOcc = findViewById(R.id.tvOccupied), tVac = findViewById(R.id.tvVacant), tUnp = findViewById(R.id.tvUnpaid),
                     tDmg = findViewById(R.id.tvDamage), tReq = findViewById(R.id.tvRequest);
            regs.add(db.collection("rooms").addSnapshotListener((s, e) -> {
                if (s == null) return; int occ = 0, vac = 0;
                for (DocumentSnapshot d : s) { String st = d.getString("status"); if ("Occupied".equals(st)) occ++; else if ("Available".equals(st)) vac++; }
                tOcc.setText(String.valueOf(occ)); tVac.setText(String.valueOf(vac));
            }));
            // unpaid = every bill whose status is not Paid (Unpaid, Pending Verification, Rejected)
            regs.add(db.collection("payments").whereNotEqualTo("status", "Paid").addSnapshotListener((s, e) -> { if (s != null) tUnp.setText(String.valueOf(s.size())); }));
            regs.add(db.collection("maintenance").whereNotEqualTo("status", "Completed").addSnapshotListener((s, e) -> { if (s != null) tDmg.setText(String.valueOf(s.size())); }));
            regs.add(db.collection("service_requests").whereEqualTo("status", "Pending").addSnapshotListener((s, e) -> {
                if (s == null) return;
                tReq.setText(String.valueOf(s.size())); badge(R.id.btnService, s.size());
            }));
        } else {
            regs.add(db.collection("notifications").whereEqualTo("userId", uid).whereEqualTo("read", false).addSnapshotListener((s, e) -> { if (s != null) badge(R.id.btnNotif, s.size()); }));
        }
    }

    @Override protected void onDestroy() {
        super.onDestroy();
        for (ListenerRegistration r : regs) r.remove();
    }
}
