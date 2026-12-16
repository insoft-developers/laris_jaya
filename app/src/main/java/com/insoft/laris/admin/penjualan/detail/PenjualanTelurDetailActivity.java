package com.insoft.laris.admin.penjualan.detail;

import android.content.Intent;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.insoft.laris.R;
import com.insoft.laris.admin.penjualan.PenjualanTelurRequest;
import com.insoft.laris.admin.penjualan.PenjualanTelurResponse;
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

public class PenjualanTelurDetailActivity extends AppCompatActivity {

    private RegisterAPI api;

    private TextView tvNota, tvTanggal, tvUser, tvKeterangan;
    private TextView tvTotalNormal, tvTotalPecah, tvGrandTotal;

    private LinearLayout containerItems;
    private ProgressBar loading;

    private MaterialButton btnKirimWhatsApp;
    private MaterialButton btnHapusPenjualan;

    private final NumberFormat rupiah =
            NumberFormat.getNumberInstance(new Locale("id", "ID"));

    private final List<PenjualanTelurDetailResponse.Item> daftarItems =
            new ArrayList<>();

    private String namaCabang = "-";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_penjualan_telur_detail);

        api = UtilsAPI.getApiService();

        MaterialToolbar toolbar =
                findViewById(R.id.toolbarDetailPenjualanTelur);

        toolbar.setNavigationOnClickListener(v -> finish());

        tvNota = findViewById(R.id.tvDetailNota);
        tvTanggal = findViewById(R.id.tvDetailTanggal);
        tvUser = findViewById(R.id.tvDetailUser);
        tvKeterangan = findViewById(R.id.tvDetailKeterangan);

        tvTotalNormal = findViewById(R.id.tvDetailTotalNormal);
        tvTotalPecah = findViewById(R.id.tvDetailTotalPecah);
        tvGrandTotal = findViewById(R.id.tvDetailGrandTotal);

        containerItems = findViewById(R.id.containerDetailItems);
        loading = findViewById(R.id.loadingDetailPenjualanTelur);

        btnKirimWhatsApp = findViewById(R.id.btnKirimWhatsApp);
        btnKirimWhatsApp.setOnClickListener(
                v -> kirimLaporanWhatsApp()
        );

        btnHapusPenjualan = findViewById(R.id.btnHapusPenjualan);

        btnHapusPenjualan.setOnClickListener(v -> konfirmasiHapus());

        // Ambil nama cabang dari session
        SessionManager session = new SessionManager(this);
        HashMap<String, String> user = session.getSessionData();

        namaCabang = user.get(session.CABANG_NAME);

        if (namaCabang == null || namaCabang.trim().isEmpty()) {
            namaCabang = "-";
        }

        String nota = getIntent().getStringExtra("nota");

        if (nota == null || nota.trim().isEmpty()) {
            Toast.makeText(
                    this,
                    "Nomor nota tidak ditemukan",
                    Toast.LENGTH_LONG
            ).show();

            finish();
            return;
        }

        tvNota.setText(nota);

        ambilDetail(nota);
    }

    private void ambilDetail(String nota) {

        SessionManager session = new SessionManager(this);

        HashMap<String, String> user = session.getSessionData();

        String kdUser = user.get(session.ID);

        if (kdUser == null || kdUser.trim().isEmpty()) {
            Toast.makeText(
                    this,
                    "Session pengguna tidak ditemukan",
                    Toast.LENGTH_LONG
            ).show();

            finish();
            return;
        }

        loading.setVisibility(View.VISIBLE);
        containerItems.removeAllViews();
        daftarItems.clear();

        btnKirimWhatsApp.setEnabled(false);

        PenjualanTelurRequest request = new PenjualanTelurRequest();
        request.setKd_user(kdUser);
        request.setNota(nota);

        api.penjualan_telur_detail(request).enqueue(
                new Callback<PenjualanTelurDetailResponse>() {

                    @Override
                    public void onResponse(
                            Call<PenjualanTelurDetailResponse> call,
                            Response<PenjualanTelurDetailResponse> response
                    ) {

                        loading.setVisibility(View.GONE);

                        if (!response.isSuccessful()
                                || response.body() == null) {

                            Toast.makeText(
                                    PenjualanTelurDetailActivity.this,
                                    "Gagal mengambil detail penjualan",
                                    Toast.LENGTH_LONG
                            ).show();

                            return;
                        }

                        PenjualanTelurDetailResponse hasil =
                                response.body();

                        if (!"00".equalsIgnoreCase(hasil.getResultcode())) {

                            Toast.makeText(
                                    PenjualanTelurDetailActivity.this,
                                    hasil.getPesan() != null
                                            ? hasil.getPesan()
                                            : "Data tidak ditemukan",
                                    Toast.LENGTH_LONG
                            ).show();

                            return;
                        }

                        tampilkanDetail(hasil);
                    }

                    @Override
                    public void onFailure(
                            Call<PenjualanTelurDetailResponse> call,
                            Throwable t
                    ) {

                        loading.setVisibility(View.GONE);

                        Toast.makeText(
                                PenjualanTelurDetailActivity.this,
                                "Koneksi gagal: " + t.getMessage(),
                                Toast.LENGTH_LONG
                        ).show();
                    }
                });
    }

    private void tampilkanDetail(PenjualanTelurDetailResponse hasil) {

        PenjualanTelurDetailResponse.Header header =
                hasil.getHeader();

        if (header != null) {

            tvNota.setText(header.getNota());
            tvTanggal.setText(header.getTanggal());
            tvUser.setText(header.getKd_user());

            tvKeterangan.setText(
                    header.getKeterangan() == null
                            || header.getKeterangan().isEmpty()
                            ? "-"
                            : header.getKeterangan()
            );
        }

        daftarItems.clear();

        int jumlahNormal = 0;
        int jumlahPecah = 0;

        long totalNormal = 0;
        long totalPecah = 0;

        if (hasil.getItems() != null) {

            daftarItems.addAll(hasil.getItems());

            for (PenjualanTelurDetailResponse.Item item : daftarItems) {

                tambahBarisItem(item);

                String nama = item.getNm_barang() == null
                        ? ""
                        : item.getNm_barang();

                boolean pecah = nama.toUpperCase(Locale.ROOT)
                        .contains("PECAH");

                if (pecah) {

                    jumlahPecah += item.getJumlah();
                    totalPecah += item.getTotal();

                } else {

                    jumlahNormal += item.getJumlah();
                    totalNormal += item.getTotal();
                }
            }
        }

        tvTotalNormal.setText(
                jumlahNormal + " butir\n"
                        + formatRupiah(totalNormal)
        );

        tvTotalPecah.setText(
                jumlahPecah + " butir\n"
                        + formatRupiah(totalPecah)
        );

        tvGrandTotal.setText(
                (jumlahNormal + jumlahPecah) + " butir\n"
                        + formatRupiah(totalNormal + totalPecah)
        );

        btnKirimWhatsApp.setEnabled(!daftarItems.isEmpty());
    }

    private void tambahBarisItem(
            PenjualanTelurDetailResponse.Item item
    ) {

        LinearLayout baris = new LinearLayout(this);
        baris.setOrientation(LinearLayout.VERTICAL);
        baris.setPadding(0, 12, 0, 12);

        TextView nama = new TextView(this);
        nama.setText(item.getNm_barang());
        nama.setTextSize(14);
        nama.setTextColor(0xFF222222);
        nama.setTypeface(null, android.graphics.Typeface.BOLD);

        TextView jumlah = new TextView(this);
        jumlah.setText(
                item.getJumlah() + " " + item.getSatuan()
                        + " x " + formatRupiah(item.getHarga())
        );

        jumlah.setTextSize(12);
        jumlah.setTextColor(0xFF777777);

        TextView subtotal = new TextView(this);
        subtotal.setText(formatRupiah(item.getTotal()));
        subtotal.setTextSize(14);
        subtotal.setTextColor(0xFF047857);
        subtotal.setTypeface(null, android.graphics.Typeface.BOLD);
        subtotal.setGravity(Gravity.END);

        baris.addView(nama);
        baris.addView(jumlah);
        baris.addView(subtotal);

        View garis = new View(this);
        garis.setBackgroundColor(0xFFEEEEEE);

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        1
                );

        garis.setLayoutParams(params);

        containerItems.addView(baris);
        containerItems.addView(garis);
    }

    private String formatRupiah(long nilai) {
        return "Rp " + rupiah.format(nilai);
    }

    // Membuat isi laporan WhatsApp
    private String buatTeksStruk() {

        StringBuilder struk = new StringBuilder();

        struk.append("LAPORAN PENJUALAN TELUR\n");
        struk.append("==============================\n");
        struk.append("Nota       : ")
                .append(tvNota.getText()).append("\n");

        struk.append("Tanggal    : ")
                .append(tvTanggal.getText()).append("\n");

        struk.append("User       : ")
                .append(tvUser.getText()).append("\n");

        struk.append("Cabang     : ")
                .append(namaCabang).append("\n");

        struk.append("==============================\n\n");

        int jumlahNormal = 0;
        int jumlahPecah = 0;

        long totalNormal = 0;
        long totalPecah = 0;

        struk.append("TELUR NORMAL\n");

        for (PenjualanTelurDetailResponse.Item item : daftarItems) {

            String nama = item.getNm_barang() == null
                    ? ""
                    : item.getNm_barang();

            if (!nama.toUpperCase(Locale.ROOT).contains("PECAH")) {

                int jumlah = item.getJumlah();
                long subtotal = item.getTotal();

                jumlahNormal += jumlah;
                totalNormal += subtotal;

                struk.append(nama).append("\n");

                struk.append(jumlah)
                        .append(" ")
                        .append(item.getSatuan())
                        .append(" x ")
                        .append(formatRupiah(item.getHarga()))
                        .append("\n");

                struk.append("Subtotal: ")
                        .append(formatRupiah(subtotal))
                        .append("\n\n");
            }
        }

        struk.append("TELUR PECAH\n");

        for (PenjualanTelurDetailResponse.Item item : daftarItems) {

            String nama = item.getNm_barang() == null
                    ? ""
                    : item.getNm_barang();

            if (nama.toUpperCase(Locale.ROOT).contains("PECAH")) {

                int jumlah = item.getJumlah();
                long subtotal = item.getTotal();

                jumlahPecah += jumlah;
                totalPecah += subtotal;

                struk.append(nama).append("\n");

                struk.append(jumlah)
                        .append(" ")
                        .append(item.getSatuan())
                        .append(" x ")
                        .append(formatRupiah(item.getHarga()))
                        .append("\n");

                struk.append("Subtotal: ")
                        .append(formatRupiah(subtotal))
                        .append("\n\n");
            }
        }

        long grandTotal = totalNormal + totalPecah;

        struk.append("==============================\n");

        struk.append("Jumlah Normal : ")
                .append(jumlahNormal)
                .append(" butir\n");

        struk.append("Total Normal  : ")
                .append(formatRupiah(totalNormal))
                .append("\n\n");

        struk.append("Jumlah Pecah  : ")
                .append(jumlahPecah)
                .append(" butir\n");

        struk.append("Total Pecah   : ")
                .append(formatRupiah(totalPecah))
                .append("\n");

        struk.append("------------------------------\n");

        struk.append("TOTAL BAYAR   : ")
                .append(formatRupiah(grandTotal))
                .append("\n");

        struk.append("==============================\n");
        struk.append("***");

        return struk.toString();
    }

    // Bagikan laporan melalui WhatsApp
    private void kirimLaporanWhatsApp() {

        if (daftarItems.isEmpty()) {

            Toast.makeText(
                    this,
                    "Data penjualan belum tersedia",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        String teksStruk = buatTeksStruk();

        Intent intent = new Intent(Intent.ACTION_SEND);
        intent.setType("text/plain");
        intent.putExtra(Intent.EXTRA_TEXT, teksStruk);

        startActivity(
                Intent.createChooser(
                        intent,
                        "Bagikan Laporan Penjualan"
                )
        );
    }

    private void konfirmasiHapus() {

        new AlertDialog.Builder(this)
                .setTitle("Hapus Penjualan")
                .setMessage(
                        "Apakah Anda yakin ingin menghapus penjualan ini?\n\n"
                                + "Stok barang akan dikembalikan ke cabang."
                )
                .setCancelable(true)
                .setNegativeButton("Batal", null)
                .setPositiveButton("Ya, Hapus", (dialog, which) -> {
                    hapusPenjualan();
                })
                .show();
    }

    private void hapusPenjualan() {

        SessionManager session = new SessionManager(this);

        HashMap<String, String> user = session.getSessionData();

        String kdUser = user.get(session.ID);
        String nota = tvNota.getText().toString().trim();

        if (kdUser == null || kdUser.trim().isEmpty()) {
            Toast.makeText(
                    this,
                    "Session pengguna tidak ditemukan",
                    Toast.LENGTH_LONG
            ).show();
            return;
        }

        if (nota.isEmpty()) {
            Toast.makeText(
                    this,
                    "Nomor nota tidak ditemukan",
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        btnHapusPenjualan.setEnabled(false);
        btnHapusPenjualan.setText("Menghapus...");

        PenjualanTelurRequest request = new PenjualanTelurRequest();
        request.setKd_user(kdUser);
        request.setNota(nota);

        api.penjualan_telur_hapus(request).enqueue(
                new Callback<PenjualanTelurResponse>() {

                    @Override
                    public void onResponse(
                            Call<PenjualanTelurResponse> call,
                            Response<PenjualanTelurResponse> response
                    ) {

                        btnHapusPenjualan.setEnabled(true);
                        btnHapusPenjualan.setText("HAPUS PENJUALAN");

                        if (!response.isSuccessful()
                                || response.body() == null) {

                            Toast.makeText(
                                    PenjualanTelurDetailActivity.this,
                                    "Gagal menghapus penjualan. HTTP "
                                            + response.code(),
                                    Toast.LENGTH_LONG
                            ).show();

                            return;
                        }

                        PenjualanTelurResponse hasil = response.body();

                        if ("00".equalsIgnoreCase(hasil.getResultcode())) {

                            Toast.makeText(
                                    PenjualanTelurDetailActivity.this,
                                    "Penjualan berhasil dihapus. Stok telah dikembalikan.",
                                    Toast.LENGTH_LONG
                            ).show();

                            setResult(RESULT_OK);
                            finish();

                        } else {

                            Toast.makeText(
                                    PenjualanTelurDetailActivity.this,
                                    hasil.getPesan() != null
                                            ? hasil.getPesan()
                                            : "Penjualan gagal dihapus",
                                    Toast.LENGTH_LONG
                            ).show();
                        }
                    }

                    @Override
                    public void onFailure(
                            Call<PenjualanTelurResponse> call,
                            Throwable t
                    ) {

                        btnHapusPenjualan.setEnabled(true);
                        btnHapusPenjualan.setText("HAPUS PENJUALAN");

                        Toast.makeText(
                                PenjualanTelurDetailActivity.this,
                                "Koneksi gagal: " + t.getMessage(),
                                Toast.LENGTH_LONG
                        ).show();
                    }
                }
        );
    }
}
