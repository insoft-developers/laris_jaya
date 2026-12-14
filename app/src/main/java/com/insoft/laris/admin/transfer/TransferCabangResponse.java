package com.insoft.laris.admin.transfer;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class TransferCabangResponse {

    @SerializedName("resultcode")
    private String resultcode;

    @SerializedName("message")
    private String message;

    @SerializedName("cabang_asal")
    private int cabangAsal;

    @SerializedName("data")
    private List<Cabang> data;

    public String getResultcode() {
        return resultcode;
    }

    public String getMessage() {
        return message;
    }

    public int getCabangAsal() {
        return cabangAsal;
    }

    public List<Cabang> getData() {
        return data;
    }

    public static class Cabang {

        @SerializedName("id")
        private String id;

        @SerializedName("nama")
        private String nama;

        public String getId() {
            return id;
        }

        public String getNama() {
            return nama;
        }

        @Override
        public String toString() {
            return nama;
        }
    }
}
