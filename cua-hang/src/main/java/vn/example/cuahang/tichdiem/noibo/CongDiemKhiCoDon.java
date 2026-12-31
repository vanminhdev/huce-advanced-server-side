package vn.example.cuahang.tichdiem.noibo;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.modulith.events.ApplicationModuleListener;
import org.springframework.stereotype.Component;
import vn.example.cuahang.donhang.DonHangDaTao;
@Component
class CongDiemKhiCoDon {
    private final JdbcClient db;
    CongDiemKhiCoDon(JdbcClient db) { this.db = db; }

    @ApplicationModuleListener
    void khi(DonHangDaTao e) {
        int moi = db.sql("""
            INSERT INTO tichdiem.su_kien_da_xu_ly (don_id)
            VALUES (:don) ON CONFLICT DO NOTHING
            """).param("don", e.donId()).update();
        if (moi == 0) return;                 // đã cộng điểm cho đơn này
        db.sql("""
            INSERT INTO tichdiem.diem (khach_id, so_diem) VALUES (:khach, 1)
            ON CONFLICT (khach_id)
            DO UPDATE SET so_diem = tichdiem.diem.so_diem + 1
            """).param("khach", e.khachId()).update();
    }
}
