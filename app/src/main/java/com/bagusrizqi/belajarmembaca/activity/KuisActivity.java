package com.bagusrizqi.belajarmembaca.activity;

import android.app.AlertDialog;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.speech.tts.TextToSpeech;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.bagusrizqi.belajarmembaca.R;
import com.bagusrizqi.belajarmembaca.model.DataHuruf;
import com.bagusrizqi.belajarmembaca.model.HurufModel;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/**
 * Halaman "Kuis Huruf".
 * Menampilkan gambar/emoji + pertanyaan "Huruf apakah ini?"
 * dengan 4 pilihan jawaban (A, B, C, D / acak), lalu menghitung skor.
 */
public class KuisActivity extends AppCompatActivity implements TextToSpeech.OnInitListener {

    private List<HurufModel> daftarSoal;   // urutan soal yang sudah diacak
    private int indexSoalSekarang = 0;
    private int totalSoal = 10;            // jumlah soal per sesi kuis
    private int skorBenar = 0;

    private TextView tvSkor, tvSoalEmoji, tvSoalNamaBenda;
    private Button btnJawaban1, btnJawaban2, btnJawaban3, btnJawaban4;
    private TextToSpeech textToSpeech;
    private boolean ttsSiap = false;

    private final int[] warnaTombolJawaban = {
            R.color.biru_sedang,
            R.color.oranye,
            R.color.hijau_muda,
            R.color.merah_muda
    };

    private final Handler handler = new Handler(Looper.getMainLooper());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_kuis);

        textToSpeech = new TextToSpeech(this, this);

        Button btnKembali = findViewById(R.id.btnKembaliKuis);
        Button btnDengarkan = findViewById(R.id.btnDengarkanKuis);
        btnKembali.setOnClickListener(v -> finish());
        btnDengarkan.setOnClickListener(v -> bacakanSoalAktif());

        tvSkor = findViewById(R.id.tvSkor);
        tvSoalEmoji = findViewById(R.id.tvSoalEmoji);
        tvSoalNamaBenda = findViewById(R.id.tvSoalNamaBenda);
        btnJawaban1 = findViewById(R.id.btnJawaban1);
        btnJawaban2 = findViewById(R.id.btnJawaban2);
        btnJawaban3 = findViewById(R.id.btnJawaban3);
        btnJawaban4 = findViewById(R.id.btnJawaban4);

        siapkanSoal();
        tampilkanSoal();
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
                bacakanSoalAktif();
                return;
            }
        }

        int hasilDefault = textToSpeech.setLanguage(Locale.getDefault());
        if (bahasaTersedia(hasilDefault)) {
            textToSpeech.setSpeechRate(0.85f);
            textToSpeech.setPitch(1.05f);
            ttsSiap = true;
            Toast.makeText(this, "Suara Bahasa Indonesia belum tersedia, memakai suara bawaan perangkat.", Toast.LENGTH_LONG).show();
            bacakanSoalAktif();
            return;
        }

        Toast.makeText(this, "Suara Text to Speech belum tersedia. Aktifkan Google Text-to-speech di pengaturan HP.", Toast.LENGTH_LONG).show();
    }

    private boolean bahasaTersedia(int hasil) {
        return hasil != TextToSpeech.LANG_MISSING_DATA && hasil != TextToSpeech.LANG_NOT_SUPPORTED;
    }

    /**
     * Mengambil semua huruf, mengacak urutannya, lalu memilih sejumlah `totalSoal`.
     */
    private void siapkanSoal() {
        List<HurufModel> semuaHuruf = new ArrayList<>(DataHuruf.getDaftarHuruf());
        Collections.shuffle(semuaHuruf);

        if (totalSoal > semuaHuruf.size()) {
            totalSoal = semuaHuruf.size();
        }
        daftarSoal = semuaHuruf.subList(0, totalSoal);
    }

    /**
     * Menampilkan soal sesuai indexSoalSekarang, beserta 4 pilihan jawaban acak.
     */
    private void tampilkanSoal() {
        if (indexSoalSekarang >= daftarSoal.size()) {
            tampilkanHasilAkhir();
            return;
        }

        HurufModel soal = daftarSoal.get(indexSoalSekarang);

        tvSkor.setText(getString(R.string.teks_skor, skorBenar, indexSoalSekarang));
        tvSoalEmoji.setText(soal.getEmoji());
        tvSoalNamaBenda.setText(soal.getNamaBenda());

        // Buat 4 pilihan jawaban: 1 jawaban benar + 3 jawaban acak lainnya
        List<String> pilihan = buatPilihanJawaban(soal.getHuruf());

        Button[] tombolJawaban = {btnJawaban1, btnJawaban2, btnJawaban3, btnJawaban4};
        for (int i = 0; i < tombolJawaban.length; i++) {
            String jawaban = pilihan.get(i);
            tombolJawaban[i].setText(jawaban);
            tombolJawaban[i].setBackgroundTintList(
                    ColorStateList.valueOf(ContextCompat.getColor(this, warnaTombolJawaban[i]))
            );
            tombolJawaban[i].setOnClickListener(v -> cekJawaban(jawaban, soal.getHuruf()));
        }

        setTombolJawabanAktif(true);
        bacakanSoalAktif();
    }

    /**
     * Membuat 4 pilihan jawaban (acak posisinya) yang berisi 1 jawaban benar.
     */
    private List<String> buatPilihanJawaban(String hurufBenar) {
        List<String> semuaHurufAlfabet = new ArrayList<>();
        for (char c = 'A'; c <= 'Z'; c++) {
            String h = String.valueOf(c);
            if (!h.equals(hurufBenar)) {
                semuaHurufAlfabet.add(h);
            }
        }
        Collections.shuffle(semuaHurufAlfabet);

        List<String> pilihan = new ArrayList<>();
        pilihan.add(hurufBenar);
        pilihan.add(semuaHurufAlfabet.get(0));
        pilihan.add(semuaHurufAlfabet.get(1));
        pilihan.add(semuaHurufAlfabet.get(2));

        Collections.shuffle(pilihan);
        return pilihan;
    }

    /**
     * Mengecek apakah jawaban yang dipilih benar, lalu lanjut ke soal berikutnya.
     */
    private void cekJawaban(String jawabanDipilih, String jawabanBenar) {
        setTombolJawabanAktif(false);

        if (jawabanDipilih.equals(jawabanBenar)) {
            skorBenar++;
            bacakanTeks("Benar. Ini huruf " + jawabanBenar + ".");
        } else {
            bacakanTeks("Belum tepat. Jawabannya huruf " + jawabanBenar + ".");
        }

        handler.postDelayed(() -> {
            indexSoalSekarang++;
            tampilkanSoal();
        }, 1200);
    }

    /**
     * Menampilkan dialog skor akhir setelah semua soal selesai dijawab.
     */
    private void tampilkanHasilAkhir() {
        new AlertDialog.Builder(this)
                .setTitle(getString(R.string.kuis_selesai_judul))
                .setMessage(buatPesanHasilAkhir())
                .setCancelable(false)
                .setPositiveButton(getString(R.string.btn_mulai_lagi), (dialog, which) -> {
                    skorBenar = 0;
                    indexSoalSekarang = 0;
                    siapkanSoal();
                    tampilkanSoal();
                })
                .setNegativeButton(getString(R.string.btn_kembali), (dialog, which) -> finish())
                .show();
    }

    private String buatPesanHasilAkhir() {
        return getString(R.string.teks_skor, skorBenar, totalSoal)
                + "\n\nBintang: " + buatBintangReward()
                + "\n" + buatPesanSemangat();
    }

    private String buatBintangReward() {
        int jumlahBintang;
        if (skorBenar >= 9) {
            jumlahBintang = 5;
        } else if (skorBenar >= 7) {
            jumlahBintang = 4;
        } else if (skorBenar >= 5) {
            jumlahBintang = 3;
        } else if (skorBenar >= 3) {
            jumlahBintang = 2;
        } else {
            jumlahBintang = 1;
        }

        StringBuilder bintang = new StringBuilder();
        for (int i = 0; i < jumlahBintang; i++) {
            bintang.append("★");
        }
        for (int i = jumlahBintang; i < 5; i++) {
            bintang.append("☆");
        }
        return bintang.toString();
    }

    private String buatPesanSemangat() {
        if (skorBenar >= 9) {
            return "Hebat sekali! Kamu sudah sangat lancar.";
        } else if (skorBenar >= 7) {
            return "Bagus! Tinggal sedikit lagi makin lancar.";
        } else if (skorBenar >= 5) {
            return "Kerja bagus! Ayo coba lagi supaya makin hafal.";
        }
        return "Tidak apa-apa, yuk belajar lagi pelan-pelan.";
    }

    private void bacakanSoalAktif() {
        if (!ttsSiap || daftarSoal == null || indexSoalSekarang >= daftarSoal.size()) {
            return;
        }

        HurufModel soal = daftarSoal.get(indexSoalSekarang);
        bacakanTeks("Ini gambar " + soal.getNamaBenda() + ". Huruf apakah ini?");
    }

    private void bacakanTeks(String teks) {
        if (ttsSiap) {
            textToSpeech.speak(teks, TextToSpeech.QUEUE_FLUSH, null, "ID_KUIS_HURUF");
        }
    }

    private void setTombolJawabanAktif(boolean aktif) {
        btnJawaban1.setEnabled(aktif);
        btnJawaban2.setEnabled(aktif);
        btnJawaban3.setEnabled(aktif);
        btnJawaban4.setEnabled(aktif);
    }

    @Override
    protected void onDestroy() {
        handler.removeCallbacksAndMessages(null);
        if (textToSpeech != null) {
            textToSpeech.stop();
            textToSpeech.shutdown();
        }
        super.onDestroy();
    }
}
