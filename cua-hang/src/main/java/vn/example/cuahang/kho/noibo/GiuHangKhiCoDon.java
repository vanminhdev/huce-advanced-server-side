package vn.example.cuahang.kho.noibo;

import org.springframework.modulith.events.ApplicationModuleListener;
import org.springframework.stereotype.Component;
import vn.example.cuahang.donhang.DonHangDaTao;

@Component
class GiuHangKhiCoDon {
    private final KhoService kho;

    GiuHangKhiCoDon(KhoService kho) {
        this.kho = kho;
    }

    @ApplicationModuleListener
    void khi(DonHangDaTao e) {
        kho.giuHang(e.donId(), e.dong());
    }
}
