package khuyenmai;

import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class TinhGia {
    private final List<KhuyenMai> khuyenMai;

    TinhGia(List<KhuyenMai> khuyenMai) { this.khuyenMai = khuyenMai; }

    public long tongSauGiam(DonHang don) {
        long giam = khuyenMai.stream()
            .filter(k -> k.apDung(don))
            .mapToLong(k -> k.soTienGiam(don))
            .max().orElse(0);
        return Math.max(0, don.tong() - giam);
    }
}
