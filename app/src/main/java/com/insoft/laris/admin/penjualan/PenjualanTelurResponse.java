package com.insoft.laris.admin.penjualan;

import com.google.gson.annotations.SerializedName;

public class PenjualanTelurResponse {

    private String resultcode;
    private String pesan;
    private String nota;
    private long total;

    private java.util.List<PenjualanTelur> data;



    @SerializedName("header")
    private Header header;

    @SerializedName("items")
    private java.util.List<Item> items;

    public String getResultcode() {
        return resultcode;
    }

    public String getPesan() {
        return pesan;
    }

    public String getNota() {
        return nota;
    }

    public long getTotal() {
        return total;
    }

    public Header getHeader() {
        return header;
    }

    public java.util.List<Item> getItems() {
        return items;
    }

    public java.util.List<PenjualanTelur> getData() {
        return data;
    }

    public static class Header {
        private String nota;
        private String tanggal;
        private String kd_pelanggan;
        private String keterangan;
        private long belanja;
        private String kd_user;



        public String getNota() {
            return nota;
        }

        public String getTanggal() {
            return tanggal;
        }

        public long getBelanja() {
            return belanja;
        }

        public String getKd_user() {
            return kd_user;
        }

        public String getKeterangan() {
            return keterangan;
        }

        public String getKd_pelanggan() {
            return kd_pelanggan;
        }
    }



    public static class Item {
        private String kd_barang;
        private String barcode;
        private String nm_barang;
        private String satuan;
        private int jumlah;
        private int harga;
        private int modal;
        private int total;
        private int status;

        public String getKd_barang() {
            return kd_barang;
        }

        public String getBarcode() {
            return barcode;
        }

        public String getNm_barang() {
            return nm_barang;
        }

        public String getSatuan() {
            return satuan;
        }

        public int getJumlah() {
            return jumlah;
        }

        public int getHarga() {
            return harga;
        }

        public int getModal() {
            return modal;
        }

        public int getTotal() {
            return total;
        }

        public int getStatus() {
            return status;
        }
    }
}
