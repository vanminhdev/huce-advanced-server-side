package cuahang.repository;

import cuahang.entity.DiemThuong;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Repository;

@Repository
public class DiemThuongRepository {
    private final Map<String, DiemThuong> ds = new ConcurrentHashMap<>();

    public DiemThuong tim(String khachId) { return ds.getOrDefault(khachId, new DiemThuong(khachId, 0)); }
    public void luu(DiemThuong diem) { ds.put(diem.khachId(), diem); }
}
