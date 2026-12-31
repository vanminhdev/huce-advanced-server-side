package khuyenmai;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class TinhGiaTest {
    TinhGia tinhGia = new TinhGia();

    @Test
    void duoiNguongThiKhongGiam() {
        assertThat(tinhGia.tongSauGiam(new DonHang(299_999, "THUONG"))).isEqualTo(299_999);
    }

    @Test
    void giamPhanTram() {
        assertThat(tinhGia.tongSauGiam(new DonHang(1_000_000, "THUONG"))).isEqualTo(900_000);
    }

    @Test
    void giamCoDinh() {
        assertThat(tinhGia.tongSauGiam(new DonHang(300_000, "THUONG"))).isEqualTo(250_000);
    }
}
