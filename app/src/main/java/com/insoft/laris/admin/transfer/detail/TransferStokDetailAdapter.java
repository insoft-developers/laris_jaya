package com.insoft.laris.admin.transfer.detail;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.insoft.laris.R;

import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

public class TransferStokDetailAdapter
        extends RecyclerView.Adapter<TransferStokDetailAdapter.ViewHolder> {

    private final List<TransferStokDetailResponse.Item> itemList;

    public TransferStokDetailAdapter(
            List<TransferStokDetailResponse.Item> itemList) {
        this.itemList = itemList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent, int viewType) {

        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_transfer_stok_detail, parent, false);

        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(
            @NonNull ViewHolder holder, int position) {

        TransferStokDetailResponse.Item item = itemList.get(position);

        double jumlah = parseAngka(item.getJumlah());
        double harga = parseAngka(item.getHargaJual());
        double subtotal = jumlah * harga;

        holder.tvNomor.setText(String.valueOf(position + 1));
        holder.tvNamaBarang.setText(nilai(item.getNmBarang()));
        holder.tvKodeBarang.setText(nilai(item.getKdBarang()));

        holder.tvJumlah.setText(formatJumlah(jumlah));
        holder.tvHarga.setText("@ " + rupiah((long) harga));
        holder.tvSubtotal.setText(rupiah((long) subtotal));
    }

    private double parseAngka(String value) {
        if (value == null || value.trim().isEmpty()) {
            return 0;
        }

        try {
            return Double.parseDouble(value.replace(",", "."));
        } catch (Exception e) {
            return 0;
        }
    }

    private String nilai(String value) {
        return value == null || value.trim().isEmpty() ? "-" : value;
    }

    private String formatAngka(long angka) {
        return NumberFormat.getNumberInstance(new Locale("id", "ID"))
                .format(angka);
    }

    private String rupiah(long angka) {
        return "Rp " + formatAngka(angka);
    }

    @Override
    public int getItemCount() {
        return itemList != null ? itemList.size() : 0;
    }

    static class ViewHolder extends RecyclerView.ViewHolder {

        TextView tvNomor, tvNamaBarang, tvKodeBarang;
        TextView tvJumlah, tvHarga, tvSubtotal;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);

            tvNomor = itemView.findViewById(R.id.tvNomor);
            tvNamaBarang = itemView.findViewById(R.id.tvNamaBarang);
            tvKodeBarang = itemView.findViewById(R.id.tvKodeBarang);
            tvJumlah = itemView.findViewById(R.id.tvJumlah);
            tvHarga = itemView.findViewById(R.id.tvHarga);
            tvSubtotal = itemView.findViewById(R.id.tvSubtotal);
        }
    }
    private String formatJumlah(double angka) {
        if (angka == Math.floor(angka)) {
            return NumberFormat.getNumberInstance(new Locale("id", "ID"))
                    .format((long) angka);
        }

        return NumberFormat.getNumberInstance(new Locale("id", "ID"))
                .format(angka);
    }

}