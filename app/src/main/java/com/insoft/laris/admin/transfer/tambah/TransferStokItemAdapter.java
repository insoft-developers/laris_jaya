package com.insoft.laris.admin.transfer.tambah;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.insoft.laris.R;

import java.util.List;

public class TransferStokItemAdapter extends RecyclerView.Adapter<TransferStokItemAdapter.ViewHolder> {

    public interface Listener {
        void onEdit(TransferStokItem item);
        void onHapus(TransferStokItem item);
    }

    private final List<TransferStokItem> items;
    private final Listener listener;

    public TransferStokItemAdapter(
            List<TransferStokItem> items,
            Listener listener
    ) {
        this.items = items;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent,
            int viewType
    ) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_transfer_stok_tambah, parent, false);

        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(
            @NonNull ViewHolder holder,
            int position
    ) {
        TransferStokItem item = items.get(position);

        holder.tvNamaBarang.setText(item.getNm_barang());
        holder.tvKodeBarang.setText(item.getKd_barang());
        holder.tvJumlah.setText(
                item.getJumlah() + " " + item.getSatuan()
        );

        holder.btnEdit.setOnClickListener(v ->
                listener.onEdit(item)
        );

        holder.btnHapus.setOnClickListener(v ->
                listener.onHapus(item)
        );

        holder.itemView.setOnClickListener(v ->
                listener.onEdit(item)
        );
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {

        TextView tvNamaBarang, tvKodeBarang, tvJumlah;
        ImageButton btnEdit, btnHapus;

        ViewHolder(@NonNull View itemView) {
            super(itemView);

            tvNamaBarang = itemView.findViewById(R.id.tvNamaBarang);
            tvKodeBarang = itemView.findViewById(R.id.tvKodeBarang);
            tvJumlah = itemView.findViewById(R.id.tvJumlah);
            btnEdit = itemView.findViewById(R.id.btnEdit);
            btnHapus = itemView.findViewById(R.id.btnHapus);
        }
    }
}