package com.example.aplikasiloginmodern.models;

import com.google.gson.annotations.SerializedName;

public class RegisterRequest {
    @SerializedName("name")
    private String name;

    @SerializedName("username")
    private String username;

    @SerializedName("password")
    private String password;

    public RegisterRequest(String name, String username, String password) {
        this.name = name;
        this.username = username;
        this.password = password;
    }

    // Getter & Setter (Opsional jika hanya dikirim, tapi baik untuk debugging)
    public String getName() { return name; }
    public String getUsername() { return username; }
    public String getPassword() { return password; }
}