package vn.example.cuahang.kho.noibo;

import java.time.Duration;
import java.util.List;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;
import vn.example.cuahang.donhang.DonHangDaTao;

@Service
class KhoService {
    private final JdbcClient db;
    private final Duration tre;   // độ trễ giả lập cho thực nghiệm chương 7

    KhoService(JdbcClient db, @Value("${kho.tre-xu-ly:0s}") Duration tre) {
        this.db = db;
        this.tre = tre;
    }

    void giuHang(UUID donId, List<DonHangDaTao.Dong> dong) {
        cho();
        for (DonHangDaTao.Dong d : dong) {
            int moi = db.sql("""
                INSERT INTO kho.giu_hang (don_id, san_pham_id, so_luong)
                VALUES (:don, :sp, :sl)
                ON CONFLICT (don_id, san_pham_id) DO NOTHING
                """)
                .param("don", donId).param("sp", d.sanPhamId())
                .param("sl", d.soLuong()).update();
            if (moi == 0) continue;               // đã giữ hàng cho đơn này
            int tru = db.sql("""
                UPDATE kho.ton SET so_luong = so_luong - :sl
                WHERE san_pham_id = :sp AND so_luong >= :sl
                """)
                .param("sl", d.soLuong()).param("sp", d.sanPhamId()).update();
            if (tru == 0) throw new HetHang(d.sanPhamId());
        }
    }

    private void cho() {
        try {
            Thread.sleep(tre);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException(e);
        }
    }

    static class HetHang extends RuntimeException {
        HetHang(UUID sanPhamId) {
            super("Không đủ hàng: " + sanPhamId);
        }
    }
}
