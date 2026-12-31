package vn.example.cuahang.luutru.noibo;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.net.URI;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@ConfigurationProperties("luu-tru")
@Validated
record CauHinhS3(
    @NotNull URI diaChi,
    @NotBlank String vung,
    @NotBlank String bucket,
    @NotBlank String maKhoa,
    @NotBlank String khoaBiMat) {

    @Override
    public String toString() {
        return "CauHinhS3[diaChi=" + diaChi + ", bucket=" + bucket + "]";
    }
}
