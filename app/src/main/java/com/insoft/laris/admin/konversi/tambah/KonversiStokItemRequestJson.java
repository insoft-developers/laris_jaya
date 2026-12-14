package com.insoft.laris.admin.konversi.tambah;

public class KonversiStokItemRequestJson {

    private String kd_barang;
    private String nm_barang;
    private String satuan;
    private int jumlah;

    public KonversiStokItemRequestJson(
            String kd_barang,
            String nm_barang,
            String satuan,
            int jumlah
    ) {
        this.kd_barang = kd_barang;
        this.nm_barang = nm_barang;
        this.satuan = satuan;
        this.jumlah = jumlah;
    }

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