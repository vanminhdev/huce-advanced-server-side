package vn.example.cuahang.donhang;

import java.util.List;
import java.util.UUID;

public record DonHangDaTao(UUID donId, UUID khachId, List<Dong> dong) {
    public record Dong(UUID sanPhamId, int soLuong) {}
}
