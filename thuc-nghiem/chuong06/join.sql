\set tu random(51, 100000)
SELECT d.id, k.ten, d.tong_tien FROM donhang.don_hang d JOIN khachhang.khach k ON k.id = d.khach_id WHERE d.id <= :tu ORDER BY d.id DESC LIMIT 50;
