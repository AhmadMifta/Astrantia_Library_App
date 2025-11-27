package com.example.aplikasiloginmodern.models;

import com.example.aplikasiloginmodern.Buku;
import com.google.gson.annotations.SerializedName;
import java.util.List;

public class BookResponse {
    @SerializedName("status")
    private boolean status;

    @SerializedName("message")
    private String message;

    @SerializedName("data")
    private List<Buku> data;

    public boolean isStatus() { return status; }
    public String getMessage() { return message; }
    public List<Buku> getData() { return data; }
}