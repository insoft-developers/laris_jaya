package com.insoft.laris.admin.konversi;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.insoft.laris.R;

import java.util.List;
import java.util.Locale;

public class KonversiStokAdapter
        extends RecyclerView.Adapter<KonversiStokAdapter.ViewHolder> {

    private final List<KonversiStok> data;
    private final OnItemClickListener listener;

    public interface OnItemClickListener {
        void onItemClick(KonversiStok item);
    }

    public KonversiStokAdapter(
            List<KonversiStok> data,
            OnItemClickListener listener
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
                .inflate(R.layout.item_konversi_stok, parent, false);

        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(
            @NonNull ViewHolder holder,
            int position
    ) {
        KonversiStok item = data.get(position);

        holder.tvNota.setText(item.getNota());
        holder.tvTanggal.setText(item.getTanggal());

        String keterangan = item.getKeterangan();

        holder.tvKeterangan.setText(
                keterangan == null || keterangan.trim().isEmpty()
                        ? "Tanpa keterangan"
                        : keterangan
        );

        holder.tvInput.setText(formatJumlah(item.getTotal_input()));
        holder.tvOutput.setText(formatJumlah(item.getTotal_output()));
        holder.tvSisa.setText(formatJumlah(item.getTotal_sisa()));

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onItemClick(item);
            }
        });
    }

    private String formatJumlah(String nilai) {
        try {
            double jumlah = Double.parseDouble(
                    nilai == null ? "0" : nilai
            );

            return String.format(
                    Locale.getDefault(),
                    "%,.0f butir",
                    jumlah
            );
        } catch (Exception e) {
            return "0 butir";
        }
    }

    @Override
    public int getItemCount() {
        return data == null ? 0 : data.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {

        TextView tvNota;
        TextView tvTanggal;
        TextView tvKeterangan;
        TextView tvInput;
        TextView tvOutput;
        TextView tvSisa;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);

            tvNota = itemView.findViewById(R.id.tvNota);
            tvTanggal = itemView.findViewById(R.id.tvTanggal);
            tvKeterangan = itemView.findViewById(R.id.tvKeterangan);
            tvInput = itemView.findViewById(R.id.tvInput);
            tvOutput = itemView.findViewById(R.id.tvOutput);
            tvSisa = itemView.findViewById(R.id.tvSisa);
        }
    }
}
