package com.insoft.laris.admin.pengguna;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.insoft.laris.R;
import com.insoft.laris.admin.cabang.Cabang;
import com.insoft.laris.admin.cabang.CabangRequestJson;
import com.insoft.laris.admin.cabang.CabangResponseJson;
import com.insoft.laris.json.GeneralResponseJson;
import com.insoft.laris.utils.RegisterAPI;
import com.insoft.laris.utils.UtilsAPI;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class PenggunaAddActivity extends AppCompatActivity {

    private Spinner spnLevel, spnCabang;
    private EditText etUsername, etPassword, etName, etAlamat, etTelepon;
    private Button btnSimpan;
    private RegisterAPI api;
    private ProgressBar loading;

    private ArrayList<Cabang> listCabang = new ArrayList<>();
    private boolean cabangLoaded = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_pengguna);

        spnLevel = findViewById(R.id.spn_level);
        spnCabang = findViewById(R.id.spn_cabang);

        api = UtilsAPI.getApiService();

        etUsername = findViewById(R.id.et_username);
        etPassword = findViewById(R.id.et_password);
        etName = findViewById(R.id.et_name);
        etAlamat = findViewById(R.id.et_alamat);
        etTelepon = findViewById(R.id.et_telepon);

        btnSimpan = findViewById(R.id.btn_simpan);
        loading = findViewById(R.id.loading);

        spnLevelInit();
        loadCabang();

        btnSimpan.setOnClickListener(view -> {

            if (etUsername.getText().toString().trim().isEmpty()) {
                etUsername.setError("Username tidak boleh kosong");
                etUsername.requestFocus();
                return;
            }

            if (etPassword.getText().toString().isEmpty()) {
                etPassword.setError("Password tidak boleh kosong");
                etPassword.requestFocus();
                return;
            }

            if (etPassword.getText().toString().trim().length() < 6) {
                etPassword.setError("Password minimal 6 karakter");
                etPassword.requestFocus();
                return;
            }

            if (etName.getText().toString().trim().isEmpty()) {
                etName.setError("Nama lengkap tidak boleh kosong");
                etName.requestFocus();
                return;
            }

            if (!cabangLoaded) {
                Toast.makeText(this, "Data cabang masih dimuat", Toast.LENGTH_SHORT).show();
                return;
            }

            if (listCabang.isEmpty()) {
                Toast.makeText(this, "Belum ada data cabang", Toast.LENGTH_SHORT).show();
                return;
            }

            int posisiCabang = spnCabang.getSelectedItemPosition();

            if (posisiCabang < 0 || posisiCabang >= listCabang.size()) {
                Toast.makeText(this, "Silakan pilih cabang", Toast.LENGTH_SHORT).show();
                return;
            }

            Cabang cabang = listCabang.get(posisiCabang);

            submit(
                    etUsername.getText().toString().trim(),
                    etPassword.getText().toString().trim(),
                    spnLevel.getSelectedItem().toString(),
                    etName.getText().toString().trim(),
                    etAlamat.getText().toString().trim(),
                    etTelepon.getText().toString().trim(),
                    cabang.getId()
            );
        });
    }

    private void spnLevelInit() {

        String[] level = {
                "Administrator",
                "Operator"
        };

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                level
        );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spnLevel.setAdapter(adapter);
    }

    private void loadCabang() {

        CabangRequestJson param = new CabangRequestJson();
        param.setCari("");

        api.cabang_list(param).enqueue(new Callback<CabangResponseJson>() {

            @Override
            public void onResponse(
                    Call<CabangResponseJson> call,
                    Response<CabangResponseJson> response) {

                if (response.isSuccessful()
                        && response.body() != null
                        && "00".equals(response.body().getResultcode())) {

                    listCabang.clear();

                    if (response.body().getData() != null) {
                        listCabang.addAll(response.body().getData());
                    }

                    List<String> namaCabang = new ArrayList<>();

                    for (Cabang cabang : listCabang) {
                        namaCabang.add(cabang.getNama());
                    }

                    ArrayAdapter<String> adapter = new ArrayAdapter<>(
                            PenggunaAddActivity.this,
                            android.R.layout.simple_spinner_item,
                            namaCabang
                    );

                    adapter.setDropDownViewResource(
                            android.R.layout.simple_spinner_dropdown_item
                    );

                    spnCabang.setAdapter(adapter);
                    cabangLoaded = true;

                    if (listCabang.isEmpty()) {
                        Toast.makeText(
                                PenggunaAddActivity.this,
                                "Belum ada data cabang",
                                Toast.LENGTH_SHORT
                        ).show();
                    }

                } else {
                    Toast.makeText(
                            PenggunaAddActivity.this,
                            "Gagal mengambil data cabang",
                            Toast.LENGTH_SHORT
                    ).show();
                }
            }

            @Override
            public void onFailure(
                    Call<CabangResponseJson> call,
                    Throwable t) {

                Toast.makeText(
                        PenggunaAddActivity.this,
                        "Gagal mengambil cabang: " + t.getMessage(),
                        Toast.LENGTH_SHORT
                ).show();
            }
        });
    }

    private void submit(
            String username,
            String password,
            String level,
            String name,
            String alamat,
            String telepon,
            int cabangId) {

        loading.setVisibility(View.VISIBLE);
        btnSimpan.setEnabled(false);

        PenggunaRequestJson param = new PenggunaRequestJson();

        param.setNm_pengguna(username);
        param.setPassword(password);
        param.setLevel(level);
        param.setNama(name);
        param.setAlamat(alamat);
        param.setTelepon(telepon);
        param.setCabang_id(cabangId);

        api.tambahPengguna(param).enqueue(new Callback<GeneralResponseJson>() {

            @Override
            public void onResponse(
                    Call<GeneralResponseJson> call,
                    Response<GeneralResponseJson> response) {

                loading.setVisibility(View.GONE);
                btnSimpan.setEnabled(true);

                if (response.isSuccessful() && response.body() != null) {

                    String resultcode = response.body().getResultcode();

                    if ("00".equalsIgnoreCase(resultcode)) {

                        Toast.makeText(
                                PenggunaAddActivity.this,
                                "Pengguna berhasil ditambahkan",
                                Toast.LENGTH_SHORT
                        ).show();

                        Intent intent = new Intent(
                                PenggunaAddActivity.this,
                                PenggunaActivity.class
                        );

                        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                        startActivity(intent);
                        finish();

                    } else {
                        Toast.makeText(
                                PenggunaAddActivity.this,
                                response.body().getMessage(),
                                Toast.LENGTH_SHORT
                        ).show();
                    }

                } else {
                    Toast.makeText(
                            PenggunaAddActivity.this,
                            "Gagal menyimpan pengguna",
                            Toast.LENGTH_SHORT
                    ).show();
                }
            }

            @Override
            public void onFailure(
                    Call<GeneralResponseJson> call,
                    Throwable t) {

                loading.setVisibility(View.GONE);
                btnSimpan.setEnabled(true);

                Toast.makeText(
                        PenggunaAddActivity.this,
                        t.getMessage(),
                        Toast.LENGTH_SHORT
                ).show();
            }
        });
    }
}
