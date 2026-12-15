package com.insoft.laris.utils;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;
import android.widget.Toast;

import androidx.annotation.Nullable;

import com.insoft.laris.model.Produk;
import com.insoft.laris.model.RingkasanTransaksi;

import java.util.ArrayList;
import java.util.Locale;

public class MyDatabaseHelper extends SQLiteOpenHelper {
    private Context context;
    private static final String DATABASE_NAME = "ikasir.db";
    private static final int DATABASE_VERSION = 3;

    private static final String TABLE_COUNTER = "counter_nota";
    private static final String TABLE_NAME = "tmp_penjualan";
    private static final String TABLE_PENJUALAN = "penjualan";
    private static final String TABLE_PENJUALAN_ITEM = "penjualan_item";
    private static final String TABLE_TRANSAKSI = "transaksi";
    private static final String MASTER_BARANG = "master_barang";
    private static final String MASTER_PELANGGAN = "master_pelanggan";

    private static final String TMP_PEMBELIAN = "tmp_pembelian";

    private static final String MASTER_PENGGUNA = "master_pengguna";

    private static final String COLUMN_ID = "id"; //0
    private static final String COLUMN_KD_BARANG = "kd_barang"; //1
    private static final String COLUMN_BARCODE = "barcode"; //2
    private static final String COLUMN_NM_BARANG = "nm_barang"; //3
    private static final String COLUMN_SATUAN = "satuan"; //4
    private static final String COLUMN_JUMLAH = "jumlah"; //5
    private static final String COLUMN_HARGA = "harga"; //6
    private static final String COLUMN_MODAL = "modal"; //7
    private static final String COLUMN_TOTAL = "total"; //8
    private static final String COLUMN_KD_USER = "kd_user";//9
    private static final String COLUMN_STATUS = "status";//10
    private static final String COLUMN_DISK = "disk";//10
    private static final String COLUMN_KONVERSI = "konversi";

    private static final String CUSTOMER_ID = "customer_id";
    private static final String CUSTOMER_NAME = "customer_name";
    private static final String CUSTOMER_ADDRESS = "customer_address";
    private static final String CUSTOMER_GROUP = "customer_group";
    private static final String ID_HOLD = "id_hold";//10
    private static final String TANGGAL = "tanggal";

    private static final String COLUMN_KATEGORI = "kd_kategori";
    private static final String COLUMN_HARGA_BELI = "harga_beli";
    private static final String COLUMN_HARGA_JUAL = "harga_jual";
    private static final String COLUMN_STOK = "stok";
    private static final String COLUMN_HJ = "hj";
    private static final String COLUMN_HARGA_MEMBER = "harga_member";
    private static final String COLUMN_DISKON_MEMBER = "diskon_member";
    private static final String COLUMN_SUPPLIER= "kd_supplier";
    private static final String COLUMN_DISKON = "diskon";

    private static final String COLUMN_CUSTMER_ID = "id";
    private static final String COLUMN_CUSTMER_CODE = "kd_pelanggan";
    private static final String COLUMN_CUSTMER_NAME = "nm_pelanggan";
    private static final String COLUMN_CUSTMER_ADDRESS = "alamat";
    private static final String COLUMN_CUSTMER_CONTACT = "contact";
    private static final String COLUMN_CUSTMER_GRUP = "grup";
    private static final String COLUMN_CUSTMER_PHONE = "telepon";


    private static final String COLUMN_NOTA = "nota";
    private static final String COLUMN_KETERANGAN = "keterangan";
    private static final String COLUMN_TANGGAL = "tanggal";
    private static final String COLUMN_BELANJA = "belanja";
    private static final String COLUMN_BAYAR = "bayar";
    private static final String COLUMN_DONASI = "donasi";
    private static final String COLUMN_KEMBALI = "kembali";
    private static final String COLUMN_DEPO = "depo";
    private static final String COLUMN_BANK_DEPOSIT = "bank_deposit";
    private static final String COLUMN_SUBTOTAL = "subtotal";
    private static final String COLUMN_HARGA_RESELLER = "harga_reseller";
    private static final String COLUMN_PRICE_TYPE = "price_type";

    private static final String COLUMN_TOTAL_DISCOUNT = "total_dicount";
    private static final String COLUMN_STATUS_PEMBAYARAN = "status_pembayaran";

    private static final String COLUMN_TEMPO_HARI = "tempo_hari";
    private static final String COLUMN_JATUH_TEMPO = "jatuh_tempo";

    private static final String COLUMN_KD_PENGGUNA = "kd_pengguna";
    private static final String COLUMN_NM_PENGGUNA = "nm_pengguna";
    private static final String COLUMN_NAME = "nama";
    private static final String COLUMN_PHONE = "telepon";
    private static final String COLUMN_LEVEL = "level";

    private static final String TMP_KONVERSI = "tmp_konversi_stok";
    private static final String TMP_KONVERSI_ITEM = "tmp_konversi_stok_item";

    private static final String TMP_TRANSFER_STOK_ITEM = "tmp_transfer_stok_item";



    public MyDatabaseHelper(@Nullable Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
        this.context = context;
    }

    @Override
    public void onCreate(SQLiteDatabase db) {

        String query_counter = "CREATE TABLE " + TABLE_COUNTER + "(" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "user_id TEXT, " +
                "last_nota INTEGER)";
        db.execSQL(query_counter);


        String query_penjualan_item = "CREATE TABLE " + TABLE_PENJUALAN_ITEM +
                " (" + COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "+
                COLUMN_NOTA + " TEXT, " +
                COLUMN_KD_BARANG + " TEXT, " +
                COLUMN_BARCODE + " TEXT, " +
                COLUMN_NM_BARANG + " TEXT, " +
                COLUMN_SATUAN + " INTEGER, " +
                COLUMN_JUMLAH + " INTEGER, " +
                COLUMN_HARGA + " INTEGER, " +
                COLUMN_MODAL + " INTEGER, " +
                COLUMN_TOTAL + " TEXT, " +
                COLUMN_STATUS + " INTEGER, " +
                COLUMN_DISK + " INTEGER, " +
                COLUMN_KONVERSI + " INTEGER, " +
                COLUMN_PRICE_TYPE + " INTEGER, " +
                COLUMN_SUBTOTAL + " INTEGER);";
        db.execSQL(query_penjualan_item);


        String query_penjualan = "CREATE TABLE " + TABLE_PENJUALAN +
                " (" + COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "+
                COLUMN_NOTA + " TEXT, " +
                COLUMN_CUSTMER_CODE + " TEXT, " +
                COLUMN_KETERANGAN + " TEXT, " +
                COLUMN_TANGGAL + " TEXT, " +
                COLUMN_BELANJA + " INTEGER, " +
                COLUMN_BAYAR + " INTEGER, " +
                COLUMN_DONASI + " INTEGER, " +
                COLUMN_KEMBALI + " INTEGER, " +
                COLUMN_KD_USER + " TEXT, " +
                COLUMN_DEPO + " INTEGER, " +
                COLUMN_BANK_DEPOSIT + " INTEGER, " +
                COLUMN_SUBTOTAL + " INTEGER, " +
                COLUMN_TOTAL_DISCOUNT + " INTEGER, " +
                COLUMN_TEMPO_HARI + " INTEGER, " +
                COLUMN_JATUH_TEMPO + " TEXT, " +
                COLUMN_STATUS_PEMBAYARAN + " TEXT);";
        db.execSQL(query_penjualan);



        String query = "CREATE TABLE " + TABLE_NAME +
                " (" + COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "+
                COLUMN_KD_BARANG + " TEXT, " +
                COLUMN_BARCODE + " TEXT, " +
                COLUMN_NM_BARANG + " TEXT, " +
                COLUMN_SATUAN + " TEXT, " +
                COLUMN_JUMLAH + " INTEGER, " +
                COLUMN_HARGA + " INTEGER, " +
                COLUMN_MODAL + " INTEGER, " +
                COLUMN_TOTAL + " INTEGER, " +
                COLUMN_KD_USER + " TEXT, " +
                COLUMN_STATUS + " INTEGER, " +
                COLUMN_DISK + " INTEGER, " +
                COLUMN_SUBTOTAL + " INTEGER, " +
                COLUMN_KONVERSI + " INTEGER, " +
                COLUMN_PRICE_TYPE + " INTEGER);";


        db.execSQL(query);




        String transaksi_table = "CREATE TABLE " + TABLE_TRANSAKSI +
                " (" + COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "+
                COLUMN_KD_BARANG + " TEXT, " +
                COLUMN_BARCODE + " TEXT, " +
                COLUMN_NM_BARANG + " TEXT, " +
                COLUMN_SATUAN + " TEXT, " +
                COLUMN_JUMLAH + " INTEGER, " +
                COLUMN_HARGA + " INTEGER, " +
                COLUMN_MODAL + " INTEGER, " +
                COLUMN_TOTAL + " INTEGER, " +
                COLUMN_KD_USER + " TEXT, " +
                COLUMN_STATUS + " INTEGER, " +
                COLUMN_DISK + " INTEGER, " +
                CUSTOMER_ID + " TEXT, " +
                CUSTOMER_NAME + " TEXT, " +
                CUSTOMER_ADDRESS + " TEXT, " +
                CUSTOMER_GROUP + " TEXT, " +
                TANGGAL + " TEXT, " +
                ID_HOLD + " INTEGER);";


        db.execSQL(transaksi_table);


        String master_barang_table = "CREATE TABLE " + MASTER_BARANG +
                " (" + COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "+
                COLUMN_KD_BARANG + " TEXT, " +
                COLUMN_BARCODE + " TEXT, " +
                COLUMN_NM_BARANG + " TEXT, " +
                COLUMN_KATEGORI + " TEXT, " +
                COLUMN_HARGA_BELI + " INTEGER, " +
                COLUMN_HARGA_JUAL + " INTEGER, " +
                COLUMN_SATUAN + " TEXT, " +
                COLUMN_STOK+ " INTEGER, " +
                COLUMN_KONVERSI + " INTEGER, " +
                COLUMN_HJ + " INTEGER, " +
                COLUMN_HARGA_MEMBER + " INTEGER, " +
                COLUMN_DISKON_MEMBER + " INTEGER, " +
                COLUMN_SUPPLIER + " TEXT, " +
                COLUMN_DISKON + " INTEGER, " +
                COLUMN_HARGA_RESELLER + " INTEGER);";

        db.execSQL(master_barang_table);


        String master_pelanggan_table = "CREATE TABLE " + MASTER_PELANGGAN +
                " (" + COLUMN_CUSTMER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "+
                COLUMN_CUSTMER_CODE + " TEXT, " +
                COLUMN_CUSTMER_NAME + " TEXT, " +
                COLUMN_CUSTMER_ADDRESS + " TEXT, " +
                COLUMN_CUSTMER_CONTACT + " TEXT, " +
                COLUMN_CUSTMER_PHONE + " TEXT, " +
                COLUMN_CUSTMER_GRUP + " INTEGER);";

        db.execSQL(master_pelanggan_table);


        String master_pengguna_table = "CREATE TABLE " + MASTER_PENGGUNA +
                " (" + COLUMN_CUSTMER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "+
                COLUMN_KD_PENGGUNA + " TEXT, " +
                COLUMN_NM_PENGGUNA + " TEXT, " +
                COLUMN_NAME + " TEXT, " +
                COLUMN_PHONE + " TEXT, " +
                COLUMN_LEVEL + " TEXT);";

        db.execSQL(master_pengguna_table);


        String tmp_pembelian_table = "CREATE TABLE " + TMP_PEMBELIAN +
                " (" + COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "+
                COLUMN_KD_BARANG + " TEXT, " +
                COLUMN_BARCODE + " TEXT, " +
                COLUMN_NM_BARANG + " TEXT, " +
                COLUMN_SATUAN + " TEXT, " +
                COLUMN_JUMLAH + " INTEGER, " +
                COLUMN_HARGA + " INTEGER, " +
                COLUMN_SUBTOTAL + " INTEGER, " +
                COLUMN_DISKON + " INTEGER, " +
                COLUMN_TOTAL + " INTEGER);";

        db.execSQL(tmp_pembelian_table);

        String tmp_konversi_table = "CREATE TABLE " + TMP_KONVERSI + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "cabang_id INTEGER, " +
                "kd_barang_asal TEXT, " +
                "nm_barang_asal TEXT, " +
                "jumlah_input INTEGER DEFAULT 0, " +
                "tanggal TEXT, " +
                "keterangan TEXT" +
                ")";

        db.execSQL(tmp_konversi_table);

        String tmp_konversi_item_table = "CREATE TABLE " + TMP_KONVERSI_ITEM + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "kd_barang TEXT, " +
                "barcode TEXT, " +
                "nm_barang TEXT, " +
                "satuan TEXT DEFAULT 'butir', " +
                "jumlah INTEGER DEFAULT 0" +
                ")";

        db.execSQL(tmp_konversi_item_table);

        db.execSQL(
                "CREATE TABLE IF NOT EXISTS " + TMP_TRANSFER_STOK_ITEM + " (" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        "kd_barang TEXT NOT NULL UNIQUE, " +
                        "barcode TEXT, " +
                        "nm_barang TEXT, " +
                        "satuan TEXT, " +
                        "jumlah INTEGER NOT NULL DEFAULT 1" +
                        ")"
        );

    }

//    @Override
//    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
//        db.execSQL("DROP TABLE IF EXISTS " + TABLE_NAME);
//        db.execSQL("DROP TABLE IF EXISTS " + TABLE_TRANSAKSI);
//        db.execSQL("DROP TABLE IF EXISTS " + MASTER_BARANG);
//        db.execSQL("DROP TABLE IF EXISTS " + MASTER_PELANGGAN);
//        db.execSQL("DROP TABLE IF EXISTS " + TABLE_PENJUALAN);
//        db.execSQL("DROP TABLE IF EXISTS " + TABLE_PENJUALAN_ITEM);
//        db.execSQL("DROP TABLE IF EXISTS " + MASTER_PELANGGAN);
//        db.execSQL("DROP TABLE IF EXISTS " + MASTER_PENGGUNA);
//        db.execSQL("DROP TABLE IF EXISTS " + TMP_PEMBELIAN);
//    }
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {

        if (oldVersion < 2) {

            String tmp_konversi_table = "CREATE TABLE IF NOT EXISTS " + TMP_KONVERSI + " (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "cabang_id INTEGER, " +
                    "kd_barang_asal TEXT, " +
                    "nm_barang_asal TEXT, " +
                    "jumlah_input INTEGER DEFAULT 0, " +
                    "tanggal TEXT, " +
                    "keterangan TEXT" +
                    ")";

            db.execSQL(tmp_konversi_table);

            String tmp_konversi_item_table = "CREATE TABLE IF NOT EXISTS " + TMP_KONVERSI_ITEM + " (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "kd_barang TEXT, " +
                    "barcode TEXT, " +
                    "nm_barang TEXT, " +
                    "satuan TEXT DEFAULT 'butir', " +
                    "jumlah INTEGER DEFAULT 0" +
                    ")";

            db.execSQL(tmp_konversi_item_table);
        }

        if (oldVersion < 3) {
            db.execSQL(
                    "CREATE TABLE IF NOT EXISTS " + TMP_TRANSFER_STOK_ITEM + " (" +
                            "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                            "kd_barang TEXT NOT NULL UNIQUE, " +
                            "barcode TEXT, " +
                            "nm_barang TEXT, " +
                            "satuan TEXT, " +
                            "jumlah INTEGER NOT NULL DEFAULT 1" +
                            ")"
            );
        }
    }



    public void insert_tmp_pembelian(
            String kdBarang,
            String barcode,
            String nmBarang,
            String satuan,
            int jumlah,
            int harga,
            int subtotal,
            int diskon,
            int total

    ) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();


        cv.put(COLUMN_KD_BARANG, kdBarang);
        cv.put(COLUMN_BARCODE, barcode);
        cv.put(COLUMN_NM_BARANG, nmBarang);
        cv.put(COLUMN_SATUAN, satuan);
        cv.put(COLUMN_JUMLAH, jumlah);
        cv.put(COLUMN_HARGA, harga);
        cv.put(COLUMN_SUBTOTAL, subtotal);
        cv.put(COLUMN_DISKON, diskon);
        cv.put(COLUMN_TOTAL, total);

        long result =  db.insert(TMP_PEMBELIAN, null, cv);
        if(result == -1) {
            Toast.makeText(context, "GAGAL TAMBAH TMP PEMBELIAN", Toast.LENGTH_SHORT).show();
        }
    }


    public boolean update_tmp_pembelian(
            String kdBarang,
            String barcode,
            String nmBarang,
            String satuan,
            int jumlah,
            int harga,
            int subtotal,
            int diskon,
            int total
    ) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COLUMN_JUMLAH, jumlah);
        cv.put(COLUMN_HARGA, harga);
        cv.put(COLUMN_SUBTOTAL, subtotal);
        cv.put(COLUMN_DISKON, diskon);
        cv.put(COLUMN_TOTAL, total);


        long result =  db.update(TMP_PEMBELIAN, cv, "kd_barang=?", new String[]{kdBarang});
        if(result == 0) {

            Toast.makeText(context, "Gagal Update Tmp Pembelian", Toast.LENGTH_SHORT).show();
            return false;
        }
        return true;
    }


    public boolean hapus_tmp_pembelian(String row_id) {
        SQLiteDatabase db = this.getWritableDatabase();
        long result = db.delete(TMP_PEMBELIAN, "kd_barang=?", new String[]{row_id});
        if(result == -1) {
            Toast.makeText(context, "Gagal Hapus Tmp Pembelian", Toast.LENGTH_SHORT).show();
            return false;
        }
        return true;
    }


    public Cursor tampilkan_tmp_pembelian() {
        String query = "SELECT * FROM " + TMP_PEMBELIAN + " ORDER BY "+ COLUMN_ID+" DESC";
        SQLiteDatabase db  = this.getReadableDatabase();

        Cursor cursor = null;
        if(db != null) {
            cursor = db.rawQuery(query, null);
        }
        return cursor;
    }

    public void insert_master_pengguna(
            String kdPengguna,
            String nmPengguna,
            String name,
            String telepon,
            String level

    ) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();


        cv.put(COLUMN_KD_PENGGUNA, kdPengguna);
        cv.put(COLUMN_NM_PENGGUNA, nmPengguna);
        cv.put(COLUMN_NAME, name);
        cv.put(COLUMN_PHONE, telepon);
        cv.put(COLUMN_LEVEL, level);

        long result =  db.insert(MASTER_PENGGUNA, null, cv);
        if(result == -1) {
            Toast.makeText(context, "Gagal Tambah Item Master Pengguna", Toast.LENGTH_SHORT).show();
        }
    }
    public void insert_master_pelanggan(
            String code,
            String name,
            String address,
            String contact,
            String grup,
            String phone

    ) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();


        cv.put(COLUMN_CUSTMER_CODE, code);
        cv.put(COLUMN_CUSTMER_NAME, name);
        cv.put(COLUMN_CUSTMER_ADDRESS, address);
        cv.put(COLUMN_CUSTMER_CONTACT, contact);
        cv.put(COLUMN_CUSTMER_GRUP, grup);
        cv.put(COLUMN_CUSTMER_PHONE, phone);

        long result =  db.insert(MASTER_PELANGGAN, null, cv);
        if(result == -1) {
            Toast.makeText(context, "Gagal Tambah Item Master Pelanggan", Toast.LENGTH_SHORT).show();
        }
    }


    public void insert_master_barang(
            String kdbarang,
            String barcode,
            String nmbarang,
            String kategori,
            int harga_beli,
            int harga_jual,
            String satuan,
            int stok,
            int konversi,
            int hj,
            int harga_member,
            int diskon_member,
            String supplier,
            int diskon,
            int harga_reseller
    ) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();


        cv.put(COLUMN_KD_BARANG, kdbarang);
        cv.put(COLUMN_BARCODE, barcode);
        cv.put(COLUMN_NM_BARANG, nmbarang);
        cv.put(COLUMN_KATEGORI, kategori);
        cv.put(COLUMN_HARGA_BELI, harga_beli);
        cv.put(COLUMN_HARGA_JUAL, harga_jual);
        cv.put(COLUMN_SATUAN, satuan);
        cv.put(COLUMN_STOK, stok);
        cv.put(COLUMN_KONVERSI, konversi);
        cv.put(COLUMN_HJ, hj);
        cv.put(COLUMN_HARGA_MEMBER, harga_member);
        cv.put(COLUMN_DISKON_MEMBER, diskon_member);
        cv.put(COLUMN_SUPPLIER, supplier);
        cv.put(COLUMN_DISKON, diskon);
        cv.put(COLUMN_HARGA_RESELLER, harga_reseller);


        long result =  db.insert(MASTER_BARANG, null, cv);
        if(result == -1) {
            Toast.makeText(context, "Gagal Tambah Item Master Barang", Toast.LENGTH_SHORT).show();
        }else {
//            Toast.makeText(context, "Sukses Tambah Item", Toast.LENGTH_SHORT).show();
        }
    }

    public void tambahtransaksi(
            String kdbarang,
            String barcode,
            String nmbarang,
            String satuan,
            int jumlah,
            int harga,
            int modal,
            int total,
            String kduser,
            int status,
            int disk,
            String customerid,
            String customername,
            String customeraddress,
            String customergroup,
            String tanggal,
            int idhold
    ) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();


        cv.put(COLUMN_KD_BARANG, kdbarang);
        cv.put(COLUMN_BARCODE, barcode);
        cv.put(COLUMN_NM_BARANG, nmbarang);
        cv.put(COLUMN_SATUAN, satuan);
        cv.put(COLUMN_JUMLAH, jumlah);
        cv.put(COLUMN_HARGA, harga);
        cv.put(COLUMN_MODAL, modal);
        cv.put(COLUMN_TOTAL, total);
        cv.put(COLUMN_KD_USER, kduser);
        cv.put(COLUMN_STATUS, status);
        cv.put(COLUMN_DISK, disk);
        cv.put(CUSTOMER_ID, customerid);
        cv.put(CUSTOMER_NAME, customername);
        cv.put(CUSTOMER_ADDRESS, customeraddress);
        cv.put(CUSTOMER_GROUP, customergroup);
        cv.put(TANGGAL, tanggal);
        cv.put(ID_HOLD, idhold);


        long result =  db.insert(TABLE_TRANSAKSI, null, cv);
        if(result == -1) {
            Toast.makeText(context, "Gagal Tambah Transaksi", Toast.LENGTH_SHORT).show();
        }
    }

    public void tambahitem(
            String kdbarang,
            String barcode,
            String nmbarang,
            String satuan,
            int jumlah,
            int harga,
            int modal,
            int total,
            String kduser,
            int status,
            int disk,
            int subtotal,
            int konversi,
            int price_type
            ) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();


        cv.put(COLUMN_KD_BARANG, kdbarang);
        cv.put(COLUMN_BARCODE, barcode);
        cv.put(COLUMN_NM_BARANG, nmbarang);
        cv.put(COLUMN_SATUAN, satuan);
        cv.put(COLUMN_JUMLAH, jumlah);
        cv.put(COLUMN_HARGA, harga);
        cv.put(COLUMN_MODAL, modal);
        cv.put(COLUMN_TOTAL, total);
        cv.put(COLUMN_KD_USER, kduser);
        cv.put(COLUMN_STATUS, status);
        cv.put(COLUMN_DISK, disk);
        cv.put(COLUMN_SUBTOTAL, subtotal);
        cv.put(COLUMN_KONVERSI, konversi);
        cv.put(COLUMN_PRICE_TYPE, price_type);


        long result =  db.insert(TABLE_NAME, null, cv);
        if(result == -1) {
            Toast.makeText(context, "Gagal Tambah Item", Toast.LENGTH_SHORT).show();
        }
    }

    public void updateitem(
            String idproduk,
            int qty,
            int harga,
            int total,
            int discount,
            int total_setelah_discount,
            int price_type
    ) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COLUMN_JUMLAH, qty);
        cv.put(COLUMN_HARGA, harga);
        cv.put(COLUMN_TOTAL, total_setelah_discount);
        cv.put(COLUMN_SUBTOTAL, total);
        cv.put(COLUMN_DISK, discount);
        cv.put(COLUMN_PRICE_TYPE, price_type);

        long result =  db.update(TABLE_NAME, cv, "kd_barang=?", new String[]{idproduk});
        if(result == 0) {
            Toast.makeText(context, "Gagal Update Item", Toast.LENGTH_SHORT).show();
        }
    }


    public Cursor tampilkandata() {
        String query = "SELECT * FROM " + TABLE_NAME + " ORDER BY "+ COLUMN_ID+" DESC";
        SQLiteDatabase db  = this.getReadableDatabase();

        Cursor cursor = null;
        if(db != null) {
            cursor = db.rawQuery(query, null);
        }
        return cursor;
    }

    public Cursor tampilkan_master_barang(String keyword) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor;
        if (keyword == null || keyword.isEmpty()) {
            cursor = db.rawQuery("SELECT * FROM " + MASTER_BARANG + " ORDER BY "+ COLUMN_ID+" DESC", null);
        } else {
            cursor = db.rawQuery("SELECT * FROM "+ MASTER_BARANG +" WHERE nm_barang LIKE ?",
                    new String[]{"%" + keyword + "%"});
        }
        return cursor;
    }


    public Cursor tampilkan_master_pelanggan(String keyword) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor;
        if (keyword == null || keyword.isEmpty()) {
            cursor = db.rawQuery("SELECT * FROM " + MASTER_PELANGGAN + " ORDER BY "+ COLUMN_ID+" DESC", null);
        } else {
            cursor = db.rawQuery("SELECT * FROM "+ MASTER_PELANGGAN +" WHERE nm_pelanggan LIKE ?",
                    new String[]{"%" + keyword + "%"});
        }
        return cursor;
    }


    public Cursor displayItem(String idhold) {
        String query = "SELECT * FROM " + TABLE_TRANSAKSI + " WHERE "+ID_HOLD+"="+idhold+" ORDER BY "+ COLUMN_ID+" DESC";
        SQLiteDatabase db  = this.getReadableDatabase();

        Cursor cursor = null;
        if(db != null) {
            cursor = db.rawQuery(query, null);
        }
        return cursor;
    }

    public Cursor tampilkantransaksi() {
        String query = "SELECT "+COLUMN_ID+","+CUSTOMER_NAME+","+CUSTOMER_ADDRESS+", SUM("+COLUMN_TOTAL+"),"+ID_HOLD+","+TANGGAL+" FROM " + TABLE_TRANSAKSI + " GROUP BY "+ ID_HOLD +" ORDER BY "+ COLUMN_ID+" DESC";
        SQLiteDatabase db  = this.getReadableDatabase();

        Cursor cursor = null;
        if(db != null) {
            cursor = db.rawQuery(query, null);
        }
        return cursor;
    }

    public Cursor tampilkan_penjualan() {

        String query = "SELECT p.id, c.nm_pelanggan, c.alamat, p.belanja, p.tanggal, p.nota, p.subtotal, p.total_dicount, p.kembali, p.bayar " +
                "FROM "+TABLE_PENJUALAN+" p " +
                "LEFT JOIN "+MASTER_PELANGGAN+" c ON p.kd_pelanggan = c.kd_pelanggan ORDER BY p.id DESC";



        SQLiteDatabase db  = this.getReadableDatabase();

            Cursor cursor = null;
            if(db != null) {
                cursor = db.rawQuery(query, null);
            }
            return cursor;

    }

    public Cursor tampilkan_penjualan_item(String nota) {
        String query = "SELECT "+COLUMN_ID+","+COLUMN_NM_BARANG+","+COLUMN_TOTAL+", "+COLUMN_JUMLAH+","+COLUMN_HARGA+","+COLUMN_KONVERSI+","+COLUMN_DISK+","+COLUMN_SUBTOTAL+","+COLUMN_PRICE_TYPE+" FROM " + TABLE_PENJUALAN_ITEM + " WHERE "+ COLUMN_NOTA+ "='"+ nota +"'  ORDER BY "+ COLUMN_ID+" DESC";
        SQLiteDatabase db  = this.getReadableDatabase();

        Cursor cursor = null;
        if(db != null) {
            cursor = db.rawQuery(query, null);
        }
        return cursor;
    }


    public Cursor periksadata(String kdbarang) {
        String query = "SELECT * FROM " + TABLE_NAME + " WHERE "+ COLUMN_KD_BARANG+ "='"+ kdbarang +"'";
        SQLiteDatabase db  = this.getReadableDatabase();

        Cursor cursor = null;
        if(db != null) {
            cursor = db.rawQuery(query, null);

        }
        return cursor;
    }


    public Cursor periksa_tmp_pembelian(String kdbarang) {
        String query = "SELECT * FROM " + TMP_PEMBELIAN + " WHERE "+ COLUMN_KD_BARANG+ "='"+ kdbarang +"'";
        SQLiteDatabase db  = this.getReadableDatabase();

        Cursor cursor = null;
        if(db != null) {
            cursor = db.rawQuery(query, null);

        }
        return cursor;
    }



    public void hapusbaris(String row_id) {
        SQLiteDatabase db = this.getWritableDatabase();
        long result = db.delete(TABLE_NAME, "kd_barang=?", new String[]{row_id});
        if(result == -1) {
            Toast.makeText(context, "Gagal Hapus Item", Toast.LENGTH_SHORT).show();
        }
    }


    public void hapustransaksibyhold(String idhold) {
        SQLiteDatabase db = this.getWritableDatabase();
        long result = db.delete(TABLE_TRANSAKSI, "id_hold=?", new String[]{idhold});
        if(result == -1) {
            Toast.makeText(context, "Gagal Hapus Transaksi", Toast.LENGTH_SHORT).show();
        }
    }

    public boolean is_master_barang_empty() {
        SQLiteDatabase db  = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM "+MASTER_BARANG, null);
        boolean isEmpty = true;
        if (cursor.moveToFirst()) {
            int count = cursor.getInt(0);
            isEmpty = (count == 0);
        }
        cursor.close();
        return isEmpty;
    }


    public boolean is_master_pelanggan_empty() {
        SQLiteDatabase db  = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM "+MASTER_PELANGGAN, null);
        boolean isEmpty = true;
        if (cursor.moveToFirst()) {
            int count = cursor.getInt(0);
            isEmpty = (count == 0);
        }
        cursor.close();
        return isEmpty;
    }





    public void hapussemua() {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_NAME, null, null);

    }


    public void hapustransaksi() {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_TRANSAKSI, null, null);

    }


    public void clear_master_barang() {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(MASTER_BARANG, null, null);

    }

    public void clear_tmp_pembelian() {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TMP_PEMBELIAN, null, null);

    }


    public void clear_master_pengguna() {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(MASTER_PENGGUNA, null, null);

    }


    public void clear_master_pelanggan() {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(MASTER_PELANGGAN, null, null);

    }

    public int totalpenjualan(){
        int total =0;
        SQLiteDatabase db = getReadableDatabase();

        Cursor cursor = db.rawQuery("SELECT SUM("+ COLUMN_TOTAL +") FROM "+TABLE_NAME, null);
        if(cursor.moveToFirst()) {
            total = cursor.getInt(0);
        }
        return total;
    }



    public int totalitem(){
        int total =0;
        SQLiteDatabase db = getReadableDatabase();

        Cursor cursor = db.rawQuery("SELECT COUNT("+ COLUMN_JUMLAH +") FROM "+TABLE_NAME, null);
        if(cursor.moveToFirst()) {
            total = cursor.getInt(0);
        }

        return total;
    }


    public Produk findProdukByBarcode(String barcode) {
        SQLiteDatabase db = this.getReadableDatabase();
        Produk p = null;
        Cursor cursor = db.rawQuery("SELECT * FROM "+MASTER_BARANG+" WHERE barcode = ?", new String[]{barcode});
        if (cursor.moveToFirst()) {
            p = new Produk();
            p.setKd_barang(cursor.getString(cursor.getColumnIndexOrThrow("kd_barang")));
            p.setBarcode(cursor.getString(cursor.getColumnIndexOrThrow("barcode")));
            p.setNm_barang(cursor.getString(cursor.getColumnIndexOrThrow("nm_barang")));
            p.setSatuan(cursor.getString(cursor.getColumnIndexOrThrow("satuan")));
            p.setHarga_beli(cursor.getInt(cursor.getColumnIndexOrThrow("harga_beli")));
            p.setHarga_jual(cursor.getInt(cursor.getColumnIndexOrThrow("harga_jual")));
            p.setHarga_member(cursor.getInt(cursor.getColumnIndexOrThrow("harga_member")));
            p.setDiskon_member(cursor.getInt(cursor.getColumnIndexOrThrow("diskon_member")));
            p.setHj(cursor.getInt(cursor.getColumnIndexOrThrow("hj")));
            p.setStok(cursor.getInt(cursor.getColumnIndexOrThrow("stok")));
            p.setKonversi(cursor.getInt(cursor.getColumnIndexOrThrow("konversi")));
            p.setKd_supplier(cursor.getString(cursor.getColumnIndexOrThrow("kd_supplier")));
            p.setDiskon(cursor.getInt(cursor.getColumnIndexOrThrow("diskon")));
            p.setHarga_reseller(cursor.getInt(cursor.getColumnIndexOrThrow("harga_reseller")));
        }
        cursor.close();
        db.close();
        return p;
    }


    public Cursor get_barang_by_kode(String kd_barang) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM " + MASTER_BARANG + " WHERE " + COLUMN_KD_BARANG + " = ?", new String[]{kd_barang});
    }

    public String generateNota(String userId) {

        // Ambil 2 digit terakhir user
        String prefix = userId.substring(
                Math.max(0, userId.length() - 2)
        );

        // Ambil waktu sekarang
        java.text.SimpleDateFormat sdf =
                new java.text.SimpleDateFormat("yyMMddHHmmss", java.util.Locale.US);

        String tanggalWaktu = sdf.format(new java.util.Date());

        // Format: 2 digit user + 12 digit tanggal dan waktu
        return prefix + tanggalWaktu;
    }


    public void tambah_penjualan(
            String nota,
            String cust_cd,
            String keterangan,
            String tanggal,
            int belanja,
            int bayar,
            int donasi,
            int kembali,
            String kd_user,
            int depo,
            int bank_deposit,
            int total_discount,
            int subtotal,
            int tempo_hari,
            String jatuh_tempo
    ) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COLUMN_NOTA, nota);
        cv.put(COLUMN_CUSTMER_CODE, cust_cd);
        cv.put(COLUMN_KETERANGAN, keterangan);
        cv.put(COLUMN_TANGGAL, tanggal);
        cv.put(COLUMN_BELANJA, belanja);
        cv.put(COLUMN_BAYAR, bayar);
        cv.put(COLUMN_DONASI, donasi);
        cv.put(COLUMN_KEMBALI, kembali);
        cv.put(COLUMN_KD_USER, kd_user);
        cv.put(COLUMN_DEPO, depo);
        cv.put(COLUMN_BANK_DEPOSIT, bank_deposit);
        cv.put(COLUMN_TOTAL_DISCOUNT, total_discount);
        cv.put(COLUMN_SUBTOTAL, subtotal);
        if (bayar < belanja) {
            cv.put(COLUMN_STATUS_PEMBAYARAN, "TEMPO");
        } else {
            cv.put(COLUMN_STATUS_PEMBAYARAN, "LUNAS");
        }

        cv.put(COLUMN_TEMPO_HARI, tempo_hari);
        cv.put(COLUMN_JATUH_TEMPO, jatuh_tempo);

        long result =  db.insert(TABLE_PENJUALAN, null, cv);
        if(result == -1) {
            Toast.makeText(context, "Gagal Tambah Penjualan", Toast.LENGTH_SHORT).show();
        }
    }



    public void tambah_penjualan_item(
            String nota,
            String kd_barang,
            String barcode,
            String nm_barang,
            String satuan,
            int jumlah,
            int harga,
            int modal,
            int total,
            int status,
            int disk,
            int subtotal,
            int konversi,
            int price_type

    ) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COLUMN_NOTA, nota);
        cv.put(COLUMN_KD_BARANG, kd_barang);
        cv.put(COLUMN_BARCODE, barcode);
        cv.put(COLUMN_NM_BARANG, nm_barang);
        cv.put(COLUMN_SATUAN, satuan);
        cv.put(COLUMN_JUMLAH, jumlah);
        cv.put(COLUMN_HARGA, harga);
        cv.put(COLUMN_MODAL, modal);
        cv.put(COLUMN_TOTAL, total);
        cv.put(COLUMN_STATUS, status);
        cv.put(COLUMN_DISK, disk);
        cv.put(COLUMN_SUBTOTAL, subtotal);
        cv.put(COLUMN_KONVERSI, konversi);
        cv.put(COLUMN_PRICE_TYPE, price_type);


        long result =  db.insert(TABLE_PENJUALAN_ITEM, null, cv);
        if(result == -1) {
            Toast.makeText(context, "Gagal Tambah Penjualan Item", Toast.LENGTH_SHORT).show();
        }
    }


    public RingkasanTransaksi getRingkasanTransaksi() {
        SQLiteDatabase db = this.getReadableDatabase();

        long subtotal = 0;
        long diskon = 0;
        long total = 0;

        String query =
                "SELECT " +
                        "COALESCE(SUM(" + COLUMN_SUBTOTAL + "), 0) AS subtotal, " +
                        "COALESCE(SUM(" + COLUMN_DISK + "), 0) AS diskon, " +
                        "COALESCE(SUM(" + COLUMN_TOTAL + "), 0) AS total " +
                        "FROM " + TABLE_NAME;

        Cursor cursor = null;

        try {
            cursor = db.rawQuery(query, null);

            if (cursor.moveToFirst()) {
                subtotal = cursor.getLong(
                        cursor.getColumnIndexOrThrow("subtotal")
                );

                diskon = cursor.getLong(
                        cursor.getColumnIndexOrThrow("diskon")
                );

                total = cursor.getLong(
                        cursor.getColumnIndexOrThrow("total")
                );
            }

        } catch (Exception e) {
            Log.e(
                    "DatabaseHelper",
                    "Gagal mengambil ringkasan transaksi",
                    e
            );

        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }

        return new RingkasanTransaksi(
                subtotal,
                diskon,
                total
        );
    }


    public String getNamaPengguna(String kdPengguna) {
        SQLiteDatabase database = this.getReadableDatabase();

        String namaPengguna = "";

        String query =
                "SELECT nama " +
                        "FROM master_pengguna " +
                        "WHERE kd_pengguna = ? " +
                        "LIMIT 1";

        try (Cursor cursor = database.rawQuery(
                query,
                new String[]{kdPengguna}
        )) {

            if (cursor.moveToFirst()) {
                namaPengguna = cursor.getString(
                        cursor.getColumnIndexOrThrow("nama")
                );
            }

        } catch (Exception e) {
            Log.e("DATABASE_ERROR",
                    "Gagal mengambil nama pengguna: " + e.getMessage());
        }

        return namaPengguna;
    }

    public boolean simpan_tmp_konversi(
            int cabang_id,
            String kd_barang_asal,
            String nm_barang_asal,
            int jumlah_input,
            String tanggal,
            String keterangan
    ) {
        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues cv = new ContentValues();
        cv.put("cabang_id", cabang_id);
        cv.put("kd_barang_asal", kd_barang_asal);
        cv.put("nm_barang_asal", nm_barang_asal);
        cv.put("jumlah_input", jumlah_input);
        cv.put("tanggal", tanggal);
        cv.put("keterangan", keterangan);

        db.beginTransaction();

        try {
            db.delete(TMP_KONVERSI_ITEM, null, null);
            db.delete(TMP_KONVERSI, null, null);

            long result = db.insert(TMP_KONVERSI, null, cv);

            if (result == -1) {
                return false;
            }

            db.setTransactionSuccessful();
            return true;

        } finally {
            db.endTransaction();
        }
    }

    public Cursor tampilkan_tmp_konversi() {
        SQLiteDatabase db = this.getReadableDatabase();

        return db.rawQuery(
                "SELECT * FROM " + TMP_KONVERSI + " ORDER BY id DESC LIMIT 1",
                null
        );
    }


    public boolean tambah_tmp_konversi_item(
            String kd_barang,
            String barcode,
            String nm_barang,
            String satuan,
            int jumlah
    ) {
        if (jumlah <= 0) return false;

        SQLiteDatabase db = this.getWritableDatabase();
        db.beginTransaction();

        Cursor cursor = null;

        try {
            cursor = db.rawQuery(
                    "SELECT id, jumlah FROM " + TMP_KONVERSI_ITEM +
                            " WHERE kd_barang = ? LIMIT 1",
                    new String[]{kd_barang}
            );

            if (cursor.moveToFirst()) {
                int id = cursor.getInt(0);
                int jumlahLama = cursor.getInt(1);

                ContentValues cv = new ContentValues();
                cv.put("jumlah", jumlahLama + jumlah);

                int result = db.update(
                        TMP_KONVERSI_ITEM,
                        cv,
                        "id = ?",
                        new String[]{String.valueOf(id)}
                );

                if (result <= 0) return false;

            } else {
                ContentValues cv = new ContentValues();
                cv.put("kd_barang", kd_barang);
                cv.put("barcode", barcode);
                cv.put("nm_barang", nm_barang);
                cv.put("satuan", satuan);
                cv.put("jumlah", jumlah);

                long result = db.insert(TMP_KONVERSI_ITEM, null, cv);

                if (result == -1) return false;
            }

            db.setTransactionSuccessful();
            return true;

        } finally {
            if (cursor != null) cursor.close();
            db.endTransaction();
        }
    }



    public boolean update_tmp_konversi_item(int id, int jumlah) {
        SQLiteDatabase db = this.getWritableDatabase();

        if (jumlah <= 0) return false;

        ContentValues cv = new ContentValues();
        cv.put("jumlah", jumlah);

        return db.update(
                TMP_KONVERSI_ITEM,
                cv,
                "id=?",
                new String[]{String.valueOf(id)}
        ) > 0;
    }

    public boolean hapus_tmp_konversi_item(int id) {
        SQLiteDatabase db = this.getWritableDatabase();

        return db.delete(
                TMP_KONVERSI_ITEM,
                "id=?",
                new String[]{String.valueOf(id)}
        ) > 0;
    }

    public Cursor tampilkan_tmp_konversi_item() {
        SQLiteDatabase db = this.getReadableDatabase();

        return db.rawQuery(
                "SELECT * FROM " + TMP_KONVERSI_ITEM + " ORDER BY id ASC",
                null
        );
    }


    public int total_tmp_konversi_item() {
        SQLiteDatabase db = this.getReadableDatabase();

        int total = 0;

        Cursor cursor = db.rawQuery(
                "SELECT COALESCE(SUM(jumlah), 0) FROM " + TMP_KONVERSI_ITEM,
                null
        );

        try {
            if (cursor.moveToFirst()) {
                total = cursor.getInt(0);
            }
        } finally {
            cursor.close();
        }

        return total;
    }


    public void clear_tmp_konversi() {
        SQLiteDatabase db = this.getWritableDatabase();

        db.beginTransaction();

        try {
            db.delete(TMP_KONVERSI_ITEM, null, null);
            db.delete(TMP_KONVERSI, null, null);

            db.setTransactionSuccessful();

        } finally {
            db.endTransaction();
        }
    }


    // Menambahkan barang ke daftar sementara transfer.
// Jika barang sudah ada, jumlahnya dijumlahkan.
    public boolean tambah_tmp_transfer_item(
            String kd_barang,
            String barcode,
            String nm_barang,
            String satuan,
            int jumlah
    ) {
        if (kd_barang == null || kd_barang.trim().isEmpty() || jumlah <= 0) {
            return false;
        }

        SQLiteDatabase db = this.getWritableDatabase();
        db.beginTransaction();

        try {
            Cursor cursor = db.rawQuery(
                    "SELECT id, jumlah FROM " + TMP_TRANSFER_STOK_ITEM +
                            " WHERE kd_barang = ? LIMIT 1",
                    new String[]{kd_barang}
            );

            try {
                if (cursor.moveToFirst()) {
                    int id = cursor.getInt(0);
                    int jumlahLama = cursor.getInt(1);

                    ContentValues cv = new ContentValues();
                    cv.put("jumlah", jumlahLama + jumlah);

                    if (db.update(
                            TMP_TRANSFER_STOK_ITEM,
                            cv,
                            "id=?",
                            new String[]{String.valueOf(id)}
                    ) <= 0) {
                        return false;
                    }
                } else {
                    ContentValues cv = new ContentValues();
                    cv.put("kd_barang", kd_barang);
                    cv.put("barcode", barcode);
                    cv.put("nm_barang", nm_barang);
                    cv.put("satuan", satuan);
                    cv.put("jumlah", jumlah);

                    if (db.insert(TMP_TRANSFER_STOK_ITEM, null, cv) == -1) {
                        return false;
                    }
                }
            } finally {
                cursor.close();
            }

            db.setTransactionSuccessful();
            return true;

        } finally {
            db.endTransaction();
        }
    }

    public Cursor tampilkan_tmp_transfer_item() {
        SQLiteDatabase db = this.getReadableDatabase();

        return db.rawQuery(
                "SELECT * FROM " + TMP_TRANSFER_STOK_ITEM + " ORDER BY id ASC",
                null
        );
    }

    public boolean update_tmp_transfer_item(int id, int jumlah) {
        if (jumlah <= 0) return false;

        ContentValues cv = new ContentValues();
        cv.put("jumlah", jumlah);

        SQLiteDatabase db = this.getWritableDatabase();

        return db.update(
                TMP_TRANSFER_STOK_ITEM,
                cv,
                "id=?",
                new String[]{String.valueOf(id)}
        ) > 0;
    }

    public boolean hapus_tmp_transfer_item(int id) {
        SQLiteDatabase db = this.getWritableDatabase();

        return db.delete(
                TMP_TRANSFER_STOK_ITEM,
                "id=?",
                new String[]{String.valueOf(id)}
        ) > 0;
    }

    public int total_tmp_transfer_item() {
        SQLiteDatabase db = this.getReadableDatabase();

        try (Cursor cursor = db.rawQuery(
                "SELECT COALESCE(SUM(jumlah), 0) FROM " + TMP_TRANSFER_STOK_ITEM,
                null
        )) {
            if (cursor.moveToFirst()) {
                return cursor.getInt(0);
            }
        }

        return 0;
    }

    public void clear_tmp_transfer_item() {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TMP_TRANSFER_STOK_ITEM, null, null);
    }

    public Cursor tampilkan_produk_telur(String kategori, String keyword) {
        SQLiteDatabase database = this.getReadableDatabase();

        String sql = "SELECT * FROM " + MASTER_BARANG +
                " WHERE UPPER(TRIM(kd_kategori)) = ?";

        ArrayList<String> args = new ArrayList<>();
        args.add(kategori.trim().toUpperCase(java.util.Locale.US));

        if (keyword != null && !keyword.trim().isEmpty()) {
            sql += " AND nm_barang LIKE ?";
            args.add("%" + keyword.trim() + "%");
        }

        sql += " ORDER BY nm_barang ASC";

        return database.rawQuery(sql, args.toArray(new String[0]));
    }
}

