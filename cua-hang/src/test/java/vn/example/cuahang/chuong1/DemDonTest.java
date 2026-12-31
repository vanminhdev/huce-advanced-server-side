package vn.example.cuahang.chuong1;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicLong;
import org.junit.jupiter.api.Test;

class DemDonTest {
    static class DemSai {
        private long soDon;
        void tang() { soDon++; }          // đọc, cộng, ghi: ba bước rời nhau
        long lay() { return soDon; }
    }

    static class DemDung {
        private final AtomicLong soDon = new AtomicLong();
        void tang() { soDon.incrementAndGet(); }
        long lay() { return soDon.get(); }
    }

    @Test
    void tamLuongCungDem() {
        DemSai sai = new DemSai();
        DemDung dung = new DemDung();
        chay(sai::tang);
        chay(dung::tang);
        System.out.println("Không đồng bộ: " + sai.lay() + "; AtomicLong: " + dung.lay());
        assertThat(dung.lay()).isEqualTo(800_000);
    }

    @Test
    void deQuyKhongDiemDung() {
        assertThatThrownBy(DemDonTest::goi).isInstanceOf(StackOverflowError.class);
    }

    static int goi() { return goi() + 1; }

    static void chay(Runnable viec) {
        try (ExecutorService luong = Executors.newFixedThreadPool(8)) {
            for (int i = 0; i < 8; i++) {
                luong.submit(() -> {
                    for (int k = 0; k < 100_000; k++) viec.run();
                });
            }
        }
    }
}
