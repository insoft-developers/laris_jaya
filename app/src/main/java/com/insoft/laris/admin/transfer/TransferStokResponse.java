package com.insoft.laris.admin.transfer;

import com.google.gson.annotations.SerializedName;

public class TransferStokResponse {

    @SerializedName("resultcode")
    private String resultcode;

    @SerializedName("message")
    private String message;

    @SerializedName("no_transfer")
    private String noTransfer;

    public String getResultcode() {
        return resultcode;
    }

    public String getMessage() {
        return message;
    }

    public String getNoTransfer() {
        return noTransfer;
    }
}
