# Bài tập - Quản lý Items (REST API)

## Phần 1 - Phân tích logic

1. Vai trò của HTTP Status Codes trong API vững chắc

- HTTP status codes giúp client hiểu kết quả của một request mà không cần parse body. Các mã như 200, 201, 204, 400, 404, 500 cho phép client xử lý luồng nghiệp vụ (business flow) và thông báo lỗi rõ ràng.
- Trả status code phù hợp làm API trở nên RESTful và dễ tích hợp: ví dụ, client có thể tự động retry trên 5xx, hoặc hiển thị "Not Found" khi nhận 404.

2. Tại sao trả `null` thay vì `ResponseEntity` với `HttpStatus.NOT_FOUND` ảnh hưởng xấu?

- Trả `null` từ controller thường dẫn tới HTTP 200 với body `null` hoặc framework exception; client không nhận được mã lỗi rõ ràng.
- Nếu server trả 200 cùng body rỗng, client không thể phân biệt được giữa "thành công nhưng không có dữ liệu" và "tài nguyên không tồn tại". Điều này làm các client (mobile, web, scanners) khó tự động xử lý lỗi.
- Trả `ResponseEntity.status(HttpStatus.NOT_FOUND).build()` đảm bảo: HTTP status = 404, body có thể rỗng hoặc chứa message; client có thể hành xử đúng.

3. Tại sao cần Jackson Dataformat XML cho Content Negotiation?

- Content Negotiation (Accept header) cho phép client chọn JSON hoặc XML.
- Spring Boot sử dụng MessageConverters để serialize/deserialize. Mặc định Spring Boot có Jackson JSON converter; để hỗ trợ XML với Jackson, cần thêm `jackson-dataformat-xml` để có converter tương ứng.
- Ngoài ra, dùng `@JacksonXmlRootElement` giúp đảm bảo tên root khi xuất XML.

## Phần 2 - Thực thi (tóm tắt thay đổi)

Tôi đã triển khai API quản lý `Item` (một model tương tự Product) với các yêu cầu sau:

- GET /api/items/{id} => 200 OK + body nếu tồn tại, hoặc 404 Not Found nếu không tồn tại.
- GET /api/items => 200 OK list tất cả items.
- POST /api/items => 201 Created + body của item vừa tạo (Location header trỏ tới resource).
- PUT /api/items/{id} => 200 OK + body nếu cập nhật thành công, hoặc 404 Not Found nếu không tồn tại.
- DELETE /api/items/{id} => 204 No Content nếu xóa thành công, hoặc 404 Not Found nếu không tồn tại.

Hỗ trợ Content Negotiation JSON/XML bằng cách thêm dependency `com.fasterxml.jackson.dataformat:jackson-dataformat-xml` và sử dụng `@JacksonXmlRootElement` trên model `Item`.

Thay đổi chính trong project:

- Thêm dependency vào `build.gradle`:
  - `com.fasterxml.jackson.dataformat:jackson-dataformat-xml` (XML support)
  - `com.h2database:h2` (in-memory DB for local testing)
- Cập nhật `src/main/resources/application.properties` để dùng H2 in-memory database và bật console.
- Thêm model `src/main/java/ra/edu/api/model/Item.java` (có `@JacksonXmlRootElement`).
- Thêm service `ItemService` và triển khai `ItemServiceImpl` (in-memory ConcurrentHashMap).
- Thêm controller `ItemController` với endpoints CRUD và sử dụng `ResponseEntity` để trả mã trạng thái chính xác.

## Chạy & Kiểm thử

1. Build và chạy (PowerShell trên Windows):

```powershell
./gradlew clean bootRun
```

2. Một số request mẫu (sử dụng curl) — JSON:

```powershell
# Get all (JSON)
curl -H "Accept: application/json" http://localhost:8080/api/items

# Get by id (JSON)
curl -H "Accept: application/json" http://localhost:8080/api/items/1

# Create (JSON)
curl -X POST -H "Content-Type: application/json" -H "Accept: application/json" -d "{\"name\":\"Pear\",\"description\":\"Green pear\",\"quantity\":50,\"price\":0.75}" http://localhost:8080/api/items

# Update (JSON)
curl -X PUT -H "Content-Type: application/json" -H "Accept: application/json" -d "{\"name\":\"Green Pear\",\"description\":\"Updated\",\"quantity\":60,\"price\":0.8}" http://localhost:8080/api/items/3

# Delete
curl -X DELETE http://localhost:8080/api/items/3 -v
```

3. XML requests/responses — thay header Accept / Content-Type sang application/xml

```powershell
# Get by id (XML)
curl -H "Accept: application/xml" http://localhost:8080/api/items/1

# Create (XML)
curl -X POST -H "Content-Type: application/xml" -H "Accept: application/xml" -d "<Item><name>Orange</name><description>Sweet</description><quantity>80</quantity><price>0.6</price></Item>" http://localhost:8080/api/items
```

4. Kiểm thử bằng Postman: set header `Accept` thành `application/json` hoặc `application/xml` và gửi requests như trên. Kiểm tra các mã trạng thái trả về (201, 200, 204, 404).

----

Nếu bạn muốn tôi chuyển implementation sang JPA/MySQL (entity + repository) thay vì lưu in-memory, tôi có thể thực hiện — nhưng cần cấu hình database MySQL hoặc dùng migration. Hiện tại solution dùng in-memory store để chạy liền mà không cần cấu hình thêm.

