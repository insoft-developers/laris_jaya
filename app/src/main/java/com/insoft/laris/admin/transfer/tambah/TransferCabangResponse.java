
package com.insoft.laris.admin.transfer.tambah;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class TransferCabangResponse {

    @SerializedName("resultcode")
    private String resultcode;

    @SerializedName("cabang_asal")
    private int cabang_asal;

    @SerializedName("data")
    private List<Cabang> data;

    public String getResultcode() {
        return resultcode;
    }

    public int getCabang_asal() {
        return cabang_asal;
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
