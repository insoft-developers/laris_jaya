package com.insoft.laris.admin.konversi;

public class KonversiStokRequestJson {

    private String kd_user;
    private String cari;
    private String tanggal_awal;
    private String tanggal_akhir;

    public void setKdUser(String kd_user) {
        this.kd_user = kd_user;
    }

    public void setCari(String cari) {
        this.cari = cari;
    }

    public void setTanggalAwal(String tanggal_awal) {
        this.tanggal_awal = tanggal_awal;
    }

    public void setTanggalAkhir(String tanggal_akhir) {
        this.tanggal_akhir = tanggal_akhir;
    }
}