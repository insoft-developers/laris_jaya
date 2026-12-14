package com.insoft.laris.admin.transfer;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class TransferStokRequest {

    @SerializedName("kd_user")
    private String kdUser;

    @SerializedName("cabang_tujuan")
    private int cabangTujuan;

    @SerializedName("keterangan")
    private String keterangan;

    @SerializedName("items")
    private List<Item> items;

    public TransferStokRequest(
            String kdUser,
            int cabangTujuan,
            String keterangan,
            List<Item> items) {
        this.kdUser = kdUser;
        this.cabangTujuan = cabangTujuan;
        this.keterangan = keterangan;
        this.items = items;
    }

    public static class Item {

        @SerializedName("kd_barang")
        private String kdBarang;

        @SerializedName("jumlah")
        private double jumlah;

        public Item(String kdBarang, double jumlah) {
            this.kdBarang = kdBarang;
            this.jumlah = jumlah;
        }
    }
}
