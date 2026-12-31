package cuahang.service;

import cuahang.entity.DiemThuong;
import cuahang.entity.DonHang;
import cuahang.repository.DiemThuongRepository;
import cuahang.repository.DonHangRepository;
import org.springframework.stereotype.Service;

@Service
public class TichDiemService {
    private final DiemThuongRepository diem;
    private final DonHangRepository donHang;

    public TichDiemService(DiemThuongRepository diem, DonHangRepository donHang) {
        this.diem = diem;
        this.donHang = donHang;
    }

    public void tinhLai(String khachId) {
        long tong = donHang.theoKhach(khachId).stream().mapToLong(DonHang::tong).sum();
        diem.luu(new DiemThuong(khachId, tong / 1_000));
    }

    public long diem(String khachId) { return diem.tim(khachId).diem(); }
}
