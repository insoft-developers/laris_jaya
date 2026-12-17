package com.insoft.laris.report.summary;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.insoft.laris.R;
import com.insoft.laris.utils.RegisterAPI;
import com.insoft.laris.utils.SessionManager;
import com.insoft.laris.utils.UtilsAPI;

import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class DashboardLaporanPenjualanActivity extends AppCompatActivity {

    private Spinner spinnerPeriode;
    private LinearLayout layoutCustomTanggal;
    private LinearLayout layoutGrafik;

    private Button btnTanggalAwal;
    private Button btnTanggalAkhir;
    private Button btnTerapkan;

    private TextView txtPeriode;
    private TextView txtTotalOmzet;
    private TextView txtTotalButir;
    private TextView txtJumlahTransaksi;
    private TextView txtJumlahCabang;
    private TextView txtGrafikKosong;

    private ProgressBar progressBar;

    private SessionManager sessionManager;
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
        setContentView(R.layout.activity_dashboard_laporan_penjualan);

        initView();
        initSession();
        initPeriode();
        initClick();

        loadDashboard();
    }

    private void initView() {
        spinnerPeriode = findViewById(R.id.spinnerPeriode);
        layoutCustomTanggal = findViewById(R.id.layoutCustomTanggal);
        layoutGrafik = findViewById(R.id.layoutGrafik);

        btnTanggalAwal = findViewById(R.id.btnTanggalAwal);
        btnTanggalAkhir = findViewById(R.id.btnTanggalAkhir);
        btnTerapkan = findViewById(R.id.btnTerapkan);

        txtPeriode = findViewById(R.id.txtPeriode);
        txtTotalOmzet = findViewById(R.id.txtTotalOmzet);
        txtTotalButir = findViewById(R.id.txtTotalButir);
        txtJumlahTransaksi = findViewById(R.id.txtJumlahTransaksi);
        txtJumlahCabang = findViewById(R.id.txtJumlahCabang);
        txtGrafikKosong = findViewById(R.id.txtGrafikKosong);

        progressBar = findViewById(R.id.progressBar);
    }

    private void initSession() {
        sessionManager = new SessionManager(this);

        HashMap<String, String> user = sessionManager.getSessionData();
        kdUser = user.get(SessionManager.ID);

        if (kdUser == null || kdUser.trim().isEmpty()) {
            Toast.makeText(this, "Data pengguna tidak ditemukan", Toast.LENGTH_LONG).show();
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
                new android.widget.AdapterView.OnItemSelectedListener() {
                    @Override
                    public void onItemSelected(
                            android.widget.AdapterView<?> parent,
                            View view,
                            int position,
                            long id
                    ) {
                        if (position == 4) {
                            layoutCustomTanggal.setVisibility(View.VISIBLE);

                            if (tanggalAwal.isEmpty()) {
                                tanggalAwal = dateFormat.format(Calendar.getInstance().getTime());
                                tanggalAkhir = tanggalAwal;
                                updateTombolTanggal();
                            }
                        } else {
                            layoutCustomTanggal.setVisibility(View.GONE);
                        }
                    }

                    @Override
                    public void onNothingSelected(
                            android.widget.AdapterView<?> parent
                    ) {
                    }
                }
        );

        btnTanggalAwal.setOnClickListener(v -> pilihTanggal(true));
        btnTanggalAkhir.setOnClickListener(v -> pilihTanggal(false));

        btnTerapkan.setOnClickListener(v -> loadDashboard());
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
                (view, year, month, dayOfMonth) -> {
                    Calendar selected = Calendar.getInstance();
                    selected.set(year, month, dayOfMonth);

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

    private void loadDashboard() {
        int posisi = spinnerPeriode.getSelectedItemPosition();
        String periode = kodePeriode[posisi];

        SummaryRequest request;

        if ("custom".equals(periode)) {
            if (tanggalAwal.isEmpty() || tanggalAkhir.isEmpty()) {
                Toast.makeText(this, "Pilih tanggal laporan", Toast.LENGTH_SHORT).show();
                return;
            }

            if (tanggalAwal.compareTo(tanggalAkhir) > 0) {
                Toast.makeText(this, "Tanggal awal tidak boleh melebihi tanggal akhir",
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

        RegisterAPI api = UtilsAPI.getApiService();
        api.summary_dashboard(request).enqueue(
                new Callback<SummaryResponse<Object>>() {
                    @Override
                    public void onResponse(
                            Call<SummaryResponse<Object>> call,
                            Response<SummaryResponse<Object>> response
                    ) {
                        progressBar.setVisibility(View.GONE);
                        btnTerapkan.setEnabled(true);

                        if (response.isSuccessful()
                                && response.body() != null
                                && response.body().status
                                && response.body().data != null
                                && response.body().data.ringkasan != null) {

                            SummaryResponse<Object> result = response.body();

                            tampilkanDashboard(
                                    result.data.ringkasan,
                                    result.data.filter
                            );

                        } else {
                            Toast.makeText(
                                    DashboardLaporanPenjualanActivity.this,
                                    response.body() != null
                                            ? response.body().message
                                            : "Gagal mengambil data dashboard",
                                    Toast.LENGTH_LONG
                            ).show();
                        }
                    }

                    @Override
                    public void onFailure(
                            Call<SummaryResponse<Object>> call,
                            Throwable t
                    ) {
                        progressBar.setVisibility(View.GONE);
                        btnTerapkan.setEnabled(true);

                        Toast.makeText(
                                DashboardLaporanPenjualanActivity.this,
                                "Koneksi gagal: " + t.getMessage(),
                                Toast.LENGTH_LONG
                        ).show();
                    }
                }
        );
    }

    private void tampilkanDashboard(
            SummaryResponse.DashboardData data,
            SummaryResponse.Filter filter
    ) {
        txtTotalOmzet.setText(formatRupiah(data.total_omzet));
        txtTotalButir.setText(formatAngka(data.total_butir) + " butir");
        txtJumlahTransaksi.setText(formatAngka(data.jumlah_transaksi));
        txtJumlahCabang.setText(formatAngka(data.jumlah_cabang));

        if (filter != null) {
            txtPeriode.setText(
                    "Periode: " + filter.tanggal_awal + " sampai " + filter.tanggal_akhir
            );
        }

        tampilkanGrafik(data.grafik);
    }

    private void tampilkanGrafik(List<SummaryResponse.GrafikItem> data) {
        layoutGrafik.removeAllViews();

        if (data == null || data.isEmpty()) {
            txtGrafikKosong.setVisibility(View.VISIBLE);
            return;
        }

        txtGrafikKosong.setVisibility(View.GONE);

        double omzetMaksimum = 0;

        for (SummaryResponse.GrafikItem item : data) {
            if (item.omzet > omzetMaksimum) {
                omzetMaksimum = item.omzet;
            }
        }

        for (SummaryResponse.GrafikItem item : data) {
            tambahBarGrafik(item, omzetMaksimum);
        }
    }

    private void tambahBarGrafik(
            SummaryResponse.GrafikItem item,
            double omzetMaksimum
    ) {
        LinearLayout itemLayout = new LinearLayout(this);
        itemLayout.setOrientation(LinearLayout.VERTICAL);
        itemLayout.setPadding(0, 8, 0, 8);

        TextView tanggal = new TextView(this);
        tanggal.setText(item.tanggal);
        tanggal.setTextColor(0xFF667085);
        tanggal.setTextSize(12);

        TextView omzet = new TextView(this);
        omzet.setText(formatRupiah(item.omzet));
        omzet.setTextColor(0xFF202B3C);
        omzet.setTextSize(12);
        omzet.setTypeface(null, android.graphics.Typeface.BOLD);

        ProgressBar bar = new ProgressBar(
                this,
                null,
                android.R.attr.progressBarStyleHorizontal
        );

        bar.setMax(100);
        bar.setProgress(omzetMaksimum > 0
                ? (int) Math.round(item.omzet / omzetMaksimum * 100)
                : 0);

        LinearLayout.LayoutParams barParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                12
        );
        barParams.topMargin = 6;

        itemLayout.addView(tanggal);
        itemLayout.addView(omzet);
        itemLayout.addView(bar, barParams);

        layoutGrafik.addView(itemLayout);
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
