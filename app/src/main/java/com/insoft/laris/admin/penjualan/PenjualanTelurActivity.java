package com.insoft.laris.admin.penjualan;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.insoft.laris.R;
import com.insoft.laris.admin.penjualan.add.PenjualanTelurTambahActivity;
import com.insoft.laris.admin.penjualan.detail.PenjualanTelurDetailActivity;
import com.insoft.laris.utils.RegisterAPI;
import com.insoft.laris.utils.SessionManager;
import com.insoft.laris.utils.UtilsAPI;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class PenjualanTelurActivity extends AppCompatActivity
        implements PenjualanTelurAdapter.Listener {

    private RegisterAPI api;
    private SessionManager session;

    private String kdUser;

    private SearchView searchPenjualanTelur;
    private MaterialButton btnTambahPenjualanTelur;

    private TextView tvJumlahPenjualanTelur;
    private TextView tvTotalPenjualanTelur;
    private TextView tvPesanKosong;

    private RecyclerView rvPenjualanTelur;
    private ProgressBar loadingPenjualanTelur;
    private View layoutDataKosong;

    private List<PenjualanTelur> daftarPenjualan =
            new ArrayList<>();

    private PenjualanTelurAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_penjualan_telur);

        api = UtilsAPI.getApiService();
        session = new SessionManager(this);

        HashMap<String, String> user = session.getSessionData();
        kdUser = user.get(session.ID);

        com.google.android.material.appbar.MaterialToolbar toolbar =
                findViewById(R.id.toolbarPenjualanTelur);

        toolbar.setNavigationOnClickListener(v -> finish());

        searchPenjualanTelur =
                findViewById(R.id.searchPenjualanTelur);

        btnTambahPenjualanTelur =
                findViewById(R.id.btnTambahPenjualanTelur);

        tvJumlahPenjualanTelur =
                findViewById(R.id.tvJumlahPenjualanTelur);

        tvTotalPenjualanTelur =
                findViewById(R.id.tvTotalPenjualanTelur);

        tvPesanKosong =
                findViewById(R.id.tvPesanKosong);

        rvPenjualanTelur =
                findViewById(R.id.rvPenjualanTelur);

        loadingPenjualanTelur =
                findViewById(R.id.loadingPenjualanTelur);

        layoutDataKosong =
                findViewById(R.id.layoutDataKosong);

        rvPenjualanTelur.setLayoutManager(
                new LinearLayoutManager(this)
        );

        if (kdUser == null || kdUser.trim().isEmpty()) {
            Toast.makeText(
                    this,
                    "Session pengguna tidak ditemukan",
                    Toast.LENGTH_LONG
            ).show();
            finish();
            return;
        }

        btnTambahPenjualanTelur.setOnClickListener(v -> {
            Intent intent = new Intent(
                    PenjualanTelurActivity.this,
                    PenjualanTelurTambahActivity.class
            );

            startActivity(intent);
        });

        searchPenjualanTelur.setOnQueryTextListener(
                new SearchView.OnQueryTextListener() {

                    @Override
                    public boolean onQueryTextSubmit(String query) {
                        fetchData(query.trim());
                        searchPenjualanTelur.clearFocus();
                        return true;
                    }

                    @Override
                    public boolean onQueryTextChange(String newText) {
                        filterData(newText.trim());
                        return true;
                    }
                }
        );

//        fetchData("");
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (kdUser != null && !kdUser.trim().isEmpty()) {
            fetchData(
                    searchPenjualanTelur == null
                            ? ""
                            : searchPenjualanTelur.getQuery().toString()
            );
        }
    }

    private void fetchData(String cari) {

        loadingPenjualanTelur.setVisibility(View.VISIBLE);
        layoutDataKosong.setVisibility(View.GONE);

        PenjualanTelurRequest request =
                new PenjualanTelurRequest(kdUser, cari);

        api.penjualan_telur_list(request).enqueue(
                new Callback<PenjualanTelurResponse>() {

                    @Override
                    public void onResponse(
                            Call<PenjualanTelurResponse> call,
                            Response<PenjualanTelurResponse> response
                    ) {
                        loadingPenjualanTelur.setVisibility(View.GONE);

                        if (!response.isSuccessful()
                                || response.body() == null) {

                            tampilkanKosong(
                                    "Gagal mengambil data penjualan"
                            );
                            return;
                        }

                        PenjualanTelurResponse hasil = response.body();

                        if ("00".equalsIgnoreCase(
                                hasil.getResultcode()
                        )) {

                            daftarPenjualan = hasil.getData() != null
                                    ? hasil.getData()
                                    : new ArrayList<>();

                            filterData(cari);

                        } else {

                            daftarPenjualan.clear();
                            tampilkanKosong(
                                    "Belum ada transaksi Penjualan Telur"
                            );
                            hitungRingkasan(daftarPenjualan);
                        }
                    }

                    @Override
                    public void onFailure(
                            Call<PenjualanTelurResponse> call,
                            Throwable t
                    ) {
                        loadingPenjualanTelur.setVisibility(View.GONE);

                        tampilkanKosong(
                                "Koneksi gagal: " + t.getMessage()
                        );
                    }
                }
        );
    }

    private void filterData(String cari) {

        List<PenjualanTelur> hasil =
                new ArrayList<>();

        for (PenjualanTelur item : daftarPenjualan) {

            if (item.getNota() == null) {
                continue;
            }

            if (item.getNota().toLowerCase(Locale.ROOT)
                    .contains(cari.toLowerCase(Locale.ROOT))) {

                hasil.add(item);
            }
        }

        tampilkanData(hasil);
    }

    @SuppressLint("NotifyDataSetChanged")
    private void tampilkanData(List<PenjualanTelur> data) {

        tvJumlahPenjualanTelur.setText(
                String.valueOf(data.size())
        );

        adapter = new PenjualanTelurAdapter(
                data,
                this
        );

        rvPenjualanTelur.setAdapter(adapter);

        if (data.isEmpty()) {
            tampilkanKosong("Tidak ada transaksi ditemukan");
        } else {
            layoutDataKosong.setVisibility(View.GONE);
            rvPenjualanTelur.setVisibility(View.VISIBLE);
        }

        hitungRingkasan(data);
    }

    private void hitungRingkasan(List<PenjualanTelur> data) {

        long total = 0;

        if (data != null) {
            for (PenjualanTelur item : data) {
                total += item.getBelanja();
            }
        }

        tvTotalPenjualanTelur.setText(formatRupiah(total));
    }

    private void tampilkanKosong(String pesan) {

        rvPenjualanTelur.setVisibility(View.GONE);
        layoutDataKosong.setVisibility(View.VISIBLE);
        tvPesanKosong.setText(pesan);
        tvJumlahPenjualanTelur.setText("0");
        tvTotalPenjualanTelur.setText(formatRupiah(0));
    }

    private String formatRupiah(long nominal) {

        NumberFormat format =
                NumberFormat.getNumberInstance(
                        new Locale("id", "ID")
                );

        format.setMaximumFractionDigits(0);
        format.setMinimumFractionDigits(0);

        return "Rp " + format.format(nominal);
    }

    @Override
    public void onKlik(PenjualanTelur item) {

        Intent intent = new Intent(
                PenjualanTelurActivity.this,
                PenjualanTelurDetailActivity.class
        );

        intent.putExtra("nota", item.getNota());

        startActivity(intent);
    }

    @Override
    public void onHapus(PenjualanTelur item) {

        new AlertDialog.Builder(this)
                .setTitle("Hapus Penjualan Telur")
                .setMessage(
                        "Hapus transaksi " + item.getNota()
                                + "?\nStok cabang akan dikembalikan."
                )
                .setNegativeButton("Batal", null)
                .setPositiveButton("Hapus", (dialog, which) ->
                        hapusPenjualan(item)
                )
                .show();
    }

    private void hapusPenjualan(PenjualanTelur item) {

        PenjualanTelurRequest request =
                new PenjualanTelurRequest();

        request.setKd_user(kdUser);
        request.setNota(item.getNota());

        api.penjualan_telur_hapus(request).enqueue(
                new Callback<PenjualanTelurResponse>() {

                    @Override
                    public void onResponse(
                            Call<PenjualanTelurResponse> call,
                            Response<PenjualanTelurResponse> response
                    ) {

                        if (response.isSuccessful()
                                && response.body() != null
                                && "00".equalsIgnoreCase(
                                response.body().getResultcode()
                        )) {

                            Toast.makeText(
                                    PenjualanTelurActivity.this,
                                    "Transaksi berhasil dihapus",
                                    Toast.LENGTH_SHORT
                            ).show();

                            fetchData(
                                    searchPenjualanTelur.getQuery().toString()
                            );

                        } else {

                            Toast.makeText(
                                    PenjualanTelurActivity.this,
                                    "Gagal menghapus transaksi",
                                    Toast.LENGTH_LONG
                            ).show();
                        }
                    }

                    @Override
                    public void onFailure(
                            Call<PenjualanTelurResponse> call,
                            Throwable t
                    ) {
                        Toast.makeText(
                                PenjualanTelurActivity.this,
                                "Koneksi gagal: " + t.getMessage(),
                                Toast.LENGTH_LONG
                        ).show();
                    }
                }
        );
    }
}
