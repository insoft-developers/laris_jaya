package com.insoft.laris.admin.transfer;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.insoft.laris.R;

import java.util.List;

public class TransferStokAdapter
        extends RecyclerView.Adapter<TransferStokAdapter.ViewHolder> {

    private final Context context;
    private final List<TransferStok> transferList;
    private final TransferStokInterface listener;

    public TransferStokAdapter(
            Context context,
            List<TransferStok> transferList,
            TransferStokInterface listener
    ) {
        this.context = context;
        this.transferList = transferList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent,
            int viewType
    ) {
        View view = LayoutInflater.from(context)
                .inflate(R.layout.item_transfer_stok, parent, false);

        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(
            @NonNull ViewHolder holder,
            int position
    ) {
        TransferStok item = transferList.get(position);

        holder.tvNoTransfer.setText(item.getNo_transfer());
        holder.tvTanggal.setText(item.getTanggal());
        holder.tvCabangAsal.setText(item.getNama_asal());
        holder.tvCabangTujuan.setText(item.getNama_tujuan());
        holder.tvPengguna.setText(item.getNama_user());

        String keterangan = item.getKeterangan();

        if (keterangan == null || keterangan.trim().isEmpty()) {
            holder.tvKeterangan.setVisibility(View.GONE);
        } else {
            holder.tvKeterangan.setVisibility(View.VISIBLE);
            holder.tvKeterangan.setText(keterangan);
        }

        holder.btnDetail.setOnClickListener(view -> {
            int pos = holder.getAdapterPosition();

            if (pos != RecyclerView.NO_POSITION) {
                listener.detail(pos);
            }
        });
    }

    @Override
    public int getItemCount() {
        return transferList == null ? 0 : transferList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {

        MaterialCardView cardTransfer;

        TextView tvNoTransfer;
        TextView tvTanggal;
        TextView tvCabangAsal;
        TextView tvCabangTujuan;
        TextView tvPengguna;
        TextView tvKeterangan;

        MaterialButton btnDetail;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);

            cardTransfer = itemView.findViewById(R.id.cardTransfer);
            tvNoTransfer = itemView.findViewById(R.id.tvNoTransfer);
            tvTanggal = itemView.findViewById(R.id.tvTanggal);
            tvCabangAsal = itemView.findViewById(R.id.tvCabangAsal);
            tvCabangTujuan = itemView.findViewById(R.id.tvCabangTujuan);
            tvPengguna = itemView.findViewById(R.id.tvPengguna);
            tvKeterangan = itemView.findViewById(R.id.tvKeterangan);
            btnDetail = itemView.findViewById(R.id.btnDetail);
        }
    }
}
