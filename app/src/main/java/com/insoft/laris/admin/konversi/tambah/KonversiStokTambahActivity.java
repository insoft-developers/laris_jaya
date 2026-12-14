package com.insoft.laris.admin.konversi.tambah;

import android.app.Activity;
import android.app.DatePickerDialog;
import android.database.Cursor;
import android.os.Build;
import android.os.Bundle;
import android.content.Intent;
import android.text.InputType;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputEditText;

import com.insoft.laris.BarangActivity;
import com.insoft.laris.R;
import com.insoft.laris.utils.MyDatabaseHelper;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.Locale;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.insoft.laris.admin.konversi.tambah.KonversiStokItemRequestJson;
import com.insoft.laris.admin.konversi.tambah.KonversiStokSimpanRequestJson;
import com.insoft.laris.admin.konversi.tambah.KonversiStokSimpanResponseJson;
import com.insoft.laris.utils.RegisterAPI;
import com.insoft.laris.utils.SessionManager;
import com.insoft.laris.utils.UtilsAPI;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class KonversiStokTambahActivity extends AppCompatActivity {

    private static final int REQUEST_BARANG_ASAL = 1201;
    private static final int REQUEST_BARANG_OUTPUT = 1202;

    private MyDatabaseHelper db;

    private TextInputEditText etTanggal;
    private TextInputEditText etKeterangan;
    private TextInputEditText etJumlahInput;

    private TextView tvBarangAsal;
    private TextView tvTotalInput;
    private TextView tvTotalOutput;
    private TextView tvSisa;

    private RecyclerView rvOutput;

    private String kdBarangAsal = "";
    private String namaBarangAsal = "";

    private ArrayList<HashMap<String, String>> daftarOutput =
            new ArrayList<>();

    private OutputAdapter adapter;

    private RegisterAPI api;
    private SessionManager session;
    private boolean sedangMenyimpan = false;
    private Button btnSimpanKonversi;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tambah_konversi_stok);

        api = UtilsAPI.getApiService();
        session = new SessionManager(this);

        db = new MyDatabaseHelper(this);

        etTanggal = findViewById(R.id.etTanggalKonversi);
        etKeterangan = findViewById(R.id.etKeteranganKonversi);
        etJumlahInput = findViewById(R.id.etJumlahInput);

        tvBarangAsal = findViewById(R.id.tvBarangAsal);
        tvTotalInput = findViewById(R.id.tvTotalInputKonversi);
        tvTotalOutput = findViewById(R.id.tvTotalOutputKonversi);
        tvSisa = findViewById(R.id.tvSisaKonversi);

        btnSimpanKonversi = findViewById(R.id.btnSimpanKonversi);

        rvOutput = findViewById(R.id.rvOutputKonversi);

        LinearLayoutManager layoutManager =
                new LinearLayoutManager(this);

        rvOutput.setLayoutManager(layoutManager);
        rvOutput.setNestedScrollingEnabled(true);
        rvOutput.setVerticalScrollBarEnabled(true);

        adapter = new OutputAdapter();
        rvOutput.setAdapter(adapter);

        aturTanggal();

        // Bersihkan draft konversi sebelumnya
        db.clear_tmp_konversi();

        findViewById(R.id.btnPilihBarangAsal)
                .setOnClickListener(v -> pilihBarang(REQUEST_BARANG_ASAL));

        findViewById(R.id.btnTambahOutput)
                .setOnClickListener(v -> {
                    if (kdBarangAsal.isEmpty()) {
                        Toast.makeText(this,
                                "Pilih barang asal terlebih dahulu",
                                Toast.LENGTH_SHORT).show();
                        return;
                    }

                    pilihBarang(REQUEST_BARANG_OUTPUT);
                });



        btnSimpanKonversi.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                tampilkanDialogSimpan();
            }
        });

        etJumlahInput.addTextChangedListener(new android.text.TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start,
                                          int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start,
                                      int before, int count) {
                hitungRingkasan();
            }

            @Override
            public void afterTextChanged(android.text.Editable s) {}
        });

        hitungRingkasan();
    }

    private void aturTanggal() {
        Calendar calendar = Calendar.getInstance();

        SimpleDateFormat sdf =
                new SimpleDateFormat("dd-MM-yyyy", Locale.getDefault());

        etTanggal.setText(sdf.format(calendar.getTime()));

        etTanggal.setOnClickListener(v -> {
            DatePickerDialog picker = new DatePickerDialog(
                    this,
                    (view, year, month, day) -> {
                        Calendar tanggal = Calendar.getInstance();
                        tanggal.set(year, month, day);

                        etTanggal.setText(
                                sdf.format(tanggal.getTime())
                        );
                    },
                    calendar.get(Calendar.YEAR),
                    calendar.get(Calendar.MONTH),
                    calendar.get(Calendar.DAY_OF_MONTH)
            );

            picker.show();
        });
    }

    private void pilihBarang(int requestCode) {
        Intent intent = new Intent(
                KonversiStokTambahActivity.this,
                BarangActivity.class
        );

        startActivityForResult(intent, requestCode);
    }

    @Override
    protected void onActivityResult(
            int requestCode,
            int resultCode,
            @Nullable Intent data
    ) {
        super.onActivityResult(requestCode, resultCode, data);

        if (resultCode != Activity.RESULT_OK || data == null) {
            return;
        }

        String kode = data.getStringExtra("intent_kodebarang");
        String barcode = data.getStringExtra("intent_barcode");
        String nama = data.getStringExtra("intent_nama_barang");
        String satuan = data.getStringExtra("intent_satuan");

        if (kode == null || kode.trim().isEmpty()) {
            Toast.makeText(this, "Kode barang tidak ditemukan",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        if (requestCode == REQUEST_BARANG_ASAL) {

            kdBarangAsal = kode;
            namaBarangAsal = nama == null ? "" : nama;

            tvBarangAsal.setText(
                    namaBarangAsal + "\nKode: " + kdBarangAsal
            );

            simpanHeaderLokal();

        } else if (requestCode == REQUEST_BARANG_OUTPUT) {

            boolean berhasil = db.tambah_tmp_konversi_item(
                    kode,
                    barcode == null ? "" : barcode,
                    nama == null ? "" : nama,
                    satuan == null ? "butir" : satuan,
                    1
            );

            if (berhasil) {
                tampilkanOutput();
            } else {
                Toast.makeText(this, "Gagal menambahkan barang",
                        Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void simpanHeaderLokal() {
        int jumlahInput = ambilJumlahInput();

        db.simpan_tmp_konversi(
                0,
                kdBarangAsal,
                namaBarangAsal,
                jumlahInput,
                konversiTanggalKeDatabase(),
                etKeterangan.getText() == null
                        ? ""
                        : etKeterangan.getText().toString()
        );
    }

    private String konversiTanggalKeDatabase() {
        try {
            SimpleDateFormat input =
                    new SimpleDateFormat("dd-MM-yyyy", Locale.getDefault());

            SimpleDateFormat output =
                    new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());

            return output.format(input.parse(etTanggal.getText().toString()));

        } catch (Exception e) {
            return new SimpleDateFormat(
                    "yyyy-MM-dd", Locale.getDefault()
            ).format(Calendar.getInstance().getTime());
        }
    }

    private int ambilJumlahInput() {
        try {
            return Integer.parseInt(
                    etJumlahInput.getText().toString().trim()
            );
        } catch (Exception e) {
            return 0;
        }
    }

    private void tampilkanOutput() {
        daftarOutput.clear();

        Cursor cursor = db.tampilkan_tmp_konversi_item();

        if (cursor != null) {
            while (cursor.moveToNext()) {
                HashMap<String, String> item = new HashMap<>();

                item.put("id", cursor.getString(0));
                item.put("kd_barang", cursor.getString(1));
                item.put("barcode", cursor.getString(2));
                item.put("nm_barang", cursor.getString(3));
                item.put("satuan", cursor.getString(4));
                item.put("jumlah", cursor.getString(5));

                daftarOutput.add(item);
            }

            cursor.close();
        }

        adapter.notifyDataSetChanged();
        hitungRingkasan();
    }

    private int hitungTotalOutput() {
        int total = 0;

        for (HashMap<String, String> item : daftarOutput) {
            try {
                total += Integer.parseInt(item.get("jumlah"));
            } catch (Exception ignored) {}
        }

        return total;
    }

    private void hitungRingkasan() {
        int input = ambilJumlahInput();
        int output = hitungTotalOutput();
        int sisa = input - output;

        tvTotalInput.setText("Total input : " + input + " butir");
        tvTotalOutput.setText("Total output : " + output + " butir");
        tvSisa.setText("Sisa : " + sisa + " butir");

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            tvSisa.setTextColor(
                    sisa < 0
                            ? getColor(android.R.color.holo_red_dark)
                            : getColor(android.R.color.holo_green_dark)
            );
        }
    }

    private void simpanDraft() {
        if (kdBarangAsal.isEmpty()) {
            Toast.makeText(this, "Pilih barang asal terlebih dahulu",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        int input = ambilJumlahInput();
        int output = hitungTotalOutput();

        if (input <= 0) {
            etJumlahInput.setError("Jumlah input harus lebih dari 0");
            etJumlahInput.requestFocus();
            return;
        }

        if (daftarOutput.isEmpty()) {
            Toast.makeText(this, "Tambahkan hasil sortir terlebih dahulu",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        if (output > input) {
            Toast.makeText(this,
                    "Total hasil sortir tidak boleh melebihi jumlah input",
                    Toast.LENGTH_LONG).show();
            return;
        }

        simpanHeaderLokal();

        Toast.makeText(this,
                "Draft konversi berhasil disimpan secara lokal. Berikutnya kita hubungkan ke API.",
                Toast.LENGTH_LONG).show();
    }

    private void editJumlah(HashMap<String, String> item) {
        EditText input = new EditText(this);
        input.setInputType(InputType.TYPE_CLASS_NUMBER);
        input.setText(item.get("jumlah"));
        input.setSelection(input.getText().length());

        new MaterialAlertDialogBuilder(this)
                .setTitle("Jumlah " + item.get("nm_barang"))
                .setView(input)
                .setNegativeButton("Batal", null)
                .setPositiveButton("Simpan", (dialog, which) -> {
                    try {
                        int jumlah = Integer.parseInt(
                                input.getText().toString().trim()
                        );

                        if (jumlah <= 0) {
                            Toast.makeText(this, "Jumlah harus lebih dari 0",
                                    Toast.LENGTH_SHORT).show();
                            return;
                        }

                        int id = Integer.parseInt(item.get("id"));

                        if (db.update_tmp_konversi_item(id, jumlah)) {
                            tampilkanOutput();
                        }

                    } catch (Exception e) {
                        Toast.makeText(this, "Jumlah tidak valid",
                                Toast.LENGTH_SHORT).show();
                    }
                })
                .show();
    }

    private void hapusOutput(HashMap<String, String> item) {
        new MaterialAlertDialogBuilder(this)
                .setTitle("Hapus Barang")
                .setMessage("Hapus " + item.get("nm_barang") + "?")
                .setNegativeButton("Batal", null)
                .setPositiveButton("Hapus", (dialog, which) -> {
                    int id = Integer.parseInt(item.get("id"));

                    if (db.hapus_tmp_konversi_item(id)) {
                        tampilkanOutput();
                    }
                })
                .show();
    }

    private class OutputAdapter
            extends RecyclerView.Adapter<OutputAdapter.ViewHolder> {

        @Override
        public ViewHolder onCreateViewHolder(
                android.view.ViewGroup parent, int viewType
        ) {
            View view = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_output_konversi, parent, false);

            return new ViewHolder(view);
        }

        @Override
        public void onBindViewHolder(ViewHolder holder, int position) {
            HashMap<String, String> item = daftarOutput.get(position);

            holder.tvNama.setText(item.get("nm_barang"));
            holder.tvJumlah.setText(
                    item.get("jumlah") + " " + item.get("satuan")
            );

            holder.tvEdit.setOnClickListener(v -> editJumlah(item));
            holder.tvHapus.setOnClickListener(v -> hapusOutput(item));
        }

        @Override
        public int getItemCount() {
            return daftarOutput.size();
        }

        class ViewHolder extends RecyclerView.ViewHolder {
            TextView tvNama, tvJumlah, tvEdit, tvHapus;

            ViewHolder(View itemView) {
                super(itemView);

                tvNama = itemView.findViewById(R.id.tvNamaOutput);
                tvJumlah = itemView.findViewById(R.id.tvJumlahOutput);
                tvEdit = itemView.findViewById(R.id.tvEditOutput);
                tvHapus = itemView.findViewById(R.id.tvHapusOutput);
            }
        }
    }

    private void tampilkanDialogSimpan() {

        new MaterialAlertDialogBuilder(this)
                .setTitle("Simpan Konversi")
                .setMessage("Apakah Anda yakin ingin menyimpan konversi stok ini?")
                .setNegativeButton("Batal", null)
                .setPositiveButton("Simpan", (dialog, which) -> {
                    submitKonversi();
                })
                .show();
    }

    private void submitKonversi() {

        if (sedangMenyimpan) return;

        if (kdBarangAsal == null || kdBarangAsal.trim().isEmpty()) {
            Toast.makeText(this, "Pilih barang asal terlebih dahulu", Toast.LENGTH_SHORT).show();
            return;
        }

        String jumlahInputText = etJumlahInput.getText().toString().trim();

        if (jumlahInputText.isEmpty()) {
            etJumlahInput.setError("Jumlah input wajib diisi");
            return;
        }

        int jumlahInput;

        try {
            jumlahInput = Integer.parseInt(jumlahInputText);
        } catch (NumberFormatException e) {
            etJumlahInput.setError("Jumlah input tidak valid");
            return;
        }

        if (jumlahInput <= 0) {
            etJumlahInput.setError("Jumlah input harus lebih dari 0");
            return;
        }

        Cursor cursor = db.tampilkan_tmp_konversi_item();

        List<KonversiStokItemRequestJson> items = new ArrayList<>();

        try {

            if (!cursor.moveToFirst()) {
                Toast.makeText(this, "Tambahkan minimal satu barang output", Toast.LENGTH_SHORT).show();
                return;
            }

            do {

                String kdBarang = cursor.getString(
                        cursor.getColumnIndexOrThrow("kd_barang")
                );

                String namaBarang = cursor.getString(
                        cursor.getColumnIndexOrThrow("nm_barang")
                );

                String satuan = cursor.getString(
                        cursor.getColumnIndexOrThrow("satuan")
                );

                int jumlah = cursor.getInt(
                        cursor.getColumnIndexOrThrow("jumlah")
                );

                if (jumlah <= 0) {
                    Toast.makeText(this, "Jumlah output tidak valid", Toast.LENGTH_SHORT).show();
                    return;
                }

                items.add(new KonversiStokItemRequestJson(
                        kdBarang,
                        namaBarang,
                        satuan,
                        jumlah
                ));

            } while (cursor.moveToNext());

        } finally {
            cursor.close();
        }

        int totalOutput = 0;

        for (KonversiStokItemRequestJson item : items) {
            totalOutput += item.getJumlah();
        }

        if (totalOutput > jumlahInput) {
            Toast.makeText(
                    this,
                    "Total output tidak boleh melebihi jumlah input",
                    Toast.LENGTH_LONG
            ).show();
            return;
        }

        HashMap<String, String> user = session.getSessionData();
        String userkode = user.get(session.ID);

        if (userkode == null || userkode.trim().isEmpty()) {
            Toast.makeText(this, "Data user tidak ditemukan. Silakan login kembali.", Toast.LENGTH_LONG).show();
            return;
        }

        KonversiStokSimpanRequestJson param =
                new KonversiStokSimpanRequestJson();

        param.setKd_user(userkode);
        param.setTanggal(konversiTanggalKeDatabase());
        param.setKeterangan(etKeterangan.getText().toString().trim());
        param.setKd_barang_asal(kdBarangAsal);
        param.setJumlah_input(jumlahInput);
        param.setItems(items);

        sedangMenyimpan = true;
        btnSimpanKonversi.setEnabled(false);

        api.konversi_stok_simpan(param).enqueue(
                new Callback<KonversiStokSimpanResponseJson>() {

                    @Override
                    public void onResponse(
                            Call<KonversiStokSimpanResponseJson> call,
                            Response<KonversiStokSimpanResponseJson> response
                    ) {

                        sedangMenyimpan = false;
                        btnSimpanKonversi.setEnabled(true);

                        if (response.isSuccessful()
                                && response.body() != null) {

                            KonversiStokSimpanResponseJson hasil = response.body();

                            if ("00".equalsIgnoreCase(hasil.getResultcode())) {

                                db.clear_tmp_konversi();

                                Toast.makeText(
                                        KonversiStokTambahActivity.this,
                                        hasil.getMessage(),
                                        Toast.LENGTH_LONG
                                ).show();

                                setResult(RESULT_OK);
                                finish();

                            } else {

                                Toast.makeText(
                                        KonversiStokTambahActivity.this,
                                        hasil.getMessage() != null
                                                ? hasil.getMessage()
                                                : "Gagal menyimpan konversi",
                                        Toast.LENGTH_LONG
                                ).show();
                            }

                        } else {

                            Toast.makeText(
                                    KonversiStokTambahActivity.this,
                                    "Gagal menghubungi server. HTTP " + response.code(),
                                    Toast.LENGTH_LONG
                            ).show();
                        }
                    }

                    @Override
                    public void onFailure(
                            Call<KonversiStokSimpanResponseJson> call,
                            Throwable t
                    ) {

                        sedangMenyimpan = false;
                        btnSimpanKonversi.setEnabled(true);

                        Toast.makeText(
                                KonversiStokTambahActivity.this,
                                "System error: " + t.getLocalizedMessage(),
                                Toast.LENGTH_LONG
                        ).show();
                    }
                });
    }

}
