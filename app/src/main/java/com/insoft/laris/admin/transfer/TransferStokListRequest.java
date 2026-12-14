package com.insoft.laris.admin.transfer;

public class TransferStokListRequest {

    private String cari;

    public void setKd_user(String kd_user) {
        this.kd_user = kd_user;
    }

    private String kd_user;

    public String getCari() {
        return cari;
    }

    public void setCari(String cari) {
        this.cari = cari;
    }
}
