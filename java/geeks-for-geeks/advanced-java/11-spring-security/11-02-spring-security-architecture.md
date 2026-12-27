# Kiến trúc Spring Security

> Nguồn: https://www.geeksforgeeks.org/springboot/spring-security-architecture/

Kiến trúc Spring Security định nghĩa các thành phần và luồng xử lý được dùng để xác thực người dùng và phân quyền truy cập vào tài nguyên của ứng dụng. Nó bảo mật ứng dụng web bằng cách cho request đi qua một chuỗi các security filter trước khi tới được ứng dụng.

- Bảo mật ứng dụng web bằng một filter chain (chuỗi filter).
- Xử lý xác thực và phân quyền.
- Hỗ trợ nhiều cách đăng nhập (Form, JWT, OAuth2, LDAP).

### Kiến trúc Spring Security

Sơ đồ này cho thấy một HTTP request được xử lý qua security filter chain của Spring Security như thế nào để xác thực và phân quyền trước khi trả về response.

![architecture](https://media.geeksforgeeks.org/wp-content/uploads/20250912101025740092/architecture.webp)

*Spring Security*

### Các thành phần cốt lõi trong kiến trúc Spring Security

#### 1. Security Filter Chain

- Là điểm vào của mọi HTTP request gửi tới trong Spring Security
- Mỗi request đi qua một chuỗi filter như `UsernamePasswordAuthenticationFilter` và `BasicAuthenticationFilter`
- Xử lý xác thực, phân quyền, bảo vệ CSRF và quản lý session
- Đảm bảo luồng bảo mật có tính module và dễ tùy biến

Ví dụ:

```java
@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain
    securityFilterChain(HttpSecurity http) throws Exception
    {

        http.csrf(
                csrf
                -> csrf.disable()) // Disable CSRF for APIs
            .authorizeHttpRequests(
                auth
                -> auth.requestMatchers("/public/**")
                       .permitAll()
                       .anyRequest()
                       .authenticated())
            .httpBasic(); // Enable Basic Authentication

        return http.build();
    }
}
```

*Ghi chú của người dịch: `.httpBasic()` không tham số (kiểu viết không dùng lambda) đã bị deprecated từ Spring Security 6.1 và bị gỡ bỏ ở Spring Security 7.0. Cách viết hiện tại là `.httpBasic(Customizer.withDefaults())`. Ghi chú này áp dụng cho mọi chỗ dùng `.httpBasic()`, `.formLogin()`, `.and()` trong các bài sau.*

#### 2. Authentication Manager

- Thành phần cốt lõi chịu trách nhiệm xử lý xác thực người dùng
- Giao các yêu cầu xác thực cho một hoặc nhiều instance `AuthenticationProvider`
- Theo mẫu thiết kế Strategy, cho phép dùng nhiều cơ chế xác thực như cơ sở dữ liệu, LDAP, JWT và OAuth2

Ví dụ:

```java
@Configuration
public class AuthManagerConfig {

    @Bean
    public AuthenticationManager authenticationManager(
        AuthenticationConfiguration configuration)
        throws Exception
    {

        return configuration.getAuthenticationManager();
    }
}
```

#### 3. Authentication Provider

- Authentication Provider là các thành phần chịu trách nhiệm kiểm tra thông tin đăng nhập (credentials) của người dùng
- Chúng xử lý các yêu cầu xác thực được chuyển tới từ `AuthenticationManager`
- Mỗi provider hỗ trợ một cơ chế xác thực khác nhau

Ví dụ:

- `DaoAuthenticationProvider` -> xác thực dựa trên cơ sở dữ liệu với `UserDetailsService` và `PasswordEncoder`
- `JwtAuthenticationProvider` -> kiểm tra JWT token

```java
@Configuration
public class ProviderConfig {

    @Bean
    public DaoAuthenticationProvider authenticationProvider(
        UserDetailsService userDetailsService,
        PasswordEncoder passwordEncoder)
    {

        DaoAuthenticationProvider provider
            = new DaoAuthenticationProvider();
        provider.setUserDetailsService(userDetailsService);
        provider.setPasswordEncoder(passwordEncoder);

        return provider;
    }
}
```

*Ghi chú của người dịch: ở Spring Security 7, `DaoAuthenticationProvider` nhận `UserDetailsService` qua constructor: `new DaoAuthenticationProvider(userDetailsService)`; cách dùng constructor không tham số rồi gọi `setUserDetailsService(...)` như trên chỉ chạy được trên các bản 6.x.*

**Lưu ý:** `DaoAuthenticationProvider` được dùng phổ biến nhất cho xác thực dựa trên cơ sở dữ liệu. Nó đảm bảo mật khẩu được kiểm tra an toàn bằng một `PasswordEncoder`.

#### 4. UserDetailsService

- Nạp dữ liệu của từng người dùng (username, password, role) từ một nguồn dữ liệu như cơ sở dữ liệu.
- Trả về một đối tượng `UserDetails`.
- Chủ yếu được dùng bởi các provider như `DaoAuthenticationProvider`.

Ví dụ:

```java
@Configuration
public class UserConfig {

    @Bean
    public UserDetailsService userDetailsService(PasswordEncoder encoder) {
        return new InMemoryUserDetailsManager(
            User.withUsername("john")
                .password(encoder.encode("password"))
                .roles("USER")
                .build(),
            User.withUsername("admin")
                .password(encoder.encode("admin123"))
                .roles("ADMIN")
                .build()
        );
    }
}
```

#### 5. Password Encoder

- Đảm bảo việc lưu trữ và kiểm tra mật khẩu an toàn.
- Mã hóa mật khẩu thô thành các giá trị băm an toàn trước khi lưu/kiểm tra.

Ví dụ:

```java
@Configuration
public class PasswordConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(); // Strong hashing
    }
}
```

#### 6. SecurityContextHolder

Lưu `SecurityContext` của request/thread hiện tại, và giữ đối tượng `Authentication`, trong đó gồm:

- **Principal:** đại diện cho người dùng đã đăng nhập (username hoặc đối tượng người dùng).
- **Authorities:** các role/quyền được cấp cho người dùng.

Ví dụ:

```java
@RestController
public class UserController {

    @GetMapping("/me")
    public String getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return "Logged in as: " + authentication.getName() +
               " | Roles: " + authentication.getAuthorities();
    }
}
```

### Cách hoạt động bên trong

- Client gửi một HTTP request tới ứng dụng.
- Request đi qua Security Filter Chain, nơi nhiều security filter được áp dụng.
- Authentication Manager nhận yêu cầu và giao việc xác thực cho Authentication Provider phù hợp.
- Authentication Provider kiểm tra thông tin đăng nhập bằng `UserDetailsService` và `PasswordEncoder` (nếu cần).
- Khi xác thực thành công, thông tin người dùng được lưu vào `SecurityContextHolder`.
- Việc phân quyền được thực hiện dựa trên principal và authorities đã lưu để kiểm tra quyền truy cập.
- Nếu mọi kiểm tra đều qua, request tới được controller và một HTTP response được trả về.
