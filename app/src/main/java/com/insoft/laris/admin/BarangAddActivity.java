package com.insoft.laris.admin;

import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import com.insoft.laris.R;
import com.insoft.laris.adapter.SpinnerAdapter;
import com.insoft.laris.adapter.SpinnerSatuanAdapter;
import com.insoft.laris.json.BarangResponseJson;
import com.insoft.laris.json.CustomerRequestJson;
import com.insoft.laris.json.KategoriResponseJson;
import com.insoft.laris.json.SatuanResponseJson;
import com.insoft.laris.json.SimpanProdukRequestJson;
import com.insoft.laris.json.SimpanProdukResponseJson;
import com.insoft.laris.model.Kategori;
import com.insoft.laris.model.Produk;
import com.insoft.laris.model.Satuan;
import com.insoft.laris.utils.RegisterAPI;
import com.insoft.laris.utils.SessionManager;
import com.insoft.laris.utils.UtilsAPI;

import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class BarangAddActivity extends AppCompatActivity {

    private EditText etBarcode, etNamaBarang, etHargaBeli;
    private EditText etKonversi, etHargaJual, etHargaJualKarton;
    private EditText etHargaMember, etHargaMemberKarton;
    private EditText etHargaFreelance, etHargaFreelanceKarton;
    private EditText etHargaReseller, etStok;

    private Button btnSimpan;

    private Spinner spnKategori, spnSatuan, spnBarangNormal;

    private ProgressBar loading;

    private RegisterAPI registerAPI;

    private ArrayList<Kategori> kategories;
    private ArrayList<Satuan> satuan;

    private final ArrayList<Produk> daftarTelurNormal = new ArrayList<>();

    private String kategoriPilih = "";
    private String satuanPilih = "";
    private String kdBarangNormal = null;
    private String kdUser = "";

    private boolean loadingBarangNormal = false;

    private static final String KATEGORI_TELUR_PECAH = "TELUR PECAH";
    private static final String KATEGORI_TELUR_NORMAL = "TELUR NORMAL";

    private static final String KARAKTER_BARCODE =
            "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";

    private final SecureRandom random = new SecureRandom();

    private TextView tvLabelBarangNormal;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_barang_add);

        registerAPI = UtilsAPI.getApiService();

        etBarcode = findViewById(R.id.et_barcode);
        etNamaBarang = findViewById(R.id.et_nama_barang);
        etHargaBeli = findViewById(R.id.et_harga_beli);

        etKonversi = findViewById(R.id.et_konversi);
        etHargaJual = findViewById(R.id.et_harga_jual);
        etHargaJualKarton = findViewById(R.id.et_harga_jual_karton);
        tvLabelBarangNormal = findViewById(R.id.tv_label_barang_normal);

        etHargaMember = findViewById(R.id.et_harga_member);
        etHargaMemberKarton = findViewById(R.id.et_harga_member_karton);

        etHargaFreelance = findViewById(R.id.et_harga_freelance);
        etHargaFreelanceKarton = findViewById(R.id.et_harga_freelance_karton);

        etHargaReseller = findViewById(R.id.et_harga_reseller);
        etStok = findViewById(R.id.et_stok);

        btnSimpan = findViewById(R.id.btn_simpan_barang);

        spnKategori = findViewById(R.id.spn_kategori);
        spnSatuan = findViewById(R.id.spn_satuan);
        spnBarangNormal = findViewById(R.id.spn_barang_normal);

        loading = findViewById(R.id.loading);

        // Ambil user login.
        SessionManager session = new SessionManager(this);
        HashMap<String, String> user = session.getSessionData();
        kdUser = user.get(session.ID);

        // Barcode otomatis 20 karakter.
        etBarcode.setText(generateBarcode());

        // Nilai otomatis.
        etKonversi.setText("1");
        etStok.setText("0");

        // Harga otomatis.
        etHargaJualKarton.setText("0");
        etHargaMemberKarton.setText("0");
        etHargaReseller.setText("0");

        // Field otomatis disembunyikan.
        etBarcode.setVisibility(View.GONE);
        etKonversi.setVisibility(View.GONE);
        etHargaJualKarton.setVisibility(View.GONE);
        etHargaMemberKarton.setVisibility(View.GONE);
        etHargaReseller.setVisibility(View.GONE);
        etStok.setVisibility(View.GONE);

        findViewById(R.id.btnbarcode).setVisibility(View.GONE);

        // Harga jual mengikuti harga jual utama.
        etHargaJual.addTextChangedListener(new TextWatcher() {

            @Override
            public void beforeTextChanged(
                    CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(
                    CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {

                String harga = s.toString().trim();

                if (harga.isEmpty()) {
                    harga = "0";
                }

                etHargaJualKarton.setText(harga);
                etHargaMemberKarton.setText(harga);
                etHargaReseller.setText(harga);
            }
        });

        initList();

        btnSimpan.setOnClickListener(v -> validasiSimpan());
    }

    // Generate barcode acak 20 karakter.
    private String generateBarcode() {

        StringBuilder barcode = new StringBuilder();

        for (int i = 0; i < 20; i++) {

            int index = random.nextInt(KARAKTER_BARCODE.length());

            barcode.append(KARAKTER_BARCODE.charAt(index));
        }

        return barcode.toString();
    }

    private void validasiSimpan() {

        if (etNamaBarang.getText().toString().trim().isEmpty()) {
            etNamaBarang.setError("Nama barang tidak boleh kosong");
            etNamaBarang.requestFocus();
            return;
        }

        if (etHargaBeli.getText().toString().trim().isEmpty()) {
            etHargaBeli.setError("Harga beli tidak boleh kosong");
            etHargaBeli.requestFocus();
            return;
        }

        if (etHargaJual.getText().toString().trim().isEmpty()) {
            etHargaJual.setError("Harga jual tidak boleh kosong");
            etHargaJual.requestFocus();
            return;
        }

        if (satuanPilih.isEmpty()) {
            Toast.makeText(this, "Pilih satuan terlebih dahulu",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        if (kategoriPilih.equalsIgnoreCase(KATEGORI_TELUR_PECAH)) {

            if (kdBarangNormal == null || kdBarangNormal.isEmpty()) {
                Toast.makeText(this,
                        "Pilih pasangan telur normal terlebih dahulu",
                        Toast.LENGTH_SHORT).show();
                return;
            }
        }

        submitNewProduct();
    }

    private void initList() {

        loading.setVisibility(View.VISIBLE);

        registerAPI.list_kategori().enqueue(new Callback<KategoriResponseJson>() {

            @Override
            public void onResponse(
                    Call<KategoriResponseJson> call,
                    Response<KategoriResponseJson> response) {

                if (response.isSuccessful()
                        && response.body() != null
                        && "00".equalsIgnoreCase(
                        response.body().getResultcode())) {

                    kategories = response.body().getData();

                    setupSpinnerKategori();

                    initListSatuan();

                } else {
                    loading.setVisibility(View.GONE);

                    Toast.makeText(BarangAddActivity.this,
                            "Gagal mengambil kategori",
                            Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(
                    Call<KategoriResponseJson> call,
                    Throwable t) {

                loading.setVisibility(View.GONE);

                Toast.makeText(BarangAddActivity.this,
                        "Koneksi kategori gagal: " + t.getMessage(),
                        Toast.LENGTH_LONG).show();
            }
        });
    }

    private void setupSpinnerKategori() {

        SpinnerAdapter adapter = new SpinnerAdapter(this, kategories);

        spnKategori.setAdapter(adapter);

        spnKategori.setOnItemSelectedListener(
                new AdapterView.OnItemSelectedListener() {

                    @Override
                    public void onItemSelected(
                            AdapterView<?> parent,
                            View view,
                            int position,
                            long id) {

                        Kategori item = (Kategori)
                                parent.getItemAtPosition(position);

                        kategoriPilih = item.getNm_kategori();

                        if (view instanceof TextView) {
                            ((TextView) view).setTextColor(
                                    getResources().getColor(R.color.black));
                        }

                        if (kategoriPilih.trim().equalsIgnoreCase(
                                KATEGORI_TELUR_PECAH)) {

                            tvLabelBarangNormal.setVisibility(View.VISIBLE);
                            spnBarangNormal.setVisibility(View.VISIBLE);

                            kdBarangNormal = null;

                            ambilTelurNormal();

                        } else {

                            tvLabelBarangNormal.setVisibility(View.GONE);
                            spnBarangNormal.setVisibility(View.GONE);

                            kdBarangNormal = null;
                        }
                    }

                    @Override
                    public void onNothingSelected(AdapterView<?> parent) {
                    }
                });
    }

    private void ambilTelurNormal() {

        if (loadingBarangNormal) {
            return;
        }

        if (kdUser == null || kdUser.trim().isEmpty()) {
            Toast.makeText(this,
                    "Session pengguna tidak ditemukan",
                    Toast.LENGTH_LONG).show();
            return;
        }

        loadingBarangNormal = true;
        loading.setVisibility(View.VISIBLE);

        CustomerRequestJson param = new CustomerRequestJson();

        param.setKd_user(kdUser);
        param.setKata_cari("");

        registerAPI.daftar_barang(param).enqueue(
                new Callback<BarangResponseJson>() {

                    @Override
                    public void onResponse(
                            Call<BarangResponseJson> call,
                            Response<BarangResponseJson> response) {

                        loadingBarangNormal = false;
                        loading.setVisibility(View.GONE);

                        if (!response.isSuccessful()
                                || response.body() == null
                                || !"00".equalsIgnoreCase(
                                response.body().getResultcode())) {

                            Toast.makeText(BarangAddActivity.this,
                                    "Gagal mengambil daftar barang",
                                    Toast.LENGTH_SHORT).show();
                            return;
                        }

                        daftarTelurNormal.clear();

                        List<Produk> semuaBarang =
                                response.body().getData();

                        if (semuaBarang != null) {

                            for (Produk produk : semuaBarang) {

                                if (produk.getKd_kategori() != null
                                        && produk.getKd_kategori().trim()
                                        .equalsIgnoreCase(
                                                KATEGORI_TELUR_NORMAL)) {

                                    daftarTelurNormal.add(produk);
                                }
                            }
                        }

                        setupSpinnerBarangNormal();
                    }

                    @Override
                    public void onFailure(
                            Call<BarangResponseJson> call,
                            Throwable t) {

                        loadingBarangNormal = false;
                        loading.setVisibility(View.GONE);

                        Toast.makeText(BarangAddActivity.this,
                                "Koneksi barang gagal: " + t.getMessage(),
                                Toast.LENGTH_LONG).show();
                    }
                });
    }

    private void setupSpinnerBarangNormal() {

        ArrayList<String> namaBarang = new ArrayList<>();

        for (Produk produk : daftarTelurNormal) {
            namaBarang.add(produk.getNm_barang());
        }

        if (namaBarang.isEmpty()) {

            kdBarangNormal = null;

            namaBarang.add("Belum ada produk Telur Normal");

            spnBarangNormal.setAdapter(
                    new ArrayAdapter<>(
                            this,
                            android.R.layout.simple_spinner_item,
                            namaBarang
                    )
            );

            Toast.makeText(this,
                    "Produk Telur Normal belum tersedia",
                    Toast.LENGTH_LONG).show();

            return;
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                namaBarang
        );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spnBarangNormal.setAdapter(adapter);

        spnBarangNormal.setOnItemSelectedListener(
                new AdapterView.OnItemSelectedListener() {

                    @Override
                    public void onItemSelected(
                            AdapterView<?> parent,
                            View view,
                            int position,
                            long id) {

                        kdBarangNormal = daftarTelurNormal
                                .get(position)
                                .getKd_barang();
                    }

                    @Override
                    public void onNothingSelected(AdapterView<?> parent) {
                        kdBarangNormal = null;
                    }
                });
    }

    private void initListSatuan() {

        registerAPI.list_satuan().enqueue(new Callback<SatuanResponseJson>() {

            @Override
            public void onResponse(
                    Call<SatuanResponseJson> call,
                    Response<SatuanResponseJson> response) {

                loading.setVisibility(View.GONE);

                if (response.isSuccessful()
                        && response.body() != null
                        && "00".equalsIgnoreCase(
                        response.body().getResultcode())) {

                    satuan = response.body().getData();

                    setupSpinnerSatuan();

                } else {
                    Toast.makeText(BarangAddActivity.this,
                            "Gagal mengambil satuan",
                            Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(
                    Call<SatuanResponseJson> call,
                    Throwable t) {

                loading.setVisibility(View.GONE);

                Toast.makeText(BarangAddActivity.this,
                        "Koneksi satuan gagal: " + t.getMessage(),
                        Toast.LENGTH_LONG).show();
            }
        });
    }

    private void setupSpinnerSatuan() {

        SpinnerSatuanAdapter adapter =
                new SpinnerSatuanAdapter(this, satuan);

        spnSatuan.setAdapter(adapter);

        spnSatuan.setOnItemSelectedListener(
                new AdapterView.OnItemSelectedListener() {

                    @Override
                    public void onItemSelected(
                            AdapterView<?> parent,
                            View view,
                            int position,
                            long id) {

                        Satuan item = (Satuan)
                                parent.getItemAtPosition(position);

                        satuanPilih = item.getNm_satuan();

                        if (view instanceof TextView) {
                            ((TextView) view).setTextColor(
                                    getResources().getColor(R.color.black));
                        }
                    }

                    @Override
                    public void onNothingSelected(AdapterView<?> parent) {
                    }
                });
    }

    private void submitNewProduct() {

        loading.setVisibility(View.VISIBLE);
        btnSimpan.setEnabled(false);

        SimpanProdukRequestJson param =
                new SimpanProdukRequestJson();

        String hargaJual = etHargaJual.getText().toString().trim();

        int harga = Integer.parseInt(hargaJual);

        param.setBarcode(etBarcode.getText().toString());

        param.setNama_barang(
                etNamaBarang.getText().toString().trim()
        );

        param.setKategori(kategoriPilih);
        param.setSatuan(satuanPilih);

        param.setHarga_beli(
                Integer.parseInt(etHargaBeli.getText().toString())
        );

        param.setKonversi(1);
        param.setStok(0);

        param.setHarga_jual(harga);
        param.setHarga_jual_karton(harga);

        // Harga member mengikuti harga jual.
        param.setHarga_member(harga);
        param.setHarga_member_karton(harga);

        // Harga reseller mengikuti harga jual.
        param.setHarga_reseller(harga);

        // Harga freelance mengikuti harga jual.
        param.setHarga_freelance(harga);
        param.setHarga_freelance_karton(harga);

        // Pasangan barang normal hanya untuk telur pecah.
        if (kategoriPilih.equalsIgnoreCase(KATEGORI_TELUR_PECAH)) {
            param.setKd_barang_normal(kdBarangNormal);
        } else {
            param.setKd_barang_normal(null);
        }

        registerAPI.simpan_produk(param).enqueue(
                new Callback<SimpanProdukResponseJson>() {

                    @Override
                    public void onResponse(
                            Call<SimpanProdukResponseJson> call,
                            Response<SimpanProdukResponseJson> response) {

                        loading.setVisibility(View.GONE);
                        btnSimpan.setEnabled(true);

                        if (response.isSuccessful()
                                && response.body() != null) {

                            String resultcode =
                                    response.body().getResultcode();

                            if ("00".equalsIgnoreCase(resultcode)) {

                                Toast.makeText(
                                        BarangAddActivity.this,
                                        "Barang berhasil disimpan",
                                        Toast.LENGTH_SHORT
                                ).show();

                                finish();

                            } else {

                                Toast.makeText(
                                        BarangAddActivity.this,
                                        response.body().getPesan() != null
                                                ? response.body().getPesan()
                                                : "Gagal menyimpan barang",
                                        Toast.LENGTH_LONG
                                ).show();
                            }

                        } else {

                            Toast.makeText(
                                    BarangAddActivity.this,
                                    "Response server tidak valid: "
                                            + response.code(),
                                    Toast.LENGTH_LONG
                            ).show();
                        }
                    }

                    @Override
                    public void onFailure(
                            Call<SimpanProdukResponseJson> call,
                            Throwable t) {

                        loading.setVisibility(View.GONE);
                        btnSimpan.setEnabled(true);

                        Toast.makeText(
                                BarangAddActivity.this,
                                "Koneksi gagal: " + t.getMessage(),
                                Toast.LENGTH_LONG
                        ).show();
                    }
                });
    }
}
