package com.insoft.laris.admin.transfer.tambah;

public class TransferStokItem {

    private String kd_barang;
    private String barcode;
    private String nm_barang;
    private String satuan;
    private int jumlah;

    public TransferStokItem() {
    }

    public TransferStokItem(
            String kd_barang,
            String barcode,
            String nm_barang,
            String satuan,
            int jumlah
    ) {
        this.kd_barang = kd_barang;
        this.barcode = barcode;
        this.nm_barang = nm_barang;
        this.satuan = satuan;
        this.jumlah = jumlah;
    }

    public String getKd_barang() {
        return kd_barang;
    }

    public String getBarcode() {
        return barcode;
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

    public void setJumlah(int jumlah) {
        this.jumlah = jumlah;
    }
}