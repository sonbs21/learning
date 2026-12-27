# Spring Boot – Giới thiệu RESTful Web Services

> Nguồn: https://www.geeksforgeeks.org/springboot/spring-boot-introduction-to-restful-web-services/

RESTful Web Services cung cấp một cách chuẩn để xây dựng các web API có khả năng mở rộng và phi trạng thái (stateless) bằng HTTP. Trong các ứng dụng hiện đại, REST API cho phép các hệ thống khác nhau như ứng dụng web, ứng dụng di động và microservice giao tiếp với nhau hiệu quả.

- Spring Boot đơn giản hóa việc tạo REST API nhờ annotation và cấu hình tối thiểu.
- REST service trao đổi dữ liệu ở các định dạng như JSON và XML, trong đó JSON được dùng rộng rãi nhất.

### REST là gì?

REST (Representational State Transfer) là một phong cách kiến trúc dùng để thiết kế các ứng dụng dựa trên mạng. Nó cho phép các hệ thống khác nhau giao tiếp qua HTTP bằng các method chuẩn như GET, POST, PUT và DELETE.

- Được Roy Thomas Fielding đưa ra nhằm đơn giản hóa việc giao tiếp web bằng giao thức HTTP.
- Được dùng rộng rãi để xây dựng web API có khả năng mở rộng và phi trạng thái trong các framework như Spring Boot.

![Rest](https://media.geeksforgeeks.org/wp-content/uploads/20260309111549502778/Rest.webp)
*REST*

## Các khái niệm chính của RESTful Web Services

### 1. Resource (tài nguyên)

Resource là bất kỳ đối tượng, dữ liệu hoặc dịch vụ nào mà client có thể truy cập bằng URI (Uniform Resource Identifier).

**Ví dụ:**

```
/users
/products
/orders
```

### 2. Giao tiếp phi trạng thái

REST API là phi trạng thái, nghĩa là mỗi request từ client phải chứa mọi thông tin cần thiết. Server không lưu dữ liệu session của client giữa các request.

### 3. Representation (biểu diễn)

Resource có thể được biểu diễn ở nhiều định dạng khi trả về cho client. Các định dạng thường gặp gồm:

- JSON
- XML
- HTML
- PDF

### 4. HTTP Verb

REST API dùng các HTTP method chuẩn để thực hiện thao tác CRUD trên resource.

## Các HTTP method trong REST API

Các method chính của HTTP mà ta xây dựng web service cho chúng là:

### 1. GET – Đọc resource

- Lấy dữ liệu, không có request body.
- Có thể lấy một resource cụ thể bằng ID hoặc một tập hợp mà không cần tham số.

**Ví dụ Spring Boot:**

```java
@GetMapping("/user/{userId}")
public ResponseEntity<UserEntity> getUser(@PathVariable int userId) {
    UserEntity user = userService.getUser(userId);
    return ResponseEntity.ok(user);
}
```

### 2. POST – Tạo resource

Tạo một resource mới dùng request body.

**Ví dụ Spring Boot:**

```java
@PostMapping("/user")
public ResponseEntity<String> addUser(@RequestBody UserEntity user) {
    userService.saveOrUpdate(user);
    return ResponseEntity.status(HttpStatus.CREATED).body("User created successfully");
}
```

### 3. PUT – Cập nhật resource

Cập nhật một resource đã có, được xác định bằng ID.

**Ví dụ Spring Boot:**

```java
@PutMapping("/user/{userId}")
public ResponseEntity<String> updateUser(@PathVariable int userId, @RequestBody UserEntity user) {
    userService.saveOrUpdate(user);
    return ResponseEntity.ok("User updated successfully");
}
```

> *Ghi chú của người dịch: method này không dùng tới `userId` lấy từ URL; nếu body không chứa đúng id, `saveOrUpdate` có thể tạo bản ghi mới thay vì cập nhật. Thường ta gán `user.setId(userId)` trước khi lưu.*

### 4. DELETE – Xóa resource

Xóa một hoặc nhiều resource dựa trên tham số.

**Ví dụ Spring Boot:**

```java
@DeleteMapping("/user/{userId}")
public ResponseEntity<String> deleteUser(@PathVariable int userId) {
    userService.deleteUser(userId);
    return ResponseEntity.ok("User deleted successfully");
}
```

| HTTP Method | Thao tác | Mô tả |
| --- | --- | --- |
| GET | Read | Lấy dữ liệu đã có |
| POST | Create | Tạo một resource mới |
| PUT | Update | Cập nhật một resource đã có |
| DELETE | Delete | Xóa một resource |

### HTTP Status Code

REST API dựa vào các mã này để thông báo kết quả của request từ client.

| Status Code | Ý nghĩa |
| --- | --- |
| 200 | Request thành công |
| 201 | Resource đã được tạo |
| 401 | Truy cập chưa được xác thực |
| 404 | Không tìm thấy resource |
| 500 | Lỗi nội bộ của server |

### Các nguyên tắc của RESTful Web Services

- **Định danh resource qua URI:** mỗi resource có một URI duy nhất.
- **Giao diện thống nhất:** các thao tác CRUD dùng các HTTP method chuẩn: GET, POST, PUT, DELETE.
- **Thông điệp tự mô tả:** request và response chứa mọi thông tin cần thiết.
- **Tương tác phi trạng thái:** mỗi request độc lập; không có dữ liệu session nào được lưu trên server.
- **Có thể cache:** response có thể được cache khi phù hợp để cải thiện hiệu năng.

### Các thực hành bảo mật tốt cho REST API

- **Xác thực và phân quyền:** dùng JWT hoặc OAuth 2.0.
- **Kiểm tra đầu vào:** làm sạch request để ngăn tấn công SQL injection và XSS.
- **Bắt buộc HTTPS:** đảm bảo mọi giao tiếp đều được mã hóa.
- **Giới hạn tốc độ (rate limiting):** chống lạm dụng bằng cách giới hạn tần suất request.

### Ưu điểm của RESTful Web Services

- **Đơn giản và nhẹ:** dễ phát triển và sử dụng hơn so với SOAP.
- **Tách rời client và server:** cho phép phát triển client và server độc lập.
- **Có khả năng mở rộng:** giao tiếp phi trạng thái hỗ trợ mở rộng theo chiều ngang.
- **Kiến trúc hệ thống phân tầng:** ứng dụng có thể chia thành các tầng, tăng tính module và khả năng bảo trì.
- **Có thể cache:** response có thể được cache để cải thiện hiệu năng và giảm băng thông.

### Dùng REST với Spring Boot

Spring Boot giúp xây dựng RESTful API nhanh và hiệu quả nhờ:

- Đơn giản hóa cấu hình và thiết lập.
- Hỗ trợ sẵn việc chuyển đổi (serialization) JSON và XML.
- Cho phép tích hợp với cơ sở dữ liệu, hệ thống messaging và API bên ngoài.
- Hỗ trợ các tính năng nâng cao như validation, xử lý exception và bảo mật.
