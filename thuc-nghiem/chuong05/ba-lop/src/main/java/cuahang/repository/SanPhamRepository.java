package cuahang.repository;

import cuahang.entity.SanPham;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Repository;

@Repository
public class SanPhamRepository {
    private final Map<String, SanPham> ds = new ConcurrentHashMap<>(Map.of("BUT", new SanPham("BUT", 5_000, 100)));

    public SanPham tim(String id) { return ds.get(id); }
    public void luu(SanPham sp) { ds.put(sp.id(), sp); }
}
