package com.insoft.laris.utils;

import com.insoft.laris.admin.cabang.CabangRequestJson;
import com.insoft.laris.admin.cabang.CabangResponseJson;
import com.insoft.laris.admin.cabang.hapus.CabangHapusRequestJson;
import com.insoft.laris.admin.cabang.hapus.CabangHapusResponseJson;
import com.insoft.laris.admin.cabang.tambah.CabangTambahRequestJson;
import com.insoft.laris.admin.cabang.tambah.CabangTambahResponseJson;
import com.insoft.laris.admin.konversi.KonversiStokRequestJson;
import com.insoft.laris.admin.konversi.KonversiStokResponseJson;
import com.insoft.laris.admin.konversi.detail.KonversiStokDetailRequestJson;
import com.insoft.laris.admin.konversi.detail.KonversiStokDetailResponseJson;
import com.insoft.laris.admin.konversi.hapus.KonversiStokHapusResponseJson;
import com.insoft.laris.admin.konversi.tambah.KonversiStokSimpanRequestJson;
import com.insoft.laris.admin.konversi.tambah.KonversiStokSimpanResponseJson;
import com.insoft.laris.admin.pembayaran.PembayaranHapusRequestJson;
import com.insoft.laris.admin.pembayaran.PembayaranHapusResponseJson;
import com.insoft.laris.admin.pembayaran.PembayaranRequestJson;
import com.insoft.laris.admin.pembayaran.PembayaranResponseJson;
import com.insoft.laris.admin.pembelian.PembelianHapusReponseJson;
import com.insoft.laris.admin.pembelian.PembelianHapusRequestJson;
import com.insoft.laris.admin.pembelian.PembelianRequestJson;
import com.insoft.laris.admin.pembelian.PembelianResponseJson;
import com.insoft.laris.admin.pembelian.tambah.PembelianSImpanRequestJson;
import com.insoft.laris.admin.pembelian.tambah.PembelianSimpanResponseJson;
import com.insoft.laris.admin.pengguna.PenggunaRequestJson;
import com.insoft.laris.admin.pengguna.PenggunaResponseJson;
import com.insoft.laris.admin.penjualan.PenjualanTelurRequest;
import com.insoft.laris.admin.penjualan.PenjualanTelurResponse;
import com.insoft.laris.admin.penjualan.detail.PenjualanTelurDetailResponse;
import com.insoft.laris.admin.piutang.PembayaranSimpanRequestJson;
import com.insoft.laris.admin.piutang.PembayaranSimpanResponseJson;
import com.insoft.laris.admin.piutang.PiutangRequestJson;
import com.insoft.laris.admin.piutang.PiutangResponseJson;
import com.insoft.laris.admin.stok.LaporanStokCabangRequest;
import com.insoft.laris.admin.stok.LaporanStokCabangResponse;
import com.insoft.laris.admin.supplier.SupplierRequestJson;
import com.insoft.laris.admin.supplier.SupplierResponseJson;
import com.insoft.laris.admin.supplier.hapus.SupplierHapusRequestJson;
import com.insoft.laris.admin.supplier.hapus.SupplierHapusResponseJson;
import com.insoft.laris.admin.supplier.tambah.SupplierTambahRequestJson;
import com.insoft.laris.admin.supplier.tambah.SupplierTambahResponseJson;
import com.insoft.laris.admin.transfer.detail.TransferStokDetailRequest;
import com.insoft.laris.admin.transfer.detail.TransferStokDetailResponse;
import com.insoft.laris.admin.transfer.hapus.TransferStokBatalRequest;
import com.insoft.laris.admin.transfer.tambah.TransferCabangResponse;
import com.insoft.laris.admin.transfer.TransferStokListRequest;
import com.insoft.laris.admin.transfer.TransferStokListResponse;
import com.insoft.laris.admin.transfer.tambah.TransferStokRequest;
import com.insoft.laris.admin.transfer.tambah.TransferStokResponse;
import com.insoft.laris.json.BarangResponseJson;
import com.insoft.laris.json.BarcodeCekRequestJson;
import com.insoft.laris.json.BarcodeCekResponseJson;
import com.insoft.laris.json.BarcodeRequestJson;
import com.insoft.laris.json.BarcodeResponseJson;
import com.insoft.laris.json.CustomerRequestJson;
import com.insoft.laris.json.CustomerResponseJson;
import com.insoft.laris.json.DetailRequestJson;
import com.insoft.laris.json.DetailResponseJson;
import com.insoft.laris.json.GeneralResponseJson;
import com.insoft.laris.json.HapusItemRequestJson;
import com.insoft.laris.json.HapusItemResponseJson;
import com.insoft.laris.json.HapusProdukRequestJson;
import com.insoft.laris.json.HapusProdukResponseJson;
import com.insoft.laris.json.HoldPenjualanResponseJson;
import com.insoft.laris.json.KategoriResponseJson;
import com.insoft.laris.json.LoginRequestJson;
import com.insoft.laris.json.LoginResponseJson;
import com.insoft.laris.json.PelangganRequestJson;
import com.insoft.laris.json.PelangganResponseJson;
import com.insoft.laris.json.PenggunaTransferRequestJson;
import com.insoft.laris.json.PenggunaTransferResponseJson;
import com.insoft.laris.json.PenjualanRequestJson;
import com.insoft.laris.json.PenjualanResponseJson;
import com.insoft.laris.json.PerInvoiceRequestJson;
import com.insoft.laris.json.PerInvoiceResponseJson;
import com.insoft.laris.json.ProdukRequestJson;
import com.insoft.laris.json.ProdukResponseJson;
import com.insoft.laris.json.SalesMonthResponseJson;
import com.insoft.laris.json.SalesRequestJson;
import com.insoft.laris.json.SalesResponseJson;
import com.insoft.laris.json.SalesTanggalRequestJson;
import com.insoft.laris.json.SalesTodayItemResponseJson;
import com.insoft.laris.json.SalesTodayRequestJson;
import com.insoft.laris.json.SalesTodayResponseJson;
import com.insoft.laris.json.SatuanResponseJson;
import com.insoft.laris.json.SimpanProdukRequestJson;
import com.insoft.laris.json.SimpanProdukResponseJson;
import com.insoft.laris.json.SubmitRequestJson;
import com.insoft.laris.json.SubmitResponseJson;
import com.insoft.laris.json.TransferPenjualanRequestJson;
import com.insoft.laris.json.TransferPenjualanResponseJson;
import com.insoft.laris.json.UpadateItemResponseJson;
import com.insoft.laris.json.UpdateItemRequestJson;
import com.insoft.laris.report.summary.SummaryRequest;
import com.insoft.laris.report.summary.SummaryResponse;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.Headers;
import retrofit2.http.POST;

public interface RegisterAPI {
    @Headers("Content-Type: application/json")

    @POST("submit_penjualan")
    Call<SubmitResponseJson> submit_penjualan(@Body SubmitRequestJson param);

    @POST("login")
    Call<LoginResponseJson> login(@Body LoginRequestJson param);

    @POST("get_produk")
    Call<BarcodeResponseJson> get_produk(@Body BarcodeRequestJson param);

    @POST("get_produk_by_kode")
    Call<ProdukResponseJson> get_produk_by_kode(@Body ProdukRequestJson param);

    @POST("daftar_barang")
    Call<BarangResponseJson> daftar_barang(@Body CustomerRequestJson param);

    @POST("daftar_barang")
    Call<BarangResponseJson> product_list(@Body CustomerRequestJson param);

    @POST("daftar_pelanggan")
    Call<CustomerResponseJson> get_customer(@Body CustomerRequestJson param);


    @POST("tambah_pelanggan")
    Call<PelangganResponseJson> tambah_pelanggan (@Body PelangganRequestJson param);

    @POST("hapus_pelanggan")
    Call<PelangganResponseJson> hapus_pelanggan (@Body PelangganRequestJson param);

    @POST("update_pelanggan")
    Call<PelangganResponseJson> update_pelanggan (@Body PelangganRequestJson param);

    @GET("hold_penjualan")
    Call<HoldPenjualanResponseJson> hold_penjualan();

    @POST("hold_by_id")
    Call<PenjualanResponseJson> penjualan(@Body PenjualanRequestJson param);

    @POST("transfer_penjualan")
    Call<TransferPenjualanResponseJson> transfer(@Body TransferPenjualanRequestJson param);

    @POST("update_item")
    Call<UpadateItemResponseJson> update_item(@Body UpdateItemRequestJson param);

    @POST("hapus_item")
    Call<HapusItemResponseJson> hapus_item(@Body HapusItemRequestJson param);

    @GET("list_kategori")
    Call<KategoriResponseJson> list_kategori();

    @GET("list_satuan")
    Call<SatuanResponseJson> list_satuan();

    @POST("simpan_produk")
    Call<SimpanProdukResponseJson> simpan_produk(@Body SimpanProdukRequestJson param);

    @POST("update_produk")
    Call<SimpanProdukResponseJson> update_produk(@Body SimpanProdukRequestJson param);

    @POST("hapus_produk")
    Call<HapusProdukResponseJson> hapus_produk(@Body HapusProdukRequestJson param);

    @POST("cek_barcode")
    Call<BarcodeCekResponseJson> cek_barcode(@Body BarcodeCekRequestJson param);

    @POST("kirim_penjualan_ke_server")
    Call<SalesResponseJson> kirim_penjualan_ke_server(@Body SalesRequestJson param);

    @POST("salestoday")
    Call<SalesTodayResponseJson> salestoday(@Body SalesTodayRequestJson param);

    @POST("salestodayitem")
    Call<SalesTodayItemResponseJson> salestodayitem(@Body SalesTodayRequestJson param);

    @POST("detailinvoice")
    Call<DetailResponseJson> detailinvoice(@Body DetailRequestJson param);

    @POST("salestanggal")
    Call<SalesMonthResponseJson> salestanggal(@Body SalesTanggalRequestJson param);

    @POST("salestanggalitem")
    Call<SalesTodayItemResponseJson> salestanggalitem(@Body SalesTanggalRequestJson param);

    @POST("perinvoice")
    Call<PerInvoiceResponseJson> perinvoice(@Body PerInvoiceRequestJson param);

    @POST("daftar_pengguna")
    Call<PenggunaResponseJson> get_daftar_pengguna(@Body PenggunaRequestJson param);

    @POST("tambah_pengguna")
    Call<GeneralResponseJson> tambahPengguna(@Body PenggunaRequestJson param);

    @POST("update_pengguna")
    Call<GeneralResponseJson> updatePengguna(@Body PenggunaRequestJson param);

    @POST("delete_pengguna")
    Call<GeneralResponseJson> deletePengguna(@Body PenggunaRequestJson param);

    @POST("piutang_list")
    Call<PiutangResponseJson> piutangList(@Body PiutangRequestJson param);

    @POST("pembayaran_list")
    Call<PembayaranResponseJson> pembayaranList(@Body PembayaranRequestJson param);

    @POST("tambah_pembayaran")
    Call<PembayaranSimpanResponseJson> tambah_pembayaran(@Body PembayaranSimpanRequestJson param);

    @POST("hapus_pembayaran")
    Call<PembayaranHapusResponseJson> hapus_pembayaran(@Body PembayaranHapusRequestJson param);


    @POST("pengguna_list")
    Call<PenggunaTransferResponseJson> pengguna_list(@Body PenggunaTransferRequestJson param);


    @POST("supplier_list")
    Call<SupplierResponseJson> supplier_list(@Body SupplierRequestJson param);



    @POST("supplier_tambah")
    Call<SupplierTambahResponseJson> supplier_tambah(@Body SupplierTambahRequestJson param);

    @POST("supplier_update")
    Call<SupplierTambahResponseJson> supplier_update(@Body SupplierTambahRequestJson param);

    @POST("supplier_hapus")
    Call<SupplierHapusResponseJson> supplier_hapus(@Body SupplierHapusRequestJson param);

    @POST("pembelian_list")
    Call<PembelianResponseJson> pembelian_list(@Body PembelianRequestJson param);

    @POST("pembelian_simpan")
    Call<PembelianSimpanResponseJson> pembelian_simpan(@Body PembelianSImpanRequestJson param);

    @POST("pembelian_hapus")
    Call<PembelianHapusReponseJson> pembelian_hapus(@Body PembelianHapusRequestJson param);

    @POST("cabang_list")
    Call<CabangResponseJson> cabang_list(@Body CabangRequestJson param);

    @POST("cabang_hapus")
    Call<CabangHapusResponseJson> cabang_hapus(@Body CabangHapusRequestJson param);

    @POST("cabang_tambah")
    Call<CabangTambahResponseJson> cabang_tambah(
            @Body CabangTambahRequestJson param
    );

    @POST("cabang_update")
    Call<CabangTambahResponseJson> cabang_update(
            @Body CabangTambahRequestJson param
    );

    @POST("konversi_stok_list")
    Call<KonversiStokResponseJson> konversi_stok_list(@Body KonversiStokRequestJson param);

    @POST("konversi_stok_simpan")
    Call<KonversiStokSimpanResponseJson> konversi_stok_simpan(
            @Body KonversiStokSimpanRequestJson param
    );
    @POST("konversi_stok_detail")
    Call<KonversiStokDetailResponseJson> konversi_stok_detail(
            @Body KonversiStokDetailRequestJson param
    );

    @POST("konversi_stok_hapus")
    Call<KonversiStokHapusResponseJson> konversi_stok_hapus(
            @Body KonversiStokDetailRequestJson param
    );


    @POST("laporan_stok_semua_cabang")
    Call<LaporanStokCabangResponse> laporan_stok_semua_cabang(
            @Body LaporanStokCabangRequest param
    );

    @POST("transfer_stok_list")
    Call<TransferStokListResponse> transfer_stok_list(
            @Body TransferStokListRequest request
    );

    @POST("transfer_stok_cabang")
    Call<TransferCabangResponse> transfer_stok_cabang(
            @Body CustomerRequestJson request
    );

    @POST("transfer_stok_simpan")
    Call<TransferStokResponse> transfer_stok_simpan(
            @Body TransferStokRequest request
    );



    @POST("transfer_stok_detail")
    Call<TransferStokDetailResponse> transfer_stok_detail(
            @Body TransferStokDetailRequest request
    );

    @POST("transfer_stok_batal")
    Call<TransferStokResponse> transfer_stok_batal(
            @Body TransferStokBatalRequest request
    );


    @POST("penjualan_telur_list")
    Call<PenjualanTelurResponse> penjualan_telur_list(
            @Body PenjualanTelurRequest param
    );



    @POST("penjualan_telur_detail")
    Call<PenjualanTelurDetailResponse> penjualan_telur_detail(
            @Body PenjualanTelurRequest param
    );

    @POST("penjualan_telur_simpan")
    Call<PenjualanTelurResponse> penjualan_telur_simpan(
            @Body PenjualanTelurRequest param
    );

    @POST("penjualan_telur_update")
    Call<PenjualanTelurResponse> penjualan_telur_update(
            @Body PenjualanTelurRequest param
    );

    @POST("penjualan_telur_hapus")
    Call<PenjualanTelurResponse> penjualan_telur_hapus(
            @Body PenjualanTelurRequest param
    );



    // SUMMARY PENJUALAN

    @POST("summary_dashboard")
    Call<SummaryResponse<Object>> summary_dashboard(
            @Body SummaryRequest param
    );

    @POST("summary_per_cabang")
    Call<SummaryResponse<SummaryResponse.CabangItem>> summary_per_cabang(
            @Body SummaryRequest param
    );

    @POST("summary_per_item")
    Call<SummaryResponse<SummaryResponse.ItemPenjualan>> summary_per_item(
            @Body SummaryRequest param
    );

    @POST("summary_perbandingan_cabang")
    Call<SummaryResponse<SummaryResponse.PerbandinganItem>> summary_perbandingan_cabang(
            @Body SummaryRequest param
    );



}
