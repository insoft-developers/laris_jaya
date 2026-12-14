package com.insoft.laris.admin.konversi.detail;

import com.insoft.laris.admin.konversi.KonversiStok;

import java.util.List;

public class KonversiStokDetailData {

    private KonversiStok header;
    private List<KonversiStokDetailItem> items;

    public KonversiStok getHeader() {
        return header;
    }

    public List<KonversiStokDetailItem> getItems() {
        return items;
    }
}
