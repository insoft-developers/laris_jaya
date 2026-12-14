package com.insoft.laris.admin.transfer;

import android.app.AlertDialog;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.ArrayAdapter;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.insoft.laris.R;
import com.insoft.laris.json.BarangResponseJson;
import com.insoft.laris.json.CustomerRequestJson;
import com.insoft.laris.model.Produk;
import com.insoft.laris.utils.RegisterAPI;
import com.insoft.laris.utils.SessionManager;
import com.insoft.laris.utils.UtilsAPI;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class TransferStokActivity extends AppCompatActivity {

    private RegisterAPI registerAPI;
    private SessionManager session;

    private String kdUser;
    private int cabangAsal;

    private TextView txtCabangAsal, txtTotalItem;
    private Spinner spCabangTujuan;
    private EditText edtCari, edtKeterangan;
    private Button btnSimpan;
    private ImageView btnBack;
    private ProgressBar loadingBarang;

    private RecyclerView rvBarang;
    private LinearLayout containerKeranjang;

    private List<TransferCabangResponse.Cabang> daftarCabang =
            new ArrayList<>();

    private List<Produk> daftarBarang = new ArrayList<>();

    private final HashMap<String, Double> keranjang =
            new HashMap<>();

    private final HashMap<String, Produk> produkKeranjang =
            new HashMap<>();

    private TransferBarangAdapter adapter;

    private boolean cabangSiap = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_transfer_stok);

        session = new SessionManager(this);
        registerAPI = UtilsAPI.getApiService();

        HashMap<String, String> user = session.getSessionData();
        kdUser = user.get(session.ID);

        txtCabangAsal = findViewById(R.id.txtCabangAsal);
        txtTotalItem = findViewById(R.id.txtTotalItem);
        spCabangTujuan = findViewById(R.id.spCabangTujuan);
        edtCari = findViewById(R.id.edtCari);
        edtKeterangan = findViewById(R.id.edtKeterangan);
        btnSimpan = findViewById(R.id.btnSimpan);
        btnBack = findViewById(R.id.btnBack);
        loadingBarang = findViewById(R.id.loadingBarang);
        rvBarang = findViewById(R.id.rvBarang);
        containerKeranjang = findViewById(R.id.containerKeranjang);

        rvBarang.setLayoutManager(new LinearLayoutManager(this));
        rvBarang.setNestedScrollingEnabled(false);

        btnBack.setOnClickListener(v -> finish());
        btnSimpan.setOnClickListener(v -> simpanTransfer());

        edtCari.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(
                    CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(
                    CharSequence s, int start, int before, int count) {
                ambilBarang(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        if (kdUser == null || kdUser.trim().isEmpty()) {
            Toast.makeText(this,
                    "Session pengguna tidak ditemukan",
                    Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        ambilCabangTujuan();
        ambilBarang("");
    }

    private void ambilCabangTujuan() {

        CustomerRequestJson request = new CustomerRequestJson();
        request.setKd_user(kdUser);

        registerAPI.transfer_stok_cabang(request)
                .enqueue(new Callback<TransferCabangResponse>() {

                    @Override
                    public void onResponse(
                            Call<TransferCabangResponse> call,
                            Response<TransferCabangResponse> response) {

                        if (!response.isSuccessful() || response.body() == null) {
                            Toast.makeText(TransferStokActivity.this,
                                    "Gagal mengambil daftar cabang",
                                    Toast.LENGTH_SHORT).show();
                            return;
                        }

                        TransferCabangResponse hasil = response.body();

                        if (!"00".equals(hasil.getResultcode())) {
                            Toast.makeText(TransferStokActivity.this,
                                    hasil.getMessage(),
                                    Toast.LENGTH_LONG).show();
                            return;
                        }

                        cabangAsal = hasil.getCabangAsal();
                        txtCabangAsal.setText("Cabang ID: " + cabangAsal);

                        daftarCabang = hasil.getData() != null
                                ? hasil.getData()
                                : new ArrayList<>();

                        ArrayAdapter<TransferCabangResponse.Cabang> spinnerAdapter =
                                new ArrayAdapter<>(
                                        TransferStokActivity.this,
                                        android.R.layout.simple_spinner_item,
                                        daftarCabang
                                );

                        spinnerAdapter.setDropDownViewResource(
                                android.R.layout.simple_spinner_dropdown_item);

                        spCabangTujuan.setAdapter(spinnerAdapter);
                        cabangSiap = !daftarCabang.isEmpty();

                        if (!cabangSiap) {
                            Toast.makeText(TransferStokActivity.this,
                                    "Tidak ada cabang tujuan",
                                    Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onFailure(
                            Call<TransferCabangResponse> call,
                            Throwable t) {
                        Toast.makeText(TransferStokActivity.this,
                                "Koneksi cabang gagal: " + t.getMessage(),
                                Toast.LENGTH_LONG).show();
                    }
                });
    }

    private void ambilBarang(String cari) {

        loadingBarang.setVisibility(View.VISIBLE);

        CustomerRequestJson request = new CustomerRequestJson();
        request.setKd_user(kdUser);
        request.setKata_cari(cari);

        registerAPI.daftar_barang(request)
                .enqueue(new Callback<BarangResponseJson>() {

                    @Override
                    public void onResponse(
                            Call<BarangResponseJson> call,
                            Response<BarangResponseJson> response) {

                        loadingBarang.setVisibility(View.GONE);

                        if (response.isSuccessful() && response.body() != null
                                && "00".equals(response.body().getResultcode())) {

                            daftarBarang = response.body().getData();

                            adapter = new TransferBarangAdapter(
                                    TransferStokActivity.this,
                                    daftarBarang,
                                    (produk, jumlah) -> tambahKeranjang(produk, jumlah)
                            );

                            rvBarang.setAdapter(adapter);

                        } else {
                            Toast.makeText(TransferStokActivity.this,
                                    "Gagal mengambil barang",
                                    Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onFailure(
                            Call<BarangResponseJson> call,
                            Throwable t) {

                        loadingBarang.setVisibility(View.GONE);

                        Toast.makeText(TransferStokActivity.this,
                                "Koneksi barang gagal: " + t.getMessage(),
                                Toast.LENGTH_LONG).show();
                    }
                });
    }

    private void tambahKeranjang(Produk produk, double jumlah) {

        String kode = produk.getKd_barang();

        double jumlahLama = keranjang.containsKey(kode)
                ? keranjang.get(kode)
                : 0;

        double stok = parseAngka(String.valueOf(produk.getStok()));

        if (jumlahLama + jumlah > stok) {
            Toast.makeText(this,
                    "Jumlah melebihi stok tersedia",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        keranjang.put(kode, jumlahLama + jumlah);
        produkKeranjang.put(kode, produk);

        tampilkanKeranjang();

        Toast.makeText(this,
                "Barang ditambahkan ke keranjang",
                Toast.LENGTH_SHORT).show();
    }

    private void tampilkanKeranjang() {

        containerKeranjang.removeAllViews();

        for (String kode : keranjang.keySet()) {

            Produk produk = produkKeranjang.get(kode);
            double jumlah = keranjang.get(kode);

            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setPadding(8, 12, 8, 12);
            row.setGravity(View.TEXT_ALIGNMENT_CENTER);

            LinearLayout info = new LinearLayout(this);
            info.setOrientation(LinearLayout.VERTICAL);

            TextView nama = new TextView(this);
            nama.setText(produk.getNm_barang());
            nama.setTextSize(13);
            nama.setTypeface(null, android.graphics.Typeface.BOLD);

            TextView detail = new TextView(this);
            detail.setText(kode + " | Jumlah: " +
                    String.format(Locale.getDefault(), "%,.2f", jumlah));
            detail.setTextSize(11);

            info.addView(nama);
            info.addView(detail);

            LinearLayout.LayoutParams infoParams =
                    new LinearLayout.LayoutParams(0,
                            LinearLayout.LayoutParams.WRAP_CONTENT, 1);

            row.addView(info, infoParams);

            Button hapus = new Button(this);
            hapus.setText("HAPUS");
            hapus.setTextSize(10);

            hapus.setOnClickListener(v -> {
                keranjang.remove(kode);
                produkKeranjang.remove(kode);
                tampilkanKeranjang();
            });

            row.addView(hapus);

            containerKeranjang.addView(row);

            View garis = new View(this);
            garis.setBackgroundColor(0xFFDDDDDD);
            containerKeranjang.addView(garis,
                    new LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT, 1));
        }

        txtTotalItem.setText(
                keranjang.size() + " jenis barang dipilih"
        );
    }

    private void simpanTransfer() {

        if (!cabangSiap || daftarCabang.isEmpty()) {
            Toast.makeText(this,
                    "Pilih cabang tujuan terlebih dahulu",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        if (keranjang.isEmpty()) {
            Toast.makeText(this,
                    "Belum ada barang dalam keranjang",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        TransferCabangResponse.Cabang tujuan =
                (TransferCabangResponse.Cabang)
                        spCabangTujuan.getSelectedItem();

        if (tujuan == null) return;

        List<TransferStokRequest.Item> items = new ArrayList<>();

        for (String kode : keranjang.keySet()) {
            items.add(new TransferStokRequest.Item(
                    kode,
                    keranjang.get(kode)
            ));
        }

        new AlertDialog.Builder(this)
                .setTitle("Konfirmasi Transfer")
                .setMessage("Transfer " + items.size() +
                        " jenis barang ke " + tujuan.getNama() + "?")
                .setNegativeButton("Batal", null)
                .setPositiveButton("Ya, Transfer", (dialog, which) ->
                        kirimTransfer(tujuan, items))
                .show();
    }

    private void kirimTransfer(
            TransferCabangResponse.Cabang tujuan,
            List<TransferStokRequest.Item> items) {

        btnSimpan.setEnabled(false);
        btnSimpan.setText("MENYIMPAN...");

        TransferStokRequest request =
                new TransferStokRequest(
                        kdUser,
                        Integer.parseInt(tujuan.getId()),
                        edtKeterangan.getText().toString().trim(),
                        items
                );

        registerAPI.transfer_stok_simpan(request)
                .enqueue(new Callback<TransferStokResponse>() {

                    @Override
                    public void onResponse(
                            Call<TransferStokResponse> call,
                            Response<TransferStokResponse> response) {

                        btnSimpan.setEnabled(true);
                        btnSimpan.setText("SIMPAN TRANSFER");

                        if (response.isSuccessful() && response.body() != null) {

                            TransferStokResponse hasil = response.body();

                            if ("00".equals(hasil.getResultcode())) {

                                new AlertDialog.Builder(TransferStokActivity.this)
                                        .setTitle("Transfer Berhasil")
                                        .setMessage(
                                                hasil.getMessage() +
                                                        "\nNomor: " + hasil.getNoTransfer()
                                        )
                                        .setPositiveButton("OK", (d, w) -> finish())
                                        .setCancelable(false)
                                        .show();

                            } else {
                                Toast.makeText(TransferStokActivity.this,
                                        hasil.getMessage(),
                                        Toast.LENGTH_LONG).show();
                            }

                        } else {
                            Toast.makeText(TransferStokActivity.this,
                                    "Response server tidak valid",
                                    Toast.LENGTH_LONG).show();
                        }
                    }

                    @Override
                    public void onFailure(
                            Call<TransferStokResponse> call,
                            Throwable t) {

                        btnSimpan.setEnabled(true);
                        btnSimpan.setText("SIMPAN TRANSFER");

                        Toast.makeText(TransferStokActivity.this,
                                "Transfer gagal: " + t.getMessage(),
                                Toast.LENGTH_LONG).show();
                    }
                });
    }

    private double parseAngka(String nilai) {
        try {
            return Double.parseDouble(nilai.replace(",", "."));
        } catch (Exception e) {
            return 0;
        }
    }
}
