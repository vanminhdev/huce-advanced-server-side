CREATE TABLE donhang.don_hang (
    id         uuid PRIMARY KEY,
    khach_id   uuid NOT NULL,          -- mã tham chiếu, không khóa ngoại
    trang_thai text NOT NULL,
    tong_tien  bigint NOT NULL CHECK (tong_tien >= 0)
);

CREATE TABLE donhang.dong_hang (
    don_id     uuid NOT NULL REFERENCES donhang.don_hang(id),
    san_pham_id uuid NOT NULL,         -- thuộc module danh mục
    ten_luc_mua text NOT NULL,
    don_gia    bigint NOT NULL,
    so_luong   integer NOT NULL CHECK (so_luong > 0)
);
