package vn.example.cuahang.luutru;

import java.io.InputStream;

/** Giao diện do phía nghiệp vụ định nghĩa; không nhắc đến S3. */
public interface KhoTep {
    String urlTaiLen(String khoa, String loai);

    void xacNhan(String khoa, long toiDa, String loai);

    InputStream tai(String khoa);

    class KhongTimThay extends RuntimeException {
        public KhongTimThay(String khoa) { super("Không có tệp " + khoa); }
    }

    class TepKhongHopLe extends RuntimeException {
        public TepKhongHopLe(String lyDo) { super(lyDo); }
    }

    class KhoTamNgung extends RuntimeException {
        public KhoTamNgung(Throwable goc) { super("Kho tệp tạm thời không phản hồi", goc); }
    }
}
