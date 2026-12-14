package com.insoft.laris.admin.konversi.detail;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.insoft.laris.R;

import java.util.List;
import java.util.Locale;

public class KonversiStokDetailAdapter
        extends RecyclerView.Adapter<KonversiStokDetailAdapter.ViewHolder> {

    private final List<KonversiStokDetailItem> data;

    public KonversiStokDetailAdapter(
            List<KonversiStokDetailItem> data
    ) {
        this.data = data;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent,
            int viewType
    ) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_konversi_stok_detail, parent, false);

        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(
            @NonNull ViewHolder holder,
            int position
    ) {
        KonversiStokDetailItem item = data.get(position);

        holder.tvNamaBarang.setText(item.getNm_barang());
        holder.tvKodeBarang.setText(item.getKd_barang());

        String jumlah = "0";

        try {
            jumlah = String.format(
                    Locale.getDefault(),
                    "%,.0f",
                    Double.parseDouble(item.getJumlah())
            );
        } catch (Exception ignored) {}

        holder.tvJumlah.setText(
                jumlah + " " + item.getSatuan()
        );
    }

    @Override
    public int getItemCount() {
        return data == null ? 0 : data.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {

        TextView tvNamaBarang;
        TextView tvKodeBarang;
        TextView tvJumlah;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);

            tvNamaBarang = itemView.findViewById(R.id.tvNamaBarang);
            tvKodeBarang = itemView.findViewById(R.id.tvKodeBarang);
            tvJumlah = itemView.findViewById(R.id.tvJumlah);
        }
    }
}
