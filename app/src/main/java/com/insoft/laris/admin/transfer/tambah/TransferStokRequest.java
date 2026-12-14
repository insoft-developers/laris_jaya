package com.insoft.laris.admin.transfer.tambah;

import java.util.List;

public class TransferStokRequest {

    private String kd_user;
    private int cabang_tujuan;
    private String keterangan;
    private List<TransferStokItem> items;

    public TransferStokRequest(
            String kd_user,
            int cabang_tujuan,
            String keterangan,
            List<TransferStokItem> items
    ) {
        this.kd_user = kd_user;
        this.cabang_tujuan = cabang_tujuan;
        this.keterangan = keterangan;
        this.items = items;
    }

    public String getKd_user() {
        return kd_user;
    }

    public int getCabang_tujuan() {
        return cabang_tujuan;
    }

    public String getKeterangan() {
        return keterangan;
    }

    public List<TransferStokItem> getItems() {
        return items;
    }
}