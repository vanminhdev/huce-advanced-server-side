# Mã đi kèm giáo trình “Phát triển hệ thống phía máy chủ nâng cao”

Ứng dụng cửa hàng viết theo kiến trúc Modular Monolith, cùng cấu hình triển khai và các script lấy số liệu cho giáo trình.

| Thư mục | Nội dung | Chương |
|---|---|---|
| `cua-hang/` | Ứng dụng Spring Boot 4.2, Spring Modulith 2.2, Java 25; kiểm thử minh họa SOLID, Clean Architecture, sự kiện, S3 | 1–7, 9, 12, 14 |
| `trien-khai/` | Docker Compose, NGINX, systemd, script triển khai và sao lưu | 8, 10, 11, 15 |
| `jenkins/` | Image Jenkins và `Jenkinsfile` | 13 |
| `thuc-nghiem/` | Mỗi chương một script `chay.sh` | 1, 2, 5, 6, 7, 9–15 |

## Chạy kiểm thử

Cần JDK 25 và Docker.

```bash
docker run -d --name cuahang-pg -p 127.0.0.1:55432:5432 \
  -e POSTGRES_USER=cuahang -e POSTGRES_PASSWORD=mat-khau-thu -e POSTGRES_DB=cuahang postgres:18
cd cua-hang
./mvnw verify
```

Mật khẩu trên chỉ dùng cho cơ sở dữ liệu thử trên máy cá nhân. Kiểm thử S3 chỉ chạy khi có biến `S3_DIA_CHI`; xem đầu tệp `KhoTepS3Test.java`.

## Chạy thực nghiệm

Cần Bash (Linux, macOS, WSL hoặc Git Bash) và Docker.

```bash
docker build -t cuahang:1.0.0 cua-hang
bash thuc-nghiem/chuong07/chay.sh
```

| Script | Đo gì | Biến điều chỉnh |
|---|---|---|
| `chuong01` | Heap và số luồng khi rảnh và khi có tải | |
| `chuong02` | Số tệp, số dòng đổi khi thêm và xóa một khuyến mãi ở hai thiết kế (cần JDK 25, Maven, Python) | |
| `chuong05` | Số vi phạm ranh giới qua từng bước chia module (cần JDK 25, Maven) | |
| `chuong06` | JOIN, hai truy vấn, bảng đọc riêng | `SO_LAN` |
| `chuong07` | Sự kiện sau khi tiến trình bị dừng đột ngột | `SO_DON`, `CHO` |
| `chuong09` | Dung lượng, thời gian dựng lại của ba Dockerfile | |
| `chuong10` | Khởi động có và không có kiểm tra sức khỏe | `LAN` |
| `chuong11` | Tỷ lệ lỗi khi dừng một bản ứng dụng | `GIAY`, `DUNG_LUC` |
| `chuong12` | Tải tệp qua máy chủ và bằng URL ký sẵn | `MB`, `VUS`, `LAN` |
| `chuong13` | Pipeline Jenkins: thay đổi đúng, thay đổi làm hỏng kiểm thử, thư viện đã có trong bộ nhớ đệm; dùng container đặc quyền | `GIU=1` để giữ Jenkins |
| `chuong14` | Thứ tự ưu tiên của các nguồn cấu hình | |
| `chuong15` | Triển khai, quay về bản cũ, sao lưu, phục hồi | |

Script chỉ tạo và xóa container, mạng có tên bắt đầu bằng `tn`. Mỗi lần chạy in ngày, phiên bản Docker, số CPU và bộ nhớ; ghi lại các dòng này cùng số liệu.

## Lưu ý

- Mã phục vụ học tập. Trước khi dùng thật cần thay tên miền, mật khẩu, địa chỉ registry và rà soát bảo mật.
- Không đưa tệp `.env`, khóa riêng hoặc bản sao lưu vào kho mã; `.gitignore` đã loại các tệp này.

## Giấy phép

Mã trong kho này theo giấy phép MIT, xem `LICENSE`.
