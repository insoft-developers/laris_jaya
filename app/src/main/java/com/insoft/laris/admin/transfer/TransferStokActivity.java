package com.insoft.laris.admin.transfer;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.insoft.laris.R;
import com.insoft.laris.admin.transfer.detail.TransferStokDetailActivity;
import com.insoft.laris.admin.transfer.tambah.TransferStokTambahActivity;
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

public class TransferStokActivity extends AppCompatActivity
        implements TransferStokInterface {

    private RegisterAPI api;
    private SessionManager session;

    private String kdUser;

    private List<TransferStok> transferList = new ArrayList<>();
    private List<TransferStok> transferListFilter = new ArrayList<>();

    private SearchView searchTransfer;
    private MaterialButton btnTambahTransfer;

    private TextView tvJumlahTransfer;
    private TextView tvPesanKosong;

    private RecyclerView rvTransfer;
    private ProgressBar loadingTransfer;
    private LinearLayout layoutDataKosong;

    private TransferStokAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_transfer_stok);

        api = UtilsAPI.getApiService();
        session = new SessionManager(this);

        HashMap<String, String> user = session.getSessionData();
        kdUser = user.get(session.ID);

        searchTransfer = findViewById(R.id.searchTransfer);
        btnTambahTransfer = findViewById(R.id.btnTambahTransfer);
        tvJumlahTransfer = findViewById(R.id.tvJumlahTransfer);
        tvPesanKosong = findViewById(R.id.tvPesanKosong);
        rvTransfer = findViewById(R.id.rvTransfer);
        loadingTransfer = findViewById(R.id.loadingTransfer);
        layoutDataKosong = findViewById(R.id.layoutDataKosong);

        rvTransfer.setLayoutManager(
                new LinearLayoutManager(this)
        );

        btnTambahTransfer.setOnClickListener(v -> {
            Intent intent = new Intent(
                    TransferStokActivity.this,
                    TransferStokTambahActivity.class
            );

            startActivityForResult(intent, 1300);
        });

        searchTransfer.setOnQueryTextListener(
                new SearchView.OnQueryTextListener() {

                    @Override
                    public boolean onQueryTextSubmit(String query) {
                        filterData(query);
                        searchTransfer.clearFocus();
                        return true;
                    }

                    @Override
                    public boolean onQueryTextChange(String newText) {
                        filterData(newText);
                        return true;
                    }
                }
        );
    }

    private void fetch_data() {

        if (kdUser == null || kdUser.trim().isEmpty()) {
            Toast.makeText(
                    this,
                    "Session pengguna tidak ditemukan",
                    Toast.LENGTH_LONG
            ).show();
            return;
        }

        loadingTransfer.setVisibility(View.VISIBLE);
        rvTransfer.setVisibility(View.GONE);
        layoutDataKosong.setVisibility(View.GONE);

        TransferStokListRequest param =
                new TransferStokListRequest();

        param.setKd_user(kdUser);

        api.transfer_stok_list(param).enqueue(
                new Callback<TransferStokListResponse>() {

                    @Override
                    public void onResponse(
                            Call<TransferStokListResponse> call,
                            Response<TransferStokListResponse> response
                    ) {

                        loadingTransfer.setVisibility(View.GONE);

                        if (!response.isSuccessful()
                                || response.body() == null) {

                            tampilkanKosong(
                                    "Gagal mengambil data transfer"
                            );
                            return;
                        }

                        TransferStokListResponse result =
                                response.body();

                        if ("00".equalsIgnoreCase(
                                result.getResultcode()
                        )) {

                            transferList = result.getData() != null
                                    ? result.getData()
                                    : new ArrayList<>();

                            filterData(
                                    searchTransfer.getQuery().toString()
                            );

                        } else {

                            transferList.clear();
                            transferListFilter.clear();

                            tvJumlahTransfer.setText("0");

                            tampilkanKosong(
                                    result.getMessage() != null
                                            ? result.getMessage()
                                            : "Belum ada data transfer"
                            );
                        }
                    }

                    @Override
                    public void onFailure(
                            Call<TransferStokListResponse> call,
                            Throwable t
                    ) {

                        loadingTransfer.setVisibility(View.GONE);

                        Toast.makeText(
                                TransferStokActivity.this,
                                "System error: " + t.getLocalizedMessage(),
                                Toast.LENGTH_LONG
                        ).show();

                        tampilkanKosong(
                                "Tidak dapat terhubung ke server"
                        );
                    }
                }
        );
    }

    private void filterData(String keyword) {

        transferListFilter.clear();

        String cari = keyword == null
                ? ""
                : keyword.trim().toLowerCase(Locale.ROOT);

        for (TransferStok item : transferList) {

            if (item == null) continue;

            String noTransfer = aman(item.getNo_transfer())
                    .toLowerCase(Locale.ROOT);

            String cabangAsal = aman(item.getNama_asal())
                    .toLowerCase(Locale.ROOT);

            String cabangTujuan = aman(item.getNama_tujuan())
                    .toLowerCase(Locale.ROOT);

            if (cari.isEmpty()
                    || noTransfer.contains(cari)
                    || cabangAsal.contains(cari)
                    || cabangTujuan.contains(cari)) {

                transferListFilter.add(item);
            }
        }

        tvJumlahTransfer.setText(
                String.valueOf(transferListFilter.size())
        );

        if (transferListFilter.isEmpty()) {

            rvTransfer.setVisibility(View.GONE);

            tampilkanKosong(
                    cari.isEmpty()
                            ? "Belum ada data transfer stok"
                            : "Data transfer tidak ditemukan"
            );

        } else {

            layoutDataKosong.setVisibility(View.GONE);
            rvTransfer.setVisibility(View.VISIBLE);

            adapter = new TransferStokAdapter(
                    TransferStokActivity.this,
                    transferListFilter,
                    TransferStokActivity.this
            );

            rvTransfer.setAdapter(adapter);
        }
    }

    private void tampilkanKosong(String pesan) {

        rvTransfer.setVisibility(View.GONE);
        layoutDataKosong.setVisibility(View.VISIBLE);
        tvPesanKosong.setText(pesan);
    }

    private String aman(String nilai) {
        return nilai == null ? "" : nilai;
    }


    @Override
    public void detail(int position) {

        if (position < 0 || position >= transferListFilter.size()) {
            return;
        }

        TransferStok item = transferListFilter.get(position);

        if (item == null || item.getNo_transfer() == null) {
            Toast.makeText(
                    this,
                    "Nomor transfer tidak ditemukan",
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        Intent intent = new Intent(
                TransferStokActivity.this,
                TransferStokDetailActivity.class
        );

        intent.putExtra("no_transfer", item.getNo_transfer());

        startActivity(intent);
    }


    @Override
    protected void onResume() {
        super.onResume();
        fetch_data();
    }
}
