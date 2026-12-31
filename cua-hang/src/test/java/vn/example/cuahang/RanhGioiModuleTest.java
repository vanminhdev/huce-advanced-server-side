package vn.example.cuahang;

import org.junit.jupiter.api.Test;
import org.springframework.modulith.core.ApplicationModules;
import org.springframework.modulith.docs.Documenter;

class RanhGioiModuleTest {
    ApplicationModules modules =
        ApplicationModules.of(CuaHangApplication.class);

    @Test
    void khongViPhamRanhGioi() {
        modules.verify();
    }

    @Test
    void sinhTaiLieu() {
        new Documenter(modules).writeDocumentation();
    }
}
