package com.bagusrizqi.belajarmembaca.model;

/**
 * Model data untuk satu huruf.
 * Setiap huruf memiliki:
 * - huruf (contoh: "A")
 * - namaBenda (contoh: "Apel")
 * - emoji (ilustrasi sederhana, contoh: "🍎")
 * - warnaResId (id resource warna kartu, supaya tiap huruf berwarna-warni)
 */
public class HurufModel {

    private String huruf;
    private String namaBenda;
    private String emoji;
    private int warnaResId;

    public HurufModel(String huruf, String namaBenda, String emoji, int warnaResId) {
        this.huruf = huruf;
        this.namaBenda = namaBenda;
        this.emoji = emoji;
        this.warnaResId = warnaResId;
    }

    public String getHuruf() {
        return huruf;
    }

    public String getNamaBenda() {
        return namaBenda;
    }

    public String getEmoji() {
        return emoji;
    }

    public int getWarnaResId() {
        return warnaResId;
    }
}
