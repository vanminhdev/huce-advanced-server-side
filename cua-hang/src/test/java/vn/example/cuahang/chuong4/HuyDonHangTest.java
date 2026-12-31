package vn.example.cuahang.chuong4;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.lang.syntax.ArchRuleDefinition;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.Test;
import vn.example.cuahang.chuong4.mien.DonHang;
import vn.example.cuahang.chuong4.mien.DonHang.TrangThai;
import vn.example.cuahang.chuong4.mien.KhoDonHang;
import vn.example.cuahang.chuong4.ungdung.HuyDonHang;

class HuyDonHangTest {
    static class KhoTrongBoNho implements KhoDonHang {
        final Map<String, DonHang> du = new HashMap<>();
        public DonHang tim(String ma) { return du.get(ma); }
        public void luu(DonHang don) { du.put(don.ma(), don); }
    }

    KhoTrongBoNho kho = new KhoTrongBoNho();
    Instant gioGiao = Instant.parse("2027-01-10T10:00:00Z");

    HuyDonHang luc(String thoiDiem) {
        return new HuyDonHang(kho, Clock.fixed(Instant.parse(thoiDiem), ZoneOffset.UTC));
    }

    @Test
    void huyDuocKhiConDungHaiTieng() {
        kho.luu(new DonHang("D1", gioGiao, TrangThai.MOI));
        luc("2027-01-10T08:00:00Z").thucHien("D1");
        assertThat(kho.tim("D1").trangThai()).isEqualTo(TrangThai.DA_HUY);
    }

    @Test
    void khongHuyDuocKhiConMotTieng59Phut() {
        kho.luu(new DonHang("D1", gioGiao, TrangThai.MOI));
        assertThatThrownBy(() -> luc("2027-01-10T08:01:00Z").thucHien("D1"))
            .isInstanceOf(DonHang.QuyTacBiViPham.class);
    }

    @Test
    void tangMienKhongPhuThuocFramework() {
        ArchRuleDefinition.noClasses().that().resideInAPackage("..mien..")
            .should().dependOnClassesThat()
            .resideInAnyPackage("org.springframework..", "jakarta.persistence..", "..ungdung..", "..hatang..")
            .check(new ClassFileImporter().importPackages("vn.example.cuahang.chuong4"));
    }
}
