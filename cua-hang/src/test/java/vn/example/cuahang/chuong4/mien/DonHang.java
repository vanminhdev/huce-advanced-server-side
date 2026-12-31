package vn.example.cuahang.chuong4.mien;

import java.time.Duration;
import java.time.Instant;

public class DonHang {
    public enum TrangThai { MOI, DA_GIAO, DA_HUY }

    public static class QuyTacBiViPham extends RuntimeException {
        public QuyTacBiViPham(String lyDo) { super(lyDo); }
    }

    private final String ma;
    private final Instant gioGiao;
    private TrangThai trangThai;

    public DonHang(String ma, Instant gioGiao, TrangThai trangThai) {
        this.ma = ma;
        this.gioGiao = gioGiao;
        this.trangThai = trangThai;
    }

    public void huy(Instant luc) {
        if (trangThai == TrangThai.DA_GIAO)
            throw new QuyTacBiViPham("Đơn đã giao không hủy được");
        if (Duration.between(luc, gioGiao).toMinutes() < 120)
            throw new QuyTacBiViPham("Chỉ hủy được trước giờ giao 2 tiếng");
        trangThai = TrangThai.DA_HUY;
    }

    public String ma() { return ma; }
    public TrangThai trangThai() { return trangThai; }
}
