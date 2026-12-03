package com.example.kostlab;

import android.content.Context;
import androidx.annotation.NonNull;
import androidx.work.*;
import com.google.android.gms.tasks.Tasks;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.*;
import java.util.Date;
import java.util.concurrent.TimeUnit;

/** Pemeriksaan berkala (tiap ~15 menit) supaya notifikasi tetap masuk walau aplikasi sudah ditutup. */
public class NotifWorker extends Worker {
    static final String NAME = "kostlab_notif_poll";

    public NotifWorker(@NonNull Context c, @NonNull WorkerParameters p) { super(c, p); }

    public static void schedule(Context c) {
        PeriodicWorkRequest req = new PeriodicWorkRequest.Builder(NotifWorker.class, 15, TimeUnit.MINUTES)
            .setConstraints(new Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build()).build();
        WorkManager.getInstance(c).enqueueUniquePeriodicWork(NAME, ExistingPeriodicWorkPolicy.KEEP, req);
    }
    public static void cancel(Context c) { WorkManager.getInstance(c).cancelUniqueWork(NAME); }

    @NonNull @Override public Result doWork() {
        Context c = getApplicationContext();
        String uid = FirebaseAuth.getInstance().getUid();
        if (uid == null) return Result.success();
        try {
            QuerySnapshot s = Tasks.await(FirebaseFirestore.getInstance().collection("notifications")
                .whereEqualTo("userId", uid).whereEqualTo("read", false).get(), 30, TimeUnit.SECONDS);
            long since = NotificationHelper.lastShown(c, uid), newest = since;
            for (DocumentSnapshot d : s.getDocuments()) {
                Date dt = d.getDate("date");
                long ms = dt == null ? 0 : dt.getTime();
                if (ms <= since) continue;
                NotificationHelper.show(c, d.getId(), d.getString("title"), d.getString("message"));
                newest = Math.max(newest, ms);
            }
            NotificationHelper.markShown(c, uid, newest);
            return Result.success();
        } catch (Exception e) { return Result.retry(); }
    }
}
