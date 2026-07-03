package com.bagusrizqi.belajarmembaca.activity;

import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

import com.bagusrizqi.belajarmembaca.R;

/**
 * Halaman "Tentang Aplikasi".
 * Menampilkan informasi singkat mengenai tujuan dan pembuat aplikasi.
 */
public class TentangActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tentang);

        Button btnKembali = findViewById(R.id.btnKembaliTentang);
        btnKembali.setOnClickListener(v -> finish());
    }
}
