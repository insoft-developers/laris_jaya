package com.insoft.laris.admin.transfer.tambah;

import com.google.gson.annotations.SerializedName;

public class TransferStokResponse {

    private String resultcode;
    private String pesan;

    public String getMessage() {
        return message;
    }

    private String message;

    @SerializedName("no_transfer")
    private String no_transfer;

    public String getResultcode() {
        return resultcode;
    }

    public String getPesan() {
        return pesan;
    }

    public String getNo_transfer() {
        return no_transfer;
    }
}