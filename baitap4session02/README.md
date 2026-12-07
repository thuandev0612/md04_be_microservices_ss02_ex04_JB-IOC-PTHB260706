# Bài 4 · Session 02 — Chuẩn hóa API Error Response

API `GET /api/v1/orders/{id}` tra cứu đơn hàng trong bảng `public.orders` của PostgreSQL. Khi ID không tồn tại, frontend nhận HTTP 404 cùng một JSON có bốn trường. Frontend có thể dựa vào `status` để xử lý và hiển thị `message` cho người dùng.

## Chạy bằng IntelliJ IDEA

1. Dùng JDK 21 và PostgreSQL 18. Trên Windows, mở PowerShell trong thư mục `baitap4session02` rồi chạy `.\start-postgres.ps1`. Script tạo database `order_db` riêng cho bài ở `127.0.0.1:55434`. Dữ liệu được lưu ngoài project và được dùng lại ở lần chạy sau.
2. Trong IntelliJ chọn **File → Open**, mở `pom.xml` dưới dạng project Maven, chọn JDK 21 rồi chạy `OrderServiceApplication`. Spring chạy `schema.sql` và `data.sql` để tạo bảng cùng đơn mẫu có ID `1`. Nếu đã cài Maven, cũng có thể chạy ứng dụng bằng `mvn spring-boot:run`.
3. Mở `orders.http` để thử từng request, hoặc dùng PowerShell như bên dưới. Khi học xong, dừng ứng dụng rồi chạy `.\start-postgres.ps1 -Stop` để dừng cụm PostgreSQL của bài.

Nếu dùng PostgreSQL có sẵn, cấu hình `ORDER_DB_URL`, `ORDER_DB_USERNAME` và `ORDER_DB_PASSWORD` trong Run Configuration. Tài khoản cần có quyền tạo bảng, thêm và đọc dữ liệu trong schema `public` của database thực hành.

## Kiểm tra API

```powershell
curl.exe -i http://localhost:8080/api/v1/orders/999
```

Kết quả thực tế với ID `999` vắng mặt trong PostgreSQL là **HTTP 404 Not Found**, kiểu nội dung `application/json`.

```json
{
  "timestamp": "2026-12-07T19:27:11",
  "status": 404,
  "error": "Not Found",
  "message": "Order với ID 999 không tồn tại trên hệ thống!"
}
```

`timestamp` ghi thời điểm xử lý lỗi theo giờ Việt Nam, chính xác đến giây. Khi gọi lại, thời gian sẽ thay đổi.

| Đường dẫn đã thử | Kết quả |
| --- | --- |
| `/api/v1/orders/1` | HTTP 200, trả về `{"id":1,"orderNumber":"ORD-0001"}`. |
| `/api/v1/orders/999` | HTTP 404, trả thông báo tiếng Việt cho ID 999 như trên. |
| `/api/v1/orders/1000` | HTTP 404, thông báo chứa đúng ID 1000 của request. |
| `/api/v1/orders/abc` | HTTP 400, cùng bốn trường lỗi, với thông báo “Tham số id phải là số nguyên hợp lệ.” |

## Luồng xử lý

1. `OrderController` nhận ID và gọi `OrderService`. `OrderRepository` dùng tham số truy vấn để đọc đơn từ PostgreSQL.
2. Khi truy vấn thành công nhưng không có bản ghi, `OrderService` ném `ResourceNotFoundException` kèm ID được yêu cầu.
3. `GlobalExceptionHandler` dùng `@RestControllerAdvice` để xử lý ngoại lệ cho các controller. Handler tạo `ApiResponseError` và đặt cùng một mã trạng thái cho HTTP response và trường `status` trong JSON.
