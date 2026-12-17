
package com.insoft.laris.report.summary;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class SummaryResponse<T> {

    @SerializedName("status")
    public boolean status;

    @SerializedName("message")
    public String message;

    @SerializedName("data")
    public Payload<T> data;

    public static class Payload<T> {

        @SerializedName("filter")
        public Filter filter;

        @SerializedName("akses")
        public String akses;

        @SerializedName("ringkasan")
        public DashboardData ringkasan;

        @SerializedName("data")
        public List<T> data;
    }

    public static class Filter {
        public String tanggal_awal;
        public String tanggal_akhir;
    }

    public static class DashboardData {
        public double total_omzet;
        public double total_butir;
        public int jumlah_transaksi;
        public int jumlah_cabang;
        public List<GrafikItem> grafik;
    }

    public static class GrafikItem {
        public String tanggal;
        public int jumlah_transaksi;
        public double omzet;
    }

    public static class CabangItem {
        public int cabang_id;
        public String nama_cabang;
        public int jumlah_transaksi;
        public double total_omzet;
        public double total_butir;
    }

    public static class ItemPenjualan {
        public String kd_barang;
        public String nm_barang;
        public String satuan;
        public double jumlah_terjual;
        public double total_omzet;
    }

    public static class PerbandinganItem {
        public int cabang_id;
        public String nama_cabang;
        public String kd_barang;
        public String nm_barang;
        public String satuan;
        public double jumlah_terjual;
        public double total_omzet;
    }
}
