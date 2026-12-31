package vn.example.cuahang.chuong4;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

import com.tngtech.archunit.core.importer.ClassFileImporter;
import org.junit.jupiter.api.Test;

class QuyTacPhuThuocTest {
    @Test
    void tangMienKhongPhuThuocFramework() {
        noClasses().that().resideInAPackage("..mien..")
            .should().dependOnClassesThat()
            .resideInAnyPackage("org.springframework..", "jakarta.persistence..")
            .check(new ClassFileImporter().importPackages("vn.example.cuahang"));
    }
}
