package com.insoft.laris.utils;


import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.net.Uri;

import androidx.core.content.FileProvider;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.text.NumberFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.ArrayList;

public final class ReceiptPenjualanUtils {

    private static final int LEBAR_KARAKTER = 32;
//    private static final int LEBAR_KARAKTER = 48;


    private ReceiptPenjualanUtils() {
    }

    public static String buatTeksStruk(
            SQLiteDatabase database,
            String nota,
            Context context
    ) throws Exception {

        String queryHeader =
                "SELECT p.nota, p.tanggal, p.belanja, p.bayar, p.kembali, " +
                        "c.nm_pelanggan, c.telepon, p.subtotal, p.total_dicount, p.kd_user " +
                        "FROM penjualan p " +
                        "LEFT JOIN master_pelanggan c " +
                        "ON c.kd_pelanggan = p.kd_pelanggan " +
                        "WHERE p.nota = ?";

        String queryDetail =
                "SELECT nm_barang, jumlah, harga, total, subtotal, disk " +
                        "FROM penjualan_item " +
                        "WHERE nota = ?";



        try (
                Cursor cursorHeader = database.rawQuery(
                        queryHeader,
                        new String[]{nota}
                );

                Cursor cursorDetail = database.rawQuery(
                        queryDetail,
                        new String[]{nota}
                )
        ) {
            if (!cursorHeader.moveToFirst()) {
                throw new Exception(
                        "Data transaksi tidak ditemukan"
                );
            }


            MyDatabaseHelper db = new MyDatabaseHelper(context);
            String namaPengguna = db.getNamaPengguna(cursorHeader.getString(9));

            String noNota = aman(cursorHeader.getString(0));
            String tanggal = aman(cursorHeader.getString(1));
            String namaPelanggan = cursorHeader.getString(5);
            String telepon = cursorHeader.getString(6);

            if (namaPelanggan == null
                    || namaPelanggan.trim().isEmpty()) {

                namaPelanggan = "Pelanggan Umum";
            }

            long totalBelanja = cursorHeader.getLong(2);
            long pembayaran = cursorHeader.getLong(3);
            long nilaiKembali = cursorHeader.getLong(4);
            long subtotalTransaksi = cursorHeader.getLong(7);
            long totalDiskon = cursorHeader.getLong(8);

            StringBuilder struk = new StringBuilder();

            /*
             * HEADER STRUK
             */
            struk.append(tengah(Constants.namaToko))
                    .append("\n");
            struk.append(tengah(Constants.alamatToko))
                    .append("\n");
            struk.append(tengah(Constants.hpToko))
                    .append("\n");

            struk.append(tengah("STRUK PENJUALAN"))
                    .append("\n");

            struk.append(garisTebal())
                    .append("\n");

            struk.append("Pelanggan: ")
                    .append(potongNilai(namaPelanggan, 21))
                    .append("\n");

            if (telepon != null && !telepon.trim().isEmpty()) {
                struk.append("Telepon  : ")
                        .append(potongNilai(
                                telepon.trim(),
                                21
                        ))
                        .append("\n");
            }

            struk.append("No. Nota : ")
                    .append(potongNilai(noNota, 21))
                    .append("\n");

            tanggal = formatTanggal(tanggal);

            struk.append("Tanggal  : ")
                    .append(potongNilai(tanggal, 21))
                    .append("\n");

            struk.append("Kasir    : ")
                    .append(potongNilai(namaPengguna.trim(), 21))
                    .append("\n");

            struk.append(garisTebal())
                    .append("\n");

            struk.append("DETAIL BELANJA")
                    .append("\n");

            struk.append(garisTipis())
                    .append("\n");

            /*
             * DETAIL BARANG
             */
            int nomorUrut = 1;

            while (cursorDetail.moveToNext()) {
                String namaBarang =
                        aman(cursorDetail.getString(0));

                long jumlah =
                        cursorDetail.getLong(1);

                long hargaSatuan =
                        cursorDetail.getLong(2);

                long totalProduk =
                        cursorDetail.getLong(3);

                long subtotalProduk =
                        cursorDetail.getLong(4);

                long diskonProduk =
                        cursorDetail.getLong(5);

                if (subtotalProduk <= 0) {
                    subtotalProduk =
                            jumlah * hargaSatuan;
                }

                if (diskonProduk <= 0) {
                    diskonProduk =
                            subtotalProduk - totalProduk;
                }

                if (diskonProduk < 0) {
                    diskonProduk = 0;
                }

                if (totalProduk <= 0) {
                    totalProduk =
                            subtotalProduk - diskonProduk;
                }

                /*
                 * Nama barang dibuat beberapa baris
                 * agar sesuai lebar cetak 32 karakter.
                 */
                struk.append(
                        bungkusTeks(
                                nomorUrut + ". " + namaBarang,
                                LEBAR_KARAKTER
                        )
                ).append("\n");

                String qtyHarga =
                        "  " + jumlah
                                + " x "
                                + formatRupiah(hargaSatuan);

                /*
                 * Subtotal item diletakkan di sebelah kanan
                 * baris jumlah × harga.
                 */
                struk.append(
                        kiriKanan(
                                qtyHarga,
                                formatRupiah(subtotalProduk)
                        )
                ).append("\n");

                /*
                 * Baris Diskon dan Total hanya ditampilkan
                 * apabila item benar-benar memiliki diskon.
                 */
                if (diskonProduk > 0) {

                    struk.append(
                            kiriKanan(
                                    "  Diskon",
                                    "-" + formatRupiah(diskonProduk)
                            )
                    ).append("\n");

                    struk.append(
                            kiriKanan(
                                    "  Total",
                                    formatRupiah(totalProduk)
                            )
                    ).append("\n");
                }

                struk.append(garisTipis())
                        .append("\n");

                nomorUrut++;
            }

            /*
             * RINGKASAN
             */
            struk.append("RINGKASAN PEMBAYARAN")
                    .append("\n");

            struk.append(garisTipis())
                    .append("\n");

            struk.append(
                    kiriKanan(
                            "Subtotal",
                            formatRupiah(subtotalTransaksi)
                    )
            ).append("\n");

            struk.append(
                    kiriKanan(
                            "Total Diskon",
                            "-" + formatRupiah(totalDiskon)
                    )
            ).append("\n");

            struk.append(garisTipis())
                    .append("\n");

            struk.append(
                    kiriKanan(
                            "TOTAL",
                            formatRupiah(totalBelanja)
                    )
            ).append("\n");

            struk.append(
                    kiriKanan(
                            "Pembayaran",
                            formatRupiah(pembayaran)
                    )
            ).append("\n");

            if (totalBelanja > pembayaran) {
                long belumDibayar =
                        nilaiKembali > 0
                                ? nilaiKembali
                                : totalBelanja - pembayaran;

                struk.append(
                        kiriKanan(
                                "Belum Dibayar",
                                formatRupiah(belumDibayar)
                        )
                ).append("\n");

            } else {
                long kembalian =
                        nilaiKembali > 0
                                ? nilaiKembali
                                : pembayaran - totalBelanja;

                struk.append(
                        kiriKanan(
                                "Kembalian",
                                formatRupiah(kembalian)
                        )
                ).append("\n");
            }

            struk.append(garisTebal())
                    .append("\n");

            struk.append(tengah("TERIMA KASIH"))
                    .append("\n");

            struk.append(
                    tengah("TELAH BERBELANJA DI KAMI")
            ).append("\n");

            struk.append(garisTebal())
                    .append("\n\n\n");

            return struk.toString();
        }
    }


    public static Bitmap buatGambarStruk(
            SQLiteDatabase database,
            String nota,
            Context context
    ) throws Exception {

        String teks = buatTeksStruk(
                database,
                nota,
                context
        );

        String[] daftarBaris = teks.split("\n", -1);

        int lebarBitmap = 576;
        int paddingHorizontal = 18;
        int paddingVertical = 22;

        // Ukuran font diperbesar
        int ukuranFont = 28;
        int tinggiBaris = 42;

        int tinggiBitmap =
                paddingVertical * 2
                        + Math.max(daftarBaris.length, 1) * tinggiBaris;

        Bitmap bitmap = Bitmap.createBitmap(
                lebarBitmap,
                tinggiBitmap,
                Bitmap.Config.ARGB_8888
        );

        Canvas canvas = new Canvas(bitmap);
        canvas.drawColor(Color.WHITE);

        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

        paint.setColor(Color.BLACK);
        paint.setTextSize(ukuranFont);
        paint.setTypeface(Typeface.MONOSPACE);
        paint.setSubpixelText(true);
        paint.setHinting(Paint.HINTING_ON);

        float posisiY = paddingVertical + ukuranFont;

        for (String baris : daftarBaris) {

            canvas.drawText(
                    baris,
                    paddingHorizontal,
                    posisiY,
                    paint
            );

            posisiY += tinggiBaris;
        }

        return bitmap;
    }


    public static Uri simpanGambarStruk(
            Context context,
            SQLiteDatabase database,
            String nota
    ) throws Exception {

        File folder = new File(
                context.getCacheDir(),
                "struk_penjualan"
        );

        if (!folder.exists() && !folder.mkdirs()) {
            throw new IOException(
                    "Folder struk gagal dibuat"
            );
        }

        String namaNota =
                nota == null
                        ? String.valueOf(
                        System.currentTimeMillis()
                )
                        : nota.replaceAll(
                        "[^a-zA-Z0-9_-]",
                        ""
                );

        File file = new File(
                folder,
                "struk_penjualan_"
                        + namaNota
                        + ".png"
        );

        Bitmap bitmap = buatGambarStruk(
                database,
                nota,
                context
        );

        try (
                FileOutputStream outputStream =
                        new FileOutputStream(file)
        ) {
            boolean berhasil = bitmap.compress(
                    Bitmap.CompressFormat.PNG,
                    100,
                    outputStream
            );

            if (!berhasil) {
                throw new IOException(
                        "Gambar struk gagal disimpan"
                );
            }

            outputStream.flush();

        } finally {
            bitmap.recycle();
        }

        return FileProvider.getUriForFile(
                context,
                context.getPackageName()
                        + ".fileprovider",
                file
        );
    }


    public static ArrayList<Uri> simpanGambarStrukPerHalaman(
            Context context,
            SQLiteDatabase database,
            String nota
    ) throws Exception {

        final int ITEM_PER_HALAMAN = 15;

        ArrayList<Uri> hasil = new ArrayList<>();
        ArrayList<String> detailItems = new ArrayList<>();

        String queryHeader =
                "SELECT p.nota, p.tanggal, p.belanja, p.bayar, p.kembali, " +
                        "c.nm_pelanggan, c.telepon, p.subtotal, p.total_dicount, p.kd_user " +
                        "FROM penjualan p " +
                        "LEFT JOIN master_pelanggan c ON c.kd_pelanggan = p.kd_pelanggan " +
                        "WHERE p.nota = ?";

        String queryDetail =
                "SELECT nm_barang, jumlah, harga, total, subtotal, disk " +
                        "FROM penjualan_item WHERE nota = ?";

        String header;
        String footer;

        try (
                Cursor cursorHeader = database.rawQuery(
                        queryHeader, new String[]{nota}
                );
                Cursor cursorDetail = database.rawQuery(
                        queryDetail, new String[]{nota}
                )
        ) {

            if (!cursorHeader.moveToFirst()) {
                throw new Exception("Data transaksi tidak ditemukan");
            }

            String namaPelanggan = cursorHeader.getString(5);
            String telepon = cursorHeader.getString(6);

            if (namaPelanggan == null || namaPelanggan.trim().isEmpty()) {
                namaPelanggan = "Pelanggan Umum";
            }

            MyDatabaseHelper dbHelper = new MyDatabaseHelper(context);
            String namaKasir = dbHelper.getNamaPengguna(
                    cursorHeader.getString(9)
            );

            if (namaKasir == null || namaKasir.trim().isEmpty()) {
                namaKasir = "-";
            }

            header =
                    tengah(Constants.namaToko) + "\n" +
                            tengah(Constants.alamatToko) + "\n" +
                            tengah(Constants.hpToko) + "\n" +
                            tengah("STRUK PENJUALAN") + "\n" +
                            garisTebal() + "\n" +
                            "Pelanggan: " + potongNilai(namaPelanggan, 21) + "\n";

            if (telepon != null && !telepon.trim().isEmpty()) {
                header += "Telepon  : " +
                        potongNilai(telepon.trim(), 21) + "\n";
            }

            header +=
                    "No. Nota : " + potongNilai(nota, 21) + "\n" +
                            "Tanggal  : " +
                            potongNilai(formatTanggal(cursorHeader.getString(1)), 21) + "\n" +
                            "Kasir    : " + potongNilai(namaKasir, 21) + "\n" +
                            garisTebal() + "\n" +
                            "DETAIL BELANJA\n" +
                            garisTipis() + "\n";

            while (cursorDetail.moveToNext()) {

                String namaBarang = aman(cursorDetail.getString(0));
                long jumlah = cursorDetail.getLong(1);
                long harga = cursorDetail.getLong(2);
                long total = cursorDetail.getLong(3);
                long subtotal = cursorDetail.getLong(4);
                long diskon = cursorDetail.getLong(5);

                if (subtotal <= 0) {
                    subtotal = jumlah * harga;
                }

                if (diskon <= 0) {
                    diskon = Math.max(0, subtotal - total);
                }

                if (total <= 0) {
                    total = Math.max(0, subtotal - diskon);
                }

                StringBuilder item = new StringBuilder();

                item.append(bungkusTeks(
                        (detailItems.size() + 1) + ". " + namaBarang,
                        LEBAR_KARAKTER
                )).append("\n");

                item.append(kiriKanan(
                        "  " + jumlah + " x " + formatRupiah(harga),
                        formatRupiah(subtotal)
                )).append("\n");

                if (diskon > 0) {
                    item.append(kiriKanan(
                            "  Diskon",
                            "-" + formatRupiah(diskon)
                    )).append("\n");

                    item.append(kiriKanan(
                            "  Total",
                            formatRupiah(total)
                    )).append("\n");
                }

                item.append(garisTipis()).append("\n");

                detailItems.add(item.toString());
            }

            long subtotalTransaksi = cursorHeader.getLong(7);
            long totalDiskon = cursorHeader.getLong(8);
            long totalBelanja = cursorHeader.getLong(2);
            long pembayaran = cursorHeader.getLong(3);
            long kembalian = cursorHeader.getLong(4);

            StringBuilder ringkasan = new StringBuilder();

            ringkasan.append("RINGKASAN PEMBAYARAN\n");
            ringkasan.append(garisTipis()).append("\n");

            ringkasan.append(kiriKanan(
                    "Subtotal",
                    formatRupiah(subtotalTransaksi)
            )).append("\n");

            ringkasan.append(kiriKanan(
                    "Total Diskon",
                    "-" + formatRupiah(totalDiskon)
            )).append("\n");

            ringkasan.append(garisTipis()).append("\n");

            ringkasan.append(kiriKanan(
                    "TOTAL",
                    formatRupiah(totalBelanja)
            )).append("\n");

            ringkasan.append(kiriKanan(
                    "Pembayaran",
                    formatRupiah(pembayaran)
            )).append("\n");

            if (totalBelanja > pembayaran) {
                ringkasan.append(kiriKanan(
                        "Belum Dibayar",
                        formatRupiah(kembalian > 0
                                ? kembalian
                                : totalBelanja - pembayaran)
                )).append("\n");
            } else {
                ringkasan.append(kiriKanan(
                        "Kembalian",
                        formatRupiah(kembalian > 0
                                ? kembalian
                                : pembayaran - totalBelanja)
                )).append("\n");
            }

            ringkasan.append(garisTebal()).append("\n");
            ringkasan.append(tengah("TERIMA KASIH")).append("\n");
            ringkasan.append(tengah("TELAH BERBELANJA DI KAMI")).append("\n");
            ringkasan.append(garisTebal());

            footer = ringkasan.toString();
        }

        int totalHalaman = Math.max(
                1,
                (int) Math.ceil(
                        detailItems.size() / (double) ITEM_PER_HALAMAN
                )
        );

        File folder = new File(
                context.getCacheDir(),
                "struk_penjualan"
        );

        if (!folder.exists() && !folder.mkdirs()) {
            throw new IOException("Folder struk gagal dibuat");
        }

        String namaNota = nota == null
                ? "struk"
                : nota.replaceAll("[^a-zA-Z0-9_-]", "_");

        for (int halaman = 0; halaman < totalHalaman; halaman++) {

            int mulai = halaman * ITEM_PER_HALAMAN;

            int sampai = Math.min(
                    mulai + ITEM_PER_HALAMAN,
                    detailItems.size()
            );

            StringBuilder teks = new StringBuilder();

            teks.append(header);

            teks.append(tengah(
                    "HALAMAN " + (halaman + 1) + "/" + totalHalaman
            )).append("\n");

            teks.append(garisTipis()).append("\n");

            for (int i = mulai; i < sampai; i++) {
                teks.append(detailItems.get(i));
            }

            // Ringkasan hanya di halaman terakhir
            if (halaman == totalHalaman - 1) {
                teks.append(footer);
            }

            Bitmap bitmap = buatGambarHalaman(teks.toString());

            File file = new File(
                    folder,
                    "struk_" + namaNota + "_halaman_" +
                            (halaman + 1) + ".png"
            );

            try (FileOutputStream output = new FileOutputStream(file)) {

                if (!bitmap.compress(
                        Bitmap.CompressFormat.PNG,
                        100,
                        output
                )) {
                    throw new IOException("Gagal menyimpan halaman " + (halaman + 1));
                }

                output.flush();

            } finally {
                bitmap.recycle();
            }

            hasil.add(FileProvider.getUriForFile(
                    context,
                    context.getPackageName() + ".fileprovider",
                    file
            ));
        }

        return hasil;
    }


    private static Bitmap buatGambarHalaman(String teks) {

        String[] baris = teks.split("\n", -1);

        // Samakan ukuran dengan struk biasa: printer thermal 80mm (576px).
        int lebar = 576;
        int padding = 18;
        int ukuranFont = 28;
        int jarakBaris = 42;

        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setColor(Color.BLACK);
        paint.setTextSize(ukuranFont);
        paint.setTypeface(Typeface.MONOSPACE);
        paint.setSubpixelText(true);
        paint.setHinting(Paint.HINTING_ON);

        int tinggi = padding * 2 + baris.length * jarakBaris;

        Bitmap bitmap = Bitmap.createBitmap(
                lebar,
                tinggi,
                Bitmap.Config.ARGB_8888
        );

        Canvas canvas = new Canvas(bitmap);
        canvas.drawColor(Color.WHITE);

        float y = padding + ukuranFont;

        for (String teksBaris : baris) {
            canvas.drawText(teksBaris, padding, y, paint);
            y += jarakBaris;
        }

        return bitmap;
    }


    public static String formatRupiah(long nilai) {
        NumberFormat formatter =
                NumberFormat.getNumberInstance(
                        new Locale("id", "ID")
                );

        formatter.setMaximumFractionDigits(0);
        formatter.setMinimumFractionDigits(0);

        return "Rp " + formatter.format(nilai);
    }

    private static String kiriKanan(
            String kiri,
            String kanan
    ) {
        kiri = kiri == null ? "" : kiri;
        kanan = kanan == null ? "" : kanan;

        int jumlahSpasi =
                LEBAR_KARAKTER
                        - kiri.length()
                        - kanan.length();

        if (jumlahSpasi < 1) {
            return kiri
                    + "\n"
                    + rataKanan(kanan);
        }

        return kiri
                + ulang(" ", jumlahSpasi)
                + kanan;
    }

    private static String tengah(String text) {
        String nilai = aman(text);

        if (nilai.length() >= LEBAR_KARAKTER) {
            return nilai.substring(
                    0,
                    LEBAR_KARAKTER
            );
        }

        int spasiKiri =
                (LEBAR_KARAKTER - nilai.length())
                        / 2;

        return ulang(" ", spasiKiri)
                + nilai;
    }

    private static String rataKanan(String text) {
        String nilai = aman(text);

        if (nilai.length() >= LEBAR_KARAKTER) {
            return nilai.substring(
                    nilai.length() - LEBAR_KARAKTER
            );
        }

        return ulang(
                " ",
                LEBAR_KARAKTER - nilai.length()
        ) + nilai;
    }

    private static String bungkusTeks(
            String text,
            int lebar
    ) {
        if (text == null || text.trim().isEmpty()) {
            return "-";
        }

        String[] kata =
                text.trim().split("\\s+");

        StringBuilder hasil =
                new StringBuilder();

        StringBuilder baris =
                new StringBuilder();

        for (String item : kata) {
            int panjangBaru =
                    baris.length()
                            + item.length()
                            + (baris.length() > 0 ? 1 : 0);

            if (panjangBaru > lebar) {
                if (hasil.length() > 0) {
                    hasil.append("\n");
                }

                hasil.append(baris);
                baris.setLength(0);
            }

            if (baris.length() > 0) {
                baris.append(" ");
            }

            baris.append(item);
        }

        if (baris.length() > 0) {
            if (hasil.length() > 0) {
                hasil.append("\n");
            }

            hasil.append(baris);
        }

        return hasil.toString();
    }

    private static String potongNilai(
            String nilai,
            int maksimal
    ) {
        String hasil = aman(nilai);

        if (hasil.length() <= maksimal) {
            return hasil;
        }

        return hasil.substring(
                0,
                maksimal
        );
    }

    private static String garisTebal() {
        return ulang(
                "=",
                LEBAR_KARAKTER
        );
    }

    private static String garisTipis() {
        return ulang(
                "-",
                LEBAR_KARAKTER
        );
    }

    private static String ulang(
            String nilai,
            int jumlah
    ) {
        StringBuilder hasil =
                new StringBuilder();

        for (int i = 0; i < jumlah; i++) {
            hasil.append(nilai);
        }

        return hasil.toString();
    }

    private static String aman(String nilai) {
        if (nilai == null || nilai.trim().isEmpty()) {
            return "-";
        }

        return nilai.trim();
    }

    private static String formatTanggal(String tanggal) {
        if (tanggal == null || tanggal.trim().isEmpty()) {
            return "-";
        }

        try {
            SimpleDateFormat formatDatabase =
                    new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());

            SimpleDateFormat formatTampilan =
                    new SimpleDateFormat("dd-MM-yyyy", Locale.getDefault());

            Date date = formatDatabase.parse(tanggal);

            return date != null ? formatTampilan.format(date) : "-";

        } catch (ParseException e) {
            return tanggal;
        }
    }
}