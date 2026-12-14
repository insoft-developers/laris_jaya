package com.insoft.laris.admin.transfer;

import com.google.gson.annotations.SerializedName;

public class TransferStok {

    private String id;

    private String no_transfer;

    private String tanggal;

    private String keterangan;

    private String cabang_asal;

    private String cabang_tujuan;

    @SerializedName("nama_asal")
    private String nama_asal;

    @SerializedName("nama_tujuan")
    private String nama_tujuan;

    public String getNama_user() {
        return nama_user;
    }

    @SerializedName("nama_user")
    private String nama_user;

    public String getId() {
        return id;
    }

    public String getNo_transfer() {
        return no_transfer;
    }

    public String getTanggal() {
        return tanggal;
    }

    public String getKeterangan() {
        return keterangan;
    }

    public String getCabang_asal() {
        return cabang_asal;
    }

    public String getCabang_tujuan() {
        return cabang_tujuan;
    }

    public String getNama_asal() {
        return nama_asal;
    }

    public String getNama_tujuan() {
        return nama_tujuan;
    }

    public void setId(String id) {
        this.id = id;
    }

    public void setNo_transfer(String no_transfer) {
        this.no_transfer = no_transfer;
    }

    public void setTanggal(String tanggal) {
        this.tanggal = tanggal;
    }

    public void setKeterangan(String keterangan) {
        this.keterangan = keterangan;
    }

    public void setCabang_asal(String cabang_asal) {
        this.cabang_asal = cabang_asal;
    }

    public void setCabang_tujuan(String cabang_tujuan) {
        this.cabang_tujuan = cabang_tujuan;
    }

    public void setNama_asal(String nama_asal) {
        this.nama_asal = nama_asal;
    }

    public void setNama_tujuan(String nama_tujuan) {
        this.nama_tujuan = nama_tujuan;
    }
}
