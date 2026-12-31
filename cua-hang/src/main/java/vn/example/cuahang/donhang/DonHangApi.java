package vn.example.cuahang.donhang;

import java.util.UUID;

/** Phần công khai của module: module khác chỉ gọi qua giao diện này. */
public interface DonHangApi {
    UUID tao(LenhTaoDon lenh);
}
