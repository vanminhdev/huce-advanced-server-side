package khuyenmai;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

class TinhGiaTest {
    record Giam(boolean apDung, long soTien) implements KhuyenMai {
        public boolean apDung(DonHang don) { return apDung; }
        public long soTienGiam(DonHang don) { return soTien; }
    }

    DonHang don = new DonHang(1_000_000, "THUONG");

    @Test
    void khongCoKhuyenMaiPhuHopThiKhongGiam() {
        assertThat(new TinhGia(List.of(new Giam(false, 1))).tongSauGiam(don)).isEqualTo(1_000_000);
    }

    @Test
    void chonMucGiamCaoNhat() {
        assertThat(new TinhGia(List.of(new Giam(true, 1), new Giam(true, 2))).tongSauGiam(don)).isEqualTo(999_998);
    }

    @Test
    void springTiemMoiKhuyenMai() {
        try (var c = new AnnotationConfigApplicationContext("khuyenmai")) {
            assertThat(c.getBean(TinhGia.class).tongSauGiam(don)).isEqualTo(900_000);
        }
    }
}
