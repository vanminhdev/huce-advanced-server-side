package vn.example.cuahang.chuong2;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.junit.jupiter.api.Test;

class KhuyenMaiTest {
    record DonHang(long tong, String hang) {}

    interface KhuyenMai {
        boolean apDung(DonHang don);
        long soTienGiam(DonHang don);
    }

    static class GiamPhanTram implements KhuyenMai {
        public boolean apDung(DonHang don) { return don.tong() >= 500_000; }
        public long soTienGiam(DonHang don) { return don.tong() * 10 / 100; }
    }

    static class GiamTheoHang implements KhuyenMai {
        public boolean apDung(DonHang don) { return don.hang().equals("VANG"); }
        public long soTienGiam(DonHang don) { return don.tong() * 15 / 100; }
    }

    static class TinhGia {
        private final List<KhuyenMai> khuyenMai;
        TinhGia(List<KhuyenMai> khuyenMai) { this.khuyenMai = khuyenMai; }

        long tongSauGiam(DonHang don) {
            long giam = khuyenMai.stream()
                .filter(k -> k.apDung(don))
                .mapToLong(k -> k.soTienGiam(don))
                .max().orElse(0);
            return Math.max(0, don.tong() - giam);
        }
    }

    TinhGia tinhGia = new TinhGia(List.of(new GiamPhanTram(), new GiamTheoHang()));

    @Test
    void duoiNguongThiKhongGiam() {
        assertThat(tinhGia.tongSauGiam(new DonHang(499_999, "THUONG"))).isEqualTo(499_999);
    }

    @Test
    void chonMucGiamCaoNhat() {
        assertThat(tinhGia.tongSauGiam(new DonHang(1_000_000, "VANG"))).isEqualTo(850_000);
    }
}
