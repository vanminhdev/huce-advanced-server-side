package khuyenmai;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class GiamPhanTramTest {
    @Test
    void tinhMucGiam() {
        var don = new DonHang(1_000_000, "THUONG");
        assertThat(new GiamPhanTram().apDung(don)).isTrue();
        assertThat(new GiamPhanTram().soTienGiam(don)).isEqualTo(100_000);
    }
}
