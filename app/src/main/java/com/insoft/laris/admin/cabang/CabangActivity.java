package com.insoft.laris.admin.cabang;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.insoft.laris.R;
import com.insoft.laris.admin.cabang.hapus.CabangHapusRequestJson;
import com.insoft.laris.admin.cabang.hapus.CabangHapusResponseJson;
import com.insoft.laris.admin.cabang.tambah.CabangTambahActivity;
import com.insoft.laris.utils.RegisterAPI;
import com.insoft.laris.utils.UtilsAPI;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class CabangActivity extends AppCompatActivity
        implements CabangInterface {

    private SearchView searchView;
    private MaterialButton btnTambahCabang;
    private RecyclerView rvCabang;
    private ProgressBar loading;
    private LinearLayout layoutCabangKosong;
    private TextView tvPesanCabangKosong;

    private List<Cabang> cabangList;
    private RegisterAPI api;

    private String keyword = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cabang);

        api = UtilsAPI.getApiService();

        searchView = findViewById(R.id.searchView);
        btnTambahCabang = findViewById(R.id.btnTambahCabang);
        rvCabang = findViewById(R.id.rvCabang);
        loading = findViewById(R.id.loading);
        layoutCabangKosong = findViewById(R.id.layoutCabangKosong);
        tvPesanCabangKosong = findViewById(R.id.tvPesanCabangKosong);

        rvCabang.setLayoutManager(new LinearLayoutManager(this));

        fetch_data("");

        searchView.setOnQueryTextListener(
                new SearchView.OnQueryTextListener() {

                    @Override
                    public boolean onQueryTextSubmit(String query) {
                        keyword = query.trim();
                        fetch_data(keyword);
                        searchView.clearFocus();
                        return true;
                    }

                    @Override
                    public boolean onQueryTextChange(String newText) {
                        keyword = newText.trim();
                        fetch_data(keyword);
                        return true;
                    }
                });

        btnTambahCabang.setOnClickListener(v -> {
            Intent intent = new Intent(
                    CabangActivity.this,
                    CabangTambahActivity.class
            );

            intent.putExtra("METHOD", "add");
            startActivity(intent);
        });
    }

    private void fetch_data(String cari) {

        loading.setVisibility(View.VISIBLE);
        layoutCabangKosong.setVisibility(View.GONE);

        rvCabang.setVisibility(View.GONE);

        CabangRequestJson param = new CabangRequestJson();
        param.setCari(cari);

        api.cabang_list(param).enqueue(
                new Callback<CabangResponseJson>() {

                    @SuppressLint("NotifyDataSetChanged")
                    @Override
                    public void onResponse(
                            Call<CabangResponseJson> call,
                            Response<CabangResponseJson> response
                    ) {

                        loading.setVisibility(View.GONE);

                        if (!response.isSuccessful() || response.body() == null) {
                            tampilkanKosong("Gagal mengambil data cabang.");
                            return;
                        }

                        CabangResponseJson result = response.body();

                        if ("00".equalsIgnoreCase(result.getResultcode())) {

                            cabangList = result.getData();

                            if (cabangList == null || cabangList.isEmpty()) {
                                tampilkanKosong("Data cabang belum tersedia.");
                                return;
                            }

                            CabangItem adapter = new CabangItem(
                                    CabangActivity.this,
                                    cabangList,
                                    CabangActivity.this
                            );

                            rvCabang.setAdapter(adapter);
                            rvCabang.setVisibility(View.VISIBLE);
                            layoutCabangKosong.setVisibility(View.GONE);

                        } else {
                            tampilkanKosong("Data cabang tidak ditemukan.");
                        }
                    }

                    @Override
                    public void onFailure(
                            Call<CabangResponseJson> call,
                            Throwable t
                    ) {

                        loading.setVisibility(View.GONE);

                        tampilkanKosong("Gagal menghubungi server.");

                        Toast.makeText(
                                CabangActivity.this,
                                "System error: " + t.getLocalizedMessage(),
                                Toast.LENGTH_LONG
                        ).show();
                    }
                });
    }

    private void tampilkanKosong(String pesan) {
        rvCabang.setVisibility(View.GONE);
        layoutCabangKosong.setVisibility(View.VISIBLE);
        tvPesanCabangKosong.setText(pesan);
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (api != null && rvCabang != null) {
            fetch_data(keyword);
        }
    }

    @Override
    public void hapusItem(int position) {

        if (cabangList == null || position < 0
                || position >= cabangList.size()) {
            return;
        }

        tampilkanDialogHapusCabang(cabangList.get(position));
    }

    @Override
    public void editItem(int position) {

        if (cabangList == null || position < 0
                || position >= cabangList.size()) {
            return;
        }

        Cabang cabang = cabangList.get(position);

        Intent intent = new Intent(
                CabangActivity.this,
                CabangTambahActivity.class
        );

        intent.putExtra("id", cabang.getId());
        intent.putExtra("nama", cabang.getNama());
        intent.putExtra("alamat", cabang.getAlamat());
        intent.putExtra("METHOD", "edit");

        startActivity(intent);
    }

    private void tampilkanDialogHapusCabang(Cabang cabang) {

        String nama = cabang.getNama();

        if (nama == null || nama.trim().isEmpty()) {
            nama = "Cabang";
        }

        AlertDialog dialog = new MaterialAlertDialogBuilder(this)
                .setTitle("Hapus Cabang?")
                .setMessage(
                        "Apakah Anda yakin ingin menghapus cabang:\n\n"
                                + nama
                                + "\n\nData yang sudah dihapus "
                                + "tidak dapat dikembalikan."
                )
                .setNegativeButton("Batal", null)
                .setPositiveButton("Hapus", null)
                .create();

        dialog.setOnShowListener(dialogInterface -> {

            dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                    .setTextColor(
                            ContextCompat.getColor(
                                    CabangActivity.this,
                                    android.R.color.holo_red_dark
                            )
                    );

            dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                    .setOnClickListener(view -> {

                        dialog.dismiss();
                        hapusCabang(cabang.getId());
                    });
        });

        dialog.show();
    }

    private void hapusCabang(int id) {

        CabangHapusRequestJson param =
                new CabangHapusRequestJson();

        param.setId(id);

        api.cabang_hapus(param).enqueue(
                new Callback<CabangHapusResponseJson>() {

                    @Override
                    public void onResponse(
                            Call<CabangHapusResponseJson> call,
                            Response<CabangHapusResponseJson> response
                    ) {

                        if (response.isSuccessful()
                                && response.body() != null) {

                            if ("00".equalsIgnoreCase(
                                    response.body().getResultcode()
                            )) {

                                Toast.makeText(
                                        CabangActivity.this,
                                        response.body().getMessage(),
                                        Toast.LENGTH_LONG
                                ).show();

                                fetch_data(keyword);

                            } else {
                                Toast.makeText(
                                        CabangActivity.this,
                                        response.body().getMessage(),
                                        Toast.LENGTH_LONG
                                ).show();
                            }

                        } else {
                            Toast.makeText(
                                    CabangActivity.this,
                                    "Gagal menghapus cabang.",
                                    Toast.LENGTH_LONG
                            ).show();
                        }
                    }

                    @Override
                    public void onFailure(
                            Call<CabangHapusResponseJson> call,
                            Throwable t
                    ) {

                        Toast.makeText(
                                CabangActivity.this,
                                "System error: " + t.getLocalizedMessage(),
                                Toast.LENGTH_LONG
                        ).show();
                    }
                });
    }
}
