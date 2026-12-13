# Tích hợp Spring Security với Spring Boot

> Nguồn: https://www.geeksforgeeks.org/advance-java/spring-security-integration-with-spring-boot/

Spring Security tích hợp với Spring Boot để mang lại một cách mạnh mẽ và linh hoạt nhằm xử lý xác thực và phân quyền trong ứng dụng. Nó giúp bảo mật ứng dụng web và REST API với rất ít cấu hình, đồng thời vẫn cho phép tùy biến mạnh mẽ.

- Hỗ trợ sẵn xác thực và kiểm soát truy cập dựa trên role.
- Dễ dàng tích hợp với cơ chế auto-configuration của Spring Boot để thiết lập nhanh.
- Bảo mật REST API và ứng dụng web bằng các filter và security chain.

### Triển khai Spring Security với Spring Boot từng bước

Làm theo các bước dưới đây để cài đặt Spring Security trong một ứng dụng Spring Boot.

#### Bước 1: Tạo project Spring Boot

Tạo một project Spring Boot bằng [Spring Initializr](https://www.geeksforgeeks.org/java/how-to-create-a-spring-boot-project-in-spring-initializr-and-run-it-in-intellij-idea/) hoặc IDE của bạn – [Eclipse](https://www.geeksforgeeks.org/java/how-to-create-and-setup-spring-boot-project-in-eclipse-ide/)/[IntelliJ](https://www.geeksforgeeks.org/springboot/how-to-create-a-spring-boot-project-with-intellij-idea/).

#### Bước 2: Thêm dependency

Thêm các dependency cần thiết của Spring Boot và Spring Security vào project.

**Maven:**

```xml
<dependencies>
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-web</artifactId>
    </dependency>

    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-security</artifactId>
    </dependency>

    <dependency>
        <groupId>org.springframework.security</groupId>
        <artifactId>spring-security-test</artifactId>
        <scope>test</scope>
    </dependency>

</dependencies>
```

**Gradle:**

```groovy
dependencies {
    implementation 'org.springframework.boot:spring-boot-starter-web'
    implementation 'org.springframework.boot:spring-boot-starter-security'
    testImplementation 'org.springframework.security:spring-security-test'
}
```

#### Bước 3: Cấu hình bảo mật cơ bản

Định nghĩa các quy tắc xác thực và phân quyền bằng `SecurityFilterChain`.

```java
@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain
    securityFilterChain(HttpSecurity http) throws Exception
    {
        http.csrf(csrf -> csrf.disable())
            .authorizeHttpRequests(
                auth
                -> auth.requestMatchers("/", "/home")
                       .permitAll()
                       .anyRequest()
                       .authenticated())
            .formLogin();

        return http.build();
    }

    @Bean public PasswordEncoder passwordEncoder()
    {
        return new BCryptPasswordEncoder();
    }
}
```

#### Bước 4: Xác thực nâng cao

Định nghĩa nhiều người dùng trong bộ nhớ (in-memory) kèm role để kiểm soát truy cập dựa trên role.

```java
@Bean public UserDetailsService userDetailsService()
{
    UserDetails user
        = User.withUsername("regularUser")
              .password(
                  passwordEncoder().encode("userPass"))
              .roles("USER")
              .build();

    UserDetails admin
        = User.withUsername("superAdmin")
              .password(
                  passwordEncoder().encode("adminPass"))
              .roles("ADMIN")
              .build();

    return new InMemoryUserDetailsManager(user, admin);
}
```

#### Bước 5: Bảo mật RESTful API

Cấu hình bảo mật API dạng stateless với các giới hạn truy cập endpoint dựa trên role.

```java
@Bean
public SecurityFilterChain apiSecurity(HttpSecurity http)
    throws Exception
{
    http.csrf(csrf -> csrf.disable())
        .sessionManagement(
            session
            -> session.sessionCreationPolicy(
                SessionCreationPolicy.STATELESS))
        .authorizeHttpRequests(
            auth
            -> auth.requestMatchers("/api/public/**")
                   .permitAll()
                   .requestMatchers("/api/user/**")
                   .hasAnyRole("USER", "ADMIN")
                   .requestMatchers("/api/admin/**")
                   .hasRole("ADMIN")
                   .anyRequest()
                   .authenticated());

    return http.build();
}
```

*Ghi chú của người dịch: nếu đặt cả bean `securityFilterChain` (Bước 3) và `apiSecurity` (Bước 5) trong cùng ứng dụng, cả hai chain đều khớp mọi request (không chain nào gọi `securityMatcher(...)`), và Spring Security 6 sẽ báo lỗi khi khởi động vì có hai filter chain cùng "match any request". Cần thêm `http.securityMatcher("/api/**")` vào đầu `apiSecurity` và đánh dấu nó `@Order(1)` để chain API được xét trước. Ngoài ra chain ở Bước 5 không bật cơ chế đăng nhập nào (không có `httpBasic` hay JWT filter), nên mọi endpoint `/api/user/**`, `/api/admin/**` đều sẽ trả 401/403.*

#### Bước 6: Cài đặt UserDetailsService

Nạp thông tin người dùng từ cơ sở dữ liệu để xác thực.

```java
@Service
public class MyUserDetailsService
    implements UserDetailsService {

    @Autowired private UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String username)
        throws UsernameNotFoundException
    {

        User user = userRepository.findByUsername(username);

        if (user == null) {
            throw new UsernameNotFoundException(
                "User not found");
        }

        return new org.springframework.security.core
            .userdetails.User(user.getUsername(),
                              user.getPassword(),
                              new ArrayList<>());
    }
}
```

*Ghi chú của người dịch: `User` ở đây là entity của bạn (bài không cung cấp lớp này và `UserRepository`), nên lớp `User` của Spring phải viết đầy đủ tên package. Danh sách quyền truyền vào là `new ArrayList<>()` rỗng, nên người dùng nạp từ cơ sở dữ liệu sẽ không có role nào và mọi quy tắc `hasRole(...)` đều từ chối họ. Bean này cũng không thể tồn tại cùng `userDetailsService()` in-memory ở Bước 4: chọn một trong hai.*

#### Bước 7: Tạo controller

Định nghĩa các endpoint để kiểm tra quyền truy cập của user và admin.

```java
@RestController
public class DemoController {

    @GetMapping("/user/home") public String userHome()
    {
        return "User Home";
    }

    @GetMapping("/admin/home") public String adminHome()
    {
        return "Admin Home";
    }
}
```

#### Bước 8: Kiểm thử cấu hình bảo mật

Kiểm thử quyền truy cập dựa trên role bằng `MockMvc` và người dùng giả lập (mock user).

```java
@SpringBootTest
@AutoConfigureMockMvc
public class AuthenticationTests {

    @Autowired private MockMvc mockMvc;

    @Test
    @WithMockUser(username = "normalUser",
                  roles = { "USER" })
    public void
    testUserAccess() throws Exception
    {
        mockMvc.perform(get("/user/home"))
            .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(username = "normalUser",
                  roles = { "USER" })
    public void
    testAdminAccessDenied() throws Exception
    {
        mockMvc.perform(get("/admin/home"))
            .andExpect(status().isForbidden());
    }
}
```

*Ghi chú của người dịch: test `testAdminAccessDenied` sẽ thất bại với cấu hình ở trên. `/admin/home` không nằm dưới `/api/admin/**`, nên nó chỉ rơi vào quy tắc `anyRequest().authenticated()` của Bước 3, và một người dùng có role `USER` vẫn được truy cập (trả 200 chứ không phải 403). Muốn test qua, cần thêm quy tắc `.requestMatchers("/admin/**").hasRole("ADMIN")` (và `/user/**` cho `USER`) vào chain ở Bước 3.*

#### Bước 9: Chạy ứng dụng

Chạy ứng dụng Spring Boot bằng lệnh Maven sau.

```
mvn spring-boot:run
```

#### Bước 10: Chạy test

Thực thi các test case để kiểm tra hành vi bảo mật bằng lệnh Maven sau.

```
mvn test
```

Sau khi chạy lệnh test, toàn bộ kết quả test được hiển thị trong console, cho biết các test case pass và fail cùng trạng thái thực thi của chúng.
