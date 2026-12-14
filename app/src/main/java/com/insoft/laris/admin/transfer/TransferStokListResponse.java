package com.insoft.laris.admin.transfer;

import java.util.List;

public class TransferStokListResponse {

    private String resultcode;
    private List<TransferStok> data;

    public String getMessage() {
        return message;
    }

    private String message;

    public String getResultcode() {
        return resultcode;
    }

    public List<TransferStok> getData() {
        return data;
    }
}
