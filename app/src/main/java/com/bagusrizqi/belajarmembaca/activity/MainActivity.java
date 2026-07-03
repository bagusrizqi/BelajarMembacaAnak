package com.bagusrizqi.belajarmembaca.activity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;

import com.bagusrizqi.belajarmembaca.R;

/**
 * Halaman utama aplikasi.
 * Menampilkan judul, logo, dan 3 tombol navigasi:
 * - Belajar Huruf
 * - Kuis Huruf
 * - Tentang Aplikasi
 */
public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        View btnBelajarHuruf = findViewById(R.id.btnBelajarHuruf);
        View btnBelajarSukuKata = findViewById(R.id.btnBelajarSukuKata);
        View btnKuisHuruf = findViewById(R.id.btnKuisHuruf);
        View btnTentang = findViewById(R.id.btnTentang);

        // Pindah ke halaman Belajar Huruf
        btnBelajarHuruf.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, BelajarHurufActivity.class);
            startActivity(intent);
        });

        // Pindah ke halaman Belajar Suku Kata
        btnBelajarSukuKata.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, BelajarSukuKataActivity.class);
            startActivity(intent);
        });

        // Pindah ke halaman Kuis Huruf
        btnKuisHuruf.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, KuisActivity.class);
            startActivity(intent);
        });

        // Pindah ke halaman Tentang Aplikasi
        btnTentang.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, TentangActivity.class);
            startActivity(intent);
        });
    }
}
