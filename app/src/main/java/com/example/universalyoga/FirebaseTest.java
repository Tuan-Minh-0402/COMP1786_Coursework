package com.example.universalyoga;

import android.os.Bundle;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.HashMap;
import java.util.Map;

public class FirebaseTest extends AppCompatActivity {

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        FirebaseFirestore db = FirebaseFirestore.getInstance();

        Map<String, Object> testData = new HashMap<>();
        testData.put("status", "connected");
        testData.put("timestamp", System.currentTimeMillis());

        db.collection("test_connection").add(testData)
                .addOnSuccessListener(documentReference ->
                        System.out.println("✅ Firestore connected: " + documentReference.getId()))
                .addOnFailureListener(e ->
                        System.err.println("❌ Firestore connection failed: " + e.getMessage()));
    }
}
