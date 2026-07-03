package com.bagusrizqi.belajarmembaca.activity;

import android.os.Bundle;
import android.speech.tts.TextToSpeech;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bagusrizqi.belajarmembaca.R;
import com.bagusrizqi.belajarmembaca.adapter.HurufAdapter;
import com.bagusrizqi.belajarmembaca.model.DataHuruf;
import com.bagusrizqi.belajarmembaca.model.HurufModel;

import java.util.List;
import java.util.Locale;

/**
 * Halaman "Belajar Huruf".
 * Menampilkan huruf A-Z dalam grid 3 kolom menggunakan RecyclerView.
 * Saat huruf ditekan, suara huruf tersebut akan dibacakan menggunakan TextToSpeech (TTS).
 */
public class BelajarHurufActivity extends AppCompatActivity implements TextToSpeech.OnInitListener {

    private TextToSpeech textToSpeech;
    private boolean ttsSiap = false;
    private String teksTerakhirDibaca = "Ayo tekan salah satu huruf.";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_belajar_huruf);

        // Inisialisasi TextToSpeech menggunakan Bahasa Indonesia
        textToSpeech = new TextToSpeech(this, this);

        Button btnKembali = findViewById(R.id.btnKembaliBelajar);
        Button btnDengarkan = findViewById(R.id.btnDengarkanBelajar);
        btnKembali.setOnClickListener(v -> finish());
        btnDengarkan.setOnClickListener(v -> bacakanTeks(teksTerakhirDibaca));

        RecyclerView rvHuruf = findViewById(R.id.rvHuruf);

        // Grid 3 kolom sesuai permintaan
        GridLayoutManager layoutManager = new GridLayoutManager(this, 3);
        rvHuruf.setLayoutManager(layoutManager);

        // Ambil data huruf A-Z
        List<HurufModel> daftarHuruf = DataHuruf.getDaftarHuruf();

        // Pasang adapter, dengan listener saat huruf ditekan
        HurufAdapter adapter = new HurufAdapter(this, daftarHuruf, huruf -> {
            bacakanHuruf(huruf);
        });

        rvHuruf.setAdapter(adapter);
    }

    /**
     * Dipanggil otomatis saat mesin TextToSpeech selesai diinisialisasi.
     */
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

    /**
     * Membacakan huruf menggunakan TextToSpeech.
     * Contoh: bacakanHuruf("A") -> suara mengucapkan "A"
     */
    private void bacakanHuruf(HurufModel huruf) {
        teksTerakhirDibaca = "Huruf " + huruf.getHuruf() + ". " + huruf.getNamaBenda() + ".";
        bacakanTeks(teksTerakhirDibaca);
    }

    private void bacakanTeks(String teks) {
        if (ttsSiap) {
            textToSpeech.speak(teks, TextToSpeech.QUEUE_FLUSH, null, "ID_HURUF");
        }
    }

    @Override
    protected void onDestroy() {
        // Selalu matikan TTS saat activity ditutup agar tidak terjadi memory leak
        if (textToSpeech != null) {
            textToSpeech.stop();
            textToSpeech.shutdown();
        }
        super.onDestroy();
    }
}
