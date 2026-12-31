package khuyenmai;

import org.springframework.stereotype.Component;

@Component
class GiamPhanTram implements KhuyenMai {
    public boolean apDung(DonHang don) { return don.tong() >= 500_000; }
    public long soTienGiam(DonHang don) { return don.tong() * 10 / 100; }
}
