package com.insoft.laris.admin.penjualan;

import java.util.List;

public class PenjualanTelurRequest {

    private String kd_user;
    private String nota;
    private String tanggal;
    private String cari;
    private List<Item> items;

    public PenjualanTelurRequest() {
    }

    public PenjualanTelurRequest(String kdUser, String cari) {
        this.kd_user = kdUser;
        this.cari = cari;
    }

    public PenjualanTelurRequest(
            String kdUser,
            String tanggal,
            List<Item> items
    ) {
        this.kd_user = kdUser;
        this.tanggal = tanggal;
        this.items = items;
    }

    public PenjualanTelurRequest(
            String kdUser,
            String nota,
            String tanggal,
            List<Item> items
    ) {
        this.kd_user = kdUser;
        this.nota = nota;
        this.tanggal = tanggal;
        this.items = items;
    }

    public String getKd_user() {
        return kd_user;
    }

    public void setKd_user(String kd_user) {
        this.kd_user = kd_user;
    }

    public String getNota() {
        return nota;
    }

    public void setNota(String nota) {
        this.nota = nota;
    }

    public String getTanggal() {
        return tanggal;
    }

    public void setTanggal(String tanggal) {
        this.tanggal = tanggal;
    }

    public String getCari() {
        return cari;
    }

    public void setCari(String cari) {
        this.cari = cari;
    }

    public List<Item> getItems() {
        return items;
    }

    public void setItems(List<Item> items) {
        this.items = items;
    }

    public static class Item {

        private String kd_barang;
        private String barcode;
        private String nm_barang;
        private String satuan;
        private int jumlah;
        private int harga;
        private int modal;
        private int status;
        private int price_type;

        public Item(
                String kd_barang,
                String barcode,
                String nm_barang,
                String satuan,
                int jumlah,
                int harga,
                int modal,
                int status,
                int price_type
        ) {
            this.kd_barang = kd_barang;
            this.barcode = barcode;
            this.nm_barang = nm_barang;
            this.satuan = satuan;
            this.jumlah = jumlah;
            this.harga = harga;
            this.modal = modal;
            this.status = status;
            this.price_type = price_type;
        }
    }
}
