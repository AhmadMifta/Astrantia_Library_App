package com.example.aplikasiloginmodern.models;

import com.google.gson.annotations.SerializedName;

public class RegisterResponse {
    @SerializedName("status")
    public boolean status;

    @SerializedName("message")
    public String message;
}