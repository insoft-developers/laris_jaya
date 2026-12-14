package com.insoft.laris.admin.transfer;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class TransferCabangResponse {

    private String resultcode;
    private String message;

    @SerializedName("cabang_asal")
    private String cabang_asal;

    private List<CabangTransfer> data;

    public String getResultcode() {
        return resultcode;
    }

    public String getMessage() {
        return message;
    }

    public String getCabang_asal() {
        return cabang_asal;
    }

    public List<CabangTransfer> getData() {
        return data;
    }
}
