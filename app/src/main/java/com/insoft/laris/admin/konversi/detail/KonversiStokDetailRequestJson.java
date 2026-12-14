package com.insoft.laris.admin.konversi.detail;

public class KonversiStokDetailRequestJson {

    private String kd_user;
    private String nota;

    public KonversiStokDetailRequestJson(
            String kd_user,
            String nota
    ) {
        this.kd_user = kd_user;
        this.nota = nota;
    }
}
