
package com.insoft.laris.admin;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import com.insoft.laris.R;
import com.insoft.laris.adapter.SpinnerAdapter;
import com.insoft.laris.adapter.SpinnerSatuanAdapter;
import com.insoft.laris.json.KategoriResponseJson;
import com.insoft.laris.json.SatuanResponseJson;
import com.insoft.laris.json.SimpanProdukRequestJson;
import com.insoft.laris.json.SimpanProdukResponseJson;
import com.insoft.laris.model.Kategori;
import com.insoft.laris.model.Satuan;
import com.insoft.laris.utils.RegisterAPI;
import com.insoft.laris.utils.UtilsAPI;

import java.util.ArrayList;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

import android.widget.ArrayAdapter;

import com.insoft.laris.json.BarangResponseJson;
import com.insoft.laris.json.CustomerRequestJson;
import com.insoft.laris.model.Produk;
import com.insoft.laris.utils.SessionManager;

import java.util.HashMap;
import java.util.List;

@SuppressWarnings("deprecation")
public class BarangEditActivity extends AppCompatActivity {

    private EditText etNamaBarang, etHargaBeli;
    private EditText etHargaJual, etHargaMember;

    private EditText etStok;
    private Button btnSimpan;

    private Spinner spnKategori, spnSatuan;

    private ProgressBar loading;
    private RegisterAPI registerAPI;

    private ArrayList<Kategori> kategories;
    private ArrayList<Satuan> satuan;

    private SpinnerAdapter kategoriAdapter;

    private String kodebarang_;
    private String barcode_;
    private String kategoriAwal_;
    private String satuanAwal_;

    private String kategoriPilih = "";
    private String satuanPilih = "";

    private int stok_ = 0;

    private boolean dataKategoriSiap = false;
    private boolean dataSatuanSiap = false;


    private Spinner spnBarangNormal;

    private ArrayList<Produk> daftarTelurNormal = new ArrayList<>();

    private String kdBarangNormalAwal = "";
    private String kdBarangNormalPilih = "";

    private static final String KATEGORI_TELUR_PECAH = "TELUR PECAH";
    private static final String KATEGORI_TELUR_NORMAL = "TELUR NORMAL";
    private TextView tvLabelBarangNormal;



    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_barang_edit);

        registerAPI = UtilsAPI.getApiService();
        tvLabelBarangNormal = findViewById(R.id.tv_label_barang_normal);
        etNamaBarang = findViewById(R.id.et_nama_barang);
        etHargaBeli = findViewById(R.id.et_harga_beli);
        etHargaJual = findViewById(R.id.et_harga_jual);
        etHargaMember = findViewById(R.id.et_harga_member);
        etStok = findViewById(R.id.et_stok);

        spnKategori = findViewById(R.id.spn_kategori);
        spnBarangNormal = findViewById(R.id.spn_barang_normal);
        spnSatuan = findViewById(R.id.spn_satuan);

        btnSimpan = findViewById(R.id.btn_simpan_barang);
        loading = findViewById(R.id.loading);

        // Ambil data barang dari MasterBarangActivity
        kodebarang_ = getIntent().getStringExtra("_kodebarang");
        barcode_ = getIntent().getStringExtra("_barcode");

        kategoriAwal_ = getIntent().getStringExtra("_kategori");
        satuanAwal_ = getIntent().getStringExtra("_satuan");

        String nama = getIntent().getStringExtra("_namabarang");

        int hargaBeli = getIntent().getIntExtra("_hargabeli", 0);
        int hargaJual = getIntent().getIntExtra("_hargajual", 0);
        int hargaMember = getIntent().getIntExtra("_hargamember", 0);

        stok_ = getIntent().getIntExtra("_stok", 0);

        kdBarangNormalAwal = getIntent().getStringExtra("_kd_barang_normal");

        if (kdBarangNormalAwal == null) {
            kdBarangNormalAwal = "";
        }

        kdBarangNormalPilih = kdBarangNormalAwal;

        etNamaBarang.setText(nama);
        etHargaBeli.setText(String.valueOf(hargaBeli));
        etHargaJual.setText(String.valueOf(hargaJual));
        etHargaMember.setText(String.valueOf(hargaMember));

        // Stok hanya ditampilkan, tidak boleh diedit.
        etStok.setText(String.valueOf(stok_));
        etStok.setKeyListener(null);
        etStok.setFocusable(false);

        // Konversi pada form edit mengikuti aturan form tambah.
        // Tidak ditampilkan di XML, nilainya tetap 1 saat update.

        initList();

        // Harga Member Karton, Reseller, Freelance, dan harga karton
        // mengikuti Harga Jual sesuai aturan form tambah.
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
                // Nilai turunan dibentuk saat submit.
            }
        });

        btnSimpan.setOnClickListener(v -> {
            if (kodebarang_ == null || kodebarang_.trim().isEmpty()) {
                Toast.makeText(
                        this,
                        "Kode barang tidak ditemukan",
                        Toast.LENGTH_SHORT
                ).show();
                return;
            }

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

            if (!dataKategoriSiap || !dataSatuanSiap) {
                Toast.makeText(
                        this,
                        "Data kategori dan satuan belum selesai dimuat",
                        Toast.LENGTH_SHORT
                ).show();
                return;
            }

            if (kategoriPilih.isEmpty()) {
                Toast.makeText(
                        this,
                        "Silakan pilih kategori",
                        Toast.LENGTH_SHORT
                ).show();
                return;
            }

            if (satuanPilih.isEmpty()) {
                Toast.makeText(
                        this,
                        "Silakan pilih satuan",
                        Toast.LENGTH_SHORT
                ).show();
                return;
            }

            updateProduk();
        });
    }

    private void initList() {
        loading.setVisibility(View.VISIBLE);

        registerAPI.list_kategori().enqueue(
                new Callback<KategoriResponseJson>() {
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
                            dataKategoriSiap = true;

                            initListSatuan();

                        } else {
                            loading.setVisibility(View.GONE);
                            Toast.makeText(
                                    BarangEditActivity.this,
                                    "Gagal memuat kategori",
                                    Toast.LENGTH_SHORT
                            ).show();
                        }
                    }

                    @Override
                    public void onFailure(
                            Call<KategoriResponseJson> call,
                            Throwable t) {

                        loading.setVisibility(View.GONE);
                        Toast.makeText(
                                BarangEditActivity.this,
                                t.getLocalizedMessage(),
                                Toast.LENGTH_SHORT
                        ).show();
                    }
                }
        );
    }

    private void initListSatuan() {
        registerAPI.list_satuan().enqueue(
                new Callback<SatuanResponseJson>() {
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
                            dataSatuanSiap = true;

                        } else {
                            Toast.makeText(
                                    BarangEditActivity.this,
                                    "Gagal memuat satuan",
                                    Toast.LENGTH_SHORT
                            ).show();
                        }
                    }

                    @Override
                    public void onFailure(
                            Call<SatuanResponseJson> call,
                            Throwable t) {

                        loading.setVisibility(View.GONE);
                        Toast.makeText(
                                BarangEditActivity.this,
                                t.getLocalizedMessage(),
                                Toast.LENGTH_SHORT
                        ).show();
                    }
                }
        );
    }

    private void setupSpinnerKategori() {
        if (kategories == null) {
            return;
        }

        kategoriAdapter = new SpinnerAdapter(this, kategories);
        spnKategori.setAdapter(kategoriAdapter);

        int posisiTerpilih = 0;

        for (int i = 0; i < kategories.size(); i++) {
            if (kategoriAwal_ != null
                    && kategoriAwal_.equalsIgnoreCase(
                    kategories.get(i).getNm_kategori())) {
                posisiTerpilih = i;
                break;
            }
        }

        spnKategori.setSelection(posisiTerpilih);

        spnKategori.setOnItemSelectedListener(
                new AdapterView.OnItemSelectedListener() {
                    @Override
                    public void onItemSelected(
                            AdapterView<?> parent,
                            View view,
                            int position,
                            long id) {

                        Kategori item =
                                (Kategori) parent.getItemAtPosition(position);

                        kategoriPilih = item.getNm_kategori();

                        if (view instanceof TextView) {
                            ((TextView) view).setTextColor(
                                    getResources().getColor(R.color.black)
                            );
                            ((TextView) view).setTextSize(18);
                        }

                        aturSpinnerBarangNormal();
                    }

                    @Override
                    public void onNothingSelected(AdapterView<?> parent) {
                    }
                });
    }

    private void setupSpinnerSatuan() {
        if (satuan == null) {
            return;
        }

        SpinnerSatuanAdapter adapter =
                new SpinnerSatuanAdapter(this, satuan);

        spnSatuan.setAdapter(adapter);

        int posisiTerpilih = 0;

        for (int i = 0; i < satuan.size(); i++) {
            if (satuanAwal_ != null
                    && satuanAwal_.equalsIgnoreCase(
                    satuan.get(i).getNm_satuan())) {
                posisiTerpilih = i;
                break;
            }
        }

        spnSatuan.setSelection(posisiTerpilih);

        spnSatuan.setOnItemSelectedListener(
                new AdapterView.OnItemSelectedListener() {
                    @Override
                    public void onItemSelected(
                            AdapterView<?> parent,
                            View view,
                            int position,
                            long id) {

                        Satuan item =
                                (Satuan) parent.getItemAtPosition(position);

                        satuanPilih = item.getNm_satuan();

                        if (view instanceof TextView) {
                            ((TextView) view).setTextColor(
                                    getResources().getColor(R.color.black)
                            );
                            ((TextView) view).setTextSize(18);
                        }
                    }

                    @Override
                    public void onNothingSelected(AdapterView<?> parent) {
                    }
                });
    }

    private void updateProduk() {
        loading.setVisibility(View.VISIBLE);
        btnSimpan.setEnabled(false);

        int hargaJual = Integer.parseInt(
                etHargaJual.getText().toString().trim()
        );

        int hargaMember;
        if (etHargaMember.getText().toString().trim().isEmpty()) {
            hargaMember = hargaJual;
        } else {
            hargaMember = Integer.parseInt(
                    etHargaMember.getText().toString().trim()
            );
        }

        SimpanProdukRequestJson param = new SimpanProdukRequestJson();

        param.setKd_barang(kodebarang_);

        // Pertahankan barcode lama, tidak membuat barcode baru.
        param.setBarcode(barcode_ == null ? "" : barcode_);

        param.setNama_barang(
                etNamaBarang.getText().toString().trim()
        );

        param.setKategori(kategoriPilih);

        if (KATEGORI_TELUR_PECAH.equalsIgnoreCase(kategoriPilih)) {

            if (kdBarangNormalPilih == null
                    || kdBarangNormalPilih.trim().isEmpty()) {

                loading.setVisibility(View.GONE);
                btnSimpan.setEnabled(true);

                Toast.makeText(
                        this,
                        "Silakan pilih barang Telur Normal",
                        Toast.LENGTH_SHORT
                ).show();

                return;
            }

            param.setKd_barang_normal(kdBarangNormalPilih);

        } else {

            param.setKd_barang_normal(null);
        }
        param.setSatuan(satuanPilih);

        param.setHarga_beli(Integer.parseInt(
                etHargaBeli.getText().toString().trim()
        ));

        param.setHarga_jual(hargaJual);

        // Harga karton mengikuti harga jual karena konversi = 1.
        param.setHarga_jual_karton(hargaJual);

        param.setHarga_member(hargaMember);
        param.setHarga_member_karton(hargaJual);

        // Harga reseller mengikuti harga jual.
        param.setHarga_reseller(hargaJual);

        // Konversi tetap 1 sesuai form tambah.
        param.setKonversi(1);



        registerAPI.update_produk(param).enqueue(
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
                                        BarangEditActivity.this,
                                        "Produk berhasil diperbarui",
                                        Toast.LENGTH_SHORT
                                ).show();

                                Intent intent = new Intent(
                                        BarangEditActivity.this,
                                        MasterBarangActivity.class
                                );

                                intent.addFlags(
                                        Intent.FLAG_ACTIVITY_CLEAR_TOP
                                                | Intent.FLAG_ACTIVITY_NEW_TASK
                                );

                                startActivity(intent);
                                finish();

                            } else {
                                Toast.makeText(
                                        BarangEditActivity.this,
                                        "Gagal memperbarui produk",
                                        Toast.LENGTH_SHORT
                                ).show();
                            }

                        } else {
                            Toast.makeText(
                                    BarangEditActivity.this,
                                    "Response server tidak valid",
                                    Toast.LENGTH_SHORT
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
                                BarangEditActivity.this,
                                t.getLocalizedMessage(),
                                Toast.LENGTH_SHORT
                        ).show();
                    }
                }
        );
    }


    private void aturSpinnerBarangNormal() {

        if (KATEGORI_TELUR_PECAH.equalsIgnoreCase(
                kategoriPilih != null ? kategoriPilih.trim() : "")) {

            tvLabelBarangNormal.setVisibility(View.VISIBLE);
            spnBarangNormal.setVisibility(View.VISIBLE);

            if (daftarTelurNormal.isEmpty()) {
                ambilDaftarTelurNormal();
            } else {
                tampilkanSpinnerBarangNormal();
            }

        } else {

            tvLabelBarangNormal.setVisibility(View.GONE);
            spnBarangNormal.setVisibility(View.GONE);

            kdBarangNormalPilih = "";
        }
    }



    private void ambilDaftarTelurNormal() {

        loading.setVisibility(View.VISIBLE);

        SessionManager session = new SessionManager(this);

        HashMap<String, String> user = session.getSessionData();

        String kdUser = user.get(session.ID);

        CustomerRequestJson request = new CustomerRequestJson();

        request.setKd_user(kdUser);
        request.setKata_cari("");

        registerAPI.daftar_barang(request).enqueue(
                new Callback<BarangResponseJson>() {

                    @Override
                    public void onResponse(
                            Call<BarangResponseJson> call,
                            Response<BarangResponseJson> response) {

                        loading.setVisibility(View.GONE);

                        if (response.isSuccessful()
                                && response.body() != null
                                && "00".equalsIgnoreCase(
                                response.body().getResultcode())) {

                            daftarTelurNormal.clear();

                            List<Produk> semuaBarang =
                                    response.body().getData();

                            if (semuaBarang != null) {

                                for (Produk produk : semuaBarang) {

                                    if (KATEGORI_TELUR_NORMAL.equalsIgnoreCase(
                                            produk.getKd_kategori())) {

                                        daftarTelurNormal.add(produk);
                                    }
                                }
                            }

                            if (daftarTelurNormal.isEmpty()) {

                                Toast.makeText(
                                        BarangEditActivity.this,
                                        "Data Telur Normal tidak ditemukan",
                                        Toast.LENGTH_SHORT
                                ).show();

                                return;
                            }

                            tampilkanSpinnerBarangNormal();

                        } else {

                            Toast.makeText(
                                    BarangEditActivity.this,
                                    "Gagal mengambil daftar Telur Normal",
                                    Toast.LENGTH_SHORT
                            ).show();
                        }
                    }

                    @Override
                    public void onFailure(
                            Call<BarangResponseJson> call,
                            Throwable t) {

                        loading.setVisibility(View.GONE);

                        Toast.makeText(
                                BarangEditActivity.this,
                                "Gagal mengambil barang: " + t.getMessage(),
                                Toast.LENGTH_LONG
                        ).show();
                    }
                }
        );
    }


    private void tampilkanSpinnerBarangNormal() {

        ArrayList<String> namaBarang = new ArrayList<>();

        int posisiTerpilih = 0;

        for (int i = 0; i < daftarTelurNormal.size(); i++) {

            Produk produk = daftarTelurNormal.get(i);

            namaBarang.add(produk.getNm_barang());

            if (kdBarangNormalAwal != null
                    && kdBarangNormalAwal.equalsIgnoreCase(
                    produk.getKd_barang())) {

                posisiTerpilih = i;
            }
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

        spnBarangNormal.setSelection(posisiTerpilih);

        spnBarangNormal.setOnItemSelectedListener(
                new AdapterView.OnItemSelectedListener() {

                    @Override
                    public void onItemSelected(
                            AdapterView<?> parent,
                            View view,
                            int position,
                            long id) {

                        Produk produk = daftarTelurNormal.get(position);

                        kdBarangNormalPilih = produk.getKd_barang();
                    }

                    @Override
                    public void onNothingSelected(AdapterView<?> parent) {
                    }
                }
        );
    }
}
