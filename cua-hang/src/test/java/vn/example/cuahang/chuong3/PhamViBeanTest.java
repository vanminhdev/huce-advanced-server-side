package vn.example.cuahang.chuong3;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.BeanCurrentlyInCreationException;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

class PhamViBeanTest {
    @Component @Scope("prototype")
    static class BoDung {}

    @Component
    static class TiemTrucTiep {
        final BoDung bo;
        TiemTrucTiep(BoDung bo) { this.bo = bo; }
    }

    @Component
    static class QuaProvider {
        final ObjectProvider<BoDung> bo;
        QuaProvider(ObjectProvider<BoDung> bo) { this.bo = bo; }
    }

    @Test
    void demSoDoiTuong() {
        try (var c = new AnnotationConfigApplicationContext(
                BoDung.class, TiemTrucTiep.class, QuaProvider.class)) {
            Set<BoDung> trucTiep = new HashSet<>();
            Set<BoDung> provider = new HashSet<>();
            for (int i = 0; i < 10; i++) {
                trucTiep.add(c.getBean(TiemTrucTiep.class).bo);
                provider.add(c.getBean(QuaProvider.class).bo.getObject());
            }
            System.out.println("Tiêm trực tiếp: " + trucTiep.size()
                + "; ObjectProvider: " + provider.size());
            assertThat(trucTiep).hasSize(1);
            assertThat(provider).hasSize(10);
        }
    }

    static int khoiTao, huy;

    @Component
    static class Chung {
        @PostConstruct void mo() { khoiTao++; }
        @PreDestroy void dong() { huy++; }
    }

    @Component @Scope("prototype")
    static class Rieng {
        @PostConstruct void mo() { khoiTao++; }
        @PreDestroy void dong() { huy++; }
    }

    @Test
    void prototypeKhongDuocGoiHamHuy() {
        try (var c = new AnnotationConfigApplicationContext(Chung.class, Rieng.class)) {
            c.getBean(Rieng.class);
        }
        assertThat(khoiTao).isEqualTo(2);
        assertThat(huy).isEqualTo(1);
    }

    @Component static class A { A(B b) {} }
    @Component static class B { B(A a) {} }

    @Test
    void phuThuocVongQuaHamTaoBiPhatHien() {
        assertThatThrownBy(() -> new AnnotationConfigApplicationContext(A.class, B.class))
            .hasRootCauseInstanceOf(BeanCurrentlyInCreationException.class);
    }
}
