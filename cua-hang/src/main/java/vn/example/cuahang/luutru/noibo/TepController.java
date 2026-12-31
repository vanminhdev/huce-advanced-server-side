package vn.example.cuahang.luutru.noibo;

import jakarta.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.util.Map;
import java.util.UUID;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

/** Hai cách tải tệp lên để so sánh ở thực nghiệm chương 12. */
@RestController
@ConditionalOnProperty("luu-tru.dia-chi")
class TepController {
    private static final String LOAI = "application/octet-stream";
    private final KhoTepS3 kho;

    TepController(KhoTepS3 kho) {
        this.kho = kho;
    }

    /** Tệp đi qua máy chủ ứng dụng. */
    @PostMapping(path = "/api/tep", consumes = LOAI)
    Map<String, String> quaMayChu(HttpServletRequest yeuCau) throws IOException {
        String khoa = "qua-may-chu/" + UUID.randomUUID();
        kho.luu(khoa, yeuCau.getInputStream(), yeuCau.getContentLengthLong(), LOAI);
        return Map.of("khoa", khoa);
    }

    /** Máy chủ chỉ ký URL, máy khách tự gửi tệp lên kho. */
    @PostMapping("/api/tep/url")
    Map<String, String> xinUrl() {
        String khoa = "truc-tiep/" + UUID.randomUUID();
        return Map.of("khoa", khoa, "url", kho.urlTaiLen(khoa, LOAI));
    }
}
