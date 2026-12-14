package com.insoft.laris.admin.transfer;


import com.google.gson.annotations.SerializedName;

public class TransferStokItemRequest {

    @SerializedName("kd_barang")
    private String kdBarang;

    @SerializedName("jumlah")
    private double jumlah;

    public TransferStokItemRequest(String kdBarang, double jumlah) {
        this.kdBarang = kdBarang;
        this.jumlah = jumlah;
    }
}
