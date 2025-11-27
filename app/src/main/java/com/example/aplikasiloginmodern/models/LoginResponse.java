package com.example.aplikasiloginmodern.models;

import com.google.gson.annotations.SerializedName;

public class LoginResponse {
    @SerializedName("status")
    public boolean status;

    @SerializedName("message")
    public String message;

    @SerializedName("access_token")
    public String accessToken; // Token ini otomatis terisi dari JSON "access_token"
}