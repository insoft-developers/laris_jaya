package com.insoft.laris.report.summary;
import com.google.gson.annotations.SerializedName;

public class SummaryRequest {

    @SerializedName("kd_user")
    private String kdUser;

    @SerializedName("periode")
    private String periode;

    @SerializedName("tanggal_awal")
    private String tanggalAwal;

    @SerializedName("tanggal_akhir")
    private String tanggalAkhir;

    public SummaryRequest(String kdUser, String periode) {
        this.kdUser = kdUser;
        this.periode = periode;
    }

    public SummaryRequest(String kdUser, String periode,
                          String tanggalAwal, String tanggalAkhir) {
        this.kdUser = kdUser;
        this.periode = periode;
        this.tanggalAwal = tanggalAwal;
        this.tanggalAkhir = tanggalAkhir;
    }
}
