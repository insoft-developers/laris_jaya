package com.insoft.laris;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.database.Cursor;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import com.insoft.laris.adapter.AdapterPenjualanTelur;
import com.insoft.laris.model.Produk;
import com.insoft.laris.utils.MyDatabaseHelper;
import com.insoft.laris.utils.SessionManager;
import com.insoft.laris.utils.SessionPelanggan;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;

public class PenjualanTelurActivity extends AppCompatActivity {

    private RecyclerView rvTelurNormal, rvTelurPecah;
    private EditText etcariTelur;
    private TextView txtTotalQtyNormal, txtTotalNormal;
    private TextView txtTotalQtyPecah, txtTotalPecah;
    private Button btnSimpanKeranjang;

    private MyDatabaseHelper db;
    private SessionManager sessionManager;
    private SessionPelanggan sessionPelanggan;

    private AdapterPenjualanTelur adapterNormal;
    private AdapterPenjualanTelur adapterPecah;

    private List<Produk> semuaNormal = new ArrayList<>();
    private List<Produk> semuaPecah = new ArrayList<>();

    private String kodePengguna;
    private String grupPelanggan;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_penjualan_telur);

        db = new MyDatabaseHelper(this);
        sessionManager = new SessionManager(this);
        sessionPelanggan = new SessionPelanggan(this);

        rvTelurNormal = findViewById(R.id.rvTelurNormal);
        rvTelurPecah = findViewById(R.id.rvTelurPecah);
        etcariTelur = findViewById(R.id.etcariTelur);

        txtTotalQtyNormal = findViewById(R.id.txtTotalQtyNormal);
        txtTotalNormal = findViewById(R.id.txtTotalNormal);
        txtTotalQtyPecah = findViewById(R.id.txtTotalQtyPecah);
        txtTotalPecah = findViewById(R.id.txtTotalPecah);

        btnSimpanKeranjang = findViewById(R.id.btnSimpanKeranjang);

        rvTelurNormal.setLayoutManager(new LinearLayoutManager(this));
        rvTelurPecah.setLayoutManager(new LinearLayoutManager(this));

        rvTelurNormal.setNestedScrollingEnabled(false);
        rvTelurPecah.setNestedScrollingEnabled(false);

        HashMap<String, String> pengguna = sessionManager.getSessionData();
        kodePengguna = pengguna.get(sessionManager.ID);

        HashMap<String, String> customer =
                sessionPelanggan.getSessionPelanggan();

        grupPelanggan = customer.get(sessionPelanggan.CGRUP);

        if (grupPelanggan == null || grupPelanggan.trim().isEmpty()) {
            Toast.makeText(this,
                    "Pilih pelanggan terlebih dahulu",
                    Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        muatSemuaProduk();

        etcariTelur.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start,
                                          int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start,
                                      int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                tampilkanProduk(s.toString());
            }
        });

        btnSimpanKeranjang.setOnClickListener(v -> simpanKeKeranjang());
    }

    private void muatSemuaProduk() {
        semuaNormal = ambilProduk("TELUR NORMAL", "");
        semuaPecah = ambilProduk("TELUR PECAH", "");

        tampilkanProduk("");
    }

    private List<Produk> ambilProduk(String kategori, String keyword) {
        List<Produk> list = new ArrayList<>();

        Cursor cursor = db.tampilkan_produk_telur(kategori, keyword);

        if (cursor != null) {
            try {
                while (cursor.moveToNext()) {
                    Produk p = new Produk();

                    p.setKd_barang(getString(cursor, "kd_barang"));
                    p.setBarcode(getString(cursor, "barcode"));
                    p.setNm_barang(getString(cursor, "nm_barang"));
                    p.setKd_kategori(getString(cursor, "kd_kategori"));

                    p.setHarga_beli(getInt(cursor, "harga_beli"));
                    p.setHarga_jual(getInt(cursor, "harga_jual"));
                    p.setSatuan(getString(cursor, "satuan"));
                    p.setStok(getInt(cursor, "stok"));
                    p.setKonversi(getInt(cursor, "konversi"));

                    p.setHj(getInt(cursor, "hj"));
                    p.setHarga_member(getInt(cursor, "harga_member"));
                    p.setDiskon_member(getInt(cursor, "diskon_member"));

                    p.setKd_supplier(getString(cursor, "kd_supplier"));
                    p.setDiskon(getInt(cursor, "diskon"));
                    p.setHarga_reseller(getInt(cursor, "harga_reseller"));

                    // Kolom harga freelance dibaca jika tersedia di SQLite.
                    p.setHarga_freelance(getInt(cursor, "harga_freelance"));
                    p.setHarga_karton_freelance(
                            getInt(cursor, "harga_karton_freelance")
                    );

                    list.add(p);
                }
            } finally {
                cursor.close();
            }
        }

        return list;
    }

    private String getString(Cursor cursor, String kolom) {
        int index = cursor.getColumnIndex(kolom);
        if (index < 0 || cursor.isNull(index)) return "";
        return cursor.getString(index);
    }

    private int getInt(Cursor cursor, String kolom) {
        int index = cursor.getColumnIndex(kolom);
        if (index < 0 || cursor.isNull(index)) return 0;
        return cursor.getInt(index);
    }

    private void tampilkanProduk(String keyword) {
        List<Produk> normal = filterProduk(semuaNormal, keyword);
        List<Produk> pecah = filterProduk(semuaPecah, keyword);

        adapterNormal = new AdapterPenjualanTelur(
                this,
                normal,
                grupPelanggan,
                (qty, total) -> {
                    txtTotalQtyNormal.setText(qty + " butir");
                    txtTotalNormal.setText(formatRupiah(total));
                }
        );

        adapterPecah = new AdapterPenjualanTelur(
                this,
                pecah,
                grupPelanggan,
                (qty, total) -> {
                    txtTotalQtyPecah.setText(qty + " butir");
                    txtTotalPecah.setText(formatRupiah(total));
                }
        );

        rvTelurNormal.setAdapter(adapterNormal);
        rvTelurPecah.setAdapter(adapterPecah);

        txtTotalQtyNormal.setText("0 butir");
        txtTotalNormal.setText(formatRupiah(0));
        txtTotalQtyPecah.setText("0 butir");
        txtTotalPecah.setText(formatRupiah(0));
    }

    private List<Produk> filterProduk(List<Produk> sumber, String keyword) {
        List<Produk> hasil = new ArrayList<>();

        String cari = keyword == null
                ? ""
                : keyword.trim().toLowerCase(Locale.ROOT);

        for (Produk p : sumber) {
            if (p.getNm_barang() != null &&
                    p.getNm_barang().toLowerCase(Locale.ROOT).contains(cari)) {
                hasil.add(p);
            }
        }

        return hasil;
    }

    private void simpanKeKeranjang() {
        if (kodePengguna == null || kodePengguna.trim().isEmpty()) {
            Toast.makeText(this, "Session pengguna tidak ditemukan",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        List<AdapterPenjualanTelur.ItemDipilih> normal =
                adapterNormal.getItemsDipilih();

        List<AdapterPenjualanTelur.ItemDipilih> pecah =
                adapterPecah.getItemsDipilih();

        if (normal.isEmpty() && pecah.isEmpty()) {
            Toast.makeText(this, "Isi jumlah barang terlebih dahulu",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        int jumlahBarang = 0;

        for (AdapterPenjualanTelur.ItemDipilih item : normal) {
            masukkanItem(item);
            jumlahBarang++;
        }

        for (AdapterPenjualanTelur.ItemDipilih item : pecah) {
            masukkanItem(item);
            jumlahBarang++;
        }

        Toast.makeText(this,
                jumlahBarang + " jenis barang berhasil dimasukkan ke keranjang",
                Toast.LENGTH_LONG).show();

        setResult(RESULT_OK);
        finish();
    }

    private void masukkanItem(AdapterPenjualanTelur.ItemDipilih item) {
        Produk p = item.produk;
        int jumlahBaru = item.jumlah;
        int konversi = p.getKonversi();

        Cursor cursor = db.periksadata(p.getKd_barang());

        try {
            if (cursor != null && cursor.moveToFirst()) {

                int jumlahLama = cursor.getInt(5);
                int priceType = cursor.getInt(14);
                int jumlahTotal = jumlahLama + jumlahBaru;

                int hargaAktif = hitungHarga(p, jumlahTotal);

                // Pertahankan aturan reseller jika barang lama memakai price_type 2.
                if (priceType == 2) {
                    hargaAktif = p.getHarga_reseller();
                }

                int totalBaru = jumlahTotal * hargaAktif;

                db.updateitem(
                        p.getKd_barang(),
                        jumlahTotal,
                        hargaAktif,
                        totalBaru,
                        0,
                        totalBaru,
                        priceType
                );

            } else {
                int hargaAktif = hitungHarga(p, jumlahBaru);
                int total = jumlahBaru * hargaAktif;

                db.tambahitem(
                        p.getKd_barang(),
                        p.getBarcode(),
                        p.getNm_barang(),
                        p.getSatuan(),
                        jumlahBaru,
                        hargaAktif,
                        p.getHarga_beli(),
                        total,
                        kodePengguna,
                        0,
                        p.getDiskon(),
                        total,
                        konversi,
                        0
                );
            }
        } finally {
            if (cursor != null) cursor.close();
        }
    }

    private int hitungHarga(Produk p, int jumlah) {
        int konversi = p.getKonversi();
        boolean karton = konversi > 0 && jumlah >= konversi;

        if ("Grosir".equalsIgnoreCase(grupPelanggan)) {
            return karton ? p.getDiskon_member() : p.getHarga_member();
        }

        if ("Freelancer".equalsIgnoreCase(grupPelanggan)) {
            return karton
                    ? p.getHarga_karton_freelance()
                    : p.getHarga_freelance();
        }

        return karton ? p.getHj() : p.getHarga_jual();
    }

    private String formatRupiah(long nilai) {
        NumberFormat format = NumberFormat.getCurrencyInstance(
                new Locale("id", "ID")
        );
        format.setMaximumFractionDigits(0);
        return format.format(nilai);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (db != null) {
            db.close();
        }
    }
}
