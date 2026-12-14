package com.insoft.laris.admin.transfer;

import android.content.Context;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.insoft.laris.model.Produk;

import java.util.List;
import java.util.Locale;

public class TransferBarangAdapter extends RecyclerView.Adapter<TransferBarangAdapter.ViewHolder> {

    public interface OnTambahListener {
        void onTambah(Produk produk, double jumlah);
    }

    private final Context context;
    private final List<Produk> data;
    private final OnTambahListener listener;

    public TransferBarangAdapter(
            Context context,
            List<Produk> data,
            OnTambahListener listener) {
        this.context = context;
        this.data = data;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent, int viewType) {

        LinearLayout root = new LinearLayout(context);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(12), dp(10), dp(12), dp(10));

        TextView nama = new TextView(context);
        nama.setTextSize(14);
        nama.setTextColor(0xFF202124);
        nama.setTypeface(null, android.graphics.Typeface.BOLD);

        TextView kode = new TextView(context);
        kode.setTextSize(11);
        kode.setTextColor(0xFF777777);

        TextView stok = new TextView(context);
        stok.setTextSize(12);
        stok.setTextColor(0xFF1976D2);

        LinearLayout bawah = new LinearLayout(context);
        bawah.setOrientation(LinearLayout.HORIZONTAL);
        bawah.setGravity(Gravity.CENTER_VERTICAL);

        EditText jumlah = new EditText(context);
        jumlah.setHint("Jumlah");
        jumlah.setSingleLine(true);
        jumlah.setInputType(InputType.TYPE_CLASS_NUMBER |
                InputType.TYPE_NUMBER_FLAG_DECIMAL);
        jumlah.setTextSize(13);
        jumlah.setPadding(dp(10), 0, dp(10), 0);

        LinearLayout.LayoutParams inputParams =
                new LinearLayout.LayoutParams(0, dp(42), 1);

        bawah.addView(jumlah, inputParams);

        Button tambah = new Button(context);
        tambah.setText("TAMBAH");
        tambah.setTextSize(11);

        LinearLayout.LayoutParams buttonParams =
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT,
                        dp(42));
        buttonParams.setMargins(dp(8), 0, 0, 0);

        bawah.addView(tambah, buttonParams);

        root.addView(nama);
        root.addView(kode);
        root.addView(stok);
        root.addView(bawah);

        return new ViewHolder(root, nama, kode, stok, jumlah, tambah);
    }

    @Override
    public void onBindViewHolder(
            @NonNull ViewHolder holder, int position) {

        Produk produk = data.get(position);

        holder.nama.setText(produk.getNm_barang());
        holder.kode.setText(produk.getKd_barang());

        double stok = parseAngka(String.valueOf(produk.getStok()));

        holder.stok.setText(
                "Stok tersedia: " +
                        String.format(Locale.getDefault(), "%,.2f", stok)
        );

        holder.jumlah.setText("");

        holder.tambah.setOnClickListener(v -> {
            String teks = holder.jumlah.getText().toString().trim();

            if (teks.isEmpty()) {
                holder.jumlah.setError("Masukkan jumlah");
                return;
            }

            double jumlah = parseAngka(teks);

            if (jumlah <= 0) {
                holder.jumlah.setError("Jumlah harus lebih dari 0");
                return;
            }

            if (jumlah > stok) {
                holder.jumlah.setError("Stok tidak mencukupi");
                return;
            }

            listener.onTambah(produk, jumlah);
            holder.jumlah.setText("");
        });
    }

    private double parseAngka(String nilai) {
        try {
            return Double.parseDouble(nilai.replace(",", "."));
        } catch (Exception e) {
            return 0;
        }
    }

    @Override
    public int getItemCount() {
        return data.size();
    }

    private int dp(int value) {
        return (int) (value *
                context.getResources().getDisplayMetrics().density + 0.5f);
    }

    static class ViewHolder extends RecyclerView.ViewHolder {

        TextView nama, kode, stok;
        EditText jumlah;
        Button tambah;

        ViewHolder(View itemView, TextView nama, TextView kode,
                   TextView stok, EditText jumlah, Button tambah) {
            super(itemView);
            this.nama = nama;
            this.kode = kode;
            this.stok = stok;
            this.jumlah = jumlah;
            this.tambah = tambah;
        }
    }
}
