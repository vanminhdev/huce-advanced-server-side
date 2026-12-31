package cuahang.repository;

import cuahang.entity.DonHang;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import org.springframework.stereotype.Repository;

@Repository
public class DonHangRepository {
    private final List<DonHang> ds = new CopyOnWriteArrayList<>();

    public DonHang luu(DonHang don) { ds.add(don); return don; }
    public long maMoi() { return ds.size() + 1L; }
    public List<DonHang> theoKhach(String khachId) { return ds.stream().filter(d -> d.khachId().equals(khachId)).toList(); }
    public int daBan(String sanPhamId) { return ds.stream().filter(d -> d.sanPhamId().equals(sanPhamId)).mapToInt(DonHang::soLuong).sum(); }
}
