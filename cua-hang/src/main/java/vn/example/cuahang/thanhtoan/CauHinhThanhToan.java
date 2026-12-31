package vn.example.cuahang.thanhtoan;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.net.URI;
import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;
import org.springframework.validation.annotation.Validated;

@ConfigurationProperties("thanh-toan")
@Validated
record CauHinhThanhToan(
    @NotBlank String khoaWebhook,
    @NotNull URI diaChi,
    @DefaultValue("5s") Duration thoiGianCho) {

    @Override
    public String toString() {      // không để lộ khóa trong nhật ký
        return "CauHinhThanhToan[diaChi=" + diaChi + ", thoiGianCho=" + thoiGianCho + "]";
    }
}
