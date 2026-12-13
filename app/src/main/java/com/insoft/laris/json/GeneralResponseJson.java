package com.insoft.laris.json;

public class GeneralResponseJson {
    private String resultcode;
    private String pesan;
    private String message;

    public String getMessage() {
        return message;
    }

    public String getResultcode() {
        return resultcode;
    }

    public void setResultcode(String resultcode) {
        this.resultcode = resultcode;
    }

    public String getPesan() {
        return pesan;
    }

    public void setPesan(String pesan) {
        this.pesan = pesan;
    }
}
