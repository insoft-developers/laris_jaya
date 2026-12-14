package com.insoft.laris.admin.konversi;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.insoft.laris.R;
import com.insoft.laris.admin.konversi.detail.KonversiStokDetailActivity;
import com.insoft.laris.admin.konversi.tambah.KonversiStokTambahActivity;
import com.insoft.laris.utils.RegisterAPI;
import com.insoft.laris.utils.SessionManager;
import com.insoft.laris.utils.UtilsAPI;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class KonversiStokActivity extends AppCompatActivity {

    private RegisterAPI api;

    private SearchView searchKonversi;
    private MaterialButton btnTambahKonversi;
    private RecyclerView rvKonversi;
    private ProgressBar loadingKonversi;
    private LinearLayout layoutKosong;

    private List<KonversiStok> daftarKonversi = new ArrayList<>();
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_konversi_stok);

        api = UtilsAPI.getApiService();
        sessionManager = new SessionManager(this);

        searchKonversi = findViewById(R.id.searchKonversi);
        btnTambahKonversi = findViewById(R.id.btnTambahKonversi);
        rvKonversi = findViewById(R.id.rvKonversi);
        loadingKonversi = findViewById(R.id.loadingKonversi);
        layoutKosong = findViewById(R.id.layoutKosong);

        rvKonversi.setLayoutManager(
                new LinearLayoutManager(this)
        );

        fetchData("");

        searchKonversi.setOnQueryTextListener(
                new SearchView.OnQueryTextListener() {

                    @Override
                    public boolean onQueryTextSubmit(String query) {
                        fetchData(query.trim());
                        searchKonversi.clearFocus();
                        return true;
                    }

                    @Override
                    public boolean onQueryTextChange(String newText) {
                        fetchData(newText.trim());
                        return true;
                    }
                }
        );

        btnTambahKonversi.setOnClickListener(v -> {
            // Nanti diarahkan ke form tambah konversi
           Intent intent = new Intent(KonversiStokActivity.this, KonversiStokTambahActivity.class);
           startActivity(intent);
        });
    }

    private void fetchData(String cari) {

        loadingKonversi.setVisibility(View.VISIBLE);
        layoutKosong.setVisibility(View.GONE);


        KonversiStokRequestJson param = new KonversiStokRequestJson();


        HashMap<String, String> user = sessionManager.getSessionData();
        String userkode = user.get(sessionManager.ID);

        param.setKdUser(userkode);
        param.setCari(cari);

        api.konversi_stok_list(param).enqueue(
                new Callback<KonversiStokResponseJson>() {

                    @Override
                    public void onResponse(
                            Call<KonversiStokResponseJson> call,
                            Response<KonversiStokResponseJson> response
                    ) {
                        loadingKonversi.setVisibility(View.GONE);

                        if (!response.isSuccessful() || response.body() == null) {
                            tampilkanKosong();
                            Toast.makeText(
                                    KonversiStokActivity.this,
                                    "Gagal mengambil daftar konversi",
                                    Toast.LENGTH_SHORT
                            ).show();
                            return;
                        }

                        KonversiStokResponseJson hasil = response.body();

                        if ("00".equalsIgnoreCase(hasil.getResultcode())) {

                            daftarKonversi = hasil.getData() != null
                                    ? hasil.getData()
                                    : new ArrayList<>();



                            KonversiStokAdapter adapter =
                                    new KonversiStokAdapter(
                                            daftarKonversi,
                                            item -> {
                                                Intent intent = new Intent(
                                                        KonversiStokActivity.this,
                                                        KonversiStokDetailActivity.class
                                                );

                                                intent.putExtra("nota", item.getNota());

                                                startActivity(intent);
                                            }
                                    );

                            rvKonversi.setAdapter(adapter);

                            if (daftarKonversi.isEmpty()) {
                                tampilkanKosong();
                            } else {
                                rvKonversi.setVisibility(View.VISIBLE);
                                layoutKosong.setVisibility(View.GONE);
                            }

                        } else {
                            daftarKonversi.clear();
                            tampilkanKosong();

                            Toast.makeText(
                                    KonversiStokActivity.this,
                                    hasil.getMessage() != null
                                            ? hasil.getMessage()
                                            : "Data konversi tidak ditemukan",
                                    Toast.LENGTH_LONG
                            ).show();
                        }
                    }

                    @Override
                    public void onFailure(
                            Call<KonversiStokResponseJson> call,
                            Throwable t
                    ) {
                        loadingKonversi.setVisibility(View.GONE);
                        tampilkanKosong();

                        Toast.makeText(
                                KonversiStokActivity.this,
                                "System error: " + t.getLocalizedMessage(),
                                Toast.LENGTH_LONG
                        ).show();
                    }
                }
        );
    }

    private void tampilkanKosong() {
        rvKonversi.setVisibility(View.GONE);
        layoutKosong.setVisibility(View.VISIBLE);
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (api != null && searchKonversi != null) {
            fetchData(
                    searchKonversi.getQuery().toString().trim()
            );
        }
    }
}