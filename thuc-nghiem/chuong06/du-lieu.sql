CREATE SCHEMA khachhang; CREATE SCHEMA donhang;
CREATE TABLE khachhang.khach (id int PRIMARY KEY, ten text NOT NULL);
INSERT INTO khachhang.khach SELECT i, 'Khách ' || i FROM generate_series(1, 10000) i;
CREATE TABLE donhang.don_hang (id int PRIMARY KEY, khach_id int NOT NULL, tong_tien bigint NOT NULL);
INSERT INTO donhang.don_hang SELECT i, 1 + (i * 7919) % 10000, i FROM generate_series(1, 100000) i;
CREATE TABLE donhang.don_kem_ten (id int PRIMARY KEY, ten_khach text NOT NULL, tong_tien bigint NOT NULL);
INSERT INTO donhang.don_kem_ten SELECT d.id, k.ten, d.tong_tien FROM donhang.don_hang d JOIN khachhang.khach k ON k.id = d.khach_id;
VACUUM ANALYZE;
