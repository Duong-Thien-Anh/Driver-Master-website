# Backend trường dạy lái xe

Ứng dụng Java 17, Spring Boot 4.1, PostgreSQL 17 và Redis 7. Các lệnh dưới đây chạy từ `backend/driving-school`.

## Chọn môi trường

Chạy lệnh từ thư mục backend/driving-school. Ba file chứa giá trị thật được Git bỏ qua.

| Môi trường | File biến | Cách chạy |
| --- | --- | --- |
| Production | .env hoặc biến hệ thống trên Render | Chạy JAR với profile mặc định hoặc prod. Điền thông tin production trước khi chạy. |
| IntelliJ | .env.local | Chạy cấu hình Driving School Local trong module driving-school hoặc đặt SPRING_PROFILES_ACTIVE=local và working directory là backend/driving-school. Windows cũng có thể chạy run-local.cmd. |
| Docker Compose | .env.docker | docker compose --env-file .env.docker --profile app up -d --build |

application.yml chứa cấu hình chung. Profile local thêm dữ liệu mẫu và ghi log vào target/logs/backend-local.log. Profile docker ghi log ra console và chỉ nạp migration nghiệp vụ. Docker và IntelliJ dùng chung PostgreSQL Windows ở cổng 5432 nên dữ liệu đã tồn tại được giữ lại. Docker kết nối bằng host.docker.internal, IntelliJ dùng 127.0.0.1. Khi đổi mật khẩu database chung, cập nhật DB_PASSWORD trong cả hai file. Theo dõi log Docker bằng `docker compose --env-file .env.docker logs -f app`.

Khi tạo checkout mới, sao chép .env.example cho từng môi trường rồi điền giá trị thực. Với Docker đặt REDIS_URL=redis://redis:6379, DB_URL=jdbc:postgresql://host.docker.internal:5432/driving_school và PORT=8080. Với IntelliJ dùng địa chỉ Redis phù hợp trên máy host và PORT=8081. Kiểm tra backend bằng `./mvnw verify` khi Docker đang hoạt động.

## API

Prefix `/api/v1`. Các API danh sách nhận `page` từ 0, `size` từ 1 đến 100 và trả `{content,totalElements,totalPages}`.

| Phương thức | Đường dẫn | Dữ liệu |
| --- | --- | --- |
| GET | /courses, /courses/{slug} | Khóa học đã công bố |
| GET | /class-sessions?courseId={uuid} | Lịch lớp của khóa đã công bố |
| GET | /posts, /posts/{slug} | Bài có thời gian xuất bản không muộn hơn hiện tại |
| POST | /enrollments | courseId, fullName, phone, classSessionId/email/note tùy chọn |
| POST | /auth/login | email, password → accessToken, refreshToken, expiresIn (giây) |
| POST | /auth/refresh, /auth/logout | refreshToken |
| GET, POST | /admin/courses, /admin/class-sessions, /admin/posts | Danh sách hoặc tạo mới |
| GET, PUT, DELETE | /admin/{courses,class-sessions,posts}/{id} | Chi tiết, thay thế dữ liệu hoặc xóa |
| GET | /admin/enrollments?status=NEW | Danh sách đăng ký |
| PATCH | /admin/enrollments/{id}/status | Ví dụ `{"status":"CONFIRMED"}` |

Gửi `Authorization: Bearer <accessToken>` cho API admin. Access token có hiệu lực 15 phút. Refresh token có hiệu lực 7 ngày và được thay khi dùng. Logout thu hồi refresh token, access token hiện tại hết hạn theo thời gian đã cấp.

Form chính gửi mã khóa học thật và gộp khu vực với ghi chú. Lựa chọn tư vấn “Bổ túc tay lái & ôn tập” dùng webhook `LEAD_WEBHOOK_URL` hiện có của frontend vì đây là yêu cầu tư vấn riêng. Đăng ký theo khóa không cần webhook. Chỉ đăng ký gắn với lớp mới thay đổi số ghế khi xác nhận hoặc hủy. Lỗi trùng đăng ký đang hoạt động và lớp đầy trả 409. Giới hạn đăng ký là 5 yêu cầu/10 phút/IP, đăng nhập là 10 yêu cầu/15 phút/IP.

## Triển khai Render

1. Chuẩn bị một database Supabase dành riêng cho ứng dụng và Redis Cloud tại Singapore. Tài khoản kết nối PostgreSQL cần sở hữu các bảng. Lấy địa chỉ **Session pooler** cổng 5432, dùng `DB_URL=jdbc:postgresql://HOST:5432/postgres?sslmode=require`, đặt username và password riêng. Dùng URL `rediss://` khi Redis bật TLS.
2. Tạo Blueprint từ `render.yaml` ở gốc repository, chọn đúng repository và revision đã chứa backend. Điền các biến có `sync: false` trong dashboard. Đặt origin HTTPS chính xác của frontend. Dùng profile mặc định cho production. Lưu mật khẩu admin trong trình quản lý bí mật.
3. Health check dùng `/actuator/health`. Kiểm tra GET `/api/v1/courses` rồi đăng nhập và tạo khóa học đầu tiên. Build lại frontend với URL HTTPS của API.
4. Khi có reverse proxy, đặt `TRUSTED_PROXIES` theo các địa chỉ/CIDR thực tế của proxy nối trực tiếp với backend và kiểm tra proxy chuẩn hóa `X-Forwarded-For`. Mặc định backend tính giới hạn theo IP của kết nối TCP. Khi Redis gián đoạn, API đọc lấy dữ liệu từ PostgreSQL. Đăng nhập và tạo đăng ký cần Redis để thực thi giới hạn.

Flyway chạy migration khi khởi động. V1 bật RLS cho bảng nghiệp vụ, V2 bật cho lịch sử Flyway. Dùng migration phiên bản mới cho mọi thay đổi schema. Cấu hình Flyway dùng khóa advisory cấp session để bước ALTER bảng lịch sử có thể hoàn tất.


## Swagger UI

Mở http://localhost:8080/swagger-ui/index.html hoặc lấy OpenAPI JSON tại http://localhost:8080/v3/api-docs. Gọi POST /api/v1/auth/login rồi dán accessToken vào Authorize để thử các API admin.

