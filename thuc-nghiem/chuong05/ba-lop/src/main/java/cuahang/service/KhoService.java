package cuahang.service;

import cuahang.repository.DonHangRepository;
import cuahang.repository.SanPhamRepository;
import org.springframework.stereotype.Service;

@Service
public class KhoService {
    private final SanPhamRepository sanPham;
    private final DonHangRepository donHang;

    public KhoService(SanPhamRepository sanPham, DonHangRepository donHang) {
        this.sanPham = sanPham;
        this.donHang = donHang;
    }

    public String tinhTrang(String sanPhamId) {
        return "tồn " + sanPham.tim(sanPhamId).ton() + ", đã bán " + donHang.daBan(sanPhamId);
    }
}
