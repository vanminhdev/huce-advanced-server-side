package vn.example.cuahang.luutru.noibo;

import java.time.LocalDate;
import java.util.List;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import tools.jackson.databind.ObjectMapper;

/** Xuất tập dữ liệu cho hệ thống học máy: tệp JSON Lines và tệp kê khai (chương 12). */
class XuatDuLieu {
    record DanhGia(String maSanPham, String noiDung, int soSao) {}

    record KeKhai(String tapDuLieu, String phienBan, int soDong, List<String> tep) {}

    private final S3Client s3;
    private final String bucket;
    private final ObjectMapper json;

    XuatDuLieu(S3Client s3, String bucket, ObjectMapper json) {
        this.s3 = s3;
        this.bucket = bucket;
        this.json = json;
    }

    String xuat(LocalDate ngay, List<DanhGia> ds) {
        String goc = "du-lieu/danh-gia/phien-ban=" + ngay + "/";
        String tep = goc + "phan-0000.jsonl";
        String noiDung = String.join("\n",
            ds.stream().map(json::writeValueAsString).toList());
        ghi(tep, noiDung, "application/x-ndjson");

        KeKhai k = new KeKhai("danh-gia", ngay.toString(), ds.size(), List.of(tep));
        ghi(goc + "ke-khai.json", json.writeValueAsString(k), "application/json");
        return goc;
    }

    private void ghi(String khoa, String noiDung, String loai) {
        s3.putObject(b -> b.bucket(bucket).key(khoa).contentType(loai),
                     RequestBody.fromString(noiDung));
    }
}
