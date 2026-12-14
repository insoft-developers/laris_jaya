package com.insoft.laris.admin.konversi.detail;

import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.insoft.laris.R;
import com.insoft.laris.admin.konversi.KonversiStok;
import com.insoft.laris.admin.konversi.hapus.KonversiStokHapusResponseJson;
import com.insoft.laris.utils.RegisterAPI;
import com.insoft.laris.utils.SessionManager;
import com.insoft.laris.utils.UtilsAPI;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;



public class KonversiStokDetailActivity extends AppCompatActivity {

    private RegisterAPI api;
    private SessionManager session;

    private String nota;

    private ProgressBar loadingDetail;
    private View layoutDetail;

    private TextView tvDetailNota;
    private TextView tvDetailTanggal;
    private TextView tvDetailPengguna;
    private TextView tvDetailKeterangan;
    private TextView tvDetailTotalInput;
    private TextView tvDetailTotalOutput;
    private TextView tvDetailTotalSisa;

    private RecyclerView rvInput;
    private RecyclerView rvOutput;

    private MaterialButton btnHapusKonversi;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_konversi_stok_detail);

        api = UtilsAPI.getApiService();

        nota = getIntent().getStringExtra("nota");

        session = new SessionManager(this);

        loadingDetail = findViewById(R.id.loadingDetail);
        layoutDetail = findViewById(R.id.layoutDetail);

        tvDetailNota = findViewById(R.id.tvDetailNota);
        tvDetailTanggal = findViewById(R.id.tvDetailTanggal);
        tvDetailPengguna = findViewById(R.id.tvDetailPengguna);
        tvDetailKeterangan = findViewById(R.id.tvDetailKeterangan);

        tvDetailTotalInput = findViewById(R.id.tvDetailTotalInput);
        tvDetailTotalOutput = findViewById(R.id.tvDetailTotalOutput);
        tvDetailTotalSisa = findViewById(R.id.tvDetailTotalSisa);

        btnHapusKonversi = findViewById(R.id.btnHapusKonversi);



        rvInput = findViewById(R.id.rvInput);
        rvOutput = findViewById(R.id.rvOutput);

        rvInput.setLayoutManager(new LinearLayoutManager(this));
        rvOutput.setLayoutManager(new LinearLayoutManager(this));

        if (nota == null || nota.trim().isEmpty()) {
            Toast.makeText(this, "Nota tidak valid", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        tvDetailNota.setText(nota);

        ambilDetail();

        btnHapusKonversi.setOnClickListener(v -> konfirmasiHapus());
    }

    private void ambilDetail() {

        loadingDetail.setVisibility(View.VISIBLE);
        layoutDetail.setVisibility(View.GONE);

        HashMap<String, String> user = session.getSessionData();
        String userkode = user.get(session.ID);

        KonversiStokDetailRequestJson param =
                new KonversiStokDetailRequestJson(userkode, nota);

        api.konversi_stok_detail(param).enqueue(
                new Callback<KonversiStokDetailResponseJson>() {

                    @Override
                    public void onResponse(
                            Call<KonversiStokDetailResponseJson> call,
                            Response<KonversiStokDetailResponseJson> response
                    ) {
                        loadingDetail.setVisibility(View.GONE);

                        if (!response.isSuccessful() || response.body() == null) {
                            Toast.makeText(
                                    KonversiStokDetailActivity.this,
                                    "Gagal mengambil detail konversi",
                                    Toast.LENGTH_LONG
                            ).show();
                            return;
                        }

                        KonversiStokDetailResponseJson hasil = response.body();

                        if (!"00".equals(hasil.getResultcode())
                                || hasil.getData() == null
                                || hasil.getData().getHeader() == null) {

                            Toast.makeText(
                                    KonversiStokDetailActivity.this,
                                    hasil.getMessage() == null
                                            ? "Detail tidak ditemukan"
                                            : hasil.getMessage(),
                                    Toast.LENGTH_LONG
                            ).show();
                            return;
                        }

                        tampilkanDetail(hasil.getData());
                    }

                    @Override
                    public void onFailure(
                            Call<KonversiStokDetailResponseJson> call,
                            Throwable t
                    ) {
                        loadingDetail.setVisibility(View.GONE);

                        Toast.makeText(
                                KonversiStokDetailActivity.this,
                                "System error: " + t.getLocalizedMessage(),
                                Toast.LENGTH_LONG
                        ).show();
                    }
                }
        );
    }

    private void tampilkanDetail(KonversiStokDetailData data) {

        KonversiStok header = data.getHeader();

        tvDetailNota.setText(header.getNota());
        tvDetailTanggal.setText("Tanggal: " + header.getTanggal());
        tvDetailPengguna.setText("Pengguna: " + header.getKd_user());

        String keterangan = header.getKeterangan();

        tvDetailKeterangan.setText(
                "Keterangan: " +
                        (keterangan == null || keterangan.trim().isEmpty()
                                ? "-"
                                : keterangan)
        );

        tvDetailTotalInput.setText(
                "Total Input: " + formatJumlah(header.getTotal_input())
        );

        tvDetailTotalOutput.setText(
                "Total Output: " + formatJumlah(header.getTotal_output())
        );

        tvDetailTotalSisa.setText(
                "Sisa: " + formatJumlah(header.getTotal_sisa())
        );

        List<KonversiStokDetailItem> input = new ArrayList<>();
        List<KonversiStokDetailItem> output = new ArrayList<>();

        if (data.getItems() != null) {
            for (KonversiStokDetailItem item : data.getItems()) {

                if ("INPUT".equalsIgnoreCase(item.getTipe())) {
                    input.add(item);
                } else if ("OUTPUT".equalsIgnoreCase(item.getTipe())) {
                    output.add(item);
                }
            }
        }

        rvInput.setAdapter(new KonversiStokDetailAdapter(input));
        rvOutput.setAdapter(new KonversiStokDetailAdapter(output));

        layoutDetail.setVisibility(View.VISIBLE);
    }

    private String formatJumlah(String nilai) {
        try {
            double jumlah = Double.parseDouble(
                    nilai == null ? "0" : nilai
            );

            return NumberFormat.getNumberInstance(new Locale("id", "ID"))
                    .format(jumlah) + " butir";

        } catch (Exception e) {
            return "0 butir";
        }
    }


    private void konfirmasiHapus() {

        new MaterialAlertDialogBuilder(this)
                .setTitle("Hapus Konversi Stok?")
                .setMessage(
                        "Transaksi " + nota +
                                " akan dihapus.\n\n" +
                                "Stok hasil konversi akan dikurangi " +
                                "dan stok barang asal akan dikembalikan.\n\n" +
                                "Apakah Anda yakin ingin melanjutkan?"
                )
                .setNegativeButton("Batal", (dialog, which) -> dialog.dismiss())
                .setPositiveButton("Ya, Hapus", (dialog, which) -> hapusKonversi())
                .show();
    }

    private void hapusKonversi() {

        btnHapusKonversi.setEnabled(false);
        btnHapusKonversi.setText("Menghapus...");

        HashMap<String, String> user = session.getSessionData();
        String userkode = user.get(session.ID);

        KonversiStokDetailRequestJson param =
                new KonversiStokDetailRequestJson(userkode, nota);

        api.konversi_stok_hapus(param).enqueue(
                new Callback<KonversiStokHapusResponseJson>() {

                    @Override
                    public void onResponse(
                            Call<KonversiStokHapusResponseJson> call,
                            Response<KonversiStokHapusResponseJson> response
                    ) {

                        btnHapusKonversi.setEnabled(true);
                        btnHapusKonversi.setText("Hapus Konversi");

                        if (!response.isSuccessful() || response.body() == null) {
                            Toast.makeText(
                                    KonversiStokDetailActivity.this,
                                    "Gagal menghapus transaksi",
                                    Toast.LENGTH_LONG
                            ).show();
                            return;
                        }

                        KonversiStokHapusResponseJson hasil = response.body();

                        if ("00".equalsIgnoreCase(hasil.getResultcode())) {

                            Toast.makeText(
                                    KonversiStokDetailActivity.this,
                                    hasil.getMessage() != null
                                            ? hasil.getMessage()
                                            : "Konversi berhasil dihapus",
                                    Toast.LENGTH_LONG
                            ).show();

                            finish();

                        } else {

                            Toast.makeText(
                                    KonversiStokDetailActivity.this,
                                    hasil.getMessage() != null
                                            ? hasil.getMessage()
                                            : "Konversi gagal dihapus",
                                    Toast.LENGTH_LONG
                            ).show();
                        }
                    }

                    @Override
                    public void onFailure(
                            Call<KonversiStokHapusResponseJson> call,
                            Throwable t
                    ) {

                        btnHapusKonversi.setEnabled(true);
                        btnHapusKonversi.setText("Hapus Konversi");

                        Toast.makeText(
                                KonversiStokDetailActivity.this,
                                "System error: " + t.getLocalizedMessage(),
                                Toast.LENGTH_LONG
                        ).show();
                    }
                }
        );
    }

}
