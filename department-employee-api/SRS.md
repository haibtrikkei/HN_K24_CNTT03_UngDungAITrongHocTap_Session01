# SRS - Department Employee RESTful API

## 1. Giới thiệu

### 1.1 Mục đích

Tài liệu này mô tả yêu cầu phần mềm cho hệ thống RESTful API quản lý phòng ban và 
nhân viên. Hệ thống cung cấp chức năng CRUD cho hai đối tượng chính: Department và Employee. Ngoài ra, hệ thống có bảo mật JWT, Redis blacklist cho token đã logout, ghi log tập trung bằng AOP và unit test cho service/controller.

### 1.2 Phạm vi

Hệ thống phục vụ các nghiệp vụ cơ bản:

- Quản lý phòng ban.
- Quản lý nhân viên.
- Gắn nhân viên vào phòng ban.
- Đăng ký, đăng nhập, đăng xuất người dùng API.
- Chặn token đã logout thông qua Redis blacklist.
- Ghi log request/response/lỗi ở controller và service bằng aspect.

### 1.3 Đối tượng sử dụng

- Admin/HR: quản lý danh sách phòng ban và nhân viên.
- Developer: tích hợp API với frontend hoặc hệ thống khác.
- Tester: kiểm thử chức năng CRUD, bảo mật và logging.

## 2. Mô tả tổng quan

### 2.1 Kiến trúc hệ thống

Hệ thống sử dụng kiến trúc phân lớp:

- Controller: định nghĩa REST API, nhận request, validate dữ liệu đầu vào.
- Service: xử lý nghiệp vụ, kiểm tra trùng dữ liệu, mapping entity/DTO.
- Repository: thao tác database thông qua Spring Data JPA.
- Model: định nghĩa entity JPA ánh xạ bảng MySQL.
- Security: xử lý JWT authentication, filter request, logout blacklist.
- Aspect: ghi log tập trung bằng Spring AOP.
- Exception: xử lý lỗi tập trung và chuẩn hóa response.

### 2.2 Công nghệ

- Java 17 trở lên.
- Spring Boot 4.1.0.
- Spring Web MVC.
- Spring Data JPA.
- Spring Security.
- MySQL.
- Redis.
- JJWT.
- JUnit 5, Mockito, MockMvc.

### 2.3 Ràng buộc

- Tất cả API nghiệp vụ Department/Employee phải yêu cầu JWT hợp lệ.
- API login/register được public.
- Token sau khi logout không được dùng lại.
- Dữ liệu `Department.code`, `Employee.code`, `Employee.email`, `UserAccount.username` phải duy nhất.
- Không xóa Department nếu còn Employee trực thuộc.

## 3. Yêu cầu chức năng

### FR-01: Đăng ký tài khoản

Người dùng gửi username, password và fullName để tạo tài khoản.

Điều kiện:

- Username không được trùng.
- Password tối thiểu 6 ký tự.
- Password phải được mã hóa BCrypt trước khi lưu.

Endpoint:

```text
POST /api/v1/auth/register
```

### FR-02: Đăng nhập

Người dùng gửi username/password hợp lệ để nhận JWT.

Endpoint:

```text
POST /api/v1/auth/login
```

Response chứa:

- accessToken
- tokenType = Bearer
- expiresInMs
- username
- role

### FR-03: Đăng xuất

Người dùng gửi JWT qua header Authorization. Hệ thống đưa `jti` của token vào Redis blacklist với TTL bằng thời gian còn lại của token.

Endpoint:

```text
POST /api/v1/auth/logout
```

### FR-04: Tạo Department

Tạo mới phòng ban.

Endpoint:

```text
POST /api/v1/departments
```

Dữ liệu:

- code: bắt buộc, duy nhất.
- name: bắt buộc.
- description: không bắt buộc.

### FR-05: Lấy danh sách Department

Endpoint:

```text
GET /api/v1/departments
```

Trả về danh sách phòng ban kèm số lượng nhân viên.

### FR-06: Lấy chi tiết Department

Endpoint:

```text
GET /api/v1/departments/{id}
```

Nếu không tìm thấy, trả về 404.

### FR-07: Cập nhật Department

Endpoint:

```text
PUT /api/v1/departments/{id}
```

Cho phép cập nhật code, name, description, active.

### FR-08: Xóa Department

Endpoint:

```text
DELETE /api/v1/departments/{id}
```

Không cho phép xóa nếu Department còn Employee.

### FR-09: Tạo Employee

Endpoint:

```text
POST /api/v1/employees
```

Dữ liệu:

- code: bắt buộc, duy nhất.
- fullName: bắt buộc.
- email: bắt buộc, duy nhất.
- phone: không bắt buộc.
- position: không bắt buộc.
- salary: không âm.
- hireDate: không bắt buộc.
- departmentId: bắt buộc, phải tồn tại.

### FR-10: Lấy danh sách Employee

Endpoint:

```text
GET /api/v1/employees
GET /api/v1/employees?departmentId=1
```

Nếu truyền departmentId thì lọc theo phòng ban.

### FR-11: Lấy chi tiết Employee

Endpoint:

```text
GET /api/v1/employees/{id}
```

Nếu không tìm thấy, trả về 404.

### FR-12: Cập nhật Employee

Endpoint:

```text
PUT /api/v1/employees/{id}
```

Cho phép cập nhật thông tin cá nhân, lương, trạng thái và phòng ban.

### FR-13: Xóa Employee

Endpoint:

```text
DELETE /api/v1/employees/{id}
```

Xóa nhân viên khỏi database.

## 4. Yêu cầu phi chức năng

### NFR-01: Bảo mật

- API nghiệp vụ yêu cầu JWT.
- Password mã hóa bằng BCrypt.
- Không log password/token rõ ràng.
- Token đã logout bị từ chối.

### NFR-02: Hiệu năng

- API CRUD đơn giản phải phản hồi trong thời gian hợp lý với dữ liệu vừa và nhỏ.
- Redis blacklist kiểm tra theo key-value O(1).

### NFR-03: Khả năng bảo trì

- Code chia layer rõ ràng: controller, service, repository, model.
- DTO tách khỏi entity.
- Exception xử lý tập trung.
- Logging tách ra aspect để không lặp code trong controller/service.

### NFR-04: Kiểm thử

- Service test bằng JUnit 5 và Mockito.
- Controller test bằng WebMvcTest và MockMvc.
- Các case chính: tạo, lấy danh sách, cập nhật, xóa, validate input, lỗi not found.

### NFR-05: Logging

- Log đầu vào/đầu ra của controller/service.
- Log thời gian xử lý.
- Log lỗi với stacktrace.
- Mask dữ liệu nhạy cảm.

## 5. Mô hình dữ liệu

### 5.1 Department

| Field | Type | Bắt buộc | Ghi chú |
|---|---|---|---|
| id | Long | Có | Primary key |
| code | String | Có | Unique |
| name | String | Có | Tên phòng ban |
| description | String | Không | Mô tả |
| active | Boolean | Có | Trạng thái hoạt động |
| createdAt | Instant | Có | Ngày tạo |
| updatedAt | Instant | Có | Ngày cập nhật |

### 5.2 Employee

| Field | Type | Bắt buộc | Ghi chú |
|---|---|---|---|
| id | Long | Có | Primary key |
| code | String | Có | Unique |
| fullName | String | Có | Họ tên |
| email | String | Có | Unique |
| phone | String | Không | Số điện thoại |
| position | String | Không | Chức vụ |
| salary | BigDecimal | Không | Lương, không âm |
| hireDate | LocalDate | Không | Ngày vào làm |
| status | EmployeeStatus | Có | ACTIVE/INACTIVE/ON_LEAVE |
| department | Department | Có | Many-to-one |
| createdAt | Instant | Có | Ngày tạo |
| updatedAt | Instant | Có | Ngày cập nhật |

### 5.3 UserAccount

| Field | Type | Bắt buộc | Ghi chú |
|---|---|---|---|
| id | Long | Có | Primary key |
| username | String | Có | Unique |
| password | String | Có | BCrypt hash |
| fullName | String | Có | Họ tên |
| role | Role | Có | USER/ADMIN |
| enabled | Boolean | Có | Trạng thái |
| createdAt | Instant | Có | Ngày tạo |
| updatedAt | Instant | Có | Ngày cập nhật |

## 6. Chuẩn response

Response thành công:

```json
{
  "success": true,
  "message": "Created department successfully",
  "data": {},
  "errors": null,
  "timestamp": "2026-06-17T00:00:00Z"
}
```

Response lỗi:

```json
{
  "success": false,
  "message": "Validation failed",
  "data": null,
  "errors": {
    "code": "Department code is required"
  },
  "timestamp": "2026-06-17T00:00:00Z"
}
```

## 7. Quy tắc bảo mật JWT và Redis blacklist

1. Sau login, hệ thống tạo JWT có `sub`, `jti`, `iat`, `exp`, `role`.
2. Client gửi token qua header `Authorization: Bearer <token>`.
3. JWT filter kiểm tra chữ ký, hạn token và Redis blacklist.
4. Nếu `jti` nằm trong blacklist, request bị từ chối 401.
5. Logout sẽ lưu `jwt:blacklist:{jti}` vào Redis với TTL bằng thời gian còn lại của token.

## 8. Tiêu chí nghiệm thu

- Chạy được với MySQL và Redis.
- Đăng ký, đăng nhập, logout hoạt động đúng.
- Token sau logout không dùng lại được.
- CRUD Department hoạt động đúng.
- CRUD Employee hoạt động đúng.
- Không cho tạo trùng code/email/username.
- Không xóa Department còn Employee.
- Log được tạo trong aspect.
- Unit test service và controller có thể chạy bằng `mvn test`.
