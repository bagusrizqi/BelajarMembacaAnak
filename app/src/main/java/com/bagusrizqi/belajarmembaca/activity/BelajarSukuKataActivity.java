package com.bagusrizqi.belajarmembaca.activity;

import android.content.res.ColorStateList;
import android.os.Bundle;
import android.speech.tts.TextToSpeech;
import android.widget.Button;
import android.widget.GridLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.bagusrizqi.belajarmembaca.R;

import java.util.Locale;

/**
 * Halaman latihan membaca suku kata sederhana.
 * Anak memilih suku kata, lalu aplikasi membacakan bunyi dan contoh katanya.
 */
public class BelajarSukuKataActivity extends AppCompatActivity implements TextToSpeech.OnInitListener {

    private final String[][] daftarSukuKata = {
            {"ba", "balon", "🎈"},
            {"bi", "biskuit", "🍪"},
            {"bu", "buku", "📚"},
            {"be", "bel", "🔔"},
            {"bo", "bola", "⚽"},
            {"ca", "cabai", "🌶️"},
            {"ci", "cincin", "💍"},
            {"cu", "cumi", "🦑"},
            {"ce", "ceri", "🍒"},
            {"co", "cokelat", "🍫"},
            {"da", "dadu", "🎲"},
            {"di", "dinding", "🧱"},
            {"du", "duit", "💵"},
            {"de", "denah", "🗺️"},
            {"do", "donat", "🍩"},
            {"ma", "mangga", "🥭"},
            {"mi", "mie", "🍜"},
            {"mu", "mug", "☕"},
            {"me", "medali", "🏅"},
            {"mo", "mobil", "🚗"}
    };

    private final int[] warnaTombolSukuKata = {
            R.color.biru_sedang,
            R.color.oranye,
            R.color.hijau_muda,
            R.color.merah_muda,
            R.color.ungu_muda,
            R.color.card_color_6
    };

    private TextView tvIkonSukuKata, tvSukuKataTerpilih, tvContohKata;
    private TextToSpeech textToSpeech;
    private boolean ttsSiap = false;
    private String teksTerakhirDibaca = "Ayo pilih suku kata.";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_belajar_suku_kata);

        textToSpeech = new TextToSpeech(this, this);

        Button btnKembali = findViewById(R.id.btnKembaliSukuKata);
        Button btnDengarkan = findViewById(R.id.btnDengarkanSukuKata);
        GridLayout gridSukuKata = findViewById(R.id.gridSukuKata);
        tvIkonSukuKata = findViewById(R.id.tvIkonSukuKata);
        tvSukuKataTerpilih = findViewById(R.id.tvSukuKataTerpilih);
        tvContohKata = findViewById(R.id.tvContohKata);

        btnKembali.setOnClickListener(v -> finish());
        btnDengarkan.setOnClickListener(v -> bacakanTeks(teksTerakhirDibaca));

        tampilkanTombolSukuKata(gridSukuKata);
        pilihSukuKata(daftarSukuKata[0][0], daftarSukuKata[0][1], daftarSukuKata[0][2]);
    }

    private void tampilkanTombolSukuKata(GridLayout gridSukuKata) {
        int margin = getResources().getDimensionPixelSize(R.dimen.margin_suku_kata);

        for (int i = 0; i < daftarSukuKata.length; i++) {
            String[] item = daftarSukuKata[i];
            Button button = new Button(this);
            button.setText(item[0].toUpperCase(Locale.ROOT) + "\n" + item[2]);
            button.setTextSize(19f);
            button.setTextColor(ContextCompat.getColor(this, R.color.putih));
            int warna = warnaTombolSukuKata[i % warnaTombolSukuKata.length];
            button.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(this, warna)));
            button.setOnClickListener(v -> pilihSukuKata(item[0], item[1], item[2]));

            GridLayout.LayoutParams params = new GridLayout.LayoutParams();
            params.width = 0;
            params.height = getResources().getDimensionPixelSize(R.dimen.tinggi_tombol_suku_kata);
            params.columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f);
            params.setMargins(margin, margin, margin, margin);
            button.setLayoutParams(params);

            gridSukuKata.addView(button);
        }
    }

    private void pilihSukuKata(String sukuKata, String contohKata, String ikon) {
        tvIkonSukuKata.setText(ikon);
        tvSukuKataTerpilih.setText(sukuKata.toUpperCase(Locale.ROOT));
        tvContohKata.setText(sukuKata + " " + contohKata);
        teksTerakhirDibaca = sukuKata + ". " + contohKata + ".";
        bacakanTeks(teksTerakhirDibaca);
    }

    @Override
    public void onInit(int status) {
        if (status == TextToSpeech.SUCCESS) {
            siapkanBahasaIndonesia();
        } else {
            Toast.makeText(this, "Text to Speech belum bisa digunakan di perangkat ini.", Toast.LENGTH_LONG).show();
        }
    }

    private void siapkanBahasaIndonesia() {
        Locale[] localeIndonesia = {
                new Locale("id", "ID"),
                new Locale("in", "ID"),
                new Locale("id")
        };

        for (Locale locale : localeIndonesia) {
            int hasil = textToSpeech.setLanguage(locale);
            if (bahasaTersedia(hasil)) {
                textToSpeech.setSpeechRate(0.85f);
                textToSpeech.setPitch(1.05f);
                ttsSiap = true;
                bacakanTeks(teksTerakhirDibaca);
                return;
            }
        }

        int hasilDefault = textToSpeech.setLanguage(Locale.getDefault());
        if (bahasaTersedia(hasilDefault)) {
            textToSpeech.setSpeechRate(0.85f);
            textToSpeech.setPitch(1.05f);
            ttsSiap = true;
            Toast.makeText(this, "Suara Bahasa Indonesia belum tersedia, memakai suara bawaan perangkat.", Toast.LENGTH_LONG).show();
            bacakanTeks(teksTerakhirDibaca);
            return;
        }

        Toast.makeText(this, "Suara Text to Speech belum tersedia. Aktifkan Google Text-to-speech di pengaturan HP.", Toast.LENGTH_LONG).show();
    }

    private boolean bahasaTersedia(int hasil) {
        return hasil != TextToSpeech.LANG_MISSING_DATA && hasil != TextToSpeech.LANG_NOT_SUPPORTED;
    }

    private void bacakanTeks(String teks) {
        if (ttsSiap) {
            textToSpeech.speak(teks, TextToSpeech.QUEUE_FLUSH, null, "ID_SUKU_KATA");
        }
    }

    @Override
    protected void onDestroy() {
        if (textToSpeech != null) {
            textToSpeech.stop();
            textToSpeech.shutdown();
        }
        super.onDestroy();
    }
}
