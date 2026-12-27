# Spring Security – Xác thực dựa trên role (Role-Based Authentication)

> Nguồn: https://www.geeksforgeeks.org/advance-java/spring-security-role-based-authentication/

Xác thực dựa trên role trong Spring Security là một cơ chế bảo mật giới hạn quyền truy cập vào tài nguyên của ứng dụng dựa trên role của người dùng, như `ADMIN` và `USER`. Sau khi xác thực thành công, Spring Security kiểm tra role được gán cho người dùng và cho phép hoặc từ chối truy cập vào các endpoint cụ thể. Cơ chế này giúp bảo vệ tài nguyên nhạy cảm và áp dụng các quy tắc phân quyền trong ứng dụng.

- Gán quyền truy cập khác nhau cho người dùng dựa trên role của họ.
- Ngăn người dùng không có quyền truy cập các API được bảo vệ.
- Hỗ trợ nhiều role thông qua các phương thức như `hasRole()` và `hasAnyRole()`.

### Triển khai xác thực dựa trên role từng bước

#### Bước 1: Tạo project

Sinh một project Spring Boot với các dependency sau:

- Spring Web
- Spring Data JPA
- Spring Security
- Lombok

#### Bước 2: Thêm dependency vào `pom.xml`

Đảm bảo đã thêm các dependency sau:

```xml
<dependencies>
    <!-- Spring Boot Starters -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-web</artifactId>
    </dependency>

    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-data-jpa</artifactId>
    </dependency>

    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-security</artifactId>
    </dependency>

    <!-- DevTools for hot reload -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-devtools</artifactId>
        <scope>runtime</scope>
        <optional>true</optional>
    </dependency>

    <!-- Lombok -->
    <dependency>
        <groupId>org.projectlombok</groupId>
        <artifactId>lombok</artifactId>
        <optional>true</optional>
    </dependency>

    <!-- Testing -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-test</artifactId>
        <scope>test</scope>
    </dependency>
</dependencies>
```

#### Bước 3: Tạo controller

Tạo một REST controller chứa các endpoint cho các loại người dùng khác nhau. Controller này định nghĩa các API sẽ được bảo vệ bằng phân quyền dựa trên role.

- `/api/getApi` → chỉ `ADMIN` được truy cập
- `/api/getAll` → `ADMIN` và `USER` được truy cập
- `/public/api/` → ai cũng truy cập được

```java
package org.technous.batchPrac3.controller;

import jdk.jfr.Description;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;
import org.technous.batchPrac3.dto.BookDTO;
import org.technous.batchPrac3.model.Book;
import org.technous.batchPrac3.service.BookService;

import java.util.List;

@RestController
@RequestMapping("/api")
public class BookController {

    @Autowired
    private BookService bookService;

    @Autowired
    private RestTemplate restTemplate;

    @GetMapping("/book/get")
    public String getAll(){
        return "get all employee";
    }

    @GetMapping("/getAll")
    public String getOne(){
        return "Get only one Employee ";
    }

    @GetMapping("/getApi")
    public String getAip(){
       return restTemplate.getForObject("https://dummyjson.com/products/1",String.class);
    }

    @PostMapping("/saveBook")
    public ResponseEntity<BookDTO> saveBook(@RequestBody BookDTO bookDTO){
        BookDTO mybookDTO = bookService.createBook(bookDTO);
        return new ResponseEntity<>(mybookDTO, HttpStatus.OK);
    }
}
```

*Ghi chú của người dịch: controller này phụ thuộc vào `BookService`, `BookDTO`, `Book` mà bài không cung cấp, và cần một bean `RestTemplate` nhưng không có lớp cấu hình nào khai báo bean đó; ứng dụng sẽ không khởi động được ("No qualifying bean of type RestTemplate"). Cần thêm `@Bean public RestTemplate restTemplate() { return new RestTemplate(); }` vào `MyConfig`, hoặc bỏ các phần liên quan nếu chỉ muốn thử phân quyền. Dòng `import jdk.jfr.Description;` thừa. Spring Data JPA cũng cần cấu hình một `DataSource`, mà `pom.xml` lại không có driver cơ sở dữ liệu nào. Cũng không có endpoint nào dưới `/public/api/`.*

#### Bước 4: Cấu hình Spring Security

Tạo một lớp cấu hình và định nghĩa các quy tắc bảo mật bằng `SecurityFilterChain`.

- Tắt CSRF (cho các API dùng để thử nghiệm/demo).
- Bảo vệ các endpoint bằng `hasRole()` và `hasAnyRole()`.

```java
package org.technous.batchPrac3.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.client.RestTemplate;

@Configuration
public class MyConfig {
    
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .cors(cors -> cors.disable())
                .authorizeHttpRequests(req -> req
                        
                        .requestMatchers("/api/getApi").hasRole("ADMIN").anyRequest().authenticated()
                       ).httpBasic(Customizer.withDefaults());
        return http.build();
    }

    @Bean
    public UserDetailsService userDetailsService() {
        UserDetails user = User.builder()
                .username("user")
                .password(passwordEncoder().encode("user123"))
                .roles("USER")
                .build();
        UserDetails admin = User.builder()
                .username("admin")
                .password(passwordEncoder().encode("admin123"))
                .roles("ADMIN")
                .build();
        return new InMemoryUserDetailsManager(user,admin);
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
```

Bây giờ, bạn cần tạo một lớp cấu hình. Ở đây bạn cấu hình nhiều request matcher và cấu hình role; trong đó có phương thức `hasAnyRole("USER","ADMIN")`, đây là cách ta định nghĩa nhiều role. Sau đó bạn cũng định nghĩa quyền truy cập cho mọi người dùng công khai mà không cần role nào. Cấu hình như sau:

```java
 @Bean
 public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .cors(cors -> cors.disable())
                .authorizeHttpRequests(req -> req
                        .requestMatchers("/public/api/*").permitAll()
                        .requestMatchers("/api/getApi").hasRole("ADMIN").anyRequest().authenticated()
                        .requestMatchers("api/getAll").hasAnyRole("ADMIN","USER").anyRequest().authenticated()
                       ).httpBasic(Customizer.withDefaults());
        return http.build();
    }
```

*Ghi chú của người dịch: cấu hình thứ hai không chạy được. Gọi `.requestMatchers(...)` sau `.anyRequest()` khiến Spring Security 6 ném `IllegalStateException` ("Can't configure requestMatchers after anyRequest") khi khởi động; `anyRequest()` chỉ được gọi một lần và phải ở cuối. Đường dẫn `"api/getAll"` cũng thiếu dấu `/` ở đầu. Cách viết đúng:*

```java
.authorizeHttpRequests(req -> req
        .requestMatchers("/public/api/**").permitAll()
        .requestMatchers("/api/getApi").hasRole("ADMIN")
        .requestMatchers("/api/getAll").hasAnyRole("ADMIN", "USER")
        .anyRequest().authenticated())
```

#### Bước 5: Chạy và kiểm tra API

Nếu không có role hoặc thông tin đăng nhập, bạn không thể truy cập tài nguyên nào.

![2](https://media.geeksforgeeks.org/wp-content/uploads/20240215153038/2.png)

Bây giờ, admin và user có thể truy cập API này.

![3](https://media.geeksforgeeks.org/wp-content/uploads/20240215153230/3.png)
