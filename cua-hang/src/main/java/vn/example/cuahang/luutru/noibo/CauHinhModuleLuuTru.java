package vn.example.cuahang.luutru.noibo;

import java.time.Duration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.S3Configuration;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;

/** Chỉ bật khi có địa chỉ kho, để các chương khác chạy được mà không cần S3. */
@Configuration
@ConditionalOnProperty("luu-tru.dia-chi")
@EnableConfigurationProperties(CauHinhS3.class)
class CauHinhModuleLuuTru {
    @Bean
    S3Client s3(CauHinhS3 c) {
        return S3Client.builder()
            .endpointOverride(c.diaChi())
            .region(Region.of(c.vung()))
            .credentialsProvider(khoa(c))
            .forcePathStyle(true)
            .overrideConfiguration(o -> o
                .apiCallAttemptTimeout(Duration.ofSeconds(10))
                .apiCallTimeout(Duration.ofSeconds(30)))
            .build();
    }

    @Bean
    S3Presigner presigner(CauHinhS3 c) {
        return S3Presigner.builder()
            .endpointOverride(c.diaChi())
            .region(Region.of(c.vung()))
            .credentialsProvider(khoa(c))
            .serviceConfiguration(S3Configuration.builder()
                .pathStyleAccessEnabled(true).build())
            .build();
    }

    @Bean
    KhoTepS3 khoTep(S3Client s3, S3Presigner presigner, CauHinhS3 c) {
        return new KhoTepS3(s3, presigner, c.bucket());
    }

    private static StaticCredentialsProvider khoa(CauHinhS3 c) {
        return StaticCredentialsProvider.create(
            AwsBasicCredentials.create(c.maKhoa(), c.khoaBiMat()));
    }
}
