package com.insoft.laris.admin.penjualan;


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

public class PenjualanTelurAdapter
        extends RecyclerView.Adapter<PenjualanTelurAdapter.ViewHolder> {

    public interface Listener {
        void onKlik(PenjualanTelur item);
        void onHapus(PenjualanTelur item);
    }

    private final List<PenjualanTelur> data;
    private final Listener listener;

    public PenjualanTelurAdapter(
            List<PenjualanTelur> data,
            Listener listener
    ) {
        this.data = data;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent,
            int viewType
    ) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_penjualan_telur, parent, false);

        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(
            @NonNull ViewHolder holder,
            int position
    ) {
        PenjualanTelur item = data.get(position);

        holder.tvNota.setText(item.getNota());
        holder.tvTanggal.setText(item.getTanggal());
        holder.tvTotal.setText(formatRupiah(item.getBelanja()));

        holder.itemView.setOnClickListener(v ->
                listener.onKlik(item)
        );

        holder.itemView.setOnLongClickListener(v -> {
            listener.onHapus(item);
            return true;
        });
    }

    @Override
    public int getItemCount() {
        return data == null ? 0 : data.size();
    }

    private String formatRupiah(long nilai) {
        return "Rp " + NumberFormat.getNumberInstance(
                new Locale("id", "ID")
        ).format(nilai);
    }

    static class ViewHolder extends RecyclerView.ViewHolder {

        TextView tvNota, tvTanggal, tvTotal;

        ViewHolder(@NonNull View itemView) {
            super(itemView);

            tvNota = itemView.findViewById(R.id.tvNotaTelur);
            tvTanggal = itemView.findViewById(R.id.tvTanggalTelur);
            tvTotal = itemView.findViewById(R.id.tvTotalTelur);
        }
    }
}

