package com.insoft.laris.admin.transfer.detail;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class TransferStokDetailResponse {

    @SerializedName("resultcode")
    private String resultcode;

    @SerializedName("data")
    private Data data;

    @SerializedName("message")
    private String message;

    public String getResultcode() {
        return resultcode;
    }

    public Data getData() {
        return data;
    }

    public String getMessage() {
        return message;
    }

    public static class Data {

        @SerializedName("no_transfer")
        private String no_transfer;

        @SerializedName("tanggal")
        private String tanggal;

        @SerializedName("cabang_asal")
        private String cabang_asal;

        @SerializedName("cabang_tujuan")
        private String cabang_tujuan;

        @SerializedName("keterangan")
        private String keterangan;

        @SerializedName("items")
        private List<Item> items;

        public String getNo_transfer() {
            return no_transfer;
        }

        public String getTanggal() {
            return tanggal;
        }

        public String getCabang_asal() {
            return cabang_asal;
        }

        public String getCabang_tujuan() {
            return cabang_tujuan;
        }

        public String getKeterangan() {
            return keterangan;
        }

        public List<Item> getItems() {
            return items;
        }
    }

    public static class Item {

        @SerializedName("kd_barang")
        private String kd_barang;

        @SerializedName("nm_barang")
        private String nm_barang;

        @SerializedName("satuan")
        private String satuan;

        @SerializedName("jumlah")
        private int jumlah;

        public String getKd_barang() {
            return kd_barang;
        }

        public String getNm_barang() {
            return nm_barang;
        }

        public String getSatuan() {
            return satuan;
        }

        public int getJumlah() {
            return jumlah;
        }
    }
}
