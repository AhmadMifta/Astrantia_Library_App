package com.example.aplikasiloginmodern.models;

import com.google.gson.annotations.SerializedName;

public class UserResponse {
    // API User mengembalikan JSON datar: {"id":..., "name":..., "username":...}
    // Jadi kita tidak butuh class "UserData" atau field "data".

    @SerializedName("id")
    public int id;

    @SerializedName("name")
    public String name;

    @SerializedName("username")
    public String username;

    // Field tambahan jika diperlukan (sesuai log JSON)
    @SerializedName("created_at")
    public String createdAt;
}