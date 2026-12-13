package com.insoft.laris.admin.konversi;

import java.util.List;

public class KonversiStokResponseJson {

    private String resultcode;
    private String message;
    private List<KonversiStok> data;

    public String getResultcode() {
        return resultcode;
    }

    public String getMessage() {
        return message;
    }

    public List<KonversiStok> getData() {
        return data;
    }
}