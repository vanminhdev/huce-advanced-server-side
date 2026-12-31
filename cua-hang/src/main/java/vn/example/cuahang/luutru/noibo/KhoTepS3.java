package vn.example.cuahang.luutru.noibo;

import java.io.InputStream;
import java.time.Duration;
import java.util.function.Supplier;
import software.amazon.awssdk.core.exception.SdkClientException;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.HeadObjectResponse;
import software.amazon.awssdk.services.s3.model.S3Exception;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import vn.example.cuahang.luutru.KhoTep;

class KhoTepS3 implements KhoTep {
    private final S3Client s3;
    private final S3Presigner presigner;
    private final String bucket;

    KhoTepS3(S3Client s3, S3Presigner presigner, String bucket) {
        this.s3 = s3;
        this.presigner = presigner;
        this.bucket = bucket;
    }

    void luu(String khoa, InputStream noiDung, long doDai, String loai) {
        doiLoi(khoa, () -> s3.putObject(b -> b.bucket(bucket).key(khoa).contentType(loai),
            RequestBody.fromInputStream(noiDung, doDai)));
    }

    @Override
    public InputStream tai(String khoa) {
        return doiLoi(khoa, () -> s3.getObject(b -> b.bucket(bucket).key(khoa)));
    }

    @Override
    public String urlTaiLen(String khoa, String loai) {
        return presigner.presignPutObject(p -> p
            .signatureDuration(Duration.ofMinutes(5))
            .putObjectRequest(r -> r.bucket(bucket).key(khoa).contentType(loai)))
            .url().toString();
    }

    @Override
    public void xacNhan(String khoa, long toiDa, String loai) {
        HeadObjectResponse tt = doiLoi(khoa,
            () -> s3.headObject(b -> b.bucket(bucket).key(khoa)));
        if (tt.contentLength() > toiDa || !loai.equals(tt.contentType())) {
            s3.deleteObject(b -> b.bucket(bucket).key(khoa));
            throw new TepKhongHopLe("Sai dung lượng hoặc loại tệp: " + khoa);
        }
    }

    private static <T> T doiLoi(String khoa, Supplier<T> viec) {
        try {
            return viec.get();
        } catch (S3Exception e) {
            if (e.statusCode() == 404) throw new KhongTimThay(khoa);
            if (e.statusCode() >= 500) throw new KhoTamNgung(e);
            throw e;                        // 403, 400: lỗi cấu hình, để lộ ra ngay
        } catch (SdkClientException e) {
            throw new KhoTamNgung(e);       // không kết nối được, hết thời gian chờ
        }
    }
}
