package com.insoft.laris.admin.transfer.detail;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class TransferStokDetailResponse {

    @SerializedName("resultcode")
    private String resultcode;

    @SerializedName("message")
    private String message;

    @SerializedName("header")
    private Header header;

    @SerializedName("data")
    private List<Item> data;

    public String getResultcode() {
        return resultcode;
    }

    public String getMessage() {
        return message;
    }

    public Header getHeader() {
        return header;
    }

    public List<Item> getData() {
        return data;
    }

    public static class Header {

        @SerializedName("id")
        private String id;

        @SerializedName("no_transfer")
        private String noTransfer;

        @SerializedName("tanggal")
        private String tanggal;

        @SerializedName("nama_asal")
        private String namaAsal;

        @SerializedName("nama_tujuan")
        private String namaTujuan;

        @SerializedName("keterangan")
        private String keterangan;

        public String getId() {
            return id;
        }

        public String getNoTransfer() {
            return noTransfer;
        }

        public String getTanggal() {
            return tanggal;
        }

        public String getNamaAsal() {
            return namaAsal;
        }

        public String getNamaTujuan() {
            return namaTujuan;
        }

        public String getKeterangan() {
            return keterangan;
        }
    }

    public static class Item {

        @SerializedName("kd_barang")
        private String kdBarang;

        @SerializedName("nm_barang")
        private String nmBarang;

        @SerializedName("jumlah")
        private String jumlah;

        @SerializedName("harga_jual")
        private String hargaJual;

        public String getKdBarang() {
            return kdBarang;
        }

        public String getNmBarang() {
            return nmBarang;
        }

        public String getJumlah() {
            return jumlah;
        }

        public String getHargaJual() {
            return hargaJual;
        }
    }
}