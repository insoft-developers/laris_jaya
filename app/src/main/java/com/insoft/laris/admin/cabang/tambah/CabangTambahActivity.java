package com.insoft.laris.admin.cabang.tambah;

import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

import com.insoft.laris.R;
import com.insoft.laris.admin.cabang.tambah.CabangTambahRequestJson;
import com.insoft.laris.admin.cabang.tambah.CabangTambahResponseJson;
import com.insoft.laris.utils.RegisterAPI;
import com.insoft.laris.utils.UtilsAPI;

// Tambahkan import RegisterAPI dan UtilsAPI sesuai package
// yang digunakan pada SupplierTambahActivity.

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class CabangTambahActivity extends AppCompatActivity {

    private TextInputEditText etNamaCabang, etAlamatCabang;
    private MaterialButton btnSimpanCabang, btnBatalCabang;
    private TextView tvJudulCabang;

    private RegisterAPI api;

    private String method = "add";
    private int id = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cabang_tambah);

        etNamaCabang = findViewById(R.id.etNamaCabang);
        etAlamatCabang = findViewById(R.id.etAlamatCabang);
        btnSimpanCabang = findViewById(R.id.btnSimpanCabang);
        btnBatalCabang = findViewById(R.id.btnBatalCabang);
        tvJudulCabang = findViewById(R.id.tvJudulCabang);

        api = UtilsAPI.getApiService();

        method = getIntent().getStringExtra("METHOD");

        if (method == null) {
            method = "add";
        }

        if (method.equals("edit")) {
            id = getIntent().getIntExtra("id", 0);

            etNamaCabang.setText(
                    getIntent().getStringExtra("nama")
            );

            etAlamatCabang.setText(
                    getIntent().getStringExtra("alamat")
            );

            tvJudulCabang.setText("Edit Cabang");
            btnSimpanCabang.setText("Update");
        } else {
            tvJudulCabang.setText("Tambah Cabang");
            btnSimpanCabang.setText("Simpan");
        }

        btnSimpanCabang.setOnClickListener(v -> simpanCabang());

        btnBatalCabang.setOnClickListener(v -> finish());
    }

    private void simpanCabang() {

        String nama = etNamaCabang.getText() == null
                ? ""
                : etNamaCabang.getText().toString().trim();

        String alamat = etAlamatCabang.getText() == null
                ? ""
                : etAlamatCabang.getText().toString().trim();

        if (nama.isEmpty()) {
            etNamaCabang.setError("Nama cabang wajib diisi");
            etNamaCabang.requestFocus();
            return;
        }

        CabangTambahRequestJson param =
                new CabangTambahRequestJson();

        param.setNama(nama);
        param.setAlamat(alamat);

        if (method.equals("edit")) {
            param.setId(id);
        }

        btnSimpanCabang.setEnabled(false);
        btnSimpanCabang.setText("Menyimpan...");

        Call<CabangTambahResponseJson> call;

        if (method.equals("edit")) {
            call = api.cabang_update(param);
        } else {
            call = api.cabang_tambah(param);
        }

        call.enqueue(new Callback<CabangTambahResponseJson>() {

            @Override
            public void onResponse(
                    Call<CabangTambahResponseJson> call,
                    Response<CabangTambahResponseJson> response) {

                btnSimpanCabang.setEnabled(true);

                btnSimpanCabang.setText(
                        method.equals("edit") ? "Update" : "Simpan"
                );

                if (response.isSuccessful() && response.body() != null) {

                    CabangTambahResponseJson result = response.body();

                    if ("00".equals(result.getResultcode())) {

                        Toast.makeText(
                                CabangTambahActivity.this,
                                result.getMessage() != null
                                        ? result.getMessage()
                                        : "Data cabang berhasil disimpan",
                                Toast.LENGTH_SHORT
                        ).show();

                        setResult(RESULT_OK);
                        finish();

                    } else {

                        Toast.makeText(
                                CabangTambahActivity.this,
                                result.getMessage() != null
                                        ? result.getMessage()
                                        : "Gagal menyimpan data cabang",
                                Toast.LENGTH_LONG
                        ).show();
                    }

                } else {

                    Toast.makeText(
                            CabangTambahActivity.this,
                            "Gagal menghubungi server",
                            Toast.LENGTH_LONG
                    ).show();
                }
            }

            @Override
            public void onFailure(
                    Call<CabangTambahResponseJson> call,
                    Throwable t) {

                btnSimpanCabang.setEnabled(true);

                btnSimpanCabang.setText(
                        method.equals("edit") ? "Update" : "Simpan"
                );

                Toast.makeText(
                        CabangTambahActivity.this,
                        "Koneksi gagal: " + t.getMessage(),
                        Toast.LENGTH_LONG
                ).show();
            }
        });
    }
}
