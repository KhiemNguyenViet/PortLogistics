# Port Logistics – Hệ thống quản lý hàng hóa cảng

Spring Boot 3 · Java 17 · MySQL 8 · Thymeleaf · Bootstrap 5 · Spring Security

## 1. Chạy thử trên máy

**Cần cài:** JDK 17 hoặc 21, Maven 3.9+ (hoặc dùng IntelliJ IDEA), và MySQL 8 *hoặc* Docker.

### Cách A – dùng Docker cho MySQL (dễ nhất)
```bash
docker compose up -d db          # chạy MySQL (user root / pass root, cổng 3306)
mvn spring-boot:run              # chạy ứng dụng
```
Mở http://localhost:8080

### Cách B – đã cài MySQL sẵn
1. Mở `src/main/resources/application.properties`, sửa `spring.datasource.username/password` cho đúng MySQL của bạn
   (hoặc đặt biến môi trường `DB_USER`, `DB_PASSWORD`).
2. `mvn spring-boot:run`

Database `port_logistics` và toàn bộ bảng được **tự tạo** ở lần chạy đầu, kèm dữ liệu mẫu.
(Không cần chạy file SQL nào.)

### Chạy bằng IntelliJ
Open project → chờ Maven tải thư viện → bật **Settings → Build → Compiler → Annotation Processors → Enable** (cho Lombok)
→ chạy `PortLogisticsApplication`.

## 2. Tài khoản demo

| Tài khoản | Mật khẩu | Vai trò | Quyền chính |
|---|---|---|---|
| admin | admin123 | ADMIN | Toàn quyền, quản lý người dùng |
| manager | manager123 | MANAGER | Điều hành, cổng, hóa đơn |
| staff | staff123 | STAFF | Điều độ, bãi, cổng |
| gate | gate123 | GATE | Cổng ra/vào |
| ketoan | ketoan123 | ACCOUNTANT | Hóa đơn, biểu phí |

## 3. Chức năng theo tuần

- **Tuần 2** – Đăng nhập + phân quyền; CRUD: khách hàng, tàu, bến, bãi, ô bãi, loại container, loại hàng, xe tải, người dùng, vai trò.
- **Tuần 3** – Chuyến tàu (ETA/ETD/ATA/ATD), lô hàng (B/L) + chi tiết hàng, container.
- **Tuần 4** – Sơ đồ bãi (dỡ từ tàu, chuyển ô, xếp lên tàu), cổng ra/vào, lịch sử di chuyển container.
- **Tuần 5** – Biểu phí, lập hóa đơn tự động (THC + phí cổng + lưu bãi), dashboard biểu đồ.

## 4. Kịch bản demo gợi ý

1. Đăng nhập `admin` → **Dashboard**.
2. **Sơ đồ bãi** → "Dỡ từ tàu xuống bãi": chọn `MSKU1234567` vào 1 ô trống.
3. **Lô hàng** → xem `BL-MSK-0001` (👁) → bấm **Thông quan**.
4. **Cổng ra/vào** → cho xe ra nhận `MSKU1234567`. (Thử trước khi thông quan sẽ bị chặn.)
5. **Lô hàng `BL-EVG-0002`** → **Lập hóa đơn** (có container lưu bãi quá 3 ngày nên có phí lưu bãi) → Phát hành → Đã thanh toán.
6. **Lịch sử di chuyển** để xem toàn bộ nhật ký; **Dashboard** để xem doanh thu.

## 5. Quy tắc nghiệp vụ đã cài

- Mỗi ô bãi chỉ chứa 1 container; ô không trống thì không xếp được.
- Container lạnh (mã loại kết thúc `RF`) chỉ vào bãi loại COLD và ngược lại.
- Lô hàng **nhập** phải `CLEARED` (thông quan) mới cho container ra cổng; lô hàng **xuất** phải `CLEARED` mới xếp lên tàu.
- Mọi thao tác di chuyển ghi vào bảng `container_movements`.
- Phí lưu bãi = (số ngày lưu − số ngày miễn phí) × đơn giá; mã biểu phí bắt buộc: `THC`, `STORAGE`, `GATE`.

## 6. Cấu trúc code

```
entity/      19 Entity JPA (ánh xạ bảng)
repository/  Spring Data JPA
service/     YardService (bãi & cổng), InvoiceService (tính phí)
controller/  Controller CRUD + Dashboard, Yard, Gate, Invoice...
web/         CrudController (CRUD dùng chung), Field/Col, MenuAdvice
config/      SecurityConfig, DataInitializer (dữ liệu mẫu)
templates/   Giao diện Thymeleaf
```
Muốn thêm 1 danh mục mới: tạo Entity + Repository + 1 controller `extends CrudController<...>` khai báo cột và ô nhập.

## 7. Đưa lên server (VPS Ubuntu)

```bash
# trên VPS đã cài Docker
git clone <repo của bạn> && cd port-logistics
# ĐỔI mật khẩu DB trong docker-compose.yml trước khi chạy thật
docker compose up -d --build
```
Sau đó dùng Nginx làm reverse proxy cổng 80/443 → `localhost:8080` và cấp HTTPS bằng Certbot.
Nhớ **đổi mật khẩu các tài khoản demo** và không mở cổng 3306 ra internet.

## 8. Lỗi thường gặp

- `Access denied for user 'root'` → sai mật khẩu MySQL trong `application.properties`.
- `Cannot find symbol getXxx()` → chưa bật Annotation Processing cho Lombok trong IDE.
- Cổng 8080 bị chiếm → thêm `server.port=8081` vào `application.properties`.
- Giao diện mất CSS/icon → máy cần internet để tải Bootstrap từ CDN.
