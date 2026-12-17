package com.insoft.laris.report.summary;

import android.app.DatePickerDialog;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.card.MaterialCardView;
import com.insoft.laris.R;
import com.insoft.laris.report.summary.SummaryRequest;
import com.insoft.laris.report.summary.SummaryResponse;
import com.insoft.laris.utils.RegisterAPI;
import com.insoft.laris.utils.SessionManager;
import com.insoft.laris.utils.UtilsAPI;

import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class PerbandinganCabangActivity extends AppCompatActivity {

    private Spinner spinnerPeriode;
    private LinearLayout layoutCustomTanggal;
    private LinearLayout layoutDaftarPerbandingan;

    private Button btnTanggalAwal;
    private Button btnTanggalAkhir;
    private Button btnTerapkan;

    private TextView txtPeriode;
    private TextView txtJumlahItem;
    private TextView txtKosong;

    private ProgressBar progressBar;

    private String kdUser;
    private String tanggalAwal = "";
    private String tanggalAkhir = "";

    private final String[] daftarPeriode = {
            "Hari Ini",
            "Kemarin",
            "Minggu Ini",
            "Bulan Ini",
            "Custom Tanggal"
    };

    private final String[] kodePeriode = {
            "hari_ini",
            "kemarin",
            "minggu_ini",
            "bulan_ini",
            "custom"
    };

    private final SimpleDateFormat dateFormat =
            new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());

    private final NumberFormat rupiahFormat =
            NumberFormat.getCurrencyInstance(new Locale("id", "ID"));

    private final NumberFormat angkaFormat =
            NumberFormat.getNumberInstance(new Locale("id", "ID"));

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_perbandingan_cabang);

        initView();
        initSession();
        initPeriode();
        initClick();

        loadData();
    }

    private void initView() {
        spinnerPeriode = findViewById(R.id.spinnerPeriode);
        layoutCustomTanggal = findViewById(R.id.layoutCustomTanggal);
        layoutDaftarPerbandingan = findViewById(R.id.layoutDaftarPerbandingan);

        btnTanggalAwal = findViewById(R.id.btnTanggalAwal);
        btnTanggalAkhir = findViewById(R.id.btnTanggalAkhir);
        btnTerapkan = findViewById(R.id.btnTerapkan);

        txtPeriode = findViewById(R.id.txtPeriode);
        txtJumlahItem = findViewById(R.id.txtJumlahItem);
        txtKosong = findViewById(R.id.txtKosong);

        progressBar = findViewById(R.id.progressBar);
    }

    private void initSession() {
        SessionManager sessionManager = new SessionManager(this);
        HashMap<String, String> user = sessionManager.getSessionData();

        kdUser = user.get(SessionManager.ID);

        if (kdUser == null || kdUser.trim().isEmpty()) {
            Toast.makeText(this, "Data pengguna tidak ditemukan",
                    Toast.LENGTH_LONG).show();
            finish();
        }
    }

    private void initPeriode() {
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                daftarPeriode
        );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spinnerPeriode.setAdapter(adapter);
        spinnerPeriode.setSelection(3);

        layoutCustomTanggal.setVisibility(View.GONE);
    }

    private void initClick() {
        spinnerPeriode.setOnItemSelectedListener(
                new AdapterView.OnItemSelectedListener() {
                    @Override
                    public void onItemSelected(
                            AdapterView<?> parent,
                            View view,
                            int position,
                            long id
                    ) {
                        if (position == 4) {
                            layoutCustomTanggal.setVisibility(View.VISIBLE);

                            if (tanggalAwal.isEmpty()) {
                                tanggalAwal = dateFormat.format(
                                        Calendar.getInstance().getTime()
                                );
                                tanggalAkhir = tanggalAwal;
                                updateTombolTanggal();
                            }
                        } else {
                            layoutCustomTanggal.setVisibility(View.GONE);
                        }
                    }

                    @Override
                    public void onNothingSelected(AdapterView<?> parent) {
                    }
                }
        );

        btnTanggalAwal.setOnClickListener(v -> pilihTanggal(true));
        btnTanggalAkhir.setOnClickListener(v -> pilihTanggal(false));
        btnTerapkan.setOnClickListener(v -> loadData());
    }

    private void pilihTanggal(boolean isAwal) {
        Calendar calendar = Calendar.getInstance();

        String tanggal = isAwal ? tanggalAwal : tanggalAkhir;

        try {
            if (!tanggal.isEmpty()) {
                calendar.setTime(dateFormat.parse(tanggal));
            }
        } catch (Exception ignored) {
        }

        DatePickerDialog dialog = new DatePickerDialog(
                this,
                (picker, year, month, day) -> {
                    Calendar selected = Calendar.getInstance();
                    selected.set(year, month, day);

                    String hasil = dateFormat.format(selected.getTime());

                    if (isAwal) {
                        tanggalAwal = hasil;
                    } else {
                        tanggalAkhir = hasil;
                    }

                    updateTombolTanggal();
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
        );

        dialog.show();
    }

    private void updateTombolTanggal() {
        btnTanggalAwal.setText("Tanggal Awal: " + tanggalAwal);
        btnTanggalAkhir.setText("Tanggal Akhir: " + tanggalAkhir);
    }

    private void loadData() {
        int posisi = spinnerPeriode.getSelectedItemPosition();
        String periode = kodePeriode[posisi];

        SummaryRequest request;

        if ("custom".equals(periode)) {
            if (tanggalAwal.isEmpty() || tanggalAkhir.isEmpty()) {
                Toast.makeText(this, "Pilih tanggal laporan",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            if (tanggalAwal.compareTo(tanggalAkhir) > 0) {
                Toast.makeText(this, "Tanggal awal melebihi tanggal akhir",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            request = new SummaryRequest(
                    kdUser,
                    periode,
                    tanggalAwal,
                    tanggalAkhir
            );
        } else {
            request = new SummaryRequest(kdUser, periode);
        }

        progressBar.setVisibility(View.VISIBLE);
        btnTerapkan.setEnabled(false);
        txtKosong.setVisibility(View.GONE);

        RegisterAPI api = UtilsAPI.getApiService();

        api.summary_perbandingan_cabang(request).enqueue(
                new Callback<SummaryResponse<SummaryResponse.PerbandinganItem>>() {
                    @Override
                    public void onResponse(
                            Call<SummaryResponse<SummaryResponse.PerbandinganItem>> call,
                            Response<SummaryResponse<SummaryResponse.PerbandinganItem>> response
                    ) {
                        progressBar.setVisibility(View.GONE);
                        btnTerapkan.setEnabled(true);

                        if (response.isSuccessful()
                                && response.body() != null
                                && response.body().status
                                && response.body().data != null) {

                            SummaryResponse<SummaryResponse.PerbandinganItem> result =
                                    response.body();

                            tampilkanData(
                                    result.data.data,
                                    result.data.filter
                            );

                        } else {
                            String pesan = response.body() != null
                                    ? response.body().message
                                    : "Gagal mengambil perbandingan cabang";

                            Toast.makeText(
                                    PerbandinganCabangActivity.this,
                                    pesan,
                                    Toast.LENGTH_LONG
                            ).show();
                        }
                    }

                    @Override
                    public void onFailure(
                            Call<SummaryResponse<SummaryResponse.PerbandinganItem>> call,
                            Throwable t
                    ) {
                        progressBar.setVisibility(View.GONE);
                        btnTerapkan.setEnabled(true);

                        Toast.makeText(
                                PerbandinganCabangActivity.this,
                                "Koneksi gagal: " + t.getMessage(),
                                Toast.LENGTH_LONG
                        ).show();
                    }
                }
        );
    }

    private void tampilkanData(
            List<SummaryResponse.PerbandinganItem> data,
            SummaryResponse.Filter filter
    ) {
        layoutDaftarPerbandingan.removeAllViews();

        if (filter != null) {
            txtPeriode.setText(
                    "Periode: " + filter.tanggal_awal
                            + " sampai " + filter.tanggal_akhir
            );
        }

        if (data == null || data.isEmpty()) {
            txtJumlahItem.setText("0 Item");
            txtKosong.setVisibility(View.VISIBLE);
            return;
        }

        txtKosong.setVisibility(View.GONE);

        // Kelompokkan data berdasarkan kode barang.
        Map<String, List<SummaryResponse.PerbandinganItem>> kelompok =
                new LinkedHashMap<>();

        for (SummaryResponse.PerbandinganItem item : data) {
            String key = item.kd_barang != null
                    ? item.kd_barang
                    : item.nm_barang;

            if (key == null) {
                key = "barang_tanpa_kode";
            }

            if (!kelompok.containsKey(key)) {
                kelompok.put(key, new ArrayList<>());
            }

            kelompok.get(key).add(item);
        }

        txtJumlahItem.setText(kelompok.size() + " Item");

        for (List<SummaryResponse.PerbandinganItem> daftarCabang
                : kelompok.values()) {
            tambahCardBarang(daftarCabang);
        }
    }

    private void tambahCardBarang(
            List<SummaryResponse.PerbandinganItem> daftarCabang
    ) {
        if (daftarCabang == null || daftarCabang.isEmpty()) {
            return;
        }

        SummaryResponse.PerbandinganItem barang = daftarCabang.get(0);

        MaterialCardView card = new MaterialCardView(this);

        LinearLayout.LayoutParams cardParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        cardParams.bottomMargin = dp(12);

        card.setLayoutParams(cardParams);
        card.setRadius(dp(14));
        card.setCardElevation(dp(2));
        card.setCardBackgroundColor(Color.WHITE);
        card.setStrokeWidth(dp(1));
        card.setStrokeColor(Color.rgb(231, 235, 240));

        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(16), dp(15), dp(16), dp(15));

        TextView namaBarang = new TextView(this);
        namaBarang.setText(barang.nm_barang != null
                ? barang.nm_barang : "Barang");
        namaBarang.setTextColor(Color.rgb(32, 43, 60));
        namaBarang.setTextSize(16);
        namaBarang.setTypeface(null, Typeface.BOLD);

        TextView kodeBarang = new TextView(this);
        kodeBarang.setText("Kode: " + (barang.kd_barang != null
                ? barang.kd_barang : "-"));
        kodeBarang.setTextColor(Color.rgb(125, 135, 148));
        kodeBarang.setTextSize(11);
        kodeBarang.setPadding(0, dp(3), 0, dp(12));

        content.addView(namaBarang);
        content.addView(kodeBarang);

        // Baris perbandingan masing-masing cabang.
        for (SummaryResponse.PerbandinganItem item : daftarCabang) {
            tambahBarisCabang(content, item);
        }

        card.addView(content);
        layoutDaftarPerbandingan.addView(card);
    }

    private void tambahBarisCabang(
            LinearLayout parent,
            SummaryResponse.PerbandinganItem item
    ) {
        View divider = new View(this);
        divider.setBackgroundColor(Color.rgb(235, 238, 242));

        LinearLayout.LayoutParams dividerParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        dp(1)
                );

        dividerParams.topMargin = dp(8);
        dividerParams.bottomMargin = dp(8);

        parent.addView(divider, dividerParams);

        TextView namaCabang = new TextView(this);
        namaCabang.setText(item.nama_cabang != null
                ? item.nama_cabang : "Cabang");
        namaCabang.setTextColor(Color.rgb(40, 120, 200));
        namaCabang.setTextSize(14);
        namaCabang.setTypeface(null, Typeface.BOLD);

        TextView jumlah = new TextView(this);
        jumlah.setText(
                "Terjual: "
                        + formatAngka(item.jumlah_terjual)
                        + " "
                        + (item.satuan != null ? item.satuan : "")
        );
        jumlah.setTextColor(Color.rgb(80, 90, 105));
        jumlah.setTextSize(12);
        jumlah.setPadding(0, dp(5), 0, dp(4));

        TextView omzet = new TextView(this);
        omzet.setText("Omzet: " + formatRupiah(item.total_omzet));
        omzet.setTextColor(Color.rgb(21, 148, 91));
        omzet.setTextSize(13);
        omzet.setTypeface(null, Typeface.BOLD);

        parent.addView(namaCabang);
        parent.addView(jumlah);
        parent.addView(omzet);
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }

    private String formatRupiah(double nilai) {
        rupiahFormat.setMaximumFractionDigits(0);
        return rupiahFormat.format(nilai);
    }

    private String formatAngka(double nilai) {
        angkaFormat.setMaximumFractionDigits(0);
        return angkaFormat.format(nilai);
    }
}
