package khuyenmai;

import org.springframework.stereotype.Component;

@Component
class GiamCoDinh implements KhuyenMai {
    public boolean apDung(DonHang don) { return don.tong() >= 300_000; }
    public long soTienGiam(DonHang don) { return 50_000; }
}
