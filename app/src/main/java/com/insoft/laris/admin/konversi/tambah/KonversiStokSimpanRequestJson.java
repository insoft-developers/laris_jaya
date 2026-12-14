package com.insoft.laris.admin.konversi.tambah;

import java.util.List;

public class KonversiStokSimpanRequestJson {

    private String kd_user;
    private String tanggal;
    private String keterangan;
    private String kd_barang_asal;
    private int jumlah_input;
    private List<KonversiStokItemRequestJson> items;

    public void setKd_user(String kd_user) {
        this.kd_user = kd_user;
    }

    public void setTanggal(String tanggal) {
        this.tanggal = tanggal;
    }

    public void setKeterangan(String keterangan) {
        this.keterangan = keterangan;
    }

    public void setKd_barang_asal(String kd_barang_asal) {
        this.kd_barang_asal = kd_barang_asal;
    }

    public void setJumlah_input(int jumlah_input) {
        this.jumlah_input = jumlah_input;
    }

    public void setItems(List<KonversiStokItemRequestJson> items) {
        this.items = items;
    }
}