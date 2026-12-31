package cuahang.service;

import cuahang.entity.DonHang;
import cuahang.repository.DonHangRepository;
import cuahang.repository.SanPhamRepository;
import org.springframework.stereotype.Service;

@Service
public class DonHangService {
    private final DonHangRepository donHang;
    private final SanPhamRepository sanPham;
    private final TichDiemService tichDiem;

    public DonHangService(DonHangRepository donHang, SanPhamRepository sanPham, TichDiemService tichDiem) {
        this.donHang = donHang;
        this.sanPham = sanPham;
        this.tichDiem = tichDiem;
    }

    public DonHang tao(String khachId, String sanPhamId, int soLuong) {
        var sp = sanPham.tim(sanPhamId);
        sanPham.luu(sp.bot(soLuong));
        var don = donHang.luu(new DonHang(donHang.maMoi(), khachId, sanPhamId, soLuong, sp.donGia() * soLuong));
        tichDiem.tinhLai(khachId);
        return don;
    }
}
