# Các annotation trong Spring Security

> Nguồn: https://www.geeksforgeeks.org/advance-java/spring-security-annotations/

Các annotation của [Spring Security](11-17-spring-security-tutorial.md) mang lại một cách khai báo (declarative) để bảo mật ứng dụng [Spring Boot](../08-spring-boot/08-20-spring-boot-complete-tutorial.md) bằng cách kiểm soát quyền truy cập ở mức phương thức và mức lớp. Chúng giúp định nghĩa các quy tắc xác thực và phân quyền ngay trong code, khiến cấu hình bảo mật đơn giản và dễ đọc hơn.

- Dùng để giới hạn truy cập dựa trên role, permission hoặc trạng thái xác thực của người dùng.
- Cải thiện việc quản lý bảo mật nhờ giảm bớt cấu hình phức tạp bằng XML hoặc [Java](https://www.geeksforgeeks.org/java/java/).
- Cho phép bảo mật chi tiết ở mức phương thức, kiểm soát truy cập dựa trên điều kiện, biểu thức hoặc role của người dùng trước khi phương thức chạy.

*Ghi chú của người dịch: các annotation ở mức phương thức chỉ có tác dụng khi bật method security bằng `@EnableMethodSecurity` trên một lớp `@Configuration`. Mặc định chỉ `@PreAuthorize`, `@PostAuthorize`, `@PreFilter`, `@PostFilter` được bật; `@Secured` cần `securedEnabled = true`, còn `@RolesAllowed` cần `jsr250Enabled = true`.*

### Các annotation của Spring Security

Đây là các annotation thường dùng của Spring Security, kèm mục đích và cú pháp để bảo mật ứng dụng Spring Boot.

#### 1. `@Secured`

- Dùng để giới hạn truy cập chỉ dựa trên các role cụ thể
- Không hỗ trợ SpEL (Spring Expression Language)
- Phân quyền đơn giản dựa trên role

**Cú pháp:**

```java
@Secured({"ROLE_ADMIN", "ROLE_USER"})
@GetMapping("/home")
public String home() {
    return "Home Page";
}
```

#### 2. `@PreAuthorize`

- Dùng cho bảo mật mức phương thức, kiểm tra trước khi phương thức chạy
- Hỗ trợ biểu thức SpEL
- Là annotation mạnh nhất và được dùng phổ biến nhất

**Cú pháp:**

```java
@PreAuthorize("hasRole('ADMIN')")
@GetMapping("/admin")
public String admin() {
    return "Admin Panel";
}
```

#### 3. `@PostAuthorize`

- Việc kiểm tra bảo mật được thực hiện sau khi phương thức chạy xong
- Hữu ích khi cần kiểm tra đối tượng trả về
- Hỗ trợ SpEL với `returnObject`

**Cú pháp:**

```java
@PostAuthorize("returnObject.owner == authentication.name")
public String getData() {
    return "Secure Data";
}
```

*Ghi chú của người dịch: ví dụ này (và ví dụ `@PreFilter`, `@PostFilter` bên dưới) không chạy được như viết: `String` không có thuộc tính `owner`, nên biểu thức SpEL sẽ ném lỗi lúc chạy. Trong thực tế kiểu trả về (hoặc kiểu phần tử của collection) phải là một đối tượng có getter `getOwner()`, ví dụ `Document`, `List<Document>`.*

#### 4. `@PreFilter`

- Lọc collection đầu vào trước khi phương thức chạy
- Làm việc với list, mảng, collection
- Dùng SpEL với `filterObject`

**Cú pháp:**

```java
@PreFilter("filterObject.owner == authentication.name")
public void process(List<String> data) {
    // filtered data is passed here
}
```

#### 5. `@PostFilter`

- Lọc collection đầu ra sau khi phương thức chạy
- Đảm bảo chỉ dữ liệu được phép mới được trả về

**Cú pháp:**

```java
@PostFilter("filterObject.owner == authentication.name")
public List<String> getAllData() {
    return dataService.findAll();
}
```

#### 6. `@RolesAllowed`

- Annotation chuẩn JSR-250
- Hoạt động tương tự `@Secured` nhưng khả chuyển hơn
- Có thể dùng với nhiều framework bảo mật khác nhau

**Cú pháp:**

```java
@RolesAllowed({"ROLE_ADMIN", "ROLE_EDITOR"})
@GetMapping("/dashboard")
public String dashboard() {
    return "Dashboard";
}
```

#### 7. `@AuthenticationPrincipal`

- Tiêm (inject) người dùng đang đăng nhập hiện tại
- Dùng trong controller và service
- Cho phép truy cập `UserDetails`

**Cú pháp:**

```java
@GetMapping("/profile")
public String profile(@AuthenticationPrincipal UserDetails user) {
    return user.getUsername();
}
```

#### 8. `RoleHierarchy`

- Dùng để định nghĩa sự kế thừa giữa các role (admin > editor > user)
- Được cấu hình bằng một bean, không phải annotation

**Lưu ý:** đây không phải annotation; nó được cấu hình như một bean của Spring Security để định nghĩa sự kế thừa role trong ứng dụng.

**Cú pháp:**

```java
@Bean
public RoleHierarchy roleHierarchy() {
    RoleHierarchyImpl hierarchy = new RoleHierarchyImpl();
    hierarchy.setHierarchy("ROLE_ADMIN > ROLE_EDITOR > ROLE_USER");
    return hierarchy;
}
```

*Ghi chú của người dịch: từ Spring Security 6.3, constructor không tham số và `setHierarchy(...)` của `RoleHierarchyImpl` bị deprecated; cách viết mới là `return RoleHierarchyImpl.fromHierarchy("ROLE_ADMIN > ROLE_EDITOR > ROLE_USER");`.*
