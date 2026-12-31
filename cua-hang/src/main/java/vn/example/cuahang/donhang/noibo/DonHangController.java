package vn.example.cuahang.donhang.noibo;

import jakarta.validation.Valid;
import java.util.Map;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import vn.example.cuahang.donhang.DonHangApi;
import vn.example.cuahang.donhang.LenhTaoDon;

@RestController
@RequestMapping("/api/don-hang")
class DonHangController {
    private final DonHangApi donHang;

    DonHangController(DonHangApi donHang) {
        this.donHang = donHang;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    Map<String, UUID> tao(@Valid @RequestBody LenhTaoDon lenh) {
        return Map.of("id", donHang.tao(lenh));
    }
}
