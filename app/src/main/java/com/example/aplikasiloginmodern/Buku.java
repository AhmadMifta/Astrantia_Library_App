package com.example.aplikasiloginmodern;

import com.google.gson.annotations.SerializedName;
import java.io.Serializable;

public class Buku implements Serializable {

    @SerializedName("id")
    private int id;

    @SerializedName("title")
    private String judul;

    @SerializedName("author")
    private String penulis;

    @SerializedName("cover_url") // Pastikan ini sudah cover_url sesuai perbaikan sebelumnya
    private String sampul;

    // Field ini tidak ada di API, jadi nilainya akan selalu null
    @SerializedName("category")
    private String kategori;

    @SerializedName("rating")
    private double rating;

    @SerializedName("description")
    private String deskripsi;

    @SerializedName("year")
    private int tahun;

    @SerializedName("publisher")
    private String penerbit;

    public Buku() {
    }

    // --- GETTER & SETTER ---

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getJudul() { return judul; }
    public void setJudul(String judul) { this.judul = judul; }

    public String getPenulis() { return penulis; }
    public void setPenulis(String penulis) { this.penulis = penulis; }

    public String getSampul() { return sampul; }
    public void setSampul(String sampul) { this.sampul = sampul; }

    // --- MODIFIKASI DI SINI ---
    public String getKategori() {
        // Jika data dari server ada, pakai itu.
        if (kategori != null && !kategori.isEmpty()) {
            return kategori;
        }
        // Jika data server null/kosong, tampilkan default agar UI tidak kosong
        return "Fiksi";

        // Opsi lain: Bisa juga random kalau mau terlihat variatif (opsional)
        // return id % 2 == 0 ? "Novel" : "Edukasi";
    }

    public void setKategori(String kategori) { this.kategori = kategori; }

    public double getRating() {
        // Sama juga dengan Rating, jika API tidak kirim, kita kasih default 4.5
        return rating > 0 ? rating : 4.5;
    }
    public void setRating(double rating) { this.rating = rating; }

    public String getDeskripsi() { return deskripsi != null ? deskripsi : "Tidak ada deskripsi."; }
    public void setDeskripsi(String deskripsi) { this.deskripsi = deskripsi; }

    public int getTahun() { return tahun; }
    public void setTahun(int tahun) { this.tahun = tahun; }

    public String getPenerbit() { return penerbit; }
    public void setPenerbit(String penerbit) { this.penerbit = penerbit; }
}