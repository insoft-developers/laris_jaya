package com.insoft.laris.report.summary;

import android.app.DatePickerDialog;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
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
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class PenjualanPerItemActivity extends AppCompatActivity {

    private Spinner spinnerPeriode;
    private LinearLayout layoutCustomTanggal;
    private LinearLayout layoutDaftarItem;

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
        setContentView(R.layout.activity_penjualan_per_item);

        initView();
        initSession();
        initPeriode();
        initClick();

        loadData();
    }

    private void initView() {
        spinnerPeriode = findViewById(R.id.spinnerPeriode);
        layoutCustomTanggal = findViewById(R.id.layoutCustomTanggal);
        layoutDaftarItem = findViewById(R.id.layoutDaftarItem);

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

        api.summary_per_item(request).enqueue(
                new Callback<SummaryResponse<SummaryResponse.ItemPenjualan>>() {
                    @Override
                    public void onResponse(
                            Call<SummaryResponse<SummaryResponse.ItemPenjualan>> call,
                            Response<SummaryResponse<SummaryResponse.ItemPenjualan>> response
                    ) {
                        progressBar.setVisibility(View.GONE);
                        btnTerapkan.setEnabled(true);

                        if (response.isSuccessful()
                                && response.body() != null
                                && response.body().status
                                && response.body().data != null) {

                            SummaryResponse<SummaryResponse.ItemPenjualan> result =
                                    response.body();

                            tampilkanData(
                                    result.data.data,
                                    result.data.filter
                            );

                        } else {
                            String pesan = response.body() != null
                                    ? response.body().message
                                    : "Gagal mengambil data penjualan item";

                            Toast.makeText(
                                    PenjualanPerItemActivity.this,
                                    pesan,
                                    Toast.LENGTH_LONG
                            ).show();
                        }
                    }

                    @Override
                    public void onFailure(
                            Call<SummaryResponse<SummaryResponse.ItemPenjualan>> call,
                            Throwable t
                    ) {
                        progressBar.setVisibility(View.GONE);
                        btnTerapkan.setEnabled(true);

                        Toast.makeText(
                                PenjualanPerItemActivity.this,
                                "Koneksi gagal: " + t.getMessage(),
                                Toast.LENGTH_LONG
                        ).show();
                    }
                }
        );
    }

    private void tampilkanData(
            List<SummaryResponse.ItemPenjualan> data,
            SummaryResponse.Filter filter
    ) {
        layoutDaftarItem.removeAllViews();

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
        txtJumlahItem.setText(data.size() + " Item Terjual");

        int nomor = 1;

        for (SummaryResponse.ItemPenjualan item : data) {
            tambahCardItem(nomor, item);
            nomor++;
        }
    }

    private void tambahCardItem(
            int nomor,
            SummaryResponse.ItemPenjualan item
    ) {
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

        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(android.view.Gravity.CENTER_VERTICAL);

        TextView ranking = new TextView(this);
        ranking.setText(String.valueOf(nomor));
        ranking.setTextColor(Color.WHITE);
        ranking.setTextSize(14);
        ranking.setTypeface(null, Typeface.BOLD);
        ranking.setGravity(android.view.Gravity.CENTER);
        ranking.setBackgroundColor(
                nomor <= 3
                        ? Color.rgb(21, 148, 91)
                        : Color.rgb(110, 120, 135)
        );

        LinearLayout.LayoutParams rankParams =
                new LinearLayout.LayoutParams(dp(32), dp(32));
        ranking.setLayoutParams(rankParams);

        LinearLayout namaLayout = new LinearLayout(this);
        namaLayout.setOrientation(LinearLayout.VERTICAL);
        namaLayout.setPadding(dp(12), 0, 0, 0);

        TextView nama = new TextView(this);
        nama.setText(item.nm_barang != null
                ? item.nm_barang : "Barang");
        nama.setTextColor(Color.rgb(32, 43, 60));
        nama.setTextSize(15);
        nama.setTypeface(null, Typeface.BOLD);

        TextView kode = new TextView(this);
        kode.setText("Kode: " + (item.kd_barang != null
                ? item.kd_barang : "-"));
        kode.setTextColor(Color.rgb(125, 135, 148));
        kode.setTextSize(11);

        namaLayout.addView(nama);
        namaLayout.addView(kode);

        header.addView(ranking);
        header.addView(namaLayout);

        TextView jumlah = new TextView(this);
        jumlah.setText(
                "Jumlah terjual: "
                        + formatAngka(item.jumlah_terjual)
                        + " "
                        + (item.satuan != null ? item.satuan : "")
        );
        jumlah.setTextColor(Color.rgb(40, 120, 200));
        jumlah.setTextSize(13);
        jumlah.setTypeface(null, Typeface.BOLD);
        jumlah.setPadding(0, dp(14), 0, dp(8));

        View divider = new View(this);
        divider.setBackgroundColor(Color.rgb(235, 238, 242));

        LinearLayout.LayoutParams dividerParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        dp(1)
                );

        TextView omzet = new TextView(this);
        omzet.setText("Total omzet: " + formatRupiah(item.total_omzet));
        omzet.setTextColor(Color.rgb(21, 148, 91));
        omzet.setTextSize(15);
        omzet.setTypeface(null, Typeface.BOLD);
        omzet.setPadding(0, dp(10), 0, 0);

        content.addView(header);
        content.addView(jumlah);
        content.addView(divider, dividerParams);
        content.addView(omzet);

        card.addView(content);
        layoutDaftarItem.addView(card);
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
