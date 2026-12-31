package cuahang.entity;

public record SanPham(String id, long donGia, int ton) {
    public SanPham bot(int soLuong) {
        if (soLuong > ton) throw new IllegalStateException("Không đủ hàng");
        return new SanPham(id, donGia, ton - soLuong);
    }
}
