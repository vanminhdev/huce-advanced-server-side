package vn.example.cuahang.donhang;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

import java.time.Duration;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.modulith.events.IncompleteEventPublications;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("dev")
class LuongDatHangTest {
    @Autowired DonHangApi donHang;
    @Autowired JdbcClient db;
    @Autowired IncompleteEventPublications chuaXong;

    @Test
    void giuHangSauKhiDonDuocLuu() {
        UUID sp = nhapKho(10);
        donHang.tao(lenh(sp, 3));
        await().untilAsserted(() -> assertThat(ton(sp)).isEqualTo(7));
    }

    @Test
    void hetHangThiSuKienThatBaiVaGuiLaiDuoc() {
        UUID sp = nhapKho(1);
        UUID don = donHang.tao(lenh(sp, 2));
        await().untilAsserted(() -> assertThat(trangThai(don, "kho")).isEqualTo("FAILED"));
        assertThat(ton(sp)).isEqualTo(1);

        db.sql("UPDATE kho.ton SET so_luong = 5 WHERE san_pham_id = :sp").param("sp", sp).update();
        chuaXong.resubmitIncompletePublications(e -> true);

        await().atMost(Duration.ofSeconds(10))
            .untilAsserted(() -> assertThat(ton(sp)).isEqualTo(3));
        await().untilAsserted(() -> assertThat(trangThai(don, "kho")).isEqualTo("COMPLETED"));
        // Bộ xử lý của module khác không bị ảnh hưởng bởi lỗi ở kho
        assertThat(trangThai(don, "tichdiem")).isEqualTo("COMPLETED");
    }

    private LenhTaoDon lenh(UUID sp, int soLuong) {
        return new LenhTaoDon(UUID.randomUUID(),
            List.of(new LenhTaoDon.Dong(sp, "Bút", 5_000, soLuong)));
    }

    private UUID nhapKho(int soLuong) {
        UUID sp = UUID.randomUUID();
        db.sql("INSERT INTO kho.ton VALUES (:sp, :sl)").param("sp", sp).param("sl", soLuong).update();
        return sp;
    }

    private int ton(UUID sp) {
        return db.sql("SELECT so_luong FROM kho.ton WHERE san_pham_id = :sp")
            .param("sp", sp).query(Integer.class).single();
    }

    private String trangThai(UUID don, String module) {
        return db.sql("""
            SELECT status FROM event_publication
            WHERE serialized_event LIKE :don AND listener_id LIKE :m
            """).param("don", "%" + don + "%").param("m", "%." + module + ".%")
            .query(String.class).optional().orElse("");
    }
}
