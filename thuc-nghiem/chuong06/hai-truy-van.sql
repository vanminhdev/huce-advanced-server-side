\set tu random(51, 100000)
SELECT array_agg(khach_id) AS ds FROM (SELECT khach_id FROM donhang.don_hang WHERE id <= :tu ORDER BY id DESC LIMIT 50) x \gset
SELECT id, ten FROM khachhang.khach WHERE id = ANY (:ds::int[]);
