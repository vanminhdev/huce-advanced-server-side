package vn.example.cuahang.tichdiem;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.modulith.test.ApplicationModuleTest;
import org.springframework.modulith.test.Scenario;
import org.springframework.test.context.ActiveProfiles;
import vn.example.cuahang.donhang.DonHangDaTao;

@ApplicationModuleTest
@ActiveProfiles("dev")
class TichDiemTest {
    @Autowired
    JdbcClient db;

    @Test
    void congDiemMotLanDuNhanBaLan(Scenario kichBan) {
        UUID khach = UUID.randomUUID();
        var suKien = new DonHangDaTao(UUID.randomUUID(), khach, List.of());

        for (int i = 0; i < 3; i++) {
            kichBan.publish(suKien)
                .andWaitForStateChange(() -> diem(khach), d -> d > 0)
                .andVerify(d -> assertThat(d).isEqualTo(1));
        }
    }

    int diem(UUID khach) {
        return db.sql("SELECT so_diem FROM tichdiem.diem WHERE khach_id = :k")
            .param("k", khach).query(Integer.class).optional().orElse(0);
    }
}
