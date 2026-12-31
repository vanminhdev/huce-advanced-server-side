package cuahang.controller;

import cuahang.entity.DonHang;
import cuahang.service.DonHangService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
class DonHangController {
    private final DonHangService donHang;
    DonHangController(DonHangService donHang) { this.donHang = donHang; }

    @PostMapping("/api/don-hang")
    DonHang tao(@RequestParam String khachId, @RequestParam String sanPhamId, @RequestParam int soLuong) {
        return donHang.tao(khachId, sanPhamId, soLuong);
    }
}
