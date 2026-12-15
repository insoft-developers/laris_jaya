package com.insoft.laris.admin.transfer.detail;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.insoft.laris.R;
import com.insoft.laris.admin.transfer.hapus.TransferStokBatalRequest;
import com.insoft.laris.admin.transfer.tambah.TransferStokResponse;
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

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.net.Uri;
import android.content.Intent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.util.TypedValue;

import androidx.core.content.FileProvider;

import com.insoft.laris.utils.Constants;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;

public class TransferStokDetailActivity extends AppCompatActivity {

    private RegisterAPI api;
    private SessionManager session;

    private String kdUser;
    private String transferId;

    private TextView tvNoTransfer;
    private TextView tvTanggal;
    private TextView tvCabangAsal;
    private TextView tvCabangTujuan;
    private TextView tvKeterangan;
    private TextView tvBarangKosong;

    private RecyclerView rvBarang;
    private ProgressBar loadingDetail;

    private TextView tvTotalHarga;
    private MaterialButton btnHapus, btnWhatsapp;

    private TransferStokDetailResponse.Header headerDetail;
    private long totalHarga = 0;

    private List<TransferStokDetailResponse.Item> itemList =
            new ArrayList<>();

    private TransferStokDetailAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_transfer_stok_detail);

        session = new SessionManager(this);

        HashMap<String, String> user = session.getSessionData();
        kdUser = user.get(session.ID);

        transferId = getIntent().getStringExtra("no_transfer");

        if (transferId == null || transferId.trim().isEmpty()) {
            Toast.makeText(this,
                    "ID transfer tidak ditemukan",
                    Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        api = UtilsAPI.getApiService();

        initView();

        fetchDetail();

        tvTotalHarga = findViewById(R.id.tvTotalHarga);
        btnHapus = findViewById(R.id.btnHapus);
        btnWhatsapp = findViewById(R.id.btnWhatsapp);

        btnHapus.setOnClickListener(v -> konfirmasiHapus());


        btnWhatsapp.setOnClickListener(v -> buatDanKirimNota());
    }

    private void initView() {

        findViewById(R.id.toolbar).setOnClickListener(v -> finish());

        tvNoTransfer = findViewById(R.id.tvNoTransfer);
        tvTanggal = findViewById(R.id.tvTanggal);
        tvCabangAsal = findViewById(R.id.tvCabangAsal);
        tvCabangTujuan = findViewById(R.id.tvCabangTujuan);
        tvKeterangan = findViewById(R.id.tvKeterangan);

        tvBarangKosong = findViewById(R.id.tvBarangKosong);
        loadingDetail = findViewById(R.id.loadingDetail);

        rvBarang = findViewById(R.id.rvBarang);
        rvBarang.setLayoutManager(new LinearLayoutManager(this));



        adapter = new TransferStokDetailAdapter(itemList);
        rvBarang.setAdapter(adapter);
    }

    private void fetchDetail() {

        loadingDetail.setVisibility(View.VISIBLE);
        tvBarangKosong.setVisibility(View.GONE);

        TransferStokDetailRequest request =
                new TransferStokDetailRequest(kdUser, transferId);

        api.transfer_stok_detail(request).enqueue(
                new Callback<TransferStokDetailResponse>() {

                    @Override
                    public void onResponse(
                            Call<TransferStokDetailResponse> call,
                            Response<TransferStokDetailResponse> response) {

                        loadingDetail.setVisibility(View.GONE);

                        if (!response.isSuccessful() || response.body() == null) {
                            Toast.makeText(
                                    TransferStokDetailActivity.this,
                                    "Gagal mengambil detail transfer",
                                    Toast.LENGTH_LONG
                            ).show();
                            return;
                        }

                        TransferStokDetailResponse result = response.body();

                        if (!"00".equals(result.getResultcode())) {
                            Toast.makeText(
                                    TransferStokDetailActivity.this,
                                    result.getMessage() != null
                                            ? result.getMessage()
                                            : "Detail transfer tidak ditemukan",
                                    Toast.LENGTH_LONG
                            ).show();
                            return;
                        }

                        tampilkanHeader(result.getHeader());

                        itemList.clear();

                        if (result.getData() != null) {
                            itemList.addAll(result.getData());
                            hitungTotalHarga();
                        }

                        adapter.notifyDataSetChanged();

                        tvBarangKosong.setVisibility(
                                itemList.isEmpty() ? View.VISIBLE : View.GONE
                        );
                    }

                    @Override
                    public void onFailure(
                            Call<TransferStokDetailResponse> call,
                            Throwable t) {

                        loadingDetail.setVisibility(View.GONE);

                        Toast.makeText(
                                TransferStokDetailActivity.this,
                                "Koneksi gagal: " + t.getMessage(),
                                Toast.LENGTH_LONG
                        ).show();
                    }
                });
    }

    private void tampilkanHeader(
            TransferStokDetailResponse.Header header) {

        headerDetail = header;

        if (header == null) {
            Toast.makeText(this,
                    "Data header transfer kosong",
                    Toast.LENGTH_LONG).show();
            return;
        }

        tvNoTransfer.setText(
                nilai(header.getNoTransfer())
        );

        tvTanggal.setText(
                nilai(header.getTanggal())
        );

        tvCabangAsal.setText(
                nilai(header.getNamaAsal())
        );

        tvCabangTujuan.setText(
                nilai(header.getNamaTujuan())
        );

        tvKeterangan.setText(
                nilai(header.getKeterangan())
        );
    }

    private String nilai(String value) {
        return value == null || value.trim().isEmpty()
                ? "-" : value;
    }

    private void hitungTotalHarga() {

        totalHarga = 0;

        for (TransferStokDetailResponse.Item item : itemList) {

            double jumlah = parseJumlah(item.getJumlah());
            long harga = parseHarga(item.getHargaJual());

            totalHarga += Math.round(jumlah * harga);
        }

        tvTotalHarga.setText(rupiah(totalHarga));
    }




    private double parseJumlah(String value) {

        if (value == null || value.trim().isEmpty()) {
            return 0;
        }

        try {
            return Double.parseDouble(value.trim().replace(",", "."));
        } catch (Exception e) {
            return 0;
        }
    }

    private long parseHarga(String value) {

        if (value == null || value.trim().isEmpty()) {
            return 0;
        }

        try {
            return new java.math.BigDecimal(value.trim())
                    .setScale(0, java.math.RoundingMode.HALF_UP)
                    .longValue();
        } catch (Exception e) {
            return 0;
        }
    }

    private String rupiah(long angka) {
        return "Rp " + NumberFormat.getNumberInstance(
                new Locale("id", "ID")
        ).format(angka);
    }

    private void tambahBarisNota(
            LinearLayout container,
            TransferStokDetailResponse.Item item,
            int nomor) {

        double jumlah = parseJumlah(item.getJumlah());
        long harga = parseHarga(item.getHargaJual());
        long subtotal = Math.round(jumlah * harga);

        LinearLayout baris = new LinearLayout(this);
        baris.setOrientation(LinearLayout.VERTICAL);
        baris.setPadding(0, dp(7), 0, dp(7));

        TextView nama = new TextView(this);
        nama.setText(nomor + ". " + nilai(item.getNmBarang()));
        nama.setTextColor(Color.BLACK);
        nama.setTextSize(12);
        nama.setTypeface(null, Typeface.BOLD);

        baris.addView(nama);

        TextView kode = new TextView(this);
        kode.setText("Kode: " + nilai(item.getKdBarang()));
        kode.setTextColor(Color.DKGRAY);
        kode.setTextSize(10);

        baris.addView(kode);

        TextView rincian = new TextView(this);
        rincian.setText(
                formatJumlah(jumlah) + " x " + rupiah(harga)
        );
        rincian.setTextColor(Color.DKGRAY);
        rincian.setTextSize(10);

        baris.addView(rincian);

        TextView totalItem = new TextView(this);
        totalItem.setText("Subtotal: " + rupiah(subtotal));
        totalItem.setTextColor(Color.BLACK);
        totalItem.setTextSize(12);
        totalItem.setTypeface(null, Typeface.BOLD);
        totalItem.setGravity(android.view.Gravity.END);

        baris.addView(totalItem);

        container.addView(baris);

        View garis = new View(this);
        garis.setBackgroundColor(Color.LTGRAY);

        container.addView(garis, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                dp(1)
        ));
    }

    private int dp(int value) {
        return (int) TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP,
                value,
                getResources().getDisplayMetrics()
        );
    }

    private String formatJumlah(double angka) {
        return NumberFormat.getNumberInstance(
                new Locale("id", "ID")
        ).format(angka);
    }

    private void buatDanKirimNota() {

        if (headerDetail == null || itemList.isEmpty()) {
            Toast.makeText(this,
                    "Data transfer belum tersedia",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        View nota = LayoutInflater.from(this)
                .inflate(R.layout.layout_transfer_whatsapp, null);

        TextView namaToko = nota.findViewById(R.id.notaNamaToko);
        TextView alamat = nota.findViewById(R.id.notaAlamat);
        TextView telepon = nota.findViewById(R.id.notaTelepon);

        TextView noTransfer = nota.findViewById(R.id.notaNoTransfer);
        TextView tanggal = nota.findViewById(R.id.notaTanggal);
        TextView asal = nota.findViewById(R.id.notaAsal);
        TextView tujuan = nota.findViewById(R.id.notaTujuan);
        TextView keterangan = nota.findViewById(R.id.notaKeterangan);
        TextView total = nota.findViewById(R.id.notaTotal);

        LinearLayout daftarBarang =
                nota.findViewById(R.id.notaDaftarBarang);

        namaToko.setText(Constants.namaToko);
        alamat.setText(Constants.alamatToko);
        telepon.setText("Telp: " + Constants.hpToko);

        noTransfer.setText("Nomor: " + nilai(headerDetail.getNoTransfer()));
        tanggal.setText("Tanggal: " + nilai(headerDetail.getTanggal()));
        asal.setText("Cabang Asal: " + nilai(headerDetail.getNamaAsal()));
        tujuan.setText("Cabang Tujuan: " + nilai(headerDetail.getNamaTujuan()));
        keterangan.setText("Keterangan: " + nilai(headerDetail.getKeterangan()));

        for (int i = 0; i < itemList.size(); i++) {
            tambahBarisNota(daftarBarang, itemList.get(i), i + 1);
        }

        total.setText(rupiah(totalHarga));

        // Ukuran gambar mengikuti lebar layar perangkat.
        int width = 384;

        nota.measure(
                View.MeasureSpec.makeMeasureSpec(
                        width, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(
                        0, View.MeasureSpec.UNSPECIFIED)
        );

        int height = nota.getMeasuredHeight();

        nota.layout(0, 0, width, height);

        Bitmap bitmap = Bitmap.createBitmap(
                width,
                height,
                Bitmap.Config.ARGB_8888
        );

        Canvas canvas = new Canvas(bitmap);
        canvas.drawColor(Color.WHITE);
        nota.draw(canvas);

        try {
            File folder = new File(getCacheDir(), "transfer_stok");

            if (!folder.exists() && !folder.mkdirs()) {
                throw new IOException("Gagal membuat folder nota");
            }

            File file = new File(folder, "Transfer_" +
                    headerDetail.getNoTransfer() + ".png");

            FileOutputStream outputStream = new FileOutputStream(file);

            bitmap.compress(Bitmap.CompressFormat.PNG, 100, outputStream);

            outputStream.flush();
            outputStream.close();
            bitmap.recycle();

            kirimGambarWhatsApp(file);

        } catch (Exception e) {
            Toast.makeText(this,
                    "Gagal membuat gambar: " + e.getMessage(),
                    Toast.LENGTH_LONG).show();
        }
    }

    private void kirimGambarWhatsApp(File file) {

        try {

            Uri uri = FileProvider.getUriForFile(
                    this,
                    getPackageName() + ".fileprovider",
                    file
            );

            Intent intent = new Intent(Intent.ACTION_SEND);
            intent.setType("image/png");

            intent.putExtra(Intent.EXTRA_STREAM, uri);
            intent.putExtra(
                    Intent.EXTRA_TEXT,
                    "Berikut bukti transfer stok " +
                            nilai(headerDetail.getNoTransfer())
            );

            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);

            Intent chooser = Intent.createChooser(
                    intent,
                    "Kirim bukti transfer stok"
            );

            startActivity(chooser);

        } catch (Exception e) {

            Toast.makeText(
                    this,
                    "Gagal membagikan gambar: " + e.getMessage(),
                    Toast.LENGTH_LONG
            ).show();
        }
    }

    private void konfirmasiHapus() {

        new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("Hapus Transfer Stok")
                .setMessage(
                        "Apakah Anda yakin ingin membatalkan transfer ini?\n\n" +
                                "Stok barang akan dikembalikan oleh sistem."
                )
                .setNegativeButton("Tidak", null)
                .setPositiveButton("Ya, Hapus", (dialog, which) -> hapusTransfer())
                .show();
    }


    private void hapusTransfer() {

        btnHapus.setEnabled(false);
        btnHapus.setText("Memproses...");

        TransferStokBatalRequest request =
                new TransferStokBatalRequest(kdUser, transferId);

        api.transfer_stok_batal(request).enqueue(
                new Callback<TransferStokResponse>() {

                    @Override
                    public void onResponse(
                            Call<TransferStokResponse> call,
                            Response<TransferStokResponse> response) {

                        btnHapus.setEnabled(true);
                        btnHapus.setText("Hapus");

                        if (!response.isSuccessful() || response.body() == null) {
                            Toast.makeText(
                                    TransferStokDetailActivity.this,
                                    "Gagal membatalkan transfer",
                                    Toast.LENGTH_LONG
                            ).show();
                            return;
                        }

                        TransferStokResponse result = response.body();

                        if ("00".equals(result.getResultcode())) {

                            Toast.makeText(
                                    TransferStokDetailActivity.this,
                                    result.getMessage() != null
                                            ? result.getMessage()
                                            : "Transfer berhasil dibatalkan",
                                    Toast.LENGTH_LONG
                            ).show();

                            setResult(RESULT_OK);
                            finish();

                        } else {

                            Toast.makeText(
                                    TransferStokDetailActivity.this,
                                    result.getMessage() != null
                                            ? result.getMessage()
                                            : "Transfer gagal dibatalkan",
                                    Toast.LENGTH_LONG
                            ).show();
                        }
                    }

                    @Override
                    public void onFailure(
                            Call<TransferStokResponse> call,
                            Throwable t) {

                        btnHapus.setEnabled(true);
                        btnHapus.setText("Hapus");

                        Toast.makeText(
                                TransferStokDetailActivity.this,
                                "Koneksi gagal: " + t.getMessage(),
                                Toast.LENGTH_LONG
                        ).show();
                    }
                });
    }
}