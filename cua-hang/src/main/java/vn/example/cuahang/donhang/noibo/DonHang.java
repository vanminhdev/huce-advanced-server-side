package vn.example.cuahang.donhang.noibo;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Embeddable;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Table;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import vn.example.cuahang.donhang.DonHangDaTao;
import vn.example.cuahang.donhang.LenhTaoDon;

@Entity
@Table(schema = "donhang", name = "don_hang")
class DonHang {
    @Id
    private UUID id;
    @Column(name = "khach_id")
    private UUID khachId;
    @Column(name = "trang_thai")
    private String trangThai;
    @Column(name = "tong_tien")
    private long tongTien;

    @ElementCollection
    @CollectionTable(schema = "donhang", name = "dong_hang",
                     joinColumns = @JoinColumn(name = "don_id"))
    private List<DongHang> dong = new ArrayList<>();

    protected DonHang() {}

    static DonHang tu(LenhTaoDon lenh) {
        DonHang don = new DonHang();
        don.id = UUID.randomUUID();
        don.khachId = lenh.khachId();
        don.trangThai = "MOI";
        for (LenhTaoDon.Dong d : lenh.dong()) {
            don.dong.add(new DongHang(d.sanPhamId(), d.ten(), d.donGia(), d.soLuong()));
            don.tongTien += d.donGia() * d.soLuong();
        }
        return don;
    }

    UUID getId() {
        return id;
    }

    DonHangDaTao suKienDaTao() {
        return new DonHangDaTao(id, khachId, dong.stream()
            .map(d -> new DonHangDaTao.Dong(d.sanPhamId, d.soLuong)).toList());
    }

    @Embeddable
    static class DongHang {
        @Column(name = "san_pham_id")
        private UUID sanPhamId;
        @Column(name = "ten_luc_mua")
        private String tenLucMua;
        @Column(name = "don_gia")
        private long donGia;
        @Column(name = "so_luong")
        private int soLuong;

        protected DongHang() {}

        DongHang(UUID sanPhamId, String tenLucMua, long donGia, int soLuong) {
            this.sanPhamId = sanPhamId;
            this.tenLucMua = tenLucMua;
            this.donGia = donGia;
            this.soLuong = soLuong;
        }
    }
}
