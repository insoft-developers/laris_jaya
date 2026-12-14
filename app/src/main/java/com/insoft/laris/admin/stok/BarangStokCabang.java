package com.insoft.laris.admin.stok;

import com.google.gson.annotations.SerializedName;
import java.util.Map;

public class BarangStokCabang {

    @SerializedName("kd_barang")
    private String kdBarang;

    @SerializedName("nm_barang")
    private String nmBarang;

    @SerializedName("stok_cabang")
    private Map<String, Double> stokCabang;

    @SerializedName("total_stok")
    private double totalStok;

    public String getKdBarang() {
        return kdBarang;
    }

    public String getNmBarang() {
        return nmBarang;
    }

    public Map<String, Double> getStokCabang() {
        return stokCabang;
    }

    public double getTotalStok() {
        return totalStok;
    }

    public double getStok(String cabangId) {
        if (stokCabang == null || !stokCabang.containsKey(cabangId)) {
            return 0;
        }

        Double nilai = stokCabang.get(cabangId);
        return nilai == null ? 0 : nilai;
    }
}