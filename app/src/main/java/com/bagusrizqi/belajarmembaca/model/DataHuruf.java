package com.bagusrizqi.belajarmembaca.model;

import com.bagusrizqi.belajarmembaca.R;

import java.util.ArrayList;
import java.util.List;

/**
 * Kelas penyedia data huruf A-Z.
 * Data dibuat statis (hardcode) agar mudah dipelajari pemula.
 * Setiap huruf dipasangkan dengan nama benda + emoji ilustrasi + warna kartu.
 */
public class DataHuruf {

    // Daftar warna kartu yang akan dirotasi (berwarna-warni / colorful)
    private static final int[] WARNA = {
            R.color.card_color_1,
            R.color.card_color_2,
            R.color.card_color_3,
            R.color.card_color_4,
            R.color.card_color_5,
            R.color.card_color_6
    };

    /**
     * Mengambil seluruh daftar huruf A-Z lengkap dengan ilustrasinya.
     */
    public static List<HurufModel> getDaftarHuruf() {
        List<HurufModel> daftar = new ArrayList<>();

        String[] huruf = {
                "A","B","C","D","E","F","G","H","I","J","K","L","M",
                "N","O","P","Q","R","S","T","U","V","W","X","Y","Z"
        };

        String[] namaBenda = {
                "Apel", "Bola", "Ceri", "Donat", "Es Krim", "Foto",
                "Gajah", "Helikopter", "Ikan", "Jeruk", "Kucing",
                "Lebah", "Mangga", "Naga", "Obat", "Pisang", "Quran",
                "Rumah", "Sapi", "Topi", "Ular", "Vas Bunga",
                "Wortel", "Xilofon", "Yoyo", "Zebra"
        };

        String[] emoji = {
                "🍎", "⚽", "🍒", "🍩", "🍦", "📷",
                "🐘", "🚁", "🐟", "🍊", "🐱",
                "🐝", "🥭", "🐉", "💊", "🍌", "📖",
                "🏠", "🐮", "🎩", "🐍", "🏺",
                "🥕", "🎵", "🪀", "🦓"
        };

        for (int i = 0; i < huruf.length; i++) {
            int warna = WARNA[i % WARNA.length];
            daftar.add(new HurufModel(huruf[i], namaBenda[i], emoji[i], warna));
        }

        return daftar;
    }
}
