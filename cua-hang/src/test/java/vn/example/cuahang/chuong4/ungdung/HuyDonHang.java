package vn.example.cuahang.chuong4.ungdung;

import java.time.Clock;
import vn.example.cuahang.chuong4.mien.DonHang;
import vn.example.cuahang.chuong4.mien.KhoDonHang;

public class HuyDonHang {
    private final KhoDonHang kho;
    private final Clock dongHo;

    public HuyDonHang(KhoDonHang kho, Clock dongHo) {
        this.kho = kho;
        this.dongHo = dongHo;
    }

    public void thucHien(String ma) {
        DonHang don = kho.tim(ma);
        don.huy(dongHo.instant());
        kho.luu(don);
    }
}
