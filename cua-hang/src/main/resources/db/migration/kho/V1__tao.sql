CREATE TABLE kho.ton (san_pham_id uuid PRIMARY KEY, so_luong int NOT NULL);
CREATE TABLE kho.giu_hang (don_id uuid, san_pham_id uuid, so_luong int NOT NULL, PRIMARY KEY (don_id, san_pham_id));
