package com.insoft.laris.admin.stok;



import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.insoft.laris.R;
import com.insoft.laris.admin.stok.CabangStok;
import com.insoft.laris.admin.stok.BarangStokCabang;
import com.insoft.laris.admin.stok.LaporanStokCabangRequest;
import com.insoft.laris.admin.stok.LaporanStokCabangResponse;
import com.insoft.laris.utils.RegisterAPI;
import com.insoft.laris.utils.SessionManager;
import com.insoft.laris.utils.UtilsAPI;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.HashMap;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LaporanStokCabangActivity extends AppCompatActivity {

    private EditText edtCari;
    private ImageButton btnCari;
    private ImageView btnBack;
    private ProgressBar loading;
    private TextView txtKosong;

    private LinearLayout headerTable;
    private LinearLayout containerRows;

    private RegisterAPI registerAPI;

    // Gunakan sessionManager yang sama dengan MasterBarangActivity
    private SessionManager sessionManager;

    private String kdUser;

    private List<CabangStok> daftarCabang = new ArrayList<>();
    private List<BarangStokCabang> daftarBarang = new ArrayList<>();

    private final int WIDTH_BARANG = 190;
    private final int WIDTH_CABANG = 120;
    private final int WIDTH_TOTAL = 120;

    private final DecimalFormat formatAngka =
            new DecimalFormat("#,##0.##",
                    DecimalFormatSymbols.getInstance(Locale.US));

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_laporan_stok_cabang);

        edtCari = findViewById(R.id.edtCari);
        btnCari = findViewById(R.id.btnCari);
        btnBack = findViewById(R.id.btnBack);
        loading = findViewById(R.id.loading);
        txtKosong = findViewById(R.id.txtKosong);

        headerTable = findViewById(R.id.headerTable);
        containerRows = findViewById(R.id.containerRows);

        registerAPI = UtilsAPI.getApiService();

        // Sesuaikan inisialisasi dengan MasterBarangActivity.
        sessionManager = new SessionManager(this);

        HashMap<String, String> user = sessionManager.getSessionData();
        kdUser = user.get(sessionManager.ID);

        btnBack.setOnClickListener(v -> finish());

        btnCari.setOnClickListener(v -> {
            ambilData(edtCari.getText().toString().trim());
        });

        edtCari.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                ambilData(edtCari.getText().toString().trim());
                return true;
            }
            return false;
        });

        ambilData("");
    }

    private void ambilData(String cari) {

        if (kdUser == null || kdUser.isEmpty()) {
            Toast.makeText(this,
                    "Data pengguna tidak ditemukan",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        loading.setVisibility(View.VISIBLE);
        txtKosong.setVisibility(View.GONE);

        btnCari.setEnabled(false);

        LaporanStokCabangRequest request =
                new LaporanStokCabangRequest(kdUser, cari);

        registerAPI.laporan_stok_semua_cabang(request)
                .enqueue(new Callback<LaporanStokCabangResponse>() {

                    @Override
                    public void onResponse(
                            Call<LaporanStokCabangResponse> call,
                            Response<LaporanStokCabangResponse> response) {

                        loading.setVisibility(View.GONE);
                        btnCari.setEnabled(true);

                        if (response.isSuccessful() && response.body() != null) {

                            LaporanStokCabangResponse hasil = response.body();

                            if ("00".equalsIgnoreCase(hasil.getResultcode())) {

                                daftarCabang = hasil.getCabang() != null
                                        ? hasil.getCabang()
                                        : new ArrayList<>();

                                daftarBarang = hasil.getData() != null
                                        ? hasil.getData()
                                        : new ArrayList<>();

                                tampilkanTabel();

                            } else {
                                Toast.makeText(
                                        LaporanStokCabangActivity.this,
                                        hasil.getMessage() != null
                                                ? hasil.getMessage()
                                                : "Gagal mengambil data",
                                        Toast.LENGTH_LONG
                                ).show();
                            }

                        } else {
                            Toast.makeText(
                                    LaporanStokCabangActivity.this,
                                    "Gagal mengambil data laporan",
                                    Toast.LENGTH_SHORT
                            ).show();
                        }
                    }

                    @Override
                    public void onFailure(
                            Call<LaporanStokCabangResponse> call,
                            Throwable t) {

                        loading.setVisibility(View.GONE);
                        btnCari.setEnabled(true);

                        Toast.makeText(
                                LaporanStokCabangActivity.this,
                                "Koneksi gagal: " + t.getMessage(),
                                Toast.LENGTH_LONG
                        ).show();
                    }
                });
    }

    private void tampilkanTabel() {

        headerTable.removeAllViews();
        containerRows.removeAllViews();

        if (daftarBarang.isEmpty()) {
            txtKosong.setVisibility(View.VISIBLE);
            return;
        }

        txtKosong.setVisibility(View.GONE);

        // HEADER
        headerTable.addView(
                buatKolom("NAMA BARANG", WIDTH_BARANG,
                        Color.WHITE, true, Gravity.CENTER_VERTICAL)
        );

        for (CabangStok cabang : daftarCabang) {

            headerTable.addView(
                    buatKolom(
                            cabang.getNama(),
                            WIDTH_CABANG,
                            Color.WHITE,
                            true,
                            Gravity.CENTER
                    )
            );
        }

        headerTable.addView(
                buatKolom("TOTAL STOK", WIDTH_TOTAL,
                        Color.WHITE, true, Gravity.CENTER)
        );

        // BARIS BARANG
        int index = 0;

        for (BarangStokCabang barang : daftarBarang) {

            LinearLayout row = new LinearLayout(this);

            row.setOrientation(LinearLayout.HORIZONTAL);

            int warnaBaris = index % 2 == 0
                    ? Color.WHITE
                    : Color.rgb(245, 247, 250);

            row.setBackgroundColor(warnaBaris);

            // Nama barang
            TextView nama = buatKolom(
                    barang.getNmBarang() + "\n" + barang.getKdBarang(),
                    WIDTH_BARANG,
                    Color.rgb(40, 40, 40),
                    false,
                    Gravity.CENTER_VERTICAL
            );

            row.addView(nama);

            // Stok per cabang
            for (CabangStok cabang : daftarCabang) {

                double stok = barang.getStok(cabang.getId());

                TextView nilai = buatKolom(
                        formatAngka.format(stok),
                        WIDTH_CABANG,
                        Color.rgb(50, 50, 50),
                        false,
                        Gravity.CENTER
                );

                row.addView(nilai);
            }

            // Total stok
            TextView total = buatKolom(
                    formatAngka.format(barang.getTotalStok()),
                    WIDTH_TOTAL,
                    Color.rgb(21, 101, 192),
                    true,
                    Gravity.CENTER
            );

            row.addView(total);

            containerRows.addView(row);

            index++;
        }
    }

    private TextView buatKolom(
            String teks,
            int lebar,
            int warnaText,
            boolean bold,
            int gravity) {

        TextView textView = new TextView(this);

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(
                        dp(lebar),
                        dp(58)
                );

        textView.setLayoutParams(params);
        textView.setText(teks);
        textView.setTextColor(warnaText);
        textView.setTextSize(12);
        textView.setGravity(gravity);
        textView.setPadding(dp(8), dp(5), dp(8), dp(5));

        if (bold) {
            textView.setTypeface(null, Typeface.BOLD);
        }

        textView.setBackground(
                getDrawable(R.drawable.bg_cell_laporan)
        );

        return textView;
    }

    private int dp(float value) {
        return (int) (value *
                getResources().getDisplayMetrics().density + 0.5f);
    }
}
