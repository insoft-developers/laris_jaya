package com.insoft.laris.admin.cabang;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.insoft.laris.R;

import java.util.List;
import java.util.Locale;

public class CabangItem extends RecyclerView.Adapter<CabangItem.ViewHolder> {

    private final Context context;
    private final List<Cabang> cabangList;
    private final CabangInterface cabangInterface;

    public CabangItem(
            Context context,
            List<Cabang> cabangList,
            CabangInterface cabangInterface
    ) {
        this.context = context;
        this.cabangList = cabangList;
        this.cabangInterface = cabangInterface;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent,
            int viewType
    ) {
        View view = LayoutInflater.from(context)
                .inflate(R.layout.item_cabang, parent, false);

        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(
            @NonNull ViewHolder holder,
            int position
    ) {

        Cabang cabang = cabangList.get(position);

        holder.tvNamaCabang.setText(cabang.getNama());

        holder.tvIdCabang.setText(
                "ID: " + cabang.getId()
        );

        holder.tvAlamatCabang.setText(
                cabang.getAlamat() == null ||
                        cabang.getAlamat().trim().isEmpty()
                        ? "-"
                        : cabang.getAlamat()
        );

        holder.tvInisialCabang.setText(
                buatInisial(cabang.getNama())
        );

        holder.btnEditCabang.setOnClickListener(v -> {
            int pos = holder.getAdapterPosition();

            if (pos != RecyclerView.NO_POSITION) {
                cabangInterface.editItem(pos);
            }
        });

        holder.btnHapusCabang.setOnClickListener(v -> {
            int pos = holder.getAdapterPosition();

            if (pos != RecyclerView.NO_POSITION) {
                cabangInterface.hapusItem(pos);
            }
        });
    }

    @Override
    public int getItemCount() {
        return cabangList == null ? 0 : cabangList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {

        TextView tvNamaCabang;
        TextView tvIdCabang;
        TextView tvAlamatCabang;
        TextView tvInisialCabang;

        MaterialButton btnEditCabang;
        MaterialButton btnHapusCabang;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);

            tvNamaCabang = itemView.findViewById(R.id.tvNamaCabang);
            tvIdCabang = itemView.findViewById(R.id.tvIdCabang);
            tvAlamatCabang = itemView.findViewById(R.id.tvAlamatCabang);
            tvInisialCabang = itemView.findViewById(R.id.tvInisialCabang);

            btnEditCabang = itemView.findViewById(R.id.btnEditCabang);
            btnHapusCabang = itemView.findViewById(R.id.btnHapusCabang);
        }
    }

    private String buatInisial(String nama) {

        if (nama == null || nama.trim().isEmpty()) {
            return "CB";
        }

        String[] kata = nama.trim().split("\\s+");

        if (kata.length == 1) {
            return kata[0]
                    .substring(0, 1)
                    .toUpperCase(Locale.ROOT);
        }

        return (
                kata[0].substring(0, 1) +
                        kata[1].substring(0, 1)
        ).toUpperCase(Locale.ROOT);
    }
}
