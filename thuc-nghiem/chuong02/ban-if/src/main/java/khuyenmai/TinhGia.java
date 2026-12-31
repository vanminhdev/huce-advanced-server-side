package khuyenmai;

import org.springframework.stereotype.Service;

@Service
public class TinhGia {
    public long tongSauGiam(DonHang don) {
        long giam = 0;
        if (don.tong() >= 500_000) {
            giam = Math.max(giam, don.tong() * 10 / 100);
        }
        if (don.tong() >= 300_000) {
            giam = Math.max(giam, 50_000);
        }
        return Math.max(0, don.tong() - giam);
    }
}
