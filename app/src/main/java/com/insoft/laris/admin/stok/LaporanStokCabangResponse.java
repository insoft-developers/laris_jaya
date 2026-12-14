package com.insoft.laris.admin.stok;


import com.google.gson.annotations.SerializedName;
import java.util.List;

public class LaporanStokCabangResponse {

    @SerializedName("resultcode")
    private String resultcode;

    @SerializedName("message")
    private String message;

    @SerializedName("cabang")
    private List<CabangStok> cabang;

    @SerializedName("data")
    private List<BarangStokCabang> data;

    public String getResultcode() {
        return resultcode;
    }

    public String getMessage() {
        return message;
    }

    public List<CabangStok> getCabang() {
        return cabang;
    }

    public List<BarangStokCabang> getData() {
        return data;
    }
}