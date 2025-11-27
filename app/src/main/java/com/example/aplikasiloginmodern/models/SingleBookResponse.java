package com.example.aplikasiloginmodern.models;

import com.example.aplikasiloginmodern.Buku;
import com.google.gson.annotations.SerializedName;

public class SingleBookResponse {
    @SerializedName("status")
    private boolean status;

    @SerializedName("message")
    private String message;

    // Perbedaan utama: 'data' di sini adalah satu objek Buku, BUKAN List
    @SerializedName("data")
    private Buku data;

    public boolean isStatus() { return status; }
    public String getMessage() { return message; }
    public Buku getData() { return data; }
}