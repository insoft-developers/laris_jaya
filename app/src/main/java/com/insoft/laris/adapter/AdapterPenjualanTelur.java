package com.insoft.laris.adapter;

import android.content.Context;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.insoft.laris.model.Produk;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class AdapterPenjualanTelur
        extends RecyclerView.Adapter<AdapterPenjualanTelur.ViewHolder> {

    public interface OnTotalChangeListener {
        void onTotalChanged(int totalQty, long totalHarga);
    }

    public static class ItemDipilih {
        public Produk produk;
        public int jumlah;
        public int harga;

        public ItemDipilih(Produk produk, int jumlah, int harga) {
            this.produk = produk;
            this.jumlah = jumlah;
            this.harga = harga;
        }
    }

    private final Context context;
    private final List<Produk> produkList;
    private final String grupPelanggan;
    private final OnTotalChangeListener listener;
    private final int[] jumlahList;

    public AdapterPenjualanTelur(
            Context context,
            List<Produk> produkList,
            String grupPelanggan,
            OnTotalChangeListener listener
    ) {
        this.context = context;
        this.produkList = produkList;
        this.grupPelanggan = grupPelanggan;
        this.listener = listener;
        this.jumlahList = new int[produkList.size()];
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView nama, harga, subtotal;
        EditText jumlah;

        TextWatcher watcher;

        ViewHolder(View itemView) {
            super(itemView);
            nama = itemView.findViewWithTag("nama");
            harga = itemView.findViewWithTag("harga");
            subtotal = itemView.findViewWithTag("subtotal");
            jumlah = itemView.findViewWithTag("jumlah");
        }
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LinearLayout root = new LinearLayout(context);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(10, 10, 10, 10);
        root.setBackgroundColor(0xFFFFFFFF);

        TextView nama = new TextView(context);
        nama.setTag("nama");
        nama.setTextColor(0xFF222222);
        nama.setTextSize(14);
        nama.setTypeface(null, android.graphics.Typeface.BOLD);

        TextView harga = new TextView(context);
        harga.setTag("harga");
        harga.setTextColor(0xFF666666);
        harga.setTextSize(12);

        LinearLayout baris = new LinearLayout(context);
        baris.setOrientation(LinearLayout.HORIZONTAL);
        baris.setGravity(Gravity.CENTER_VERTICAL);

        EditText jumlah = new EditText(context);
        jumlah.setTag("jumlah");
        jumlah.setHint("Jumlah");
        jumlah.setText("0");
        jumlah.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        jumlah.setSelectAllOnFocus(true);
        jumlah.setPadding(12, 4, 12, 4);
        jumlah.setGravity(Gravity.CENTER);
        jumlah.setBackgroundResource(com.insoft.laris.R.drawable.button_round_4);

        LinearLayout.LayoutParams jumlahParams =
                new LinearLayout.LayoutParams(90, 42);
        jumlahParams.rightMargin = 12;
        baris.addView(jumlah, jumlahParams);

        TextView subtotal = new TextView(context);
        subtotal.setTag("subtotal");
        subtotal.setTextColor(0xFF111111);
        subtotal.setTextSize(13);
        subtotal.setTypeface(null, android.graphics.Typeface.BOLD);
        baris.addView(subtotal, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1
        ));

        root.addView(nama);
        root.addView(harga);
        root.addView(baris);

        View divider = new View(context);
        divider.setBackgroundColor(0xFFEEEEEE);
        LinearLayout.LayoutParams dividerParams =
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, 1
                );
        dividerParams.topMargin = 8;
        root.addView(divider, dividerParams);

        return new ViewHolder(root);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Produk produk = produkList.get(position);

        if (holder.watcher != null) {
            holder.jumlah.removeTextChangedListener(holder.watcher);
        }

        holder.nama.setText(produk.getNm_barang());
        holder.harga.setText("Harga: " +
                formatRupiah(hitungHarga(produk, 1)) +
                " / " + produk.getSatuan());

        holder.jumlah.setText(String.valueOf(jumlahList[position]));

        hitungSubtotal(holder, produk, jumlahList[position]);

        holder.watcher = new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start,
                                          int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start,
                                      int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                int pos = holder.getAdapterPosition();

                if (pos == RecyclerView.NO_POSITION) return;

                int jumlah = 0;
                try {
                    jumlah = Integer.parseInt(s.toString());
                } catch (Exception ignored) {
                }

                jumlahList[pos] = Math.max(0, jumlah);

                hitungSubtotal(holder, produkList.get(pos), jumlahList[pos]);
                hitungTotalKeseluruhan();
            }
        };

        holder.jumlah.addTextChangedListener(holder.watcher);
    }

    private void hitungSubtotal(ViewHolder holder, Produk produk, int jumlah) {
        int harga = jumlah > 0 ? hitungHarga(produk, jumlah) : hitungHarga(produk, 1);
        long subtotal = (long) harga * jumlah;

        holder.subtotal.setText("Subtotal: " + formatRupiah(subtotal));
    }

    public int hitungHarga(Produk produk, int jumlah) {
        int konversi = produk.getKonversi();
        boolean hargaKarton = konversi > 0 && jumlah >= konversi;

        if ("Grosir".equalsIgnoreCase(grupPelanggan)) {
            return hargaKarton
                    ? produk.getDiskon_member()
                    : produk.getHarga_member();
        }

        if ("Freelancer".equalsIgnoreCase(grupPelanggan)) {
            return hargaKarton
                    ? produk.getHarga_karton_freelance()
                    : produk.getHarga_freelance();
        }

        return hargaKarton ? produk.getHj() : produk.getHarga_jual();
    }

    public List<ItemDipilih> getItemsDipilih() {
        List<ItemDipilih> hasil = new ArrayList<>();

        for (int i = 0; i < produkList.size(); i++) {
            int jumlah = jumlahList[i];

            if (jumlah > 0) {
                Produk produk = produkList.get(i);
                hasil.add(new ItemDipilih(
                        produk,
                        jumlah,
                        hitungHarga(produk, jumlah)
                ));
            }
        }

        return hasil;
    }

    private void hitungTotalKeseluruhan() {
        int totalQty = 0;
        long totalHarga = 0;

        for (int i = 0; i < produkList.size(); i++) {
            int jumlah = jumlahList[i];

            if (jumlah > 0) {
                totalQty += jumlah;
                totalHarga += (long) jumlah *
                        hitungHarga(produkList.get(i), jumlah);
            }
        }

        if (listener != null) {
            listener.onTotalChanged(totalQty, totalHarga);
        }
    }

    private String formatRupiah(long nilai) {
        NumberFormat format = NumberFormat.getCurrencyInstance(
                new Locale("id", "ID")
        );
        format.setMaximumFractionDigits(0);
        return format.format(nilai);
    }

    @Override
    public int getItemCount() {
        return produkList.size();
    }
}