package com.example.kostlab;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.*;

public class Notif {
    public static void send(String userId, String title, String msg) {
        Map<String, Object> m = new HashMap<>();
        m.put("userId", userId); m.put("title", title); m.put("message", msg); m.put("date", new Date()); m.put("read", false);
        FirebaseFirestore.getInstance().collection("notifications").add(m);
    }
}
