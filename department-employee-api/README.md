# Department Employee API - Spring Boot 4.x

RESTful API quản lý phòng ban và nhân viên, dùng Spring Boot 4.1.0, MySQL, JWT, Redis blacklist và AOP logging.

## Công nghệ

- Java 17+
- Spring Boot 4.1.0
- Spring Web MVC
- Spring Data JPA
- Spring Security
- MySQL 8.x
- Redis 7.x
- JJWT
- JUnit 5, Mockito, MockMvc

## Chạy nhanh

```bash
docker compose up -d
mvn clean test
mvn spring-boot:run
```

Ứng dụng chạy tại:

```text
http://localhost:8080
```

## Tài khoản và xác thực

Đăng ký:

```bash
curl -X POST http://localhost:8080/api/v1/auth/register \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"123456","fullName":"System Admin"}'
```

Đăng nhập:

```bash
curl -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"123456"}'
```

Gọi API bảo mật:

```bash
curl http://localhost:8080/api/v1/departments \
  -H "Authorization: Bearer <access_token>"
```

Đăng xuất, token sẽ được lưu vào Redis blacklist đến khi hết hạn:

```bash
curl -X POST http://localhost:8080/api/v1/auth/logout \
  -H "Authorization: Bearer <access_token>"
```

## Endpoint chính

### Auth

| Method | Endpoint | Mô tả |
|---|---|---|
| POST | `/api/v1/auth/register` | Đăng ký user |
| POST | `/api/v1/auth/login` | Đăng nhập, nhận JWT |
| POST | `/api/v1/auth/logout` | Logout, đưa token vào Redis blacklist |

### Department

| Method | Endpoint | Mô tả |
|---|---|---|
| GET | `/api/v1/departments` | Danh sách phòng ban |
| GET | `/api/v1/departments/{id}` | Chi tiết phòng ban |
| POST | `/api/v1/departments` | Tạo phòng ban |
| PUT | `/api/v1/departments/{id}` | Cập nhật phòng ban |
| DELETE | `/api/v1/departments/{id}` | Xóa phòng ban |

### Employee

| Method | Endpoint | Mô tả |
|---|---|---|
| GET | `/api/v1/employees` | Danh sách nhân viên |
| GET | `/api/v1/employees?departmentId=1` | Nhân viên theo phòng ban |
| GET | `/api/v1/employees/{id}` | Chi tiết nhân viên |
| POST | `/api/v1/employees` | Tạo nhân viên |
| PUT | `/api/v1/employees/{id}` | Cập nhật nhân viên |
| DELETE | `/api/v1/employees/{id}` | Xóa nhân viên |

## Ví dụ tạo Department

```bash
curl -X POST http://localhost:8080/api/v1/departments \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer <access_token>" \
  -d '{"code":"IT","name":"Information Technology","description":"IT department"}'
```

## Ví dụ tạo Employee

```bash
curl -X POST http://localhost:8080/api/v1/employees \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer <access_token>" \
  -d '{"code":"EMP001","fullName":"Nguyen Van A","email":"a@example.com","phone":"0900000000","position":"Developer","salary":15000000,"hireDate":"2026-06-17","departmentId":1}'
```

## Logging

Logging nghiệp vụ được cài trong `aspect/LoggingAspect.java` bằng Spring AOP:

- Log request vào controller và service
- Log thời gian xử lý
- Log lỗi khi exception xảy ra
- Mask các tham số nhạy cảm như password, token, authorization

File log mặc định:

```text
logs/department-employee-api.log
```

## Redis blacklist

Khi logout:

1. Lấy JWT từ header `Authorization`.
2. Parse `jti` và `expiration` từ token.
3. Lưu key `jwt:blacklist:{jti}` vào Redis.
4. TTL của key bằng thời gian còn lại của token.
5. Các request sau đó dùng token này sẽ bị từ chối.

## Kiến trúc package

```text
controller  -> nhận HTTP request
service     -> xử lý nghiệp vụ
repository  -> truy cập database
model       -> entity JPA
dto         -> request/response object
security    -> JWT, filter, user detail
aspect      -> logging AOP
exception   -> xử lý lỗi tập trung
```
