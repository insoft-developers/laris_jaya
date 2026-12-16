package com.insoft.laris.admin.penjualan.add;


import android.app.DatePickerDialog;
import android.database.Cursor;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.insoft.laris.R;
import com.insoft.laris.admin.penjualan.PenjualanTelurRequest;
import com.insoft.laris.admin.penjualan.PenjualanTelurResponse;
import com.insoft.laris.utils.MyDatabaseHelper;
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

import android.content.Intent;
import androidx.appcompat.app.AlertDialog;

public class PenjualanTelurTambahActivity extends AppCompatActivity {

    private MyDatabaseHelper db;
    private boolean sedangMenyimpan = false;

    private LinearLayout containerTelurNormal;
    private LinearLayout containerTelurPecah;

    private TextView txtJumlahNormal;
    private TextView txtTotalNormal;
    private TextView txtJumlahPecah;
    private TextView txtTotalPecah;

    private EditText edtTanggal;

    private final List<BarisProduk> produkNormal = new ArrayList<>();
    private final List<BarisProduk> produkPecah = new ArrayList<>();

    private final NumberFormat rupiah =
            NumberFormat.getCurrencyInstance(new Locale("id", "ID"));

    private static class BarisProduk {
        String kdBarang;
        String barcode;
        String nama;
        String satuan;
        int harga;
        int modal;

        EditText edtJumlah;
        TextView txtSubtotal;

        int jumlah = 0;

        long getSubtotal() {
            return (long) jumlah * harga;
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tambah_penjualan_telur);

        db = new MyDatabaseHelper(this);

        containerTelurNormal = findViewById(R.id.containerTelurNormal);
        containerTelurPecah = findViewById(R.id.containerTelurPecah);

        txtJumlahNormal = findViewById(R.id.txtJumlahNormal);
        txtTotalNormal = findViewById(R.id.txtTotalNormal);

        txtJumlahPecah = findViewById(R.id.txtJumlahPecah);
        txtTotalPecah = findViewById(R.id.txtTotalPecah);

        edtTanggal = findViewById(R.id.edtTanggal);

        ImageView btnBack = findViewById(R.id.btnBack);
        MaterialButton btnSimpan = findViewById(R.id.btnSimpan);

        btnBack.setOnClickListener(v -> finish());

        edtTanggal.setText(
                new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                        .format(Calendar.getInstance().getTime())
        );

        edtTanggal.setOnClickListener(v -> pilihTanggal());

        tampilkanProduk();

        btnSimpan.setOnClickListener(v -> simpanPenjualan(btnSimpan));
    }

    private void tampilkanProduk() {

        produkNormal.clear();
        produkPecah.clear();

        containerTelurNormal.removeAllViews();
        containerTelurPecah.removeAllViews();

        ambilProduk("TELUR NORMAL", produkNormal, containerTelurNormal);
        ambilProduk("TELUR PECAH", produkPecah, containerTelurPecah);

        hitungTotalNormal();
        hitungTotalPecah();
    }

    private void ambilProduk(
            String kategori,
            List<BarisProduk> daftar,
            LinearLayout container
    ) {

        Cursor cursor = null;

        try {

            cursor = db.tampilkan_barang_penjualan_telur(kategori);

            if (cursor == null || cursor.getCount() == 0) {

                TextView kosong = new TextView(this);
                kosong.setText("Belum ada produk " + kategori);
                kosong.setPadding(0, 15, 0, 15);

                container.addView(kosong);
                return;
            }

            while (cursor.moveToNext()) {

                BarisProduk item = new BarisProduk();

                item.kdBarang = cursor.getString(
                        cursor.getColumnIndexOrThrow("kd_barang")
                );

                item.barcode = cursor.getString(
                        cursor.getColumnIndexOrThrow("barcode")
                );

                item.nama = cursor.getString(
                        cursor.getColumnIndexOrThrow("nm_barang")
                );

                item.satuan = cursor.getString(
                        cursor.getColumnIndexOrThrow("satuan")
                );

                item.harga = cursor.getInt(
                        cursor.getColumnIndexOrThrow("harga_jual")
                );

                item.modal = cursor.getInt(
                        cursor.getColumnIndexOrThrow("harga_beli")
                );

                daftar.add(item);

                buatBarisProduk(item, container, daftar == produkNormal);
            }

        } catch (Exception e) {

            Toast.makeText(
                    this,
                    "Gagal membaca produk: " + e.getMessage(),
                    Toast.LENGTH_LONG
            ).show();

        } finally {

            if (cursor != null) {
                cursor.close();
            }
        }
    }

    private void buatBarisProduk(
            BarisProduk item,
            LinearLayout container,
            boolean normal
    ) {

        LinearLayout baris = new LinearLayout(this);
        baris.setOrientation(LinearLayout.VERTICAL);
        baris.setPadding(0, 12, 0, 12);

        TextView txtNama = new TextView(this);
        txtNama.setText(item.nama);
        txtNama.setTextSize(14);
        txtNama.setTextColor(0xFF222222);
        txtNama.setTypeface(null, android.graphics.Typeface.BOLD);

        TextView txtHarga = new TextView(this);
        txtHarga.setText("Harga: " + formatRupiah(item.harga));
        txtHarga.setTextSize(12);
        txtHarga.setTextColor(0xFF777777);

        LinearLayout bagianInput = new LinearLayout(this);
        bagianInput.setGravity(Gravity.CENTER_VERTICAL);
        bagianInput.setOrientation(LinearLayout.HORIZONTAL);

        item.edtJumlah = new EditText(this);
        item.edtJumlah.setInputType(
                android.text.InputType.TYPE_CLASS_NUMBER
        );
        item.edtJumlah.setSingleLine(true);
        item.edtJumlah.setHint("Jumlah");
        item.edtJumlah.setText("0");
        item.edtJumlah.setGravity(Gravity.CENTER);
        item.edtJumlah.setTextSize(14);
        item.edtJumlah.setBackgroundColor(0xFFF1F3F5);
        item.edtJumlah.setPadding(8, 8, 8, 8);

        LinearLayout.LayoutParams inputParams =
                new LinearLayout.LayoutParams(90, 48);

        item.edtJumlah.setLayoutParams(inputParams);

        item.txtSubtotal = new TextView(this);
        item.txtSubtotal.setText(formatRupiah(0));
        item.txtSubtotal.setTextSize(14);
        item.txtSubtotal.setTypeface(null, android.graphics.Typeface.BOLD);
        item.txtSubtotal.setGravity(Gravity.END | Gravity.CENTER_VERTICAL);

        LinearLayout.LayoutParams subtotalParams =
                new LinearLayout.LayoutParams(
                        0,
                        48,
                        1
                );

        subtotalParams.setMargins(10, 0, 0, 0);
        item.txtSubtotal.setLayoutParams(subtotalParams);

        bagianInput.addView(item.edtJumlah);
        bagianInput.addView(item.txtSubtotal);

        baris.addView(txtNama);
        baris.addView(txtHarga);
        baris.addView(bagianInput);

        View garis = new View(this);
        garis.setBackgroundColor(0xFFEEEEEE);

        LinearLayout.LayoutParams garisParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        1
                );

        garis.setLayoutParams(garisParams);

        container.addView(baris);
        container.addView(garis);

        item.edtJumlah.addTextChangedListener(new TextWatcher() {

            @Override
            public void beforeTextChanged(
                    CharSequence s, int start, int count, int after
            ) {}

            @Override
            public void onTextChanged(
                    CharSequence s, int start, int before, int count
            ) {

                String nilai = s.toString().trim();

                try {
                    item.jumlah = nilai.isEmpty() ? 0 : Integer.parseInt(nilai);
                } catch (NumberFormatException e) {
                    item.jumlah = 0;
                }

                item.txtSubtotal.setText(
                        formatRupiah(item.getSubtotal())
                );

                if (normal) {
                    hitungTotalNormal();
                } else {
                    hitungTotalPecah();
                }
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void hitungTotalNormal() {

        long totalHarga = 0;
        long totalJumlah = 0;

        for (BarisProduk item : produkNormal) {
            totalJumlah += item.jumlah;
            totalHarga += item.getSubtotal();
        }

        txtJumlahNormal.setText("Total Jumlah: " + totalJumlah);
        txtTotalNormal.setText("Total Harga: " + formatRupiah(totalHarga));
    }

    private void hitungTotalPecah() {

        long totalHarga = 0;
        long totalJumlah = 0;

        for (BarisProduk item : produkPecah) {
            totalJumlah += item.jumlah;
            totalHarga += item.getSubtotal();
        }

        txtJumlahPecah.setText("Total Jumlah: " + totalJumlah);
        txtTotalPecah.setText("Total Harga: " + formatRupiah(totalHarga));
    }

    private String formatRupiah(long nilai) {
        return rupiah.format(nilai);
    }

    private void pilihTanggal() {

        Calendar calendar = Calendar.getInstance();

        new DatePickerDialog(
                this,
                (view, year, month, day) -> {

                    String tanggal = String.format(
                            Locale.getDefault(),
                            "%04d-%02d-%02d",
                            year,
                            month + 1,
                            day
                    );

                    edtTanggal.setText(tanggal);
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
        ).show();
    }


    private void simpanPenjualan(MaterialButton btnSimpan) {

        if (sedangMenyimpan) {
            return;
        }

        String tanggal = edtTanggal.getText().toString().trim();

        if (tanggal.isEmpty()) {
            Toast.makeText(this, "Tanggal belum dipilih", Toast.LENGTH_SHORT).show();
            return;
        }

        List<PenjualanTelurRequest.Item> items = new ArrayList<>();

        int jumlahNormal = 0;
        int jumlahPecah = 0;

        // Ambil produk telur normal
        for (BarisProduk item : produkNormal) {

            if (item.jumlah > 0) {

                items.add(new PenjualanTelurRequest.Item(
                        item.kdBarang,
                        item.barcode,
                        item.nama,
                        item.satuan,
                        item.jumlah,
                        item.harga,
                        item.modal,
                        0,
                        0
                ));

                jumlahNormal++;
            }
        }

        // Ambil produk telur pecah
        for (BarisProduk item : produkPecah) {

            if (item.jumlah > 0) {

                items.add(new PenjualanTelurRequest.Item(
                        item.kdBarang,
                        item.barcode,
                        item.nama,
                        item.satuan,
                        item.jumlah,
                        item.harga,
                        item.modal,
                        0,
                        0
                ));

                jumlahPecah++;
            }
        }

        if (items.isEmpty()) {
            Toast.makeText(
                    this,
                    "Masukkan jumlah telur terlebih dahulu",
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        // Ambil kode user dari session
        SessionManager session = new SessionManager(this);

        HashMap<String, String> user = session.getSessionData();

        String kdUser = user.get(session.ID);
        String namaUserTemp = user.get(session.FULLNAME);
        String namaCabangTemp = user.get(session.CABANG_NAME);

        if (namaUserTemp == null || namaUserTemp.trim().isEmpty()) {
            namaUserTemp = kdUser;
        }

        if (namaCabangTemp == null || namaCabangTemp.trim().isEmpty()) {
            namaCabangTemp = "-";
        }

        final String namaUser = namaUserTemp;
        final String namaCabang = namaCabangTemp;

        if (kdUser == null || kdUser.trim().isEmpty()) {
            Toast.makeText(
                    this,
                    "Session pengguna tidak ditemukan",
                    Toast.LENGTH_LONG
            ).show();
            return;
        }

        PenjualanTelurRequest request = new PenjualanTelurRequest(
                kdUser,
                tanggal,
                items
        );

        sedangMenyimpan = true;
        btnSimpan.setEnabled(false);
        btnSimpan.setText("Menyimpan...");

        RegisterAPI api = UtilsAPI.getApiService();

        api.penjualan_telur_simpan(request).enqueue(new Callback<PenjualanTelurResponse>() {

            @Override
            public void onResponse(
                    Call<PenjualanTelurResponse> call,
                    Response<PenjualanTelurResponse> response
            ) {

                sedangMenyimpan = false;
                btnSimpan.setEnabled(true);
                btnSimpan.setText("Simpan");

                if (!response.isSuccessful() || response.body() == null) {

                    Toast.makeText(
                            PenjualanTelurTambahActivity.this,
                            "Gagal menyimpan. HTTP " + response.code(),
                            Toast.LENGTH_LONG
                    ).show();

                    return;
                }

                PenjualanTelurResponse hasil = response.body();

                if ("00".equals(hasil.getResultcode())) {

                    String nota = hasil.getNota();

                    new AlertDialog.Builder(PenjualanTelurTambahActivity.this)
                            .setTitle("Penjualan Berhasil")
                            .setMessage(
                                    "Penjualan berhasil disimpan dengan nota "
                                            + nota
                                            + ".\n\nApakah Anda ingin membagikan struk melalui WhatsApp?"
                            )
                            .setCancelable(false)
                            .setPositiveButton("Bagikan Struk", (dialog, which) -> {

                                bagikanStrukWhatsApp(
                                        nota,
                                        tanggal,
                                        namaUser,
                                        namaCabang
                                );

                                setResult(RESULT_OK);
                                finish();
                            })
                            .setNegativeButton("Tidak", (dialog, which) -> {

                                setResult(RESULT_OK);
                                finish();
                            })
                            .show();

                }else {

                    Toast.makeText(
                            PenjualanTelurTambahActivity.this,
                            hasil.getPesan() != null
                                    ? hasil.getPesan()
                                    : "Penjualan gagal disimpan",
                            Toast.LENGTH_LONG
                    ).show();
                }
            }

            @Override
            public void onFailure(
                    Call<PenjualanTelurResponse> call,
                    Throwable t
            ) {

                sedangMenyimpan = false;
                btnSimpan.setEnabled(true);
                btnSimpan.setText("Simpan");

                Toast.makeText(
                        PenjualanTelurTambahActivity.this,
                        "Koneksi gagal: " + t.getMessage(),
                        Toast.LENGTH_LONG
                ).show();
            }
        });
    }

    private String buatTeksStruk(
            String nota,
            String tanggal,
            String namaUser,
            String namaCabang
    ) {

        StringBuilder struk = new StringBuilder();

        struk.append("LAPORAN PENJUALAN TELUR\n");
        struk.append("==============================\n");
        struk.append("Nota       : ").append(nota).append("\n");
        struk.append("Tanggal    : ").append(tanggal).append("\n");
        struk.append("User       : ").append(namaUser).append("\n");
        struk.append("Cabang     : ").append(namaCabang).append("\n");
        struk.append("==============================\n\n");

        long totalNormal = 0;
        long totalPecah = 0;

        struk.append("TELUR NORMAL\n");

        for (BarisProduk item : produkNormal) {
            if (item.jumlah > 0) {
                long subtotal = item.getSubtotal();
                totalNormal += subtotal;

                struk.append(item.nama).append("\n");
                struk.append(item.jumlah).append(" ")
                        .append(item.satuan)
                        .append(" x ")
                        .append(formatRupiah(item.harga))
                        .append("\n");
                struk.append("Subtotal: ")
                        .append(formatRupiah(subtotal))
                        .append("\n\n");
            }
        }

        struk.append("TELUR PECAH\n");

        for (BarisProduk item : produkPecah) {
            if (item.jumlah > 0) {
                long subtotal = item.getSubtotal();
                totalPecah += subtotal;

                struk.append(item.nama).append("\n");
                struk.append(item.jumlah).append(" ")
                        .append(item.satuan)
                        .append(" x ")
                        .append(formatRupiah(item.harga))
                        .append("\n");
                struk.append("Subtotal: ")
                        .append(formatRupiah(subtotal))
                        .append("\n\n");
            }
        }

        long grandTotal = totalNormal + totalPecah;

        struk.append("==============================\n");
        struk.append("Total Normal : ")
                .append(formatRupiah(totalNormal)).append("\n");
        struk.append("Total Pecah  : ")
                .append(formatRupiah(totalPecah)).append("\n");
        struk.append("------------------------------\n");
        struk.append("TOTAL BAYAR  : ")
                .append(formatRupiah(grandTotal)).append("\n");
        struk.append("==============================\n");
        struk.append("***");

        return struk.toString();
    }

    private void bagikanStrukWhatsApp(
            String nota,
            String tanggal,
            String namaUser,
            String namaCabang
    ) {

        String teksStruk = buatTeksStruk(
                nota,
                tanggal,
                namaUser,
                namaCabang
        );

        Intent intent = new Intent(Intent.ACTION_SEND);
        intent.setType("text/plain");
        intent.putExtra(Intent.EXTRA_TEXT, teksStruk);

        startActivity(
                Intent.createChooser(intent, "Bagikan Laporan Penjualan")
        );
    }


}
