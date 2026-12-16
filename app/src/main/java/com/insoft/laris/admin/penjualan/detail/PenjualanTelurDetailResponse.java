package com.insoft.laris.admin.penjualan.detail;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class PenjualanTelurDetailResponse {

    private String resultcode;
    private String pesan;

    @SerializedName("data")
    private Header header;

    private List<Item> items;

    public String getResultcode() {
        return resultcode;
    }

    public String getPesan() {
        return pesan;
    }

    public Header getHeader() {
        return header;
    }

    public List<Item> getItems() {
        return items;
    }

    public static class Header {
        private String id;
        private String nota;
        private String tanggal;
        private String kd_pelanggan;
        private String keterangan;
        private long belanja;
        private String bayar;
        private String kd_user;
        private String status_pembayaran;
        private String cabang_id;

        public String getId() { return id; }
        public String getNota() { return nota; }
        public String getTanggal() { return tanggal; }
        public String getKd_pelanggan() { return kd_pelanggan; }
        public String getKeterangan() { return keterangan; }
        public long getBelanja() { return belanja; }
        public String getBayar() { return bayar; }
        public String getKd_user() { return kd_user; }
        public String getStatus_pembayaran() { return status_pembayaran; }
        public String getCabang_id() { return cabang_id; }
    }

    public static class Item {
        private String id;
        private String nota;
        private String kd_barang;
        private String barcode;
        private String nm_barang;
        private String satuan;
        private int jumlah;
        private int harga;
        private int modal;
        private int total;
        private int status;
        private int disk;
        private int price_type;

        public String getId() { return id; }
        public String getNota() { return nota; }
        public String getKd_barang() { return kd_barang; }
        public String getBarcode() { return barcode; }
        public String getNm_barang() { return nm_barang; }
        public String getSatuan() { return satuan; }
        public int getJumlah() { return jumlah; }
        public int getHarga() { return harga; }
        public int getModal() { return modal; }
        public int getTotal() { return total; }
        public int getStatus() { return status; }
        public int getDisk() { return disk; }
        public int getPrice_type() { return price_type; }
    }
}
