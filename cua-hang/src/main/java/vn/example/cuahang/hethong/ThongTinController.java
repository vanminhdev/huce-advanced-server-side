package vn.example.cuahang.hethong;

import jakarta.servlet.http.HttpServletRequest;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/** Cho biết bản ứng dụng nào trả lời và ứng dụng thấy máy khách ra sao (chương 11, 14). */
@RestController
class ThongTinController {
    private final String may;
    private final String thoiGianCho;

    ThongTinController(@Value("${HOSTNAME:cuc-bo}") String may,
                       @Value("${thanh-toan.thoi-gian-cho}") String thoiGianCho) {
        this.may = may;
        this.thoiGianCho = thoiGianCho;
    }

    @GetMapping("/api/thong-tin")
    Map<String, Object> thongTin(HttpServletRequest yeuCau) {
        return Map.of("may", may,
            "diaChiMayKhach", yeuCau.getRemoteAddr(),
            "giaoThuc", yeuCau.getScheme(),
            "thoiGianCho", thoiGianCho);
    }
}
