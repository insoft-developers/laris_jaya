package com.insoft.laris;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.material.card.MaterialCardView;
import com.insoft.laris.admin.MasterBarangActivity;
import com.insoft.laris.admin.MasterPelangganActivity;
import com.insoft.laris.admin.cabang.CabangActivity;
import com.insoft.laris.admin.konversi.KonversiStokActivity;
import com.insoft.laris.admin.pembayaran.PembayaranActivity;
import com.insoft.laris.admin.pembelian.PembelianActivity;
import com.insoft.laris.admin.pengguna.PenggunaModel;
import com.insoft.laris.admin.penjualan.PenjualanTelurActivity;
import com.insoft.laris.admin.piutang.PiutangActivity;
import com.insoft.laris.admin.SalesReportActivity;
import com.insoft.laris.admin.pengguna.PenggunaActivity;
import com.insoft.laris.admin.stok.LaporanStokCabangActivity;
import com.insoft.laris.admin.supplier.SupplierActivity;
import com.insoft.laris.admin.transfer.TransferStokActivity;
import com.insoft.laris.json.BarangResponseJson;
import com.insoft.laris.json.CustomerRequestJson;
import com.insoft.laris.json.CustomerResponseJson;
import com.insoft.laris.json.PenggunaTransferRequestJson;
import com.insoft.laris.json.PenggunaTransferResponseJson;
import com.insoft.laris.model.Pelanggan;
import com.insoft.laris.model.Produk;
import com.insoft.laris.report.SummaryPenjualanActivity;
import com.insoft.laris.utils.MyDatabaseHelper;
import com.insoft.laris.utils.RegisterAPI;
import com.insoft.laris.utils.SessionManager;
import com.insoft.laris.utils.UtilsAPI;

import java.util.HashMap;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AdminActivity extends AppCompatActivity {
    private ProgressBar loading;
    private MaterialCardView btnbarang, btnlaporan, btnpelanggan, btn_sync, btnPengguna, btnPiutang, btnCabang;
    private MaterialCardView btnpembayaran, btnsupplier, btnpembelian, btnkonversi, btnmutasi, btn_laporan_stok_cabang, btn_penjualan_telur;
    MyDatabaseHelper db;
    private List<Produk> dataProduk;
    private List<Pelanggan> dataPelanggan;

    private List<PenggunaModel>dataPengguna;
    private TextView txtKeluar;
    private SessionManager sessionManager;

    private RegisterAPI registerAPI;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin);

        db = new MyDatabaseHelper(this);

        btnbarang = findViewById(R.id.btn_barang);
        btnlaporan = findViewById(R.id.btn_laporan);
        btnpelanggan = findViewById(R.id.btn_pelangggan);
        btnlaporan = findViewById(R.id.btn_laporan);
        btnPengguna = findViewById(R.id.btn_pengguna);
        btnpembayaran = findViewById(R.id.btn_pembayaran);
        btnsupplier = findViewById(R.id.btn_supplier);
        btnCabang = findViewById(R.id.btn_cabang);
        btnkonversi = findViewById(R.id.btn_konversi_stok);
        btnmutasi = findViewById(R.id.btn_transfer_stok);
        txtKeluar = findViewById(R.id.txt_keluar);
        btn_sync = findViewById(R.id.btn_sync);
        btnPiutang = findViewById(R.id.btn_piutang);
        btnpembelian = findViewById(R.id.btn_pembelian);
        btn_laporan_stok_cabang = findViewById(R.id.btn_laporan_stok_cabang);
        btn_penjualan_telur = findViewById(R.id.btn_penjualan_telur);
        loading = findViewById(R.id.loading);


        TextView tvFullname = findViewById(R.id.tvAdminFullname);
        TextView tvCabang = findViewById(R.id.tvAdminCabang);

        MaterialCardView btnSummaryPenjualan =
                findViewById(R.id.btn_summary_penjualan);

        btnSummaryPenjualan.setOnClickListener(v -> {
            startActivity(new Intent(
                    AdminActivity.this,
                    SummaryPenjualanActivity.class
            ));
        });

        // Inisialisasi SessionManager
        sessionManager = new SessionManager(this);

// Ambil data session
        HashMap<String, String> user = sessionManager.getSessionData();

        String username = user.get(SessionManager.ID);
        String fullname = user.get(SessionManager.FULLNAME);
        String cabang = user.get(SessionManager.CABANG_NAME);


        tvFullname.setText("Nama: " +
                (fullname != null ? fullname : "-"));

        tvCabang.setText("Cabang: " +
                (cabang != null ? cabang : "-"));


        aturMenuBerdasarkanLevel();



        MaterialCardView btnPointOfSales = findViewById(R.id.btn_point_of_sales);

        btnPointOfSales.setOnClickListener(v -> {
            Intent intent = new Intent(AdminActivity.this, MainActivity.class);
            startActivity(intent);
        });

        btn_penjualan_telur.setOnClickListener(v -> {

            sync_product_only(() -> {
                Intent intent = new Intent(
                        AdminActivity.this,
                        PenjualanTelurActivity.class
                );
                startActivity(intent);
            });


        });


        btnmutasi.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {


                sync_product_only(() -> {
                    Intent intent = new Intent(
                            AdminActivity.this,
                            TransferStokActivity.class
                    );
                    startActivity(intent);
                });
            }
        });


        btn_laporan_stok_cabang.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(AdminActivity.this, LaporanStokCabangActivity.class);
                startActivity(intent);
            }
        });


        btnkonversi.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                sync_product_only(() -> {
                    Intent intent = new Intent(
                            AdminActivity.this,
                            KonversiStokActivity.class
                    );
                    startActivity(intent);
                });
            }
        });

        btn_sync.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                get_product_list();
            }
        });


        btnpembelian.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {


                sync_product_only(() -> {
                    Intent intent = new Intent(
                            AdminActivity.this,
                            PembelianActivity.class
                    );
                    startActivity(intent);
                });
            }
        });

        btnpembayaran.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                Intent intent = new Intent(AdminActivity.this, PembayaranActivity.class);
                startActivity(intent);

            }
        });

        btnlaporan.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(AdminActivity.this, SalesReportActivity.class);
                startActivity(intent);
            }
        });

        btnPengguna.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(AdminActivity.this, PenggunaActivity.class);
                startActivity(intent);
            }
        });


//        btnpenjualan.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View v) {
//                Intent intent = new Intent(AdminActivity.this, ListPenjualanActivity.class);
//                startActivity(intent);
//            }
//        });

        btnpelanggan.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(AdminActivity.this, MasterPelangganActivity.class);
                startActivity(intent);

            }
        });

        btnbarang.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(AdminActivity.this, MasterBarangActivity.class);
                startActivity(intent);
            }
        });

        btnPiutang.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(AdminActivity.this, PiutangActivity.class);
                startActivity(intent);
            }
        });

        btnsupplier.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(AdminActivity.this, SupplierActivity.class);
                startActivity(intent);
            }
        });

        btnCabang.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(AdminActivity.this, CabangActivity.class);
                startActivity(intent);
            }
        });

        txtKeluar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                sessionManager.logout();
            }
        });
    }


    private void get_product_list() {
        registerAPI = UtilsAPI.getApiService();
        loading.setVisibility(View.VISIBLE);
        CustomerRequestJson param = new CustomerRequestJson();
        HashMap<String, String> user = sessionManager.getSessionData();
        String userkode = user.get(sessionManager.ID);

        param.setKd_user(userkode);
        param.setKata_cari("");
        registerAPI.product_list(param).enqueue(new Callback<BarangResponseJson>() {
            @Override
            public void onResponse(Call<BarangResponseJson> call, Response<BarangResponseJson> response) {
                loading.setVisibility(View.GONE);
                if(response.isSuccessful()) {
                    String resultcode = response.body().getResultcode();
                    if(resultcode.equalsIgnoreCase("00")) {
                        dataProduk = response.body().getData();
                        if (dataProduk != null && !dataProduk.isEmpty()) {

                            db.clear_master_barang();

                            for (Produk p : dataProduk) {
                                db.insert_master_barang(
                                        p.getKd_barang(),
                                        p.getBarcode(),
                                        p.getNm_barang(),
                                        p.getKd_kategori(),
                                        p.getHarga_beli(),
                                        p.getHarga_jual(),
                                        p.getSatuan(),
                                        p.getStok(),
                                        p.getKonversi(),
                                        p.getHj(),
                                        p.getHarga_member(),
                                        p.getDiskon_member(),
                                        p.getKd_supplier(),
                                        p.getDiskon(),
                                        p.getHarga_reseller()
                                );
                            }

                            db.close();

                            Toast.makeText(AdminActivity.this, "DataProduk berhasil di sync: " + dataProduk.size(), Toast.LENGTH_LONG).show();
                            get_pelanggan_list();
                        } else {
                            Log.e("SYNC", "DataProduk kosong / null");
                        }
                    }
                }
            }

            @Override
            public void onFailure(Call<BarangResponseJson> call, Throwable t) {
                loading.setVisibility(View.GONE);
            }
        });
    }

    private void get_pelanggan_list() {
        loading.setVisibility(View.VISIBLE);
        CustomerRequestJson param = new CustomerRequestJson();
        param.setKata_cari("");
        registerAPI.get_customer(param).enqueue(new Callback<CustomerResponseJson>() {
            @Override
            public void onResponse(Call<CustomerResponseJson> call, Response<CustomerResponseJson> response) {
                loading.setVisibility(View.GONE);
                if(response.isSuccessful()) {
                    String resultcode = response.body().getResultcode();
                    if(resultcode.equalsIgnoreCase("00")) {
                        dataPelanggan = response.body().getData();
                        if (dataPelanggan != null && !dataPelanggan.isEmpty()) {

                            db.clear_master_pelanggan();

                            for (Pelanggan p : dataPelanggan) {
                                db.insert_master_pelanggan(
                                        p.getKd_pelanggan(),
                                        p.getNm_pelanggan(),
                                        p.getAlamat(),
                                        p.getKontak(),
                                        p.getGrup(),
                                        p.getTelepon()
                                );
                            }

                            db.close();
                            Toast.makeText(AdminActivity.this, "DataPelanggan berhasil di sync: " + dataPelanggan.size(), Toast.LENGTH_LONG).show();
                            get_pengguna_list();
                        } else {
                            Log.e("SYNC", "DataPelanggan kosong / null");
                        }
                    }
                }
            }

            @Override
            public void onFailure(Call<CustomerResponseJson> call, Throwable t) {
                loading.setVisibility(View.GONE);
            }
        });
    }



    private void get_pengguna_list() {
        loading.setVisibility(View.VISIBLE);
        PenggunaTransferRequestJson param = new PenggunaTransferRequestJson();
        param.setCari("");
        registerAPI.pengguna_list(param).enqueue(new Callback<PenggunaTransferResponseJson>() {
            @Override
            public void onResponse(Call<PenggunaTransferResponseJson> call, Response<PenggunaTransferResponseJson> response) {
                loading.setVisibility(View.GONE);
                if(response.isSuccessful()) {
                    String resultcode = response.body().getResultcode();
                    if(resultcode.equalsIgnoreCase("00")) {
                        dataPengguna = response.body().getData();
                        if (dataPengguna != null && !dataPengguna.isEmpty()) {

                            db.clear_master_pengguna();

                            for (PenggunaModel p : dataPengguna) {
                                db.insert_master_pengguna(
                                        p.getKd_pengguna(),
                                        p.getNm_pengguna(),
                                        p.getNama(),
                                        p.getTelepon(),
                                        p.getLevel()
                                );
                            }

                            db.close();
                            Toast.makeText(AdminActivity.this, "DataPengguna berhasil di sync: " + dataPengguna.size(), Toast.LENGTH_LONG).show();
                        } else {
                            Log.e("SYNC", "DataPengguna kosong / null");
                        }
                    }
                }
            }

            @Override
            public void onFailure(Call<PenggunaTransferResponseJson> call, Throwable t) {
                loading.setVisibility(View.GONE);
            }
        });
    }


    private void sync_product_only(Runnable onComplete) {

        registerAPI = UtilsAPI.getApiService();
        loading.setVisibility(View.VISIBLE);

        CustomerRequestJson param = new CustomerRequestJson();

        HashMap<String, String> user = sessionManager.getSessionData();
        String userkode = user.get(sessionManager.ID);

        param.setKd_user(userkode);
        param.setKata_cari("");

        registerAPI.product_list(param).enqueue(new Callback<BarangResponseJson>() {

            @Override
            public void onResponse(Call<BarangResponseJson> call,
                                   Response<BarangResponseJson> response) {

                loading.setVisibility(View.GONE);

                if (response.isSuccessful() && response.body() != null) {

                    String resultcode = response.body().getResultcode();

                    if (resultcode.equalsIgnoreCase("00")) {

                        dataProduk = response.body().getData();

                        if (dataProduk != null && !dataProduk.isEmpty()) {

                            db.clear_master_barang();

                            for (Produk p : dataProduk) {
                                db.insert_master_barang(
                                        p.getKd_barang(),
                                        p.getBarcode(),
                                        p.getNm_barang(),
                                        p.getKd_kategori(),
                                        p.getHarga_beli(),
                                        p.getHarga_jual(),
                                        p.getSatuan(),
                                        p.getStok(),
                                        p.getKonversi(),
                                        p.getHj(),
                                        p.getHarga_member(),
                                        p.getDiskon_member(),
                                        p.getKd_supplier(),
                                        p.getDiskon(),
                                        p.getHarga_reseller()
                                );
                            }

                            db.close();

                            Toast.makeText(AdminActivity.this,
                                    "Produk berhasil disinkronisasi: " + dataProduk.size(),
                                    Toast.LENGTH_LONG).show();

                            // Pindah halaman setelah produk selesai disimpan
                            if (onComplete != null) {
                                onComplete.run();
                            }

                        } else {
                            Log.e("SYNC", "Data produk kosong");

                            Toast.makeText(AdminActivity.this,
                                    "Data produk kosong",
                                    Toast.LENGTH_SHORT).show();
                        }

                    } else {
                        Toast.makeText(AdminActivity.this,
                                "Gagal sinkronisasi produk",
                                Toast.LENGTH_SHORT).show();
                    }

                } else {
                    Toast.makeText(AdminActivity.this,
                            "Response server tidak valid",
                            Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<BarangResponseJson> call, Throwable t) {

                loading.setVisibility(View.GONE);

                Toast.makeText(AdminActivity.this,
                        "Koneksi gagal: " + t.getMessage(),
                        Toast.LENGTH_SHORT).show();
            }
        });
    }


    private void aturMenuBerdasarkanLevel() {

        HashMap<String, String> user = sessionManager.getSessionData();

        String level = user.get(SessionManager.LEVEL);

        boolean isAdministrator = level != null
                && level.trim().equalsIgnoreCase("Administrator");

        if (!isAdministrator) {

            // Menu Utama
            findViewById(R.id.btn_pelangggan).setVisibility(View.GONE);
            findViewById(R.id.btn_pengguna).setVisibility(View.GONE);
            findViewById(R.id.btn_supplier).setVisibility(View.GONE);
            findViewById(R.id.btn_cabang).setVisibility(View.GONE);

            // Menu Transaksi
            findViewById(R.id.btn_pembelian).setVisibility(View.GONE);
            findViewById(R.id.btn_konversi_stok).setVisibility(View.GONE);

            // Menu Laporan
            findViewById(R.id.btn_summary_penjualan).setVisibility(View.GONE);
            findViewById(R.id.btn_laporan_stok_cabang).setVisibility(View.GONE);
        }
    }


}