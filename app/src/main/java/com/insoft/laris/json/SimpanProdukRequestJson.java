package com.insoft.laris.json;

public class SimpanProdukRequestJson {

    private String kd_barang;
    private String barcode;
    private String nama_barang;
    private String kategori;
    private int harga_beli;
    private String satuan;
    private int konversi;
    private int harga_jual;
    private int harga_jual_karton;
    private int harga_member;
    private int harga_member_karton;
    private int harga_freelance;
    private int harga_freelance_karton;
    private String kd_barang_normal;

    public String getKd_barang_normal() {
        return kd_barang_normal;
    }

    public void setKd_barang_normal(String kd_barang_normal) {
        this.kd_barang_normal = kd_barang_normal;
    }


    public int getHarga_reseller() {
        return harga_reseller;
    }

    public void setHarga_reseller(int harga_reseller) {
        this.harga_reseller = harga_reseller;
    }

    private int harga_reseller;

    public int getStok() {
        return stok;
    }

    public void setStok(int stok) {
        this.stok = stok;
    }

    private int stok;

    public String getKd_barang() {
        return kd_barang;
    }

    public void setKd_barang(String kd_barang) {
        this.kd_barang = kd_barang;
    }

    public String getBarcode() {
        return barcode;
    }

    public void setBarcode(String barcode) {
        this.barcode = barcode;
    }

    public String getNama_barang() {
        return nama_barang;
    }

    public void setNama_barang(String nama_barang) {
        this.nama_barang = nama_barang;
    }

    public String getKategori() {
        return kategori;
    }

    public void setKategori(String kategori) {
        this.kategori = kategori;
    }

    public int getHarga_beli() {
        return harga_beli;
    }

    public void setHarga_beli(int harga_beli) {
        this.harga_beli = harga_beli;
    }

    public String getSatuan() {
        return satuan;
    }

    public void setSatuan(String satuan) {
        this.satuan = satuan;
    }

    public int getKonversi() {
        return konversi;
    }

    public void setKonversi(int konversi) {
        this.konversi = konversi;
    }

    public int getHarga_jual() {
        return harga_jual;
    }

    public void setHarga_jual(int harga_jual) {
        this.harga_jual = harga_jual;
    }

    public int getHarga_jual_karton() {
        return harga_jual_karton;
    }

    public void setHarga_jual_karton(int harga_jual_karton) {
        this.harga_jual_karton = harga_jual_karton;
    }

    public int getHarga_member() {
        return harga_member;
    }

    public void setHarga_member(int harga_member) {
        this.harga_member = harga_member;
    }

    public int getHarga_member_karton() {
        return harga_member_karton;
    }

    public void setHarga_member_karton(int harga_member_karton) {
        this.harga_member_karton = harga_member_karton;
    }

    public int getHarga_freelance() {
        return harga_freelance;
    }

    public void setHarga_freelance(int harga_freelance) {
        this.harga_freelance = harga_freelance;
    }

    public int getHarga_freelance_karton() {
        return harga_freelance_karton;
    }

    public void setHarga_freelance_karton(int harga_freelance_karton) {
        this.harga_freelance_karton = harga_freelance_karton;
    }
}
