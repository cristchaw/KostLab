package com.example.kostlab;

import android.content.Context;
import com.google.firebase.firestore.*;
import java.util.Date;

/** Mendengarkan koleksi "notifications" secara real-time; tiap dokumen baru ditampilkan sebagai notifikasi HP. */
public class NotifWatcher {
    private static ListenerRegistration reg;

    public static synchronized void start(Context ctx, String uid) {
        stop();
        if (uid == null) return;
        Context app = ctx.getApplicationContext();
        NotificationHelper.createChannel(app);
        long since = NotificationHelper.lastShown(app, uid);
        reg = FirebaseFirestore.getInstance().collection("notifications")
            .whereEqualTo("userId", uid).whereEqualTo("read", false)
            .addSnapshotListener((s, e) -> {
                if (s == null) return;
                long newest = since;
                for (DocumentChange ch : s.getDocumentChanges()) {
                    if (ch.getType() != DocumentChange.Type.ADDED) continue;
                    DocumentSnapshot d = ch.getDocument();
                    Date dt = d.getDate("date");
                    long ms = dt == null ? System.currentTimeMillis() : dt.getTime();
                    if (ms <= since) continue;
                    NotificationHelper.show(app, d.getId(), d.getString("title"), d.getString("message"));
                    newest = Math.max(newest, ms);
                }
                NotificationHelper.markShown(app, uid, newest);
            });
    }

    public static synchronized void stop() { if (reg != null) { reg.remove(); reg = null; } }
}
