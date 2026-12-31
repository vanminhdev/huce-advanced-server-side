package khuyenmai;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class GiamCoDinhTest {
    @Test
    void tinhMucGiam() {
        var don = new DonHang(300_000, "THUONG");
        assertThat(new GiamCoDinh().apDung(don)).isTrue();
        assertThat(new GiamCoDinh().soTienGiam(don)).isEqualTo(50_000);
    }
}
