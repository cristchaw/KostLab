package com.example.kostlab;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.appbar.MaterialToolbar;

/** Semua layar mewarisi ini: kalau layout punya @id/toolbar, otomatis jadi app bar dengan tombol back. */
public class BaseActivity extends AppCompatActivity {
    @Override public void setContentView(int layoutResID) {
        super.setContentView(layoutResID);
        MaterialToolbar tb = findViewById(R.id.toolbar);
        if (tb != null) {
            setSupportActionBar(tb);
            if (getSupportActionBar() != null) getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
    }
    @Override public boolean onSupportNavigateUp() { finish(); return true; }
}
