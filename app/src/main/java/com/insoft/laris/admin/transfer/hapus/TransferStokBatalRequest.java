package com.insoft.laris.admin.transfer.hapus;

public class TransferStokBatalRequest {

    private String kd_user;
    private String transfer_id;

    public TransferStokBatalRequest(
            String kd_user,
            String transfer_id
    ) {
        this.kd_user = kd_user;
        this.transfer_id = transfer_id;
    }

    public String getKd_user() {
        return kd_user;
    }

    public String getTransfer_id() {
        return transfer_id;
    }
}