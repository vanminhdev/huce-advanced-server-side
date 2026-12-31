\set tu random(51, 100000)
SELECT id, ten_khach, tong_tien FROM donhang.don_kem_ten WHERE id <= :tu ORDER BY id DESC LIMIT 50;
