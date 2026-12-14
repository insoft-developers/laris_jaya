package com.insoft.laris.admin.transfer.tambah;

import android.app.Activity;
import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.insoft.laris.BarangActivity;
import com.insoft.laris.R;
import com.insoft.laris.json.CustomerRequestJson;
import com.insoft.laris.utils.MyDatabaseHelper;
import com.insoft.laris.utils.RegisterAPI;
import com.insoft.laris.utils.SessionManager;
import com.insoft.laris.utils.UtilsAPI;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class TransferStokTambahActivity extends AppCompatActivity
        implements TransferStokItemAdapter.Listener {

    private static final int REQUEST_BARANG = 1200;

    private MaterialToolbar toolbar;
    private TextInputLayout layoutCabang;
    private AutoCompleteTextView dropdownCabang;
    private TextInputEditText etKeterangan;
    private RecyclerView rvBarang;
    private TextView tvJumlahBarang;
    private TextView tvBarangKosong;
    private MaterialButton btnTambahBarang;
    private MaterialButton btnSimpan;

    private MyDatabaseHelper db;
    private SessionManager session;
    private RegisterAPI api;

    private final List<TransferCabangResponse.Cabang> daftarCabang =
            new ArrayList<>();

    private TransferCabangResponse.Cabang cabangTerpilih;

    private final List<TransferStokItem> daftarItem =
            new ArrayList<>();

    private TransferStokItemAdapter adapter;
    private boolean sedangMenyimpan = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_transfer_stok_tambah);

        db = new MyDatabaseHelper(this);
        session = new SessionManager(this);
        api = UtilsAPI.getApiService();

        toolbar = findViewById(R.id.toolbarTransferTambah);
        layoutCabang = findViewById(R.id.layoutCabangTujuan);
        dropdownCabang = findViewById(R.id.dropdownCabangTujuan);
        etKeterangan = findViewById(R.id.etKeteranganTransfer);
        rvBarang = findViewById(R.id.rvBarangTransfer);
        tvJumlahBarang = findViewById(R.id.tvJumlahBarangTransfer);
        tvBarangKosong = findViewById(R.id.tvBarangKosongTransfer);
        btnTambahBarang = findViewById(R.id.btnTambahBarangTransfer);
        btnSimpan = findViewById(R.id.btnSimpanTransfer);

        toolbar.setNavigationOnClickListener(v -> finish());

        rvBarang.setLayoutManager(new LinearLayoutManager(this));

        adapter = new TransferStokItemAdapter(daftarItem, this);
        rvBarang.setAdapter(adapter);

        // Bersihkan daftar sementara ketika memulai transfer baru.
        db.clear_tmp_transfer_item();
        tampilkanItem();

        ambilDaftarCabang();

        btnTambahBarang.setOnClickListener(v -> {
            if (cabangTerpilih == null) {
                layoutCabang.setError("Pilih cabang tujuan terlebih dahulu");
                return;
            }

            Intent intent = new Intent(
                    TransferStokTambahActivity.this,
                    BarangActivity.class
            );

            startActivityForResult(intent, REQUEST_BARANG);
        });

        btnSimpan.setOnClickListener(v -> simpanTransfer());
    }


    private void ambilDaftarCabang() {

        HashMap<String, String> user = session.getSessionData();
        String kdUser = user.get(session.ID);

        CustomerRequestJson request = new CustomerRequestJson();
        request.setKd_user(kdUser);

        layoutCabang.setEnabled(false);
        dropdownCabang.setText("Mengambil daftar cabang...", false);

        api.transfer_stok_cabang(request).enqueue(
                new Callback<TransferCabangResponse>() {

                    @Override
                    public void onResponse(
                            Call<TransferCabangResponse> call,
                            Response<TransferCabangResponse> response
                    ) {
                        layoutCabang.setEnabled(true);

                        android.util.Log.d("TRANSFER_CABANG",
                                "HTTP CODE: " + response.code());

                        if (!response.isSuccessful()) {

                            try {
                                String error = response.errorBody() != null
                                        ? response.errorBody().string()
                                        : "Tidak ada error body";

                                android.util.Log.e("TRANSFER_CABANG",
                                        "ERROR RESPONSE: " + error);

                                Toast.makeText(
                                        TransferStokTambahActivity.this,
                                        "HTTP " + response.code() + ": " + error,
                                        Toast.LENGTH_LONG
                                ).show();

                            } catch (Exception e) {
                                android.util.Log.e("TRANSFER_CABANG",
                                        "Gagal membaca error", e);
                            }

                            dropdownCabang.setText("", false);
                            return;
                        }

                        if (response.body() == null) {
                            dropdownCabang.setText("", false);

                            Toast.makeText(
                                    TransferStokTambahActivity.this,
                                    "Response API kosong",
                                    Toast.LENGTH_LONG
                            ).show();

                            return;
                        }

                        TransferCabangResponse hasil = response.body();

                        android.util.Log.d("TRANSFER_CABANG",
                                "RESULT CODE: " + hasil.getResultcode());

                        android.util.Log.d("TRANSFER_CABANG",
                                "DATA: " + (
                                        hasil.getData() == null
                                                ? "NULL"
                                                : hasil.getData().size()
                                ));

                        if (!"00".equals(String.valueOf(hasil.getResultcode()))) {
                            dropdownCabang.setText("", false);

                            Toast.makeText(
                                    TransferStokTambahActivity.this,
                                    "API: " + hasil.getResultcode(),
                                    Toast.LENGTH_LONG
                            ).show();

                            return;
                        }

                        // Kosongkan data sebelumnya
                        daftarCabang.clear();

                        // Siapkan daftar nama untuk adapter
                        List<String> namaCabang = new ArrayList<>();

                        if (hasil.getData() != null) {

                            for (TransferCabangResponse.Cabang cabang : hasil.getData()) {

                                // Lewati objek cabang null
                                if (cabang == null) {
                                    continue;
                                }

                                String id = cabang.getId();
                                String nama = cabang.getNama();

                                android.util.Log.d(
                                        "TRANSFER_CABANG",
                                        "ID: " + id + ", NAMA: " + nama
                                );

                                // Jangan masukkan data kosong/null
                                if (id == null || id.trim().isEmpty()) {
                                    continue;
                                }

                                if (nama == null || nama.trim().isEmpty()) {
                                    continue;
                                }

                                // Simpan objek dan nama dengan urutan yang sama
                                daftarCabang.add(cabang);
                                namaCabang.add(nama.trim());
                            }
                        }

                        // Periksa apakah ada cabang valid
                        if (namaCabang.isEmpty()) {

                            dropdownCabang.setAdapter(null);
                            dropdownCabang.setText("", false);

                            Toast.makeText(
                                    TransferStokTambahActivity.this,
                                    "Tidak ada data cabang yang valid",
                                    Toast.LENGTH_LONG
                            ).show();

                            return;
                        }

                        // Buat adapter menggunakan String, bukan objek Cabang
                        ArrayAdapter<String> adapterCabang = new ArrayAdapter<>(
                                TransferStokTambahActivity.this,
                                android.R.layout.simple_dropdown_item_1line,
                                namaCabang
                        );

                        dropdownCabang.setAdapter(adapterCabang);

                        // Tangani pemilihan cabang
                        dropdownCabang.setOnItemClickListener(
                                (parent, view, position, id) -> {

                                    if (position < 0 || position >= daftarCabang.size()) {
                                        return;
                                    }

                                    cabangTerpilih = daftarCabang.get(position);

                                    layoutCabang.setError(null);

                                    android.util.Log.d(
                                            "TRANSFER_CABANG",
                                            "Dipilih: "
                                                    + cabangTerpilih.getId()
                                                    + " - "
                                                    + cabangTerpilih.getNama()
                                    );
                                }
                        );

                        dropdownCabang.setText("", false);

                        android.util.Log.d(
                                "TRANSFER_CABANG",
                                "Berhasil memuat " + namaCabang.size() + " cabang"
                        );
                    }

                    @Override
                    public void onFailure(
                            Call<TransferCabangResponse> call,
                            Throwable t
                    ) {
                        layoutCabang.setEnabled(true);
                        dropdownCabang.setText("", false);

                        android.util.Log.e(
                                "TRANSFER_CABANG",
                                "API FAILURE",
                                t
                        );

                        Toast.makeText(
                                TransferStokTambahActivity.this,
                                "Koneksi gagal: " + t.getLocalizedMessage(),
                                Toast.LENGTH_LONG
                        ).show();
                    }
                }
        );
    }


    @Override
    protected void onActivityResult(
            int requestCode,
            int resultCode,
            @Nullable Intent data
    ) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode != REQUEST_BARANG ||
                resultCode != Activity.RESULT_OK ||
                data == null) {
            return;
        }

        String kodeBarang = data.getStringExtra("intent_kodebarang");

        if (kodeBarang == null || kodeBarang.trim().isEmpty()) {
            Toast.makeText(this, "Kode barang tidak ditemukan", Toast.LENGTH_SHORT).show();
            return;
        }

        tampilkanDialogJumlah(
                kodeBarang,
                data.getStringExtra("intent_barcode"),
                data.getStringExtra("intent_nama_barang"),
                data.getStringExtra("intent_satuan"),
                1,
                false,
                0
        );
    }

    private void tampilkanDialogJumlah(
            String kodeBarang,
            String barcode,
            String namaBarang,
            String satuan,
            int jumlahAwal,
            boolean modeEdit,
            int id
    ) {

        View view = LayoutInflater.from(this)
                .inflate(R.layout.dialog_edit_transfer_stok, null);

        TextView tvNama = view.findViewById(R.id.tvNamaBarangEdit);
        TextInputEditText etJumlah = view.findViewById(R.id.etJumlahTransfer);

        tvNama.setText(namaBarang);
        etJumlah.setText(String.valueOf(jumlahAwal));

        AlertDialog dialog = new com.google.android.material.dialog.MaterialAlertDialogBuilder(this)
                .setTitle(modeEdit ? "Edit Jumlah Transfer" : "Jumlah Transfer")
                .setView(view)
                .setNegativeButton("Batal", null)
                .setPositiveButton("Simpan", null)
                .create();

        dialog.setOnShowListener(d -> {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {

                String teksJumlah = etJumlah.getText() == null
                        ? ""
                        : etJumlah.getText().toString().trim();

                if (teksJumlah.isEmpty()) {
                    etJumlah.setError("Jumlah harus diisi");
                    return;
                }

                int jumlah;

                try {
                    jumlah = Integer.parseInt(teksJumlah);
                } catch (NumberFormatException e) {
                    etJumlah.setError("Jumlah tidak valid");
                    return;
                }

                if (jumlah <= 0) {
                    etJumlah.setError("Jumlah harus lebih dari nol");
                    return;
                }

                boolean berhasil;

                if (modeEdit) {
                    berhasil = db.update_tmp_transfer_item(id, jumlah);
                } else {
                    berhasil = db.tambah_tmp_transfer_item(
                            kodeBarang,
                            barcode,
                            namaBarang,
                            satuan,
                            jumlah
                    );
                }

                if (!berhasil) {
                    Toast.makeText(
                            this,
                            "Gagal menyimpan jumlah barang",
                            Toast.LENGTH_SHORT
                    ).show();
                    return;
                }

                dialog.dismiss();
                tampilkanItem();
            });
        });

        dialog.show();
    }

    private void tampilkanItem() {

        daftarItem.clear();

        Cursor cursor = db.tampilkan_tmp_transfer_item();

        try {
            while (cursor.moveToNext()) {

                TransferStokItem item = new TransferStokItem(
                        cursor.getString(cursor.getColumnIndexOrThrow("kd_barang")),
                        cursor.getString(cursor.getColumnIndexOrThrow("barcode")),
                        cursor.getString(cursor.getColumnIndexOrThrow("nm_barang")),
                        cursor.getString(cursor.getColumnIndexOrThrow("satuan")),
                        cursor.getInt(cursor.getColumnIndexOrThrow("jumlah"))
                );

                daftarItem.add(item);
            }
        } finally {
            cursor.close();
        }

        adapter.notifyDataSetChanged();

        int total = db.total_tmp_transfer_item();

        tvJumlahBarang.setText(total + " item");



        tvBarangKosong.setVisibility(
                daftarItem.isEmpty() ? View.VISIBLE : View.GONE
        );

        rvBarang.setVisibility(
                daftarItem.isEmpty() ? View.GONE : View.VISIBLE
        );
    }

    @Override
    public void onEdit(TransferStokItem item) {

        Cursor cursor = db.tampilkan_tmp_transfer_item();

        try {
            while (cursor.moveToNext()) {
                String kode = cursor.getString(
                        cursor.getColumnIndexOrThrow("kd_barang")
                );

                if (kode.equals(item.getKd_barang())) {
                    int id = cursor.getInt(
                            cursor.getColumnIndexOrThrow("id")
                    );

                    tampilkanDialogJumlah(
                            item.getKd_barang(),
                            item.getBarcode(),
                            item.getNm_barang(),
                            item.getSatuan(),
                            item.getJumlah(),
                            true,
                            id
                    );
                    return;
                }
            }
        } finally {
            cursor.close();
        }
    }

    @Override
    public void onHapus(TransferStokItem item) {

        new com.google.android.material.dialog.MaterialAlertDialogBuilder(this)
                .setTitle("Hapus Barang")
                .setMessage("Hapus " + item.getNm_barang() + " dari daftar transfer?")
                .setNegativeButton("Batal", null)
                .setPositiveButton("Hapus", (dialog, which) -> {

                    Cursor cursor = db.tampilkan_tmp_transfer_item();

                    try {
                        while (cursor.moveToNext()) {

                            String kode = cursor.getString(
                                    cursor.getColumnIndexOrThrow("kd_barang")
                            );

                            if (kode.equals(item.getKd_barang())) {

                                int id = cursor.getInt(
                                        cursor.getColumnIndexOrThrow("id")
                                );

                                db.hapus_tmp_transfer_item(id);
                                break;
                            }
                        }
                    } finally {
                        cursor.close();
                    }

                    tampilkanItem();
                })
                .show();
    }

    private void simpanTransfer() {

        if (sedangMenyimpan) return;

        if (cabangTerpilih == null) {
            layoutCabang.setError("Pilih cabang tujuan");
            return;
        }

        if (daftarItem.isEmpty()) {
            Toast.makeText(this, "Tambahkan barang terlebih dahulu", Toast.LENGTH_SHORT).show();
            return;
        }

        HashMap<String, String> user = session.getSessionData();
        String kdUser = user.get(session.ID);

        if (kdUser == null || kdUser.trim().isEmpty()) {
            Toast.makeText(this, "Data pengguna tidak ditemukan", Toast.LENGTH_SHORT).show();
            return;
        }

        String keterangan = etKeterangan.getText() == null
                ? ""
                : etKeterangan.getText().toString().trim();

        List<TransferStokItem> itemsKirim = new ArrayList<>();

        for (TransferStokItem item : daftarItem) {
            itemsKirim.add(new TransferStokItem(
                    item.getKd_barang(),
                    item.getBarcode(),
                    item.getNm_barang(),
                    item.getSatuan(),
                    item.getJumlah()
            ));
        }

        TransferStokRequest request = new TransferStokRequest(
                kdUser,
                Integer.parseInt(cabangTerpilih.getId()),
                keterangan,
                itemsKirim
        );

        sedangMenyimpan = true;
        btnSimpan.setEnabled(false);
        btnSimpan.setText("Menyimpan...");

        api.transfer_stok_simpan(request).enqueue(
                new Callback<TransferStokResponse>() {
                    @Override
                    public void onResponse(
                            Call<TransferStokResponse> call,
                            Response<TransferStokResponse> response
                    ) {
                        sedangMenyimpan = false;
                        btnSimpan.setEnabled(true);
                        btnSimpan.setText("Simpan Transfer");

                        if (!response.isSuccessful() || response.body() == null) {
                            Toast.makeText(
                                    TransferStokTambahActivity.this,
                                    "Gagal menyimpan transfer",
                                    Toast.LENGTH_LONG
                            ).show();
                            return;
                        }

                        TransferStokResponse hasil = response.body();

                        if ("00".equals(hasil.getResultcode())) {

                            db.clear_tmp_transfer_item();

                            String pesan = hasil.getMessage() == null
                                    ? "Transfer stok berhasil disimpan"
                                    : hasil.getMessage();

                            Toast.makeText(
                                    TransferStokTambahActivity.this,
                                    pesan,
                                    Toast.LENGTH_LONG
                            ).show();

                            setResult(Activity.RESULT_OK);
                            finish();

                        } else {

                            String pesan = hasil.getMessage() == null
                                    ? "Transfer stok gagal"
                                    : hasil.getMessage();

                            Toast.makeText(
                                    TransferStokTambahActivity.this,
                                    pesan,
                                    Toast.LENGTH_LONG
                            ).show();
                        }
                    }

                    @Override
                    public void onFailure(
                            Call<TransferStokResponse> call,
                            Throwable t
                    ) {
                        sedangMenyimpan = false;
                        btnSimpan.setEnabled(true);
                        btnSimpan.setText("Simpan Transfer");

                        Toast.makeText(
                                TransferStokTambahActivity.this,
                                "System error: " + t.getLocalizedMessage(),
                                Toast.LENGTH_LONG
                        ).show();
                    }
                }
        );
    }
}