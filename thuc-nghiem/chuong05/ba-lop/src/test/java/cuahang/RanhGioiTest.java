package cuahang;

import org.junit.jupiter.api.Test;
import org.springframework.modulith.core.ApplicationModules;
import org.springframework.modulith.docs.Documenter;

class RanhGioiTest {
    @Test
    void demViPham() {
        var modules = ApplicationModules.of(CuaHangApplication.class);
        var viPham = modules.detectViolations().getMessages();
        System.out.println("Module: " + modules.stream().map(m -> m.getIdentifier().toString()).sorted().toList());
        System.out.println("Số vi phạm: " + viPham.size());
        viPham.forEach(v -> System.out.println("  * " + v.replace("\n", "\n    ")));
        new Documenter(modules).writeModulesAsPlantUml();
    }
}
