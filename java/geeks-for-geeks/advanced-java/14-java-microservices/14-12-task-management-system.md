# Xây dựng backend hệ thống quản lý công việc bằng microservices

> Nguồn: https://www.geeksforgeeks.org/advance-java/create-a-backend-task-management-system-using-microservices/

Microservices là một mẫu kiến trúc trong đó các ứng dụng lớn được xây dựng như một tập hợp các service gắn kết lỏng, có thể triển khai độc lập. Các service này giao tiếp bằng các giao thức nhẹ (thường là HTTP) qua các API được định nghĩa rõ ràng.

Với Hệ thống quản lý công việc (Task Management System), ta chia backend thành 5 microservice:

1. **Task User Service:** quản lý xác thực, phân quyền, hồ sơ và vai trò (USER, ADMIN) của người dùng. Admin có thể tạo/duyệt công việc.
2. **Task Creation Service:** xử lý việc tạo, sửa và giao công việc. Chỉ Admin mới được tạo công việc.
3. **Task Submission Service:** quản lý việc người dùng nộp bài cho công việc, kiểm tra và xử lý bài nộp.
4. **Eureka Server:** cho phép service discovery và giao tiếp động giữa các microservice.
5. **API Gateway:** định tuyến request của client tới service phù hợp.

*Ghi chú của người dịch (đọc trước khi làm theo): project này **không chạy được** nếu chép nguyên. Các lỗi chính:*

- *Code dùng `jakarta.*` (Spring Boot 3), nhưng User Service lại dùng **Hystrix** (`@EnableHystrix`, `@HystrixCommand`). Hystrix đã bị gỡ khỏi Spring Cloud từ 2020.0 và không có bản cho Boot 3, nên các import `com.netflix.hystrix...` và `org.springframework.cloud.netflix.hystrix.EnableHystrix` không biên dịch được. Thay thế hiện nay là Resilience4j (Spring Cloud Circuit Breaker).*
- *Interface `UserService` của User Service thiếu dấu `;` → lỗi biên dịch.*
- *Task Submission Service không có lớp cài đặt `SubmissionService` (bài nhảy từ Bước 6 sang Bước 8) → ứng dụng không khởi động được vì thiếu bean.*
- *Bài không đưa `pom.xml` nào, nên không rõ phiên bản Spring Boot, Spring Cloud và thư viện JJWT.*
- *Cấu hình Zipkin dùng thuộc tính của Sleuth (`spring.zipkin.*`, `spring.sleuth.*`), bị Boot 3 bỏ qua (xem bài [Zipkin](../13-spring-cloud/13-11-tracing-services-with-zipkin.md)). "Zipkin Server" trong danh sách dependency của từng service cũng không đúng: các service cần thư viện gửi trace, còn Zipkin server chạy riêng.*

*Các lỗi cụ thể khác được ghi chú tại từng bước.*

### Microservice TaskUserService

Một microservice Spring Boot chịu trách nhiệm:

- Xác thực và phân quyền người dùng (dựa trên JWT).
- Quản lý hồ sơ người dùng.
- Hỗ trợ ROLE_USER và ROLE_ADMIN.
- Admin có thể tạo và duyệt công việc cho người dùng.
- Tích hợp với Eureka, Hystrix, Zipkin và MongoDB.

#### Thiết lập project

Ta có thể tạo project bằng Spring STS IDE; khi tạo project, thêm các dependency sau:

- Spring Web
- Spring Security
- Spring Data cho MongoDB
- Spring Dev Tools
- Lombok
- Spring Actuator
- Netflix Eureka client
- Zipkin server

Sau khi tạo project với các dependency trên, cấu trúc file như hình dưới:

![Project Structure](https://media.geeksforgeeks.org/wp-content/uploads/20240218143921/taskuserservicefilestructure.png)

Mở file `application.properties` và đặt code dưới đây vào để gán cổng server, cấu hình cơ sở dữ liệu, Spring Security và Eureka client.

```properties
server.port=8081
spring.data.mongodb.uri=mongodb://localhost:27017/userData
spring.application.name=USER-SERVICE
eureka.instance.prefer-ip-address=true
eureka.client.fetch-registry=true
eureka.client.register-with-eureka=true
eureka.client.service-url.defaultZone = http://localhost:8085/eureka
# Session Management Configuration
spring.security.filter.chain.content-negotiation.parameter-strategy=ignore
spring.security.filter.chain.any-request.authorized=permitAll
spring.security.filter.chain.request-matcher.path.pattern=/api/**
spring.security.filter.chain.request-matcher.path.authenticated=true
#Zipkin server configuration
spring.zipkin.base-url=http://localhost:9411
spring.sleuth.sampler.probability=1.0
```

*Ghi chú của người dịch: các thuộc tính `spring.security.filter.chain.*` trong mục "Session Management Configuration" **không tồn tại** trong Spring Boot và bị bỏ qua hoàn toàn; quy tắc bảo mật thật sự nằm ở lớp cấu hình Bước 6. Cổng Eureka `8085` khớp với Eureka Server ở cuối bài.*

Bây giờ project và các dependency đã sẵn sàng, hãy bắt đầu xây dựng microservice TaskUserService từng bước.

#### Bước 1. Lớp model

- Sau khi cấu hình xong cơ sở dữ liệu, Eureka server, Spring Security và Zipkin server, tạo một package trong `in.mahesh.tasks` tên `usermodel` và tạo lớp `User` trong package đó.
- Vào **src -> java -> in.mahesh.tasks -> usermodel -> User** và đặt code dưới đây vào:

```java
package in.mahesh.tasks.usermodel;

import java.util.List;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Document(collection = "user")
@AllArgsConstructor
@NoArgsConstructor
@Data
public class User {

    @Id
    private String id;
    private String fullName;
    private String email;
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private String password;
    private String role = "ROLE_CUSTOMER";
    private String mobile;
    
    private List<Long> completedTasks;
    
    public String getId() {
        return id;
    }
    public void setId(String id) {
        this.id = id;
    }
    public List<Long> getCompletedTasks() {
        return completedTasks;
    }
    public void setCompletedTasks(List<Long> completedTasks) {
        this.completedTasks = completedTasks;
    }
    public String get_id() {
        return id;
    }
    public void set_id(String id) {
        this.id = id;
    }
    public String getFullName() {
        return fullName;
    }
    public void setFullName(String fullName) {
        this.fullName = fullName;
    }
    public String getEmail() {
        return email;
    }
    public void setEmail(String email) {
        this.email = email;
    }
    public String getPassword() {
        return password;
    }
    public void setPassword(String password) {
        this.password = password;
    }
    public String getRole() {
        return role;
    }
    public void setRole(String role) {
        this.role = role;
    }
    public String getMobile() {
        return mobile;
    }
    public void setMobile(String mobile) {
        this.mobile = mobile;
    }
}
```

*Ghi chú của người dịch: vai trò mặc định là `ROLE_CUSTOMER`, không khớp với ROLE_USER/ROLE_ADMIN nêu ở đầu bài. `@Data` của Lombok đã sinh getter/setter, nên các phương thức viết tay là thừa; cặp `get_id()`/`set_id()` còn tạo thêm một thuộc tính JSON `_id` trùng với `id`.*

#### Bước 2. Repository

- Tạo một package trong `in.mahesh.tasks` tên `repository` và tạo interface `UserRepository` trong package đó.
- Vào **src -> java -> in.mahesh.tasks -> repository -> UserRepository** và đặt code dưới đây vào:

```java
package in.mahesh.tasks.repository;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;
import in.mahesh.tasks.usermodel.User;

@Repository
public interface UserRepository extends MongoRepository<User,String> {
    @Query("{email :?0}")
    User findByEmail(String email);
}
```

#### Bước 3. Các lớp service

- Tạo một package trong `in.mahesh.tasks` tên `service` và tạo lớp `UserService` trong package đó.
- Vào **src -> java -> in.mahesh.tasks -> service -> UserService** và đặt code dưới đây vào:

```java
package in.mahesh.tasks.service;
import in.mahesh.tasks.exception.UserException;
import in.mahesh.tasks.usermodel.User;
import java.util.List;

public interface UserService {
     
     public List<User> getAllUser()  throws UserException;
     
     public User findUserProfileByJwt(String jwt) throws UserException;
     
     public User findUserByEmail(String email) throws UserException;
     
     public User findUserById(String userId) throws UserException;

     public List<User> findAllUsers()
     }
```

*Ghi chú của người dịch: dòng `public List<User> findAllUsers()` thiếu dấu `;` ở cuối nên không biên dịch được.*

#### Bước 4. UserServiceImplementation

- Tạo thêm một lớp trong cùng package, đặt tên `UserServiceImplementation`.
- Vào **src -> java > in.mahesh.tasks -> service -> UserServiceImplementation** và đặt code dưới đây vào:

```java
package in.mahesh.tasks.service;

import in.mahesh.tasks.exception.UserException;
import in.mahesh.tasks.repository.UserRepository;
import in.mahesh.tasks.taskSecurityConfig.JwtProvider;
import in.mahesh.tasks.usermodel.User;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class UserServiceImplementation implements UserService {

    @Autowired
    private UserRepository userRepository;
    
    @Override
    public User findUserProfileByJwt(String jwt) throws UserException {
        String email= JwtProvider.getEmailFromJwtToken(jwt);
        
        User user = userRepository.findByEmail(email);
        
        if(user==null) {
            throw new UserException("user not exist with email "+email);
        }
        return user;
    }
    
    public List<User> getAllUser()  throws UserException{
        return userRepository.findAll();
        
    }

    @Override
    public User findUserByEmail(String email) throws UserException {
        User user=userRepository.findByEmail(email);
        return user;
    }

    @Override
    public User findUserById(String userId) throws UserException {
        // TODO Auto-generated method stub
java.util.Optional<User> opt = userRepository.findById(userId);
        
        if(opt.isEmpty()) {
            throw new UserException("user not found with id "+userId);
        }
        return opt.get();
    }

    @Override
    public List<User> findAllUsers() {
        // TODO Auto-generated method stub
        return userRepository.findAll();
    }
}
```

#### Bước 5. CustomerServiceImplementation

- Tạo thêm một lớp trong cùng package, đặt tên `CustomerServiceImplementation`.
- Vào **src -> java > in.mahesh.tasks -> service -> CustomerServiceImplementation** và đặt code dưới đây vào:

```java
package in.mahesh.tasks.service;

import in.mahesh.tasks.repository.UserRepository;
import in.mahesh.tasks.usermodel.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.List;

@Service
public class CustomerServiceImplementation implements UserDetailsService {

    @Autowired
    private UserRepository userRepository;
    
    public CustomerServiceImplementation(UserRepository userRepository) {
        this.userRepository=userRepository;
    }
    
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = userRepository.findByEmail(username);
        System.out.println(user);
       
        if(user==null) {
            throw new UsernameNotFoundException("User not found with this email"+username);
        }
        
        System.out.println("Loaded user: " + user.getEmail() + ", Role: " + user.getRole());
        List<GrantedAuthority> authorities = new ArrayList<>();
        return new org.springframework.security.core.userdetails.User(
                user.getEmail(),
                user.getPassword(),
                authorities);
    }
}
```

*Ghi chú của người dịch: danh sách `authorities` luôn rỗng, nên vai trò của người dùng (`user.getRole()`) bị bỏ mất khi đăng nhập; token JWT sinh ra ở Bước 7 vì thế không chứa quyền nào. Muốn giữ vai trò, thêm `authorities.add(new SimpleGrantedAuthority(user.getRole()));`.*

#### Bước 6. Cấu hình bảo mật

- Tạo một package khác tên `taskSecurityConfig`, trong đó tạo một lớp tên `ApplicationConfig`.
- Vào **src -> java -> in.mahesh.tasks -> taskSecurityConfig -> ApplicationConfig** và đặt code dưới đây vào:

```java
package in.mahesh.tasks.taskSecurityConfig;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.www.BasicAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import java.util.Arrays;
import java.util.Collections;

@Configuration
public class ApplicatonConfig {

    @SuppressWarnings("deprecation")
    @Bean
    SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http.sessionManagement(management -> management.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeRequests(
                        authorize -> authorize.requestMatchers("/api/**")
                        .authenticated().anyRequest().permitAll())
                .addFilterBefore(new JwtTokenValidator(), BasicAuthenticationFilter.class)
                .csrf(csrf -> csrf.disable())
                .cors(cors -> cors.configurationSource(corsConfigurationSource()));
        return http.build();
    }

    private CorsConfigurationSource corsConfigurationSource() {
        return new CorsConfigurationSource() {
            @Override
            public CorsConfiguration getCorsConfiguration(HttpServletRequest request) {
                CorsConfiguration ccfg = new CorsConfiguration();
                ccfg.setAllowedOrigins(Arrays.asList("http://localhost:3000"));
                ccfg.setAllowedMethods(Collections.singletonList("*"));
                ccfg.setAllowCredentials(true);
                ccfg.setAllowedHeaders(Collections.singletonList("*"));
                ccfg.setExposedHeaders(Arrays.asList("Authorization"));
                ccfg.setMaxAge(3600L);
                return ccfg;
            }
        };
    }

    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
```

*Ghi chú của người dịch: tên lớp trong code là `ApplicatonConfig` (thiếu chữ `i`), khác với tên trong mô tả; tên file phải khớp tên lớp. `authorizeRequests` đã deprecated từ Spring Security 6 và bị gỡ ở 7.0; thay bằng `authorizeHttpRequests` (xem [Security Filter Chain](../11-spring-security/11-08-security-filter-chain.md)).*

#### Bước 7. Tạo JwtProvider

- Tạo thêm một lớp trong cùng package, đặt tên `JwtProvider`.
- Vào **src -> java -> in.mahesh.tasks -> taskSecurityConfig -> JwtProvider** và đặt code dưới đây vào:

```java
package in.mahesh.tasks.taskSecurityConfig;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;

import javax.crypto.SecretKey;
import java.util.Collection;
import java.util.Date;
import java.util.HashSet;
import java.util.Set;

public class JwtProvider {
    static SecretKey key = Keys.hmacShaKeyFor(JwtConstant.SECRET_KEY.getBytes());

    public static String generateToken(Authentication auth) {
        Collection<? extends GrantedAuthority> authorities = auth.getAuthorities();
        String roles = populateAuthorities(authorities);
        @SuppressWarnings("deprecation")
        String jwt = Jwts.builder()
                .setIssuedAt(new Date())
                .setExpiration(new Date(new Date().getTime()+86400000))
                .claim("email", auth.getName())
                .claim( "authorities",roles)
                .signWith(key)
                .compact();
        System.out.println("Token for parsing in JwtProvider: " + jwt);
        return jwt;

    }

    private static String populateAuthorities(Collection<? extends GrantedAuthority> authorities) {
        Set<String> auths = new HashSet<>();
        for(GrantedAuthority authority: authorities) {
            auths.add(authority.getAuthority());
        }
        return String.join(",",auths);
    }

    @SuppressWarnings("deprecation")
    public static String getEmailFromJwtToken(String jwt) {
        jwt = jwt.substring(7); // Assuming "Bearer " is removed from the token
        try {
            //Claims claims=Jwts.parserBuilder().setSigningKey(key).build().parseClaimsJws(jwt).getBody();
            Claims claims = Jwts.parser().setSigningKey(key).build().parseClaimsJws(jwt).getBody();
            String email = String.valueOf(claims.get("email"));
            System.out.println("Email extracted from JWT: " + claims);
            return email;
        } catch (Exception e) {
            System.err.println("Error extracting email from JWT: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }
}
```

*Ghi chú của người dịch: `getEmailFromJwtToken` luôn cắt 7 ký tự đầu (giả định có tiền tố `Bearer `) và trả về `null` khi token lỗi; khi đó `findByEmail(null)` không tìm thấy ai và service báo "user not exist with email null". Code in cả token và claims ra console, không nên làm vậy với ứng dụng thật.*

#### Bước 8: Tạo JwtTokenValidator

- Tạo thêm một lớp trong cùng package, đặt tên `JwtTokenValidator`.
- Vào **src -> java -> in.mahesh.tasks -> taskSecurityConfig -> JwtTokenValidator** và đặt code dưới đây vào:

```java
package in.mahesh.tasks.taskSecurityConfig;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;
import javax.crypto.SecretKey;
import java.io.IOException;
import java.util.List;

public class JwtTokenValidator extends OncePerRequestFilter {

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        String jwt = request.getHeader(JwtConstant.JWT_HEADER);
        System.out.println("JWT Token in JwtTokenValidator: " + jwt);
        if (jwt != null && jwt.startsWith("Bearer ")) {
            jwt = jwt.substring(7);
            
            System.out.println("JWT Token in JwtTokenValidator: " + jwt);
            try {
                SecretKey key = Keys.hmacShaKeyFor(JwtConstant.SECRET_KEY.getBytes());
                @SuppressWarnings("deprecation")
                Claims claims = Jwts.parser().setSigningKey(key).build().parseClaimsJws(jwt).getBody();
                System.out.print(claims);

                String email = String.valueOf(claims.get("email"));
                System.out.print(email);
                String authorities = String.valueOf(claims.get("authorities"));
                List<GrantedAuthority> auth = AuthorityUtils.commaSeparatedStringToAuthorityList(authorities);
                Authentication authentication = new UsernamePasswordAuthenticationToken(email, null, auth);
                SecurityContextHolder.getContext().setAuthentication(authentication);

            } catch (Exception e) {
                throw new BadCredentialsException("Invalid token", e);
            }
        }
        filterChain.doFilter(request, response);
    }
}
```

#### Bước 9: Tạo JwtConstant

- Tạo thêm một lớp trong cùng package, đặt tên `JwtConstant`.
- Vào **src -> java -> in.mahesh.tasks -> taskSecurityConfig -> JwtConstant** và đặt code dưới đây vào:

```java
package in.mahesh.tasks.taskSecurityConfig;

public class JwtConstant {
    public static final String SECRET_KEY = "wpembytrwcvnryxksdbqwjebruyGHyudqgwveytrtrCSnwifoesarjbwe";
    public static final String JWT_HEADER = "Authorization";
}
```

*Ghi chú của người dịch: khóa bí mật được viết cứng trong mã nguồn; ai đọc được code (hoặc bài viết này) đều có thể tự ký token hợp lệ. Với ứng dụng thật, đọc khóa từ biến môi trường hoặc secret manager.*

#### Bước 10: Tạo AuthController

- Tạo package mới tên `controller`, trong đó tạo một lớp tên `AuthController`.
- Vào **src -> java -> in.mahesh.tasks -> controller -> AuthController** và đặt code dưới đây vào:

```java
package in.mahesh.tasks.controller;

import com.netflix.hystrix.contrib.javanica.annotation.HystrixCommand;
import in.mahesh.tasks.exception.UserException;
import in.mahesh.tasks.repository.UserRepository;
import in.mahesh.tasks.request.LoginRequest;
import in.mahesh.tasks.response.AuthResponse;
import in.mahesh.tasks.service.CustomerServiceImplementation;
import in.mahesh.tasks.service.UserService;
import in.mahesh.tasks.taskSecurityConfig.JwtProvider;
import in.mahesh.tasks.usermodel.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
public class AuthController {

    @Autowired
    private UserRepository userRepository;
    @Autowired
    private PasswordEncoder passwordEncoder;
   
    @Autowired
    private CustomerServiceImplementation customUserDetails;
    
    @Autowired
    private UserService userService;

    @HystrixCommand(fallbackMethod = "createUserFallback")
    @PostMapping("/signup")
    public ResponseEntity<AuthResponse> createUserHandler(@RequestBody User user) throws UserException {
        String email = user.getEmail();
        String password = user.getPassword();
        String fullName = user.getFullName();
        String mobile = user.getMobile();
        String role = user.getRole();

        User isEmailExist = userRepository.findByEmail(email);
        if (isEmailExist != null) {
            throw new UserException("Email Is Already Used With Another Account");

        }
        User createdUser = new User();
        createdUser.setEmail(email);
        createdUser.setFullName(fullName);
        createdUser.setMobile(mobile);
        createdUser.setRole(role);
        createdUser.setPassword(passwordEncoder.encode(password));
        
        User savedUser = userRepository.save(createdUser);
          userRepository.save(savedUser);
        Authentication authentication = new UsernamePasswordAuthenticationToken(email,password);
        SecurityContextHolder.getContext().setAuthentication(authentication);
        String token = JwtProvider.generateToken(authentication);

        AuthResponse authResponse = new AuthResponse();
        authResponse.setJwt(token);
        authResponse.setMessage("Register Success");
        authResponse.setStatus(true);
        return new ResponseEntity<AuthResponse>(authResponse, HttpStatus.OK);

    }
    public ResponseEntity<AuthResponse> createUserFallback(User user, Throwable throwable) {
        // Handle the fallback logic here, You can return a default response or log the error
        AuthResponse authResponse = new AuthResponse();
        authResponse.setMessage("User registration failed due to a temporary issue.");
        authResponse.setStatus(false);
        return new ResponseEntity<>(authResponse, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    @HystrixCommand(fallbackMethod = "signinFallback")
    @PostMapping("/signin")
    public ResponseEntity<AuthResponse> signin(@RequestBody LoginRequest loginRequest) {
        String username = loginRequest.getemail();
        String password = loginRequest.getPassword();

        System.out.println(username+"-------"+password);

        Authentication authentication = authenticate(username,password);
        SecurityContextHolder.getContext().setAuthentication(authentication);

        String token = JwtProvider.generateToken(authentication);
        AuthResponse authResponse = new AuthResponse();

        authResponse.setMessage("Login success");
        authResponse.setJwt(token);
        authResponse.setStatus(true);

        return new ResponseEntity<>(authResponse,HttpStatus.OK);
    }
    public ResponseEntity<AuthResponse> signinFallback(LoginRequest loginRequest, Throwable throwable) {
        // Handle the fallback logic here, You can return a default response or log the error
        AuthResponse authResponse = new AuthResponse();
        authResponse.setMessage("Login failed due to a temporary issue.");
        authResponse.setStatus(false);
        return new ResponseEntity<>(authResponse, HttpStatus.INTERNAL_SERVER_ERROR);
    }
    
    private Authentication authenticate(String username, String password) {

        System.out.println(username+"---++----"+password);

        UserDetails userDetails = customUserDetails.loadUserByUsername(username);

        System.out.println("Sig in in user details"+ userDetails);

        if(userDetails == null) {
            System.out.println("Sign in details - null" + userDetails);

            throw new BadCredentialsException("Invalid username and password");
        }
        if(!passwordEncoder.matches(password,userDetails.getPassword())) {
            System.out.println("Sign in userDetails - password mismatch"+userDetails);

            throw new BadCredentialsException("Invalid password");

        }
        return new UsernamePasswordAuthenticationToken(userDetails,null,userDetails.getAuthorities());
    }
}
```

*Ghi chú của người dịch:*

- ***Lỗ hổng bảo mật:** `/auth/signup` lấy `role` thẳng từ body request, nên bất kỳ ai cũng có thể tự đăng ký với `"role": "ROLE_ADMIN"` và có quyền tạo công việc. Vai trò phải do server gán (ví dụ luôn là ROLE_USER), không lấy từ client.*
- *Token sinh lúc đăng ký được tạo từ `new UsernamePasswordAuthenticationToken(email, password)` không có quyền nào, nên JWT không chứa vai trò. `userRepository.save(savedUser)` gọi lần thứ hai là thừa.*
- *Phương thức fallback của `@HystrixCommand` sẽ "nuốt" cả lỗi nghiệp vụ (ví dụ email đã tồn tại, sai mật khẩu) và trả 500 với thông báo "temporary issue", che mất nguyên nhân thật.*

#### Bước 11. Tạo UserController

- Tạo thêm một lớp trong cùng package, đặt tên `UserController`.
- Vào **src -> java -> in.mahesh.tasks -> controller -> UserController** và đặt code dưới đây vào:

```java
package in.mahesh.tasks.controller;

import com.netflix.hystrix.contrib.javanica.annotation.HystrixCommand;
import in.mahesh.tasks.exception.UserException;
import in.mahesh.tasks.response.ApiResponse;
import in.mahesh.tasks.service.UserService;
import in.mahesh.tasks.usermodel.User;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
public class UserController {

    @Autowired
    private UserService userService;
    
    public UserController(UserService userService) {
        this.userService = userService;
    }

    @HystrixCommand(fallbackMethod = "fallbackForGetUserProfile")
    @GetMapping("/profile")
    public ResponseEntity<User> getUserProfile(@RequestHeader("Authorization") String jwt) throws UserException {
        
        User user = userService.findUserProfileByJwt(jwt);
        user.setPassword(null);
        System.out.print(user);
        return new ResponseEntity<>(user, HttpStatus.OK);
    }

    public ResponseEntity<User> fallbackForGetUserProfile(String jwt, Throwable throwable) {
        // Handle the fallback logic here, For example, you can return a default user or a custom error message
        return new ResponseEntity<>(new User(), HttpStatus.INTERNAL_SERVER_ERROR);
    }

    @HystrixCommand(fallbackMethod = "fallbackForFindUserById")
    @GetMapping("/api/users/{userId}")
    public ResponseEntity<User> findUserById(
            @PathVariable String userId,
            @RequestHeader("Authorization") String jwt) throws UserException {

        User user = userService.findUserById(userId);
        user.setPassword(null);

        return new ResponseEntity<>(user, HttpStatus.ACCEPTED);
    }

    public ResponseEntity<User> fallbackForFindUserById(String userId, String jwt, Throwable throwable) {
        // Handle the fallback logic here, For example, you can return a default user or a custom error message
        return new ResponseEntity<>(new User(), HttpStatus.INTERNAL_SERVER_ERROR);
    }

    @HystrixCommand(fallbackMethod = "fallbackForFindAllUsers")
    @GetMapping("/api/users")
    public ResponseEntity<List<User>> findAllUsers(

            @RequestHeader("Authorization") String jwt)  {

        List<User> users = userService.findAllUsers();

        return new ResponseEntity<>(users, HttpStatus.ACCEPTED);
    }
    public ResponseEntity<List<User>> fallbackForFindAllUsers(String jwt, Throwable throwable) {
        // Handle the fallback logic here, For example, you can return an empty list or a custom error message
        return new ResponseEntity<>(List.of(), HttpStatus.INTERNAL_SERVER_ERROR);
    }

    @GetMapping()
    public ResponseEntity<?> getUsers(@RequestHeader("Authorization") String jwt) {
        try {
            List<User> users = userService.getAllUser();
            System.out.print(users);
            return new ResponseEntity<>(users, HttpStatus.OK);
        } catch (Exception e) {
            // Log the exception or handle it based on your application's requirements
            return new ResponseEntity<>("Error retrieving users", HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}
```

*Ghi chú của người dịch: lớp đã có `@RequestMapping("/api/users")`, nên `@GetMapping("/api/users/{userId}")` thực ra ánh xạ tới `/api/users/api/users/{userId}`, và `@GetMapping("/api/users")` ánh xạ tới `/api/users/api/users`; các đường dẫn trong bảng endpoint bên dưới (`/api/users/{UserId}`) sẽ không khớp. Hai phương thức này nên dùng `@GetMapping("/{userId}")` và bỏ hẳn phương thức trùng với `getUsers()`.*

#### Bước 12. Tạo HomeController

- Tạo thêm một lớp trong cùng package, đặt tên `HomeController`.
- Vào **src -> java -> in.mahesh.tasks -> controller > HomeController** và đặt code dưới đây vào:

```java
package in.mahesh.tasks.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import in.mahesh.tasks.response.ApiResponse;

@RestController
public class HomeController {
    
    @GetMapping
    public ResponseEntity<ApiResponse> homeController(){
        ApiResponse res=new ApiResponse("Welcome To Task Management Microservice Project",true);
        return new ResponseEntity<ApiResponse>(res,HttpStatus.ACCEPTED);
    }

    @GetMapping("/users")
    public ResponseEntity<ApiResponse> userHomeController(){
        ApiResponse res=new ApiResponse("Welcome To Task Management User Service",true);
        return new ResponseEntity<ApiResponse>(res,HttpStatus.ACCEPTED);
    }
}
```

#### Bước 13. Tạo LoginRequest

- Tạo package mới tên `request`, trong đó tạo một lớp tên `LoginRequest`.
- Vào **src -> java -> in.mahesh.tasks -> request -> LoginRequest** và đặt code dưới đây vào:

```java
package in.mahesh.tasks.request;

import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import org.springframework.data.mongodb.core.mapping.Document;

@AllArgsConstructor
@NoArgsConstructor
@Document
public class LoginRequest {

    private String email;
    private String password;

    public String getemail() {
        return email;
    }

    public void setUsername(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public void setemail(String username) {
        // TODO Auto-generated method stub
        this.setUsername(username);
        
    }
}
```

*Ghi chú của người dịch: `@Document` là thừa vì `LoginRequest` chỉ là dữ liệu request, không lưu vào MongoDB.*

#### Bước 14. Tạo AuthResponse

- Tạo package mới tên `response`, trong đó tạo một lớp tên `AuthResponse`.
- Vào **src -> java -> in.mahesh.tasks -> response -> AuthResponse** và đặt code dưới đây vào:

```java
package in.mahesh.tasks.response;

import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
public class AuthResponse {
    private String jwt;
    private String message;
    private Boolean status;

    public String getJwt() {
        return jwt;
    }

    public void setJwt(String jwt) {
        this.jwt = jwt;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public Boolean getStatus() {
        return status;
    }

    public void setStatus(Boolean status) {
        this.status = status;
    }
}
```

#### Bước 15. Tạo ApiResponse

- Trong package `response`, tạo một lớp tên `ApiResponse`.
- Vào **src -> java -> in.mahesh.tasks -> response -> ApiResponse** và đặt code dưới đây vào:

```java
package in.mahesh.tasks.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
public class ApiResponse {
    private String message;
    private boolean status;
    public ApiResponse(String string, boolean b) {
        // TODO Auto-generated constructor stub
    }
    public String getMessage() {
        return message;
    }
    public void setMessage(String message) {
        this.message = message;
    }
    public boolean isStatus() {
        return status;
    }
    public void setStatus(boolean status) {
        this.status = status;
    }
}
```

*Ghi chú của người dịch: constructor `ApiResponse(String string, boolean b)` bỏ qua cả hai tham số, nên `HomeController` luôn trả về `{"message": null, "status": false}` thay vì câu chào. Cần gán `this.message = string; this.status = b;`.*

#### Bước 16. UserException

- Tạo package mới tên `exception`, trong đó tạo một lớp tên `UserException`.
- Vào **src -> java -> in.mahesh.tasks -> exception -> UserException** và đặt code dưới đây vào:

```java
package in.mahesh.tasks.exception;

public class UserException extends Exception {
    
    public UserException(String message) {
        super(message);
    }
}
```

#### Bước 17. Lớp main

Mở lớp main và bật Hystrix bằng annotation `@EnableHystrix`.

```java
package in.mahesh.tasks;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.netflix.hystrix.EnableHystrix;

@SpringBootApplication
@EnableHystrix
public class TaskUserServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(TaskUserServiceApplication.class, args);
    }
}
```

#### Bước 18. Chạy ứng dụng

Sau khi hoàn thành microservice TaskUserService, chạy ứng dụng; khi chạy thành công, nó trông như hình dưới.

![TaskUserService Application runs](https://media.geeksforgeeks.org/wp-content/uploads/20240220211512/taskuserrun-compressed.jpg)

**Các endpoint của microservice TaskUserService:**

| Tên endpoint | Phương thức | Endpoint |
|---|---|---|
| Sign Up | POST | `http://localhost:8081/auth/signUp` |
| Sign In | POST | `http://localhost:8081/auth/signin` |
| Get Profile | GET | `http://localhost:8081/api/users/profile` |
| Get Profile by Id | GET | `http://localhost:8081/api/users/{UserId}` |
| Get All Users | GET | `http://localhost:8081/users` |

*Ghi chú của người dịch: mapping trong code là `/auth/signup` (chữ thường); đường dẫn trong Spring MVC phân biệt hoa thường nên `/auth/signUp` sẽ trả 404. `/users` thuộc `HomeController` và chỉ trả câu chào; danh sách người dùng nằm ở `GET /api/users`.*

**SignUp:**

![TaskUserSignup](https://media.geeksforgeeks.org/wp-content/uploads/20240220211110/taskusersignup.png)

**Token đăng nhập:**

![TaskUserSignToken](https://media.geeksforgeeks.org/wp-content/uploads/20240220211141/taskusersigntoken.png)

**Thông tin đăng nhập:**

![TaskUserSignin](https://media.geeksforgeeks.org/wp-content/uploads/20240220211219/taskusersignin.png)

**Profile:**

![TaskUserProfile](https://media.geeksforgeeks.org/wp-content/uploads/20240220211721/taskuserprofile-compressed.jpg)

**Mọi profile:**

![TaskUserAllUsers](https://media.geeksforgeeks.org/wp-content/uploads/20240220211814/taskuserallusers-compressed.jpg)

### Microservice TaskService

Trong microservice này, ta xây dựng chức năng tạo, sửa công việc và giao công việc cho người dùng; thêm một điều nữa là chỉ admin mới được tạo công việc, người dùng thường không tạo được.

#### Thiết lập project

Tạo project Spring bằng Spring STS IDE; khi tạo, thêm các dependency sau:

- Spring Web
- Netflix Eureka client
- OpenFeign
- Spring Data cho MongoDB
- Spring Actuator
- Spring Dev Tools
- Zipkin Server
- Lombok

Sau khi tạo project với các dependency trên, cấu trúc file như hình dưới.

**Cấu trúc file:**

![TaskServiceFileStructure](https://media.geeksforgeeks.org/wp-content/uploads/20240218145507/taskservicefilestructure.png)

Mở file `application.properties` và đặt code dưới đây vào để cấu hình cơ sở dữ liệu và gán cổng cho project.

```properties
server.port=8082
spring.data.mongodb.uri=mongodb://localhost:27017/userData
spring.application.name= TASK-SERVICE
#eureka server configuration
eureka.instance.prefer-ip-address=true
eureka.client.fetch-registry=true
eureka.client.register-with-eureka=true
eureka.client.service-url.defaultZone = http://localhost:8085/eureka
#Zipkin server configuration
spring.zipkin.base-url=http://localhost:9411
spring.sleuth.sampler.probability=1.0
```

Bây giờ project và các dependency đã sẵn sàng, hãy bắt đầu xây dựng microservice TaskService từng bước.

*Ghi chú của người dịch: bài không đưa lớp main của TaskService. Vì service này dùng Feign client (Bước 7), lớp main phải có `@EnableFeignClients` (như lớp main của TaskSubmissionService ở Bước 12 phần sau), nếu không sẽ không có bean `UserService`.*

#### Bước 1. Tạo lớp Task

- Tạo package trong `in.mahesh.tasks` tên `taskModel`. Trong `taskModel`, tạo lớp tên `Task`.
- Vào **src -> java -> in.mahesh.tasks -> taskModel -> Task** và đặt code dưới đây vào:

```java
package in.mahesh.tasks.taskModel;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import com.fasterxml.jackson.annotation.JsonFormat;
import in.mahesh.tasks.enums.TaskStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Document(collection="Tasks")
@AllArgsConstructor
@NoArgsConstructor
public class Task {
    
    @Id
    private String id;
    private String title;
    private String description;
    private String imageUrl;
    private String assignedUserId;
    
    @JsonFormat(shape = JsonFormat.Shape.STRING)
    private TaskStatus status;

    private LocalDateTime deadline;
    private LocalDateTime createAt;

    private List<String> tags = new ArrayList<>();

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public String getAssignedUserId() {
        return assignedUserId;
    }

    public void setAssignedUserId(String assignedUserId) {
        this.assignedUserId = assignedUserId;
    }

    public LocalDateTime getDeadline() {
        return deadline;
    }

    public void setDeadline(LocalDateTime deadline) {
        this.deadline = deadline;
    }

    public LocalDateTime getCreateAt() {
        return createAt;
    }

    public void setCreateAt(LocalDateTime createAt) {
        this.createAt = createAt;
    }

    public List<String> getTags() {
        return tags;
    }

    public void setTags(List<String> tags) {
        this.tags = tags;
    }

    public TaskStatus getStatus() {
        return status;
    }

    public void setStatus(TaskStatus status) {
        this.status = status;
    }
}
```

#### Bước 2. Tạo lớp UserDTO

- Trong `taskModel`, tạo thêm một lớp tên `UserDTO`.
- Vào **src -> java -> in.mahesh.tasks -> taskModel -> UserDTO** và đặt code dưới đây vào:

```java
package in.mahesh.tasks.taskModel;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserDTO {

    private String id;
    private String fullName;
    private String email;
    private String password;
    private String role;
    private String mobile;
    
    public String getId() {
        return id;
    }
    public void setId(String id) {
        this.id = id;
    }
    public String getFullName() {
        return fullName;
    }
    public void setFullName(String fullName) {
        this.fullName = fullName;
    }
    public String getEmail() {
        return email;
    }
    public void setEmail(String email) {
        this.email = email;
    }
    public String getPassword() {
        return password;
    }
    public void setPassword(String password) {
        this.password = password;
    }
    public String getRole() {
        return role;
    }
    public void setRole(String role) {
        this.role = role;
    }
    public String getMobile() {
        return mobile;
    }
    public void setMobile(String mobile) {
        this.mobile = mobile;
    }
}
```

#### Bước 3. Tạo TaskStatus

- Tạo package trong `in.mahesh.tasks` tên `enums`. Trong `enums`, tạo enum tên `TaskStatus`.
- Vào **src -> java -> in.mahesh.tasks -> enums -> TaskStatus** và đặt code dưới đây vào:

```java
package in.mahesh.tasks.enums;

import com.fasterxml.jackson.annotation.JsonFormat;

@JsonFormat(shape = JsonFormat.Shape.STRING)
public enum TaskStatus {
     PENDING("PENDING"),
        ASSIGNED("ASSIGNED"),
        DONE("DONE");

    private final String name;

    TaskStatus (String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }
}
```

#### Bước 4. Tạo TaskRepository

- Tạo package trong `in.mahesh.tasks` tên `repository`. Trong `repository`, tạo interface tên `TaskRepository`.
- Vào **src -> java -> in.mahesh.tasks -> repository -> TaskRepository** và đặt code dưới đây vào:

```java
package in.mahesh.tasks.repository;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;
import in.mahesh.tasks.taskModel.Task;
import java.util.List;
import java.util.Optional;

@Repository

public interface TaskRepository extends MongoRepository<Task,String> {

    public List<Task> findByassignedUserId(String userId);

    public void deleteById(String id);

     public Task getTaskById(String id);
}
```

#### Bước 5. Tạo TaskService

- Tạo package trong `in.mahesh.tasks` tên `service`. Trong `service`, tạo interface tên `TaskService`.
- Vào **src -> java -> in.mahesh.tasks -> service -> TaskService** và đặt code dưới đây vào:

```java
package in.mahesh.tasks.service;

import java.util.List;

import in.mahesh.tasks.enums.TaskStatus;
import in.mahesh.tasks.taskModel.Task;

public interface TaskService {
    Task create(Task task, String requestRole) throws Exception;
    
    Task getTaskById(String id) throws Exception;
    
    List<Task> getAllTasks(TaskStatus taskStatus, String sortByDeadline, String sortByCreatedAt);
    
    Task updateTask(String id, Task updatedTask, String userId) throws Exception;
    
    void deleteTask(String id) throws Exception;
    
    Task assignedToUser(String userId, String id) throws Exception;
    
    List<Task> assignedUsersTask(String userId, TaskStatus taskStatus, String sortByDeadline, String sortByCreatedAt);
    
    Task completeTask(String taskId) throws Exception;
}
```

#### Bước 6. Tạo TaskServiceImplementation

- Trong `service`, tạo lớp tên `TaskServiceImplementation`.
- Vào **src -> java -> in.mahesh.tasks -> service -> TaskServiceImplementation** và đặt code dưới đây vào:

```java
package in.mahesh.tasks.service;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Autowired;
import in.mahesh.tasks.enums.TaskStatus;
import in.mahesh.tasks.repository.TaskRepository;
import in.mahesh.tasks.taskModel.Task;
import org.springframework.stereotype.Service;

@Service
public class TaskServiceImplementation implements TaskService {
    
    @Autowired
    private TaskRepository taskRepository;
     public TaskServiceImplementation(TaskRepository taskRepository) {
            this.taskRepository = taskRepository;
        }

    @Override
    public Task create(Task task, String requestRole) throws Exception {
        if (!requestRole.equals("ROLE_ADMIN")) {
            throw new Exception("Only admin can create tasks");
        }

        task.setStatus(TaskStatus.PENDING);
        task.setCreateAt(LocalDateTime.now());

        return taskRepository.save(task);
    }

    @Override
    public Task getTaskById(String id) {
        return taskRepository.findById(id).orElse(null); // Return null if task is not found
    }

    public List<Task> getAllTasks(TaskStatus taskStatus) {
        List<Task> allTasks = taskRepository.findAll();

        List<Task> fliteredTasks = allTasks.stream().filter(
                task -> taskStatus == null || task.getStatus().name().equalsIgnoreCase(taskStatus.toString())

        ).collect(Collectors.toList());
        // TODO Auto-generated method stub
        return fliteredTasks;
    }

    @Override
    public Task updateTask(String id, Task updatedTask, String userId) throws Exception {
        Task existingTasks = getTaskById(id);
        if(updatedTask.getTitle() != null) {
            existingTasks.setTitle(updatedTask.getTitle());
        }
        if(updatedTask.getImageUrl() != null) {
            existingTasks.setImageUrl(updatedTask.getImageUrl());
        }
        if (updatedTask.getDescription() != null) {
            existingTasks.setDescription(updatedTask.getDescription());
        }
        
          if (updatedTask.getStatus() != null) {
          existingTasks.setStatus(updatedTask.getStatus()); }
         
        if (updatedTask.getDeadline() != null) {
            existingTasks.setDeadline(updatedTask.getDeadline());
        }
        return taskRepository.save(existingTasks);
    }

    @Override
    public void deleteTask(String id) throws Exception {
        getTaskById(id);
        taskRepository.deleteById(id);
    }

    @Override
    public Task assignedToUser(String userId, String taskId) throws Exception {
        Task task = getTaskById(taskId);
        task.setAssignedUserId(userId);
        task.setStatus(TaskStatus.DONE);

        return taskRepository.save(task);
    }

    public List<Task> assignedUsersTask(String userId, TaskStatus taskStatus) {
        List<Task> allTasks = taskRepository.findByassignedUserId(userId);

        return allTasks.stream()
                .filter(task -> taskStatus == null || task.getStatus() == taskStatus)
                .collect(Collectors.toList());
    }

    @Override
    public Task completeTask(String taskId) throws Exception {
        Task task = getTaskById(taskId);
        task.setStatus(TaskStatus.DONE);

        // TODO Auto-generated method stub
        return taskRepository.save(task);
    }

    @Override
    public List<Task> getAllTasks(TaskStatus taskStatus, String sortByDeadline, String sortByCreatedAt) {
        // TODO Auto-generated method stub
        return null;
    }

     public List<Task> assignedUsersTask(String userId,TaskStatus status, String sortByDeadline, String sortByCreatedAt) {
            List<Task> allTasks = taskRepository.findByassignedUserId(userId);

            List<Task> filteredTasks = allTasks.stream().filter(task -> status == null || task.getStatus().name().equalsIgnoreCase(status.toString()))

                    .collect(Collectors.toList());

            if (sortByDeadline != null && !sortByDeadline.isEmpty()) {
                filteredTasks.sort(Comparator.comparing(Task::getDeadline));
            } else if (sortByCreatedAt != null && !sortByCreatedAt.isEmpty()) {
               // filteredTasks.sort(Comparator.comparing(Task::getCreatedAt));
            }
            return filteredTasks;
        }
}
```

*Ghi chú của người dịch:*

- *`getAllTasks(TaskStatus, String, String)`, phương thức mà controller thật sự gọi, chỉ `return null;` nên `GET /api/tasks` luôn trả body rỗng. Phần lọc thật nằm ở overload `getAllTasks(TaskStatus)` nhưng không ai gọi tới.*
- *`assignedToUser` đặt trạng thái `DONE` thay vì `ASSIGNED` ngay khi giao việc.*
- *`getTaskById` trả `null` khi không tìm thấy, nên `updateTask`, `assignedToUser` và `completeTask` sẽ ném `NullPointerException` với id không tồn tại; `deleteTask` cũng không báo lỗi.*
- *Chỉ `create` kiểm tra vai trò ADMIN; sửa, giao, xóa và hoàn thành công việc thì ai cũng gọi được, kể cả không có token (xóa và hoàn thành không đọc header `Authorization`).*

#### Bước 7. Tạo UserService

- Trong `service`, tạo interface tên `UserService`.
- Vào **src -> java -> in.mahesh.tasks -> service -> UserService** và đặt code dưới đây vào:

```java
package in.mahesh.tasks.service;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;

import in.mahesh.tasks.taskModel.UserDTO;

//connect with taskUserService microService
@FeignClient(name = "user-SERVICE",url = "http://localhost:8081")
public interface UserService { 

    @GetMapping("/api/users/profile")
    public UserDTO getUserProfileHandler(@RequestHeader("Authorization") String jwt);
}
```

*Ghi chú của người dịch: vì có `url`, Feign gọi thẳng `localhost:8081` chứ không qua Eureka/LoadBalancer, nên Eureka không được dùng cho lời gọi này (xem ghi chú ở bài [OpenFeign](../13-spring-cloud/13-08-openfeign.md)).*

#### Bước 8. Tạo HomeController

- Tạo package trong `in.mahesh.tasks` tên `controller`. Trong `controller`, tạo lớp tên `HomeController`.
- Vào **src -> java -> in.mahesh.tasks -> controller -> HomeController** và đặt code dưới đây vào:

```java
package in.mahesh.tasks.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import in.mahesh.tasks.service.UserService;

@RestController
public class HomeController {

    @GetMapping("/tasks")
    public ResponseEntity<String> HomeController() {
        
        return new ResponseEntity<>("Welcome to task Service", HttpStatus.OK);
    }
}
```

#### Bước 9. Tạo TaskController

- Trong `controller`, tạo lớp tên `TaskController`.
- Vào **src -> java -> in.mahesh.tasks -> controller -> TaskController** và đặt code dưới đây vào:

```java
package in.mahesh.tasks.controller;

import in.mahesh.tasks.enums.TaskStatus;
import in.mahesh.tasks.service.TaskService;
import in.mahesh.tasks.service.UserService;
import in.mahesh.tasks.taskModel.Task;
import in.mahesh.tasks.taskModel.UserDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tasks")
public class TaskController {

      private TaskService taskService;
        private UserService userService;

        @Autowired
        public TaskController(TaskService taskService, UserService userService) {
            this.taskService = taskService;
            this.userService=userService;
        }

    // create Task API

    @PostMapping
    public ResponseEntity<Task> createTask(@RequestBody Task task, @RequestHeader("Authorization") String jwt)
            throws Exception {
        
         if(jwt==null){
                throw new Exception("jwt required...");
            }
        UserDTO user = userService.getUserProfileHandler(jwt);
        Task createdTask = taskService.create(task, user.getRole());

        return new ResponseEntity<>(createdTask, HttpStatus.CREATED);

    }

    @GetMapping("/{id}")
    public ResponseEntity<Task> getTaskById(@PathVariable String id, @RequestHeader("Authorization") String jwt)
            throws Exception {
         if(jwt==null){
                throw new Exception("jwt required...");
            }
        
        //UserDTO user = userService.getUserProfile(jwt);
        Task task = taskService.getTaskById(id);

        //return new ResponseEntity<>(task, HttpStatus.OK);
        return task != null ? new ResponseEntity<>(task, HttpStatus.OK) : new ResponseEntity<>(HttpStatus.NOT_FOUND);

    }

     @GetMapping("/user")
        public ResponseEntity< List<Task> > getAssignedUsersTask(
                @RequestHeader("Authorization") String jwt,
                @RequestParam(required = false) TaskStatus status,
                @RequestParam(required = false) String sortByDeadline,
                @RequestParam(required = false) String sortByCreatedAt) throws Exception {
            UserDTO user=userService.getUserProfileHandler(jwt);
            List<Task> tasks = taskService.assignedUsersTask(user.getId(),status, sortByDeadline, sortByCreatedAt);
            return new ResponseEntity<>(tasks, HttpStatus.OK);
        }
    /*
     * Test with Posman with Post Method http://localhost:8082/api/tasks requestBody
     * and gobal config with JWT { "title":"New Website Creation using springBoot",
     * "image":"https://www.image.com/dhdbhjf.png",
     * "description":"Do it this Website as soon as possible ",
     * "deadline":"2024-02-29T12:34:38.9056991 " } reponse { "id":
     * "65b913d02071402a82b2f9b8", "title": "New Website Creation using springBoot",
     * "description": "Do it this Website as soon as possible ", "imageUrl": null,
     * "assignedUserId": 0, "status": "PENDING", "deadline":
     * "2024-02-29T12:34:38.9056991", "createAt": "2024-01-30T20:50:48.2276611" }
     */

     @GetMapping
        public ResponseEntity<List<Task>> getAllTasks(
                @RequestHeader("Authorization") String jwt,
                @RequestParam(required = false) TaskStatus status,
                @RequestParam(required = false) String sortByDeadline,
                @RequestParam(required = false) String sortByCreatedAt
        ) throws Exception {
            if(jwt==null){
                throw new Exception("jwt required...");
            }
            List<Task> tasks = taskService.getAllTasks(status, sortByDeadline, sortByCreatedAt);
            return new ResponseEntity<>(tasks, HttpStatus.OK);
        }
     
        @PutMapping("/{id}/user/{userId}/assigned")
        public ResponseEntity<Task> assignedTaskToUser(
                @PathVariable String id,
                @PathVariable String userId,
                @RequestHeader("Authorization") String jwt
        ) throws Exception {
            UserDTO user=userService.getUserProfileHandler(jwt);
            Task task = taskService.assignedToUser(userId,id);
            return new ResponseEntity<>(task, HttpStatus.OK);
        }

        @PutMapping("/{id}")
        public ResponseEntity<Task> updateTask(
                @PathVariable String id,
                @RequestBody Task req,
                @RequestHeader("Authorization") String jwt
        ) throws Exception {
            if(jwt==null){
                throw new Exception("jwt required...");
            }
            UserDTO user=userService.getUserProfileHandler(jwt);
            Task task = taskService.updateTask(id, req, user.getId());
            return task != null ? new ResponseEntity<>(task, HttpStatus.OK) : new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }

        @DeleteMapping("/{id}")
        public ResponseEntity<Void> deleteTask(@PathVariable String id) {
            try {
                taskService.deleteTask(id);
            } catch (Exception e) {
                // TODO Auto-generated catch block
                e.printStackTrace();
            }
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        }

        @PutMapping("/{id}/complete")
        public ResponseEntity<Task> completeTask(@PathVariable String id) throws Exception {
            Task task = taskService.completeTask(id);
            return new ResponseEntity<>(task, HttpStatus.NO_CONTENT);
        }
}
```

*Ghi chú của người dịch: `completeTask` trả `HttpStatus.NO_CONTENT` (204) kèm body; với 204 body bị bỏ đi, nên client (và Feign client ở TaskSubmissionService) không nhận được đối tượng `Task`.*

#### Bước 10. Chạy ứng dụng

Sau khi hoàn thành project, chạy ứng dụng như một project Spring; khi chạy thành công, project chạy ở cổng 8082. Xem hình dưới để hiểu rõ hơn.

![TaskService Application Runs](https://media.geeksforgeeks.org/wp-content/uploads/20240220212118/taskservicerun-compressed-(1).jpg)

**Các endpoint của microservice TaskService:**

| Phương thức | Endpoint |
|---|---|
| POST | `http://localhost:8082/api/tasks` |
| GET | `http://localhost:8082/api/tasks/{id}` |
| GET | `http://localhost:8082/api/tasks/user` |
| PUT | `http://localhost:8082/api/tasks/{id}` |
| GET | `http://localhost:8082/` |
| PUT | `http://localhost:8082/api/tasks/{id}/user/{userId}/assigned` |
| PUT | `http://localhost:8082/api/tasks/{id}/complete` |
| DELETE | `http://localhost:8082/api/tasks/{id}` |

*Ghi chú của người dịch: không có mapping cho `GET /`; `HomeController` của service này ánh xạ tới `/tasks`. Bảng cũng thiếu `GET /api/tasks` (lấy mọi công việc).*

Xem các hình dưới:

**Tạo công việc:**

![CreateTask](https://media.geeksforgeeks.org/wp-content/uploads/20240222114107/createtask-compressed.jpg)

**Lấy công việc theo TaskId:**

![GetTaskId](https://media.geeksforgeeks.org/wp-content/uploads/20240222114308/gettaskid-compressed.jpg)

**Lấy mọi công việc:**

![GetAllTasks](https://media.geeksforgeeks.org/wp-content/uploads/20240222114448/getalltasks-compressed.jpg)

### Microservice TaskSubmissionService

Trong microservice này, ta xây dựng chức năng quản lý việc người dùng nộp bài cho công việc và các chức năng liên quan như kiểm tra và xử lý bài nộp.

#### Thiết lập project

Tạo project Spring bằng Spring STS IDE; khi tạo, thêm các dependency sau:

- Spring Web
- Spring Data cho MongoDB
- Spring Netflix Eureka client
- OpenFeign
- Spring Dev Tools
- Lombok
- Zipkin server

Sau khi tạo project với các dependency trên, cấu trúc file như hình dưới.

**Cấu trúc file:**

![TaskSubservice Project Structure](https://media.geeksforgeeks.org/wp-content/uploads/20240218150421/tasksubservicefilestructure.png)

Mở file `application.properties` và đặt code dưới đây vào để cấu hình cơ sở dữ liệu, gán cổng server và cấu hình Zipkin server cho project.

```properties
server.port=8083
spring.data.mongodb.uri=mongodb://localhost:27017/userSubmission
spring.application.name=TASK-SUBMISSION
logging.level.org.springframework=DEBUG
eureka.instance.prefer-ip-address=true
eureka.client.fetch-registry=true
eureka.client.register-with-eureka=true
eureka.client.service-url.defaultZone = http://localhost:8085/eureka
#Zipkin server configuration
spring.zipkin.base-url=http://localhost:9411
spring.sleuth.sampler.probability=1.0
```

Bây giờ project và các dependency đã sẵn sàng, hãy bắt đầu xây dựng microservice TaskSubmissionService từng bước.

#### Bước 1. Tạo TaskSubmission

- Tạo package trong `in.mahesh.tasks` tên `submissionModel` và tạo lớp `TaskSubmission` trong package đó.
- Vào **src > java > in.mahesh.tasks > submissionModel > TaskSubmission** và đặt code dưới đây vào:

```java
package in.mahesh.tasks.submissionModel;

import java.time.LocalDateTime;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

@Document(collection = "taskSubmission")
@AllArgsConstructor
@NoArgsConstructor
public class TaskSubmission {
    
    @Id
    private String id;
    
    private String taskId;
    
    private String githubLink;
    
    private String userId;
    
    private String status = "PENDING";
    
    private LocalDateTime submissionTime;

    public LocalDateTime getSubmissionTime() {
        return submissionTime;
    }

    public void setSubmissionTime(LocalDateTime submissionTime) {
        this.submissionTime = submissionTime;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getTaskId() {
        return taskId;
    }

    public void setTaskId(String taskId) {
        this.taskId = taskId;
    }

    public String getGithubLink() {
        return githubLink;
    }

    public void setGithubLink(String githubLink) {
        this.githubLink = githubLink;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
```

#### Bước 2. Tạo TaskDTO

- Trong cùng package, tạo thêm một lớp tên `TaskDTO`.
- Vào **src > java > in.mahesh.tasks > submissionModel > TaskDTO** và đặt code dưới đây vào:

```java
package in.mahesh.tasks.submissionModel;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
public class TaskDTO {
    
    private String id;
    private String title;
    private String description;
    private String image;
    //private String assignedUserId;
    private String status;
    private LocalDateTime deadline;
    private LocalDateTime createAt;
    //private List<String> tags = new ArrayList<>();
    public String getId() {
        return id;
    }
    public void setId(String id) {
        this.id = id;
    }
    public String getTitle() {
        return title;
    }
    public void setTitle(String title) {
        this.title = title;
    }
    public String getDescription() {
        return description;
    }
    public void setDescription(String description) {
        this.description = description;
    }
    public String getImage() {
        return image;
    }
    public void setImage(String image) {
        this.image = image;
    }
    public String getStatus() {
        return status;
    }
    public void setStatus(String status) {
        this.status = status;
    }
    public LocalDateTime getDeadline() {
        return deadline;
    }
    public void setDeadline(LocalDateTime deadline) {
        this.deadline = deadline;
    }
    public LocalDateTime getCreateAt() {
        return createAt;
    }
    public void setCreateAt(LocalDateTime createAt) {
        this.createAt = createAt;
    }    
}
```

#### Bước 3. Tạo UserDTO

- Trong cùng package, tạo thêm một lớp tên `UserDTO`.
- Vào **src -> java -> in.mahesh.tasks -> submissionModel -> UserDTO** và đặt code dưới đây vào:

```java
package in.mahesh.tasks.submissionModel;

import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
public class UserDTO {
    
     private String id;
        private String fullName;
        private String email;
        //private String password;
        private String role;
        private String mobile;
        public String getId() {
            return id;
        }
        public void setId(String id) {
            this.id = id;
        }
        public String getFullName() {
            return fullName;
        }
        public void setFullName(String fullName) {
            this.fullName = fullName;
        }
        public String getEmail() {
            return email;
        }
        public void setEmail(String email) {
            this.email = email;
        }
        public String getRole() {
            return role;
        }
        public void setRole(String role) {
            this.role = role;
        }
        public String getMobile() {
            return mobile;
        }
        public void setMobile(String mobile) {
            this.mobile = mobile;
        }        
}
```

#### Bước 4. Tạo TaskStatus

- Trong cùng package, tạo một enum tên `TaskStatus`.
- Vào **src -> java -> in.mahesh.tasks -> submissionModel -> TaskStatus** và đặt code dưới đây vào:

```java
package in.mahesh.tasks.submissionModel;

public enum TaskStatus {
    PENDING("PENDING"),
    ASSIGNED("ASSIGNED"),
    DONE("DONE");
    
    TaskStatus(String done) {
    }
}
```

#### Bước 5. Tạo SubRepository

- Tạo package trong `in.mahesh.tasks` tên `repository` và tạo interface `SubRepository` trong package đó.
- Vào **src > java > in.mahesh.tasks > repository > SubRepository** và đặt code dưới đây vào:

```java
package in.mahesh.tasks.repository;

import java.util.List;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;
import in.mahesh.tasks.submissionModel.TaskSubmission;

@Repository
public interface SubRepository extends MongoRepository<TaskSubmission,String>{
    //List<TaskSubmission> findByTaskId(String taskId);
}
```

#### Bước 6. Tạo SubmissionService

- Tạo package `service` và tạo trong đó một interface tên `SubmissionService`.
- Vào **src > java > in.mahesh.tasks > service > SubmissionService** và đặt code dưới đây vào:

```java
package in.mahesh.tasks.service;

import java.util.List;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;
import in.mahesh.tasks.submissionModel.TaskSubmission;

@Component
public interface SubmissionService {
    
      TaskSubmission submitTask(String taskId, String githubLink, String userId,String jwt) throws Exception;
      
      TaskSubmission getTaskSubmissionById(String submissionId) throws Exception;
      
     List<TaskSubmission> getAllTaskSubmissions(); 
      
      List<TaskSubmission> getTaskSubmissionByTaskId(String taskId) ;
      
      TaskSubmission acceptDeclineSubmission(String id, String status) throws Exception;
}
```

*Ghi chú của người dịch: bài gốc nhảy từ Bước 6 sang Bước 8; lớp cài đặt `SubmissionService` (có lẽ là Bước 7) bị thiếu. `@Component` đặt trên một interface không tạo ra bean nào, nên `SubController` không inject được `SubmissionService` và ứng dụng không khởi động được. Bạn phải tự viết một lớp `@Service` cài đặt interface này (dùng `SubRepository`, và khi nộp bài thì gọi `TaskService.getTaskById` để kiểm tra công việc tồn tại).*

#### Bước 8. Tạo TaskService

- Trong cùng package, tạo thêm một interface tên `TaskService`.
- Vào **src > java > in.mahesh.tasks > service > TaskService** và đặt code dưới đây vào:

```java
package in.mahesh.tasks.service;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import in.mahesh.tasks.submissionModel.TaskDTO;

@FeignClient(name = "TASK-SERVICE",url = "http://localhost:8082")
public interface TaskService {

    @GetMapping("/api/tasks/{id}")
    TaskDTO getTaskById(@PathVariable String id, @RequestHeader("Authorization") String jwt) throws Exception;

    @PutMapping("/api/tasks/{id}/complete")
    TaskDTO completeTask(@PathVariable
                         String id);
}
```

#### Bước 9. Tạo UserService

- Trong cùng package, tạo thêm một interface tên `UserService`.
- Vào **src > java > in.mahesh.tasks > service > UserService** và đặt code dưới đây vào:

```java
package in.mahesh.tasks.service;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import in.mahesh.tasks.submissionModel.UserDTO;

//connect with taskUserService microService
@FeignClient(name = "USER-SERVICE",url = "http://localhost:8081")
public interface UserService {

    @GetMapping("/api/users/profile")
    public UserDTO getUserProfileHandler(@RequestHeader("Authorization") String jwt);
}
```

#### Bước 10. Tạo HomeController

- Tạo package trong `in.mahesh.tasks` tên `controller` và tạo lớp `HomeController` trong package đó.
- Vào **src > java > in.mahesh.tasks > controller > HomeController** và đặt code dưới đây vào:

```java
package in.mahesh.tasks.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HomeController {
    
    @GetMapping("/submissions")
    public ResponseEntity<String> homeController() {
        return new ResponseEntity<>("Welcome to Task Submission Service",HttpStatus.OK);
    }
}
```

#### Bước 11. Tạo SubController

- Trong cùng package, tạo thêm một lớp tên `SubController`.
- Vào **src > java > in.mahesh.tasks > controller > SubController** và đặt code dưới đây vào:

```java
package in.mahesh.tasks.controller;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import in.mahesh.tasks.service.SubmissionService;
import in.mahesh.tasks.service.TaskService;
import in.mahesh.tasks.service.UserService;
import in.mahesh.tasks.submissionModel.TaskSubmission;
import in.mahesh.tasks.submissionModel.UserDTO;
import jakarta.inject.Qualifier;

@RestController
@RequestMapping("/api/submissions")
public class SubController {

    @Autowired
    private TaskService taskService;

    @Autowired
    private SubmissionService submissionService;

    @Autowired
    private UserService userService;

    public ResponseEntity<TaskSubmission> submitTask(@RequestParam String task_id,
                                                     @RequestParam String github_link, @RequestHeader("Authorization") String jwt) throws Exception {
        try {
            UserDTO user = userService.getUserProfileHandler(jwt);
            TaskSubmission sub = submissionService.submitTask(task_id, github_link, user.getId(), jwt);

            return new ResponseEntity<>(sub, HttpStatus.CREATED);
        } catch (Exception e) {
            e.printStackTrace();
            throw e; // Re-throwing the exception to propagate it up
        }
    }

    @GetMapping("/{submissionId}")
    public ResponseEntity<TaskSubmission> getTaskSubmissionById(@PathVariable String id) throws Exception {
        try {
            TaskSubmission sub = submissionService.getTaskSubmissionById(id);
            return new ResponseEntity<>(sub, HttpStatus.OK);
        } catch (Exception e) {
            e.printStackTrace();
            throw e; // Re-throwing the exception to propagate it up
        }
    }

    @GetMapping()
    public ResponseEntity<List<TaskSubmission>> getAllTaskSubmissions() throws Exception {
        try {
            List<TaskSubmission> sub = submissionService.getAllTaskSubmissions();
            return new ResponseEntity<>(sub, HttpStatus.CREATED);
        } catch (Exception e) {
            e.printStackTrace();
            throw e; // Re-throwing the exception to propagate it up
        }
    }

    @GetMapping("/task/{taskId}")
    public ResponseEntity<List<TaskSubmission>> getTaskSubmissionsByTaskId(@PathVariable String taskId) {
        try {
            List<TaskSubmission> submissions = submissionService.getTaskSubmissionByTaskId(taskId);
            return new ResponseEntity<>(submissions, HttpStatus.OK);
        } catch (Exception e) {
            e.printStackTrace();
            throw e; // Re-throwing the exception to propagate it up
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<TaskSubmission>
    acceptOrDeclineTaskSubmission(

            @PathVariable String id,

            @RequestParam("status") String status) throws Exception {
        try {
            TaskSubmission submission = submissionService.acceptDeclineSubmission(id, status);

            if (submission.getStatus().equals("COMPLETE")) {
                taskService.completeTask(submission.getTaskId());
            }

            return new ResponseEntity<>(submission, HttpStatus.OK);
        } catch (Exception e) {
            e.printStackTrace();
            throw e; // Re-throwing the exception to propagate it
        }
    }
}
```

*Ghi chú của người dịch:*

- *`submitTask` không có `@PostMapping`, nên **không có endpoint nộp bài**: chức năng chính của service này không gọi được. Cần thêm `@PostMapping`.*
- *`getTaskSubmissionById` khai báo `@PathVariable String id` trong khi đường dẫn là `{submissionId}` → lỗi "Missing URI template variable 'id'". Cần `@PathVariable("submissionId") String id` hoặc đổi tên biến.*
- *`getAllTaskSubmissions` trả `201 CREATED` cho một thao tác đọc; nên là `200 OK`.*
- *`import jakarta.inject.Qualifier;` thừa và có thể không có trên classpath (gây lỗi biên dịch); nên xóa.*

#### Bước 12. Lớp main

Mở lớp main và bật Feign client bằng annotation `@EnableFeignClients`.

```java
package in.mahesh.tasks;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableFeignClients
public class TaskSubmissionServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(TaskSubmissionServiceApplication.class, args);
    }
}
```

#### Bước 13. Chạy ứng dụng

Sau khi hoàn thành project, chạy ứng dụng như một Spring Boot app; khi chạy thành công, nó mở cổng 8083. Xem hình dưới để hiểu rõ hơn.

![TaskSubmission Application Runs](https://media.geeksforgeeks.org/wp-content/uploads/20240220212243/tasksubmissionrun-compressed.jpg)

**Các endpoint của microservice TaskSubmissionService:**

| Phương thức | Endpoint |
|---|---|
| GET | `http://localhost:8083/submissions` |
| GET | `http://localhost:8083/api/submissions/{submissionId}` |
| GET | `http://localhost:8083/api/submissions` |
| GET | `http://localhost:8083/api/submissions/task/{taskId}` |
| PUT | `http://localhost:8083/api/submissions/{id}` |

### Microservice EurekaServerConfiguration

Trong microservice này, ta xây dựng Eureka server để thiết lập việc giao tiếp giữa các microservice: các discovery client đăng ký với server và giao tiếp với nhau một cách động.

#### Thiết lập project

Tạo project Spring bằng Spring STS IDE; khi tạo, thêm các dependency sau:

- Spring Web
- Spring Netflix Eureka Server
- Spring Boot Actuator
- Spring Dev Tools
- Zipkin Server

Sau khi tạo project với các dependency trên, cấu trúc file của project như hình dưới.

**Cấu trúc file:**

![EurekaServer Project Structure](https://media.geeksforgeeks.org/wp-content/uploads/20240218151541/eurekaserverfilestructure.png)

Mở file `application.properties` và đặt nội dung dưới đây vào.

```properties
server.port=8085
eureka.instance.hostname=localhost
eureka.client.register-with-eureka=false
eureka.client.fetch-registry=false
eureka.client.service-url.defaultZone =http://${eureka.instance.hostname}:${server.port}/eureka
#Zipkin server configuration
spring.zipkin.base-url=http://localhost:9411
spring.sleuth.sampler.probability=1.0
```

Mở lớp main và bật Eureka server bằng annotation `@EnableEurekaServer`.

```java
package in.mahesh.tasks;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.netflix.eureka.server.EnableEurekaServer;

@SpringBootApplication
@EnableEurekaServer
public class EurekaServerConfigurationApplication {

    public static void main(String[] args) {
        SpringApplication.run(EurekaServerConfigurationApplication.class, args);
    }
}
```

Sau khi hoàn thành project, chạy ứng dụng như một Spring Boot app; khi chạy thành công, nó chạy ở cổng 8085. Xem hình dưới để hiểu rõ hơn.

![EurekaServer Application Runs](https://media.geeksforgeeks.org/wp-content/uploads/20240220212500/eurekaserverrun-compressed.jpg)

### Microservice APIGateway

Trong microservice này, ta xây dựng API Gateway để định tuyến các request của client trong hệ thống.

#### Thiết lập project

Tạo project Spring bằng Spring STS IDE; khi tạo, thêm các dependency sau:

- Spring Web
- Spring Netflix Eureka client
- Spring Routing Gateway
- Spring Actuator
- Zipkin Server

*Ghi chú của người dịch: **không** thêm Spring Web vào project gateway. Spring Cloud Gateway (bản WebFlux) báo lỗi lúc khởi động nếu Spring MVC (`spring-boot-starter-web`) có trên classpath (xem bài [Spring Cloud Gateway](../13-spring-cloud/13-09-spring-cloud-gateway.md)).*

Sau khi tạo project xong, cấu trúc file như hình dưới:

![API Project Structure](https://media.geeksforgeeks.org/wp-content/uploads/20240218151828/ApiFilestructure.png)

Mở file `application.properties`, đổi tên thành `application.yml` và đặt nội dung dưới đây vào.

```yaml
server:
  port: 8090
spring:
  application:
    name: API-GATEWAY-SERVER
  zipkin:
    base-url: http://localhost:9411
  sleuth:
    sampler:
      probability: 1.0
  cloud:
    gateway:
      routes:
        - id: USER-SERVICE
          uri: lb://USER-SERVICE
          predicates:
            - Path=/auth/**, /users/**, /api/users/**, /
        - id: TASK-SERVICE
          uri: lb://TASK-SERVICE
          predicates:
            - Path=/api/tasks/**, /tasks/**
        - id: TASK-SUBMISSION
          uri: lb://TASK-SUBMISSION
          predicates:
            - Path=/api/submissions/**, /submissions
      default-filters:
        - DedupeResponseHeader=Access-Control-Allow-Credentials Access-Control-Allow-Origin
      globalcors:
        cors-configurations:
          '[/**]':
            allowedOrigins: "*"
            allowedMethods: "*"
            allowedHeaders: "*"     
eureka:
  instance:
    prefer-ip-address: true
  client:
    fetch-registry: true
    register-with-eureka: true
    service-url:
      defaultZone: http://localhost:8085/eureka
```

*Ghi chú của người dịch: `uri: lb://USER-SERVICE` nghĩa là gateway tra Eureka theo tên service (`spring.application.name` của từng service) và cân bằng tải qua Spring Cloud LoadBalancer. Từ Spring Cloud Gateway 4.3, tiền tố `spring.cloud.gateway.*` đổi thành `spring.cloud.gateway.server.webflux.*`.*

Project này không cần thay đổi gì thêm; cấu hình xong `application.yml` thì chạy project.

```java
package in.mahesh.tasks;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class ApiGateWayApplication {

    public static void main(String[] args) {
        SpringApplication.run(ApiGateWayApplication.class, args);
    }
}
```

Sau khi hoàn thành, chạy project như một Spring Boot application; khi chạy thành công, nó chạy ở cổng 8090. Xem hình dưới để hiểu rõ hơn.

![API Server Run](https://media.geeksforgeeks.org/wp-content/uploads/20240220212650/apiserverrun-compressed-(1).jpg)

Bây giờ mọi microservice đều được truy cập qua một cổng duy nhất là 8090, và request được định tuyến bằng load balancer trên API Gateway.

**Các endpoint cuối cùng của ứng dụng:**

| STT | Phương thức | Endpoint |
|---|---|---|
| 1 | POST | `http://localhost:8090/auth/signUp` |
| 2 | POST | `http://localhost:8090/auth/signin` |
| 3 | GET | `http://localhost:8090/api/users/profile` |
| 4 | GET | `http://localhost:8090/api/users/{UserId}` |
| 5 | GET | `http://localhost:8090/users` |
| 6 | POST | `http://localhost:8090/api/tasks` |
| 7 | GET | `http://localhost:8090/api/tasks/{id}` |
| 8 | GET | `http://localhost:8090/api/tasks/user` |
| 9 | PUT | `http://localhost:8090/api/tasks/{id}` |
| 10 | GET | `http://localhost:8082/api/tasks` |
| 11 | PUT | `http://localhost:8090/api/tasks/{id}/user/{userId}/assigned` |
| 12 | PUT | `http://localhost:8090/api/tasks/{id}/complete` |
| 13 | DELETE | `http://localhost:8090/api/tasks/{id}` |
| 14 | GET | `http://localhost:8090/submissions` |
| 15 | GET | `http://localhost:8090/api/submissions/{submissionId}` |
| 16 | GET | `http://localhost:8090/api/submissions` |
| 17 | GET | `http://localhost:8090/api/submissions/task/{taskId}` |
| 18 | PUT | `http://localhost:8090/api/submissions/{id}` |

*Ghi chú của người dịch: dòng 10 dùng cổng 8082 (gọi thẳng TaskService) thay vì 8090 như các dòng khác. Các vấn đề về `/auth/signUp` (dòng 1) và `/api/users/{UserId}` (dòng 4) đã nêu ở phần TaskUserService.*

Xem các hình dưới để hiểu rõ hơn cách các endpoint của hệ thống quản lý công việc hoạt động.

**Đặt token làm biến môi trường toàn cục (Global Environment Variables):**

![SETtoken-global](https://media.geeksforgeeks.org/wp-content/uploads/20240222113053/SETtoken-global.png)

**SignUp (admin):**

![API SignUp Admin](https://media.geeksforgeeks.org/wp-content/uploads/20240222111804/APIsignUpadmin.png)

**SignIn:**

![API SignIn Token](https://media.geeksforgeeks.org/wp-content/uploads/20240222111839/Apisignintoken.png)

**Response của SignIn:**

![API SignIn Response](https://media.geeksforgeeks.org/wp-content/uploads/20240222112126/APIsigninresponse.png)

**Profile:**

![API Profile](https://media.geeksforgeeks.org/wp-content/uploads/20240222112251/APIprofile-compressed.jpg)

**Lấy mọi người dùng:**

![API All Users](https://media.geeksforgeeks.org/wp-content/uploads/20240222112411/APIallusers-compressed.jpg)

**Tạo công việc:**

![API Create Task](https://media.geeksforgeeks.org/wp-content/uploads/20240222112507/Apicreatetask-compressed.jpg)

**Lấy mọi công việc:**

![API All Tasks2](https://media.geeksforgeeks.org/wp-content/uploads/20240222112648/APIalltasks2-compressed.jpg)

**Giao công việc:**

![API Assign Task](https://media.geeksforgeeks.org/wp-content/uploads/20240222112739/APIassigntask-compressed.jpg)

**Xóa công việc:**

![API Delete Task](https://media.geeksforgeeks.org/wp-content/uploads/20240222112810/APIdeltetask.png)

**API bài nộp:**

![API Submissions](https://media.geeksforgeeks.org/wp-content/uploads/20240222112846/APIsubmissions.png)

*Ghi chú của người dịch: hình "SignUp (admin)" ở trên minh họa đúng lỗ hổng đã nêu ở Bước 10: tài khoản admin được tạo bằng cách gửi vai trò trong body request đăng ký.*
