package vn.example.cuahang.luutru.noibo;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.ByteArrayInputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.BucketAlreadyExistsException;
import software.amazon.awssdk.services.s3.model.BucketAlreadyOwnedByYouException;
import tools.jackson.databind.json.JsonMapper;
import vn.example.cuahang.luutru.KhoTep;

/** Chạy khi có biến S3_DIA_CHI, ví dụ http://127.0.0.1:8333. */
@EnabledIfEnvironmentVariable(named = "S3_DIA_CHI", matches = ".+")
class KhoTepS3Test {
    CauHinhS3 c = new CauHinhS3(URI.create(System.getenv().getOrDefault("S3_DIA_CHI", "http://x")),
        "us-east-1", "thu-nghiem",
        System.getenv().getOrDefault("S3_MA_KHOA", "ma"),
        System.getenv().getOrDefault("S3_KHOA_BI_MAT", "bi-mat"));
    CauHinhModuleLuuTru cauHinh = new CauHinhModuleLuuTru();
    S3Client s3 = cauHinh.s3(c);
    KhoTepS3 kho = cauHinh.khoTep(s3, cauHinh.presigner(c), c);

    @BeforeEach
    void taoBucket() {
        try {
            s3.createBucket(b -> b.bucket(c.bucket()));
        } catch (BucketAlreadyOwnedByYouException | BucketAlreadyExistsException e) {
            // đã có từ lần chạy trước
        }
    }

    @Test
    void luuRoiTai() throws Exception {
        byte[] noiDung = "xin chào".getBytes("UTF-8");
        kho.luu("a.txt", new ByteArrayInputStream(noiDung), noiDung.length, "text/plain");
        try (var luong = kho.tai("a.txt")) {
            assertThat(luong.readAllBytes()).isEqualTo(noiDung);
        }
    }

    @Test
    void khongCoTep() {
        assertThatThrownBy(() -> kho.tai("khong-co")).isInstanceOf(KhoTep.KhongTimThay.class);
    }

    @Test
    void urlKySan() throws Exception {
        String url = kho.urlTaiLen("b.jpg", "image/jpeg");
        assertThat(gui(url, "image/jpeg", 2000)).isEqualTo(200);
        kho.xacNhan("b.jpg", 5000, "image/jpeg");
        assertThatThrownBy(() -> kho.xacNhan("b.jpg", 1000, "image/jpeg"))
            .isInstanceOf(KhoTep.TepKhongHopLe.class);
        assertThatThrownBy(() -> kho.tai("b.jpg")).isInstanceOf(KhoTep.KhongTimThay.class);
        System.out.println("Sai loại tệp so với URL đã ký: HTTP " + gui(url, "text/html", 10));
    }

    @Test
    void khoNgung() {
        var hong = new CauHinhS3(URI.create("http://127.0.0.1:1"), "auto", "b", "m", "k");
        var khoHong = cauHinh.khoTep(cauHinh.s3(hong), cauHinh.presigner(hong), hong);
        assertThatThrownBy(() -> khoHong.tai("x")).isInstanceOf(KhoTep.KhoTamNgung.class);
    }

    @Test
    void xuatDuLieu() {
        String goc = new XuatDuLieu(s3, c.bucket(), JsonMapper.builder().build()).xuat(
            LocalDate.of(2026, 12, 31),
            List.of(new XuatDuLieu.DanhGia("SP1", "Tốt", 5), new XuatDuLieu.DanhGia("SP2", "Giao chậm", 2)));
        String keKhai = s3.getObjectAsBytes(b -> b.bucket(c.bucket()).key(goc + "ke-khai.json")).asUtf8String();
        System.out.println(keKhai);
        assertThat(keKhai).contains("\"soDong\":2");
    }

    static int gui(String url, String loai, int doDai) throws Exception {
        var yc = HttpRequest.newBuilder(URI.create(url)).header("Content-Type", loai)
            .PUT(HttpRequest.BodyPublishers.ofByteArray(new byte[doDai])).build();
        return HttpClient.newHttpClient().send(yc, HttpResponse.BodyHandlers.ofString()).statusCode();
    }
}
