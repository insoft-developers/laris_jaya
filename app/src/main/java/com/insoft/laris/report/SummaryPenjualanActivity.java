package com.insoft.laris.report;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.card.MaterialCardView;
import com.insoft.laris.R;
import com.insoft.laris.report.summary.DashboardLaporanPenjualanActivity;
import com.insoft.laris.report.summary.PenjualanPerCabangActivity;
import com.insoft.laris.report.summary.PenjualanPerItemActivity;
import com.insoft.laris.report.summary.PerbandinganCabangActivity;

public class SummaryPenjualanActivity extends AppCompatActivity {

    private MaterialCardView btnDashboardPenjualan;
    private MaterialCardView btnPenjualanPerCabang;
    private MaterialCardView btnPenjualanPerItem;
    private MaterialCardView btnPerbandinganCabang;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_summary_penjualan);

        initView();
        initClick();
    }

    private void initView() {
        btnDashboardPenjualan = findViewById(R.id.btn_dashboard_penjualan);
        btnPenjualanPerCabang = findViewById(R.id.btn_penjualan_per_cabang);
        btnPenjualanPerItem = findViewById(R.id.btn_penjualan_per_item);
        btnPerbandinganCabang = findViewById(R.id.btn_perbandingan_cabang);


    }

    private void initClick() {

        btnDashboardPenjualan.setOnClickListener(v ->
                startActivity(new Intent(
                        SummaryPenjualanActivity.this,
                        DashboardLaporanPenjualanActivity.class
                ))
        );


        btnPenjualanPerCabang.setOnClickListener(v -> {
            startActivity(new Intent(
                    SummaryPenjualanActivity.this,
                    PenjualanPerCabangActivity.class
            ));
        });

        btnPenjualanPerItem.setOnClickListener(v -> {
            startActivity(new Intent(
                    SummaryPenjualanActivity.this,
                    PenjualanPerItemActivity.class
            ));
        });

        btnPerbandinganCabang.setOnClickListener(v -> {
            startActivity(new Intent(
                    SummaryPenjualanActivity.this,
                    PerbandinganCabangActivity.class
            ));
        });
    }

    private void tampilPesan(String menu) {
        Toast.makeText(
                this,
                menu + " akan dibuka",
                Toast.LENGTH_SHORT
        ).show();
    }
}
