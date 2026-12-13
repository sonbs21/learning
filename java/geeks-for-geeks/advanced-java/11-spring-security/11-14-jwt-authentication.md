# Spring Boot 3.0 – Xác thực JWT với Spring Security dùng cơ sở dữ liệu MySQL

> Nguồn: https://www.geeksforgeeks.org/springboot/spring-boot-3-0-jwt-authentication-with-spring-security-using-mysql-database/

Xác thực JWT (JSON Web Token) trong Spring Boot 3.0 cho phép REST API giao tiếp an toàn và stateless (không lưu trạng thái phiên phía server). Bằng cách tích hợp Spring Security với JWT và MySQL, ứng dụng có thể xử lý xác thực người dùng hiệu quả mà không phụ thuộc vào session phía server. Cách tiếp cận này cải thiện khả năng mở rộng và tính bảo mật trong các hệ thống phân tán hiện đại.

- Lưu dữ liệu người dùng trong MySQL với mật khẩu đã được mã hóa để đảm bảo an toàn.
- Cài đặt kiểm soát truy cập dựa trên role để giới hạn các endpoint theo role của người dùng.
- Đảm bảo xác thực stateless, không cần session phía server.

*Ghi chú của người dịch: code trong bài này **không biên dịch và không khởi động được** như được viết; các chỗ cần sửa được ghi chú ngay dưới từng đoạn code. Tóm tắt: thiếu `getPassword()` trong `UserInfoDetails`, thiếu một số `import`, có vòng phụ thuộc giữa các bean, và thiếu endpoint dùng để test ở cuối bài.*

### Triển khai project từng bước

Trong project này, ta sẽ xây dựng một ứng dụng Spring Boot 3.0 tích hợp Spring Security với JWT và kết nối tới cơ sở dữ liệu MySQL để quản lý người dùng.

#### Bước 1: Tạo project Spring Boot

[Tạo một project Spring Boot](https://www.geeksforgeeks.org/java/how-to-create-a-spring-boot-project-in-spring-initializr-and-run-it-in-intellij-idea/) trong Spring Initializr. Với project này, chọn các tùy chọn sau:

- Project: Maven
- Language: Java
- Packaging: Jar
- Java: 17

Hãy chọn các dependency sau khi tạo project:

- Spring Web
- Spring Security
- MySQL Driver
- Spring Data JPA
- Lombok

Ngoài ra, ta thêm các dependency cho JWT. Dưới đây là các dependency đó:

```xml
<dependency>
    <groupId>io.jsonwebtoken</groupId>
    <artifactId>jjwt-api</artifactId>
    <version>0.11.5</version>
</dependency>
<dependency>
    <groupId>io.jsonwebtoken</groupId>
    <artifactId>jjwt-impl</artifactId>
    <version>0.11.5</version>
</dependency>
<dependency>
    <groupId>io.jsonwebtoken</groupId>
    <artifactId>jjwt-jackson</artifactId>
    <version>0.11.5</version>
</dependency>
```

Dưới đây là file `pom.xml` hoàn chỉnh. Hãy đối chiếu xem bạn có thiếu dependency nào không.

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="https://maven.apache.org/POM/4.0.0"
         xmlns:xsi="https://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="https://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>

    <parent>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-parent</artifactId>
        <version>3.0.8</version>
        <relativePath/> <!-- lookup parent from repository -->
    </parent>

    <groupId>com.gfg</groupId>
    <artifactId>springboot3-security</artifactId>
    <version>0.0.1-SNAPSHOT</version>
    <name>springboot3-security</name>
    <description>Demo project for Spring Boot 3 Security</description>

    <properties>
        <java.version>17</java.version>
        <jjwt.version>0.11.5</jjwt.version>
    </properties>

    <dependencies>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-data-jpa</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-security</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-web</artifactId>
        </dependency>

        <dependency>
            <groupId>com.mysql</groupId>
            <artifactId>mysql-connector-j</artifactId>
            <scope>runtime</scope>
        </dependency>
        <dependency>
            <groupId>org.projectlombok</groupId>
            <artifactId>lombok</artifactId>
            <optional>true</optional>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-test</artifactId>
            <scope>test</scope>
        </dependency>
        <dependency>
            <groupId>org.springframework.security</groupId>
            <artifactId>spring-security-test</artifactId>
            <scope>test</scope>
        </dependency>
        <dependency>
            <groupId>io.jsonwebtoken</groupId>
            <artifactId>jjwt-api</artifactId>
            <version>${jjwt.version}</version>
        </dependency>
        <dependency>
            <groupId>io.jsonwebtoken</groupId>
            <artifactId>jjwt-impl</artifactId>
            <version>${jjwt.version}</version>
        </dependency>
        <dependency>
            <groupId>io.jsonwebtoken</groupId>
            <artifactId>jjwt-jackson</artifactId>
            <version>${jjwt.version}</version>
        </dependency>
    </dependencies>

    <build>
        <plugins>
            <plugin>
                <groupId>org.springframework.boot</groupId>
                <artifactId>spring-boot-maven-plugin</artifactId>
                <version>3.0.8</version> <!-- Specify the version explicitly -->
                <configuration>
                    <excludes>
                        <exclude>
                            <groupId>org.projectlombok</groupId>
                            <artifactId>lombok</artifactId>
                        </exclude>
                    </excludes>
                </configuration>
            </plugin>
        </plugins>
    </build>
</project>
```

**Cấu trúc project:**

Trước khi đi vào project, đây là cấu trúc đầy đủ của project.

![](https://media.geeksforgeeks.org/wp-content/cdn-uploads/20230723215938/Spring-Boot-3.0-JWT-Authentication-with-Spring-Security-using-MySQL-Database-1.png)

#### Bước 2: Tạo controller

Vào `src -> main -> java -> controller`, tạo lớp `UserController` và thêm đoạn code dưới đây. Trong lớp controller này, ta tạo một REST API đơn giản.

`UserController.java`:

```java
package com.ey.springboot3security.controller;

import com.ey.springboot3security.entity.AuthRequest;
import com.ey.springboot3security.entity.UserInfo;
import com.ey.springboot3security.service.JwtService;
import com.ey.springboot3security.service.UserInfoService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import org.springframework.web.bind.annotation.*;

@RequiredArgsConstructor
@RestController
@RequestMapping("/auth")
public class UserController {

    private final UserInfoService service;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    @GetMapping("/welcome")
    public String welcome() {
        return "Welcome this endpoint is not secure";
    }

    @PostMapping("/addNewUser")
    public String addNewUser(@RequestBody UserInfo userInfo) {
        return service.addUser(userInfo);
    }

    // Removed the role checks here as they are already managed in SecurityConfig

    @PostMapping("/generateToken")
    public String authenticateAndGetToken(@RequestBody AuthRequest authRequest) {
        Authentication authentication = authenticationManager.authenticate(
            new UsernamePasswordAuthenticationToken(authRequest.getUsername(), authRequest.getPassword())
        );
        if (authentication.isAuthenticated()) {
            return jwtService.generateToken(authRequest.getUsername());
        } else {
            throw new UsernameNotFoundException("Invalid user request!");
        }
    }
}
```

*Ghi chú của người dịch: thiếu `import lombok.RequiredArgsConstructor;` nên `@RequiredArgsConstructor` không biên dịch được (còn `PreAuthorize` được import nhưng không dùng). Controller cũng không có endpoint `/auth/user/userProfile` (và `/auth/admin/adminProfile`) mà phần test cuối bài gọi tới, nên request đó sẽ trả 404 dù token hợp lệ. Cần thêm, ví dụ:*

```java
@GetMapping("/user/userProfile")
public String userProfile() {
    return "Welcome to User Profile";
}

@GetMapping("/admin/adminProfile")
public String adminProfile() {
    return "Welcome to Admin Profile";
}
```

#### Bước 3: Tạo lớp `SecurityConfig`

Vào `src -> main -> java -> config`, tạo lớp `SecurityConfig` và thêm đoạn code dưới đây. Đây là những thay đổi mới có trong Spring Boot 3.0.

```java
package com.ey.springboot3security.config;

import com.ey.springboot3security.filter.JwtAuthFilter;
import com.ey.springboot3security.service.UserInfoDetails;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final JwtAuthFilter jwtAuthFilter;
    private final UserDetailsService userDetailsService;

    // Constructor injection for required dependencies
    public SecurityConfig(JwtAuthFilter jwtAuthFilter, 
                     UserDetailsService userDetailsService) {
    this.jwtAuthFilter = jwtAuthFilter;
    this.userDetailsService = userDetailsService;
}
    /* 
     * Main security configuration
     * Defines endpoint access rules and JWT filter setup
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            // Disable CSRF (not needed for stateless JWT)
            .csrf(csrf -> csrf.disable())

            // Configure endpoint authorization
            .authorizeHttpRequests(auth -> auth
                // Public endpoints
                .requestMatchers("/auth/welcome", "/auth/addNewUser", "/auth/generateToken").permitAll()
                
                // Role-based endpoints
                .requestMatchers("/auth/user/**").hasAuthority("ROLE_USER")
                .requestMatchers("/auth/admin/**").hasAuthority("ROLE_ADMIN")
                
                // All other endpoints require authentication
                .anyRequest().authenticated()
            )

            // Stateless session (required for JWT)
            .sessionManagement(sess -> sess.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            
            // Set custom authentication provider
            .authenticationProvider(authenticationProvider())
            
            // Add JWT filter before Spring Security's default filter
            .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    /* 
     * Password encoder bean (uses BCrypt hashing)
     * Critical for secure password storage
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /* 
     * Authentication provider configuration
     * Links UserDetailsService and PasswordEncoder
     */
    @Bean
    public AuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
        provider.setUserDetailsService(userDetailsService);
        provider.setPasswordEncoder(passwordEncoder());
        return provider;
    }

    /* 
     * Authentication manager bean
     * Required for programmatic authentication (e.g., in /generateToken)
     */
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }
}
```

*Ghi chú của người dịch: cấu hình này tạo ra một vòng phụ thuộc. `SecurityConfig` cần `UserDetailsService` (chính là `UserInfoService`) qua constructor; `UserInfoService` lại cần bean `PasswordEncoder`, mà bean này được khai báo bên trong `SecurityConfig`, lớp đang được khởi tạo dở. Từ Spring Boot 2.6, vòng phụ thuộc bị cấm mặc định, nên ứng dụng sẽ dừng lúc khởi động với lỗi "The dependencies of some of the beans in the application context form a cycle". Cách sửa đơn giản: chuyển bean `passwordEncoder()` sang một lớp `@Configuration` riêng (ví dụ `PasswordConfig`). Ngoài ra `.hasAuthority("ROLE_USER")` so khớp nguyên văn chuỗi trong cột `roles`, nên khi tạo người dùng phải ghi role có tiền tố, ví dụ `"roles": "ROLE_USER"` hoặc `"ROLE_USER,ROLE_ADMIN"`. (Trên Spring Security 7, `DaoAuthenticationProvider` nhận `UserDetailsService` qua constructor; xem bài [Kiến trúc Spring Security](11-02-spring-security-architecture.md).)*

#### Bước 4: Tạo các lớp entity

Vào `src -> main -> java -> entity`, tạo lớp `UserInfo` và thêm đoạn code dưới đây.

```java
package com.ey.springboot3security.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserInfo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;
    private String name;
    private String email;
    private String password;
    private String roles;
}
```

Tương tự, tạo lớp `AuthRequest` và thêm đoạn code dưới đây.

```java
package com.ey.springboot3security.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AuthRequest {

    private String username;
    private String password;
}
```

*Ghi chú của người dịch: ứng dụng dùng **email** làm tên đăng nhập (xem `UserInfoService` ở Bước 7), nên khi gọi `/auth/generateToken`, trường `username` trong `AuthRequest` phải chứa email của người dùng chứ không phải `name`.*

#### Bước 5: Tạo lớp filter

Vào `src -> main -> java -> filter`, tạo lớp `JwtAuthFilter` và thêm đoạn code dưới đây.

```java
package com.ey.springboot3security.filter;

import com.ey.springboot3security.service.UserInfoDetails;
import com.ey.springboot3security.service.JwtService;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class JwtAuthFilter extends OncePerRequestFilter {

    private final UserDetailsService userDetailsService;
    private final JwtService jwtService;

    @Autowired
    public JwtAuthFilter(UserDetailsService userDetailsService, JwtService jwtService) {
        this.userDetailsService = userDetailsService;
        this.jwtService = jwtService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        String authHeader = request.getHeader("Authorization");
        String token = null;
        String username = null;

        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            token = authHeader.substring(7);
            username = jwtService.extractUsername(token);
        }

        if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {
            UserDetails userDetails = userDetailsService.loadUserByUsername(username);
            if (jwtService.validateToken(token, userDetails)) {
                UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                        userDetails,
                        null,
                        userDetails.getAuthorities());
                authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                SecurityContextHolder.getContext().setAuthentication(authToken);
            }
        }
        filterChain.doFilter(request, response);
    }
}
```

*Ghi chú của người dịch: thiếu `import org.springframework.security.core.userdetails.UserDetailsService;`. Thêm nữa, khi token hết hạn hoặc sai chữ ký, `jwtService.extractUsername(token)` ném `ExpiredJwtException`/`SignatureException` ngay trong filter. Exception này không được bắt, nên client nhận lỗi 500 thay vì 401. Nên bọc đoạn đọc token trong `try/catch (JwtException e)` và trả về `HttpServletResponse.SC_UNAUTHORIZED`.*

#### Bước 6: Tạo repository interface

Vào `src -> main -> java -> repository`, tạo interface `UserInfoRepository` và thêm đoạn code dưới đây.

```java
package com.ey.springboot3security.repository;

import com.ey.springboot3security.entity.UserInfo;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

@Repository
public interface UserInfoRepository extends JpaRepository<UserInfo, Integer> {
    Optional<UserInfo> findByEmail(String email); // Use 'email' if that is the correct field for login
}
```

*Ghi chú của người dịch: thiếu `import org.springframework.stereotype.Repository;` (annotation này thực ra cũng không cần cho interface kế thừa `JpaRepository`, có thể bỏ).*

#### Bước 7: Tạo các lớp service

Vào `src -> main -> java -> service`, tạo lớp `JwtService` và thêm đoạn code dưới đây.

```java
package com.ey.springboot3security.service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import java.security.Key;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

@Component
public class JwtService {

    public static final String SECRET = "5367566859703373367639792F423F452848284D6251655468576D5A71347437";

    public String generateToken(String email) { // Use email as username
        Map<String, Object> claims = new HashMap<>();
        return createToken(claims, email);
    }

    private String createToken(Map<String, Object> claims, String email) {
        return Jwts.builder()
                .setClaims(claims)
                .setSubject(email)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + 1000 * 60 * 30))
                .signWith(getSignKey(), SignatureAlgorithm.HS256)
                .compact();
    }

    private Key getSignKey() {
        byte[] keyBytes = Decoders.BASE64.decode(SECRET);
        return Keys.hmacShaKeyFor(keyBytes);
    }

    public String extractUsername(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    public Date extractExpiration(String token) {
        return extractClaim(token, Claims::getExpiration);
    }

    public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = extractAllClaims(token);
        return claimsResolver.apply(claims);
    }

    private Claims extractAllClaims(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(getSignKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    private Boolean isTokenExpired(String token) {
        return extractExpiration(token).before(new Date());
    }

    public Boolean validateToken(String token, UserDetails userDetails) {
        final String username = extractUsername(token);
        return (username.equals(userDetails.getUsername()) && !isTokenExpired(token));
    }
}
```

*Ghi chú của người dịch: khóa bí mật `SECRET` được viết cứng trong code chỉ phù hợp để demo. Ai có mã nguồn đều ký được token hợp lệ. Thực tế hãy đọc khóa từ biến môi trường hoặc kho bí mật (ví dụ `@Value("${jwt.secret}")`). Các API `setSigningKey`, `parserBuilder`, `parseClaimsJws` thuộc jjwt 0.11.x; từ jjwt 0.12 chúng bị deprecated và được thay bằng `verifyWith`, `parser()`, `parseSignedClaims`.*

Tương tự, tạo lớp `UserInfoDetails` và thêm đoạn code dưới đây.

```java
package com.ey.springboot3security.service;

import com.ey.springboot3security.entity.UserInfo;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

public class UserInfoDetails implements UserDetails {

    private String username; // Changed from 'name' to 'email' for clarity
    private String password;
    private List<GrantedAuthority> authorities;

    public UserInfoDetails(UserInfo userInfo) {
        this.username = userInfo.getEmail(); // Use email as username
        this.password = userInfo.getPassword();
        this.authorities = List.of(userInfo.getRoles().split(","))
                .stream()
                .map(SimpleGrantedAuthority::new)
                .collect(Collectors.toList());
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return authorities;
    }

    @Override
    public String getUsername() {
        return username;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return true;
    }
}
```

*Ghi chú của người dịch: lớp này không biên dịch được vì thiếu phương thức trừu tượng `getPassword()` của interface `UserDetails`. Cần thêm:*

```java
@Override
public String getPassword() {
    return password;
}
```

Tương tự, tạo lớp `UserInfoService` và thêm đoạn code dưới đây.

```java
package com.ey.springboot3security.service;

import com.ey.springboot3security.entity.UserInfo;
import com.ey.springboot3security.repository.UserInfoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class UserInfoService implements UserDetailsService {

    private final UserInfoRepository repository;
    private final PasswordEncoder encoder;

    @Autowired
    public UserInfoService(UserInfoRepository repository, PasswordEncoder encoder) {
        this.repository = repository;
        this.encoder = encoder;
    }

    @Override
public UserDetails loadUserByUsername(String username)
        throws UsernameNotFoundException {

    UserInfo user = repository.findByEmail(username)
            .orElseThrow(() ->
                    new UsernameNotFoundException(
                            "User not found with email: " + username));

    return new UserInfoDetails(user);
}

    // Add any additional methods for registering or managing users
    public String addUser(UserInfo userInfo) {
        // Encrypt password before saving
        userInfo.setPassword(encoder.encode(userInfo.getPassword())); 
        repository.save(userInfo);
        return "User added successfully!";
    }
}
```

*Ghi chú của người dịch: thiếu `import org.springframework.security.core.userdetails.UserDetailsService;` (còn `User` được import nhưng không dùng).*

#### Bước 8: `application.properties`

Thực hiện các thay đổi sau trong file `application.properties`:

```properties
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver
spring.datasource.url = jdbc:mysql://localhost:3306/university
spring.datasource.username=${DB_USERNAME}
spring.datasource.password=${DB_PASSWORD}
spring.jpa.hibernate.ddl-auto = update
spring.jpa.properties.hibernate.dialect = org.hibernate.dialect.MySQLDialect
spring.jpa.hibernate.naming.physical-strategy=org.hibernate.boot.model.naming.PhysicalNamingStrategyStandardImpl
```

*Ghi chú của người dịch: `${DB_USERNAME}` và `${DB_PASSWORD}` được đọc từ biến môi trường; cần đặt chúng trước khi chạy ứng dụng.*

#### Kiểm thử ứng dụng

Bây giờ chạy ứng dụng và kiểm thử. Gọi URL sau:

```
http://localhost:8080/auth/addNewUser
```

Nó sẽ thêm người dùng vào cơ sở dữ liệu.

![](https://media.geeksforgeeks.org/wp-content/cdn-uploads/20230723221306/Spring-Boot-3.0-JWT-Authentication-with-Spring-Security-using-MySQL-Database-2.png)

Dưới đây là ảnh chụp cơ sở dữ liệu.

![](https://media.geeksforgeeks.org/wp-content/cdn-uploads/20230723221417/Spring-Boot-3.0-JWT-Authentication-with-Spring-Security-using-MySQL-Database-3.png)

Bây giờ, gọi URL sau để sinh token.

```
http://localhost:8080/auth/generateToken
```

Nó sẽ sinh ra token.

![](https://media.geeksforgeeks.org/wp-content/cdn-uploads/20230723221543/Spring-Boot-3.0-JWT-Authentication-with-Spring-Security-using-MySQL-Database-4.png)

Bây giờ, dùng token này ta có thể truy cập endpoint tương ứng với ROLE. Gọi URL sau và gửi kèm Bearer token.

```
http://localhost:8080/auth/user/userProfile
```

Xem ảnh chụp màn hình bên dưới.

![](https://media.geeksforgeeks.org/wp-content/cdn-uploads/20230723221821/Spring-Boot-3.0-JWT-Authentication-with-Spring-Security-using-MySQL-Database-5.png)

*Ghi chú của người dịch: cả hai endpoint `/auth/addNewUser` và `/auth/generateToken` đều là `POST` với body JSON, ví dụ:*

```json
{ "name": "Ana", "email": "ana@example.com", "password": "123", "roles": "ROLE_USER" }
```

```json
{ "username": "ana@example.com", "password": "123" }
```

*Token gửi kèm trong header `Authorization: Bearer <token>`.*
