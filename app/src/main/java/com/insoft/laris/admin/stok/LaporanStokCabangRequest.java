package com.insoft.laris.admin.stok;

import com.google.gson.annotations.SerializedName;

public class LaporanStokCabangRequest {

    @SerializedName("kd_user")
    private String kdUser;

    @SerializedName("cari")
    private String cari;

    public LaporanStokCabangRequest(String kdUser, String cari) {
        this.kdUser = kdUser;
        this.cari = cari;
    }
}