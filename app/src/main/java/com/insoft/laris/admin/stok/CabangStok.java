package com.insoft.laris.admin.stok;

import com.google.gson.annotations.SerializedName;

public class CabangStok {

    @SerializedName("id")
    private String id;

    @SerializedName("nama")
    private String nama;

    public String getId() {
        return id;
    }

    public String getNama() {
        return nama;
    }
}