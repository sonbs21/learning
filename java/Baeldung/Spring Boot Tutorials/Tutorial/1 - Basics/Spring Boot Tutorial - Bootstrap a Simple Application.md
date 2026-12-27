# Hướng dẫn Spring Boot – Khởi tạo một ứng dụng đơn giản

> Nguồn: [Spring Boot Tutorial – Bootstrap a Simple Application](https://www.baeldung.com/spring-boot-start) (Baeldung, cập nhật 11/11/2025)

## 1. Tổng quan

Spring Boot là một phần mở rộng **có quan điểm riêng (opinionated)** của nền tảng Spring, tập trung vào nguyên tắc **convention over configuration** (ưu tiên quy ước hơn cấu hình) — rất hữu ích để bắt đầu với ít công sức nhất và tạo ra các ứng dụng độc lập (standalone), sẵn sàng cho môi trường production.

Bài hướng dẫn này là điểm khởi đầu với Boot — nói cách khác, là cách bắt đầu đơn giản với một ứng dụng web cơ bản.

Chúng ta sẽ đi qua một số cấu hình cốt lõi, phần front-end, thao tác dữ liệu nhanh và xử lý ngoại lệ.

**Đọc thêm:**
- *How to Change the Default Port in Spring Boot* — cách đổi cổng mặc định trong ứng dụng Spring Boot.
- *Intro to Spring Boot Starters* — tổng quan nhanh về các Spring Boot Starter phổ biến nhất, kèm ví dụ dùng trong dự án thực tế.

## 2. Thiết lập (Setup)

Đầu tiên, hãy dùng [Spring Initializr](https://start.spring.io/) để sinh khung cho dự án.

Dự án được sinh ra dựa trên Boot parent:

```xml
<parent>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-parent</artifactId>
    <version>3.5.4</version>
    <relativePath />
</parent>
```

Các dependency ban đầu khá đơn giản:

```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-web</artifactId>
    <version>3.5.4</version>
</dependency>
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-data-jpa</artifactId>
    <version>3.5.4</version>
</dependency>
<dependency>
    <groupId>com.h2database</groupId>
    <artifactId>h2</artifactId>
</dependency>
```

## 3. Cấu hình ứng dụng

Tiếp theo, ta cấu hình một main class đơn giản cho ứng dụng:

```java
@SpringBootApplication
public class Application {
    public static void main(String[] args) {
        SpringApplication.run(Application.class, args);
    }
}
```

Lưu ý cách ta dùng `@SpringBootApplication` làm class cấu hình chính của ứng dụng. Bên dưới, annotation này **tương đương với `@Configuration`, `@EnableAutoConfiguration` và `@ComponentScan` gộp lại**.

Cuối cùng, ta định nghĩa một file `application.properties` đơn giản, hiện tại chỉ có một property:

```properties
server.port=8081
```

`server.port` đổi cổng server từ mặc định `8080` sang `8081`; tất nhiên còn rất nhiều [Spring Boot properties](https://docs.spring.io/spring-boot/appendix/application-properties/index.html) khác.

## 4. View MVC đơn giản

Giờ hãy thêm một front-end đơn giản bằng Thymeleaf.

Trước tiên, cần thêm dependency `spring-boot-starter-thymeleaf` vào `pom.xml`:

```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-thymeleaf</artifactId>
    <version>3.5.4</version>
</dependency>
```

Việc này bật Thymeleaf mặc định. Không cần cấu hình thêm.

Giờ ta có thể cấu hình nó trong `application.properties`:

```properties
spring.thymeleaf.cache=false
spring.thymeleaf.enabled=true
spring.thymeleaf.prefix=classpath:/templates/
spring.thymeleaf.suffix=.html

spring.application.name=Bootstrap Spring Boot
```

Tiếp theo, ta định nghĩa một controller đơn giản và một trang chủ cơ bản với lời chào:

```java
@Controller
public class SimpleController {
    @Value("${spring.application.name}")
    String appName;

    @RequestMapping("/")
    public String homePage(Model model) {
        model.addAttribute("appName", appName);
        return "home";
    }
}
```

Cuối cùng, đây là file `home.html`:

```html
<html>
<head><title>Home Page</title></head>
<body>
<h1>Hello !</h1>
<p>Welcome to <span th:text="${appName}">Our App</span></p>
</body>
</html>
```

Để ý cách ta dùng một property đã định nghĩa trong file properties rồi inject nó vào để hiển thị trên trang chủ.

## 5. Bảo mật (Security)

Tiếp theo, hãy thêm bảo mật cho ứng dụng bằng cách khai báo security starter:

```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-security</artifactId>
    <version>3.5.4</version>
</dependency>
```

Đến đây, ta có thể nhận ra một khuôn mẫu: **hầu hết các thư viện Spring đều được import dễ dàng vào dự án bằng các Boot starter đơn giản.**

Khi dependency `spring-boot-starter-security` có mặt trên classpath, **mọi endpoint đều được bảo vệ mặc định**, dùng `httpBasic` hoặc `formLogin` tùy theo chiến lược content negotiation của Spring Security.

Vì vậy, nếu có starter này trên classpath, ta thường nên tự định nghĩa cấu hình Security riêng:

```java
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .authorizeHttpRequests(expressionInterceptUrlRegistry ->
                expressionInterceptUrlRegistry
                    .anyRequest()
                    .permitAll())
            .csrf(AbstractHttpConfigurer::disable);
        return http.build();
    }
}
```

Trong ví dụ này, ta cho phép truy cập không giới hạn tới mọi endpoint.

Tất nhiên, Spring Security là một chủ đề rộng, không thể gói gọn trong vài dòng cấu hình. Vì vậy, rất nên tìm hiểu sâu hơn về chủ đề này.

## 6. Lưu trữ dữ liệu đơn giản (Persistence)

Hãy bắt đầu bằng việc định nghĩa data model — một entity `Book` đơn giản:

```java
@Entity
public class Book {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private long id;

    @Column(nullable = false, unique = true)
    private String title;

    @Column(nullable = false)
    private String author;
}
```

và repository của nó, tận dụng Spring Data:

```java
public interface BookRepository extends CrudRepository<Book, Long> {
    List<Book> findByTitle(String title);
}
```

Cuối cùng, tất nhiên ta cần cấu hình tầng persistence mới này:

```java
@EnableJpaRepositories("com.baeldung.persistence.repo")
@EntityScan("com.baeldung.persistence.model")
@SpringBootApplication
public class Application {
    ...
}
```

Lưu ý ta đang dùng:

- `@EnableJpaRepositories` để quét package chỉ định tìm các repository
- `@EntityScan` để nhận diện các JPA entity

Để đơn giản, ta dùng cơ sở dữ liệu H2 in-memory. Nhờ vậy khi chạy dự án sẽ không phụ thuộc vào bất kỳ thành phần bên ngoài nào.

Khi đã thêm dependency H2, **Spring Boot tự động phát hiện nó và thiết lập persistence mà không cần cấu hình thêm**, ngoài các property cho data source:

```properties
spring.datasource.driver-class-name=org.h2.Driver
spring.datasource.url=jdbc:h2:mem:bootapp;DB_CLOSE_DELAY=-1
spring.datasource.username=sa
spring.datasource.password=
```

Tất nhiên, giống như security, persistence là chủ đề rộng hơn nhiều so với phần cơ bản ở đây và chắc chắn nên tìm hiểu thêm.

## 7. Tầng Web và Controller

Tiếp theo, hãy xem tầng web. Ta bắt đầu bằng việc tạo một controller đơn giản — `BookController`.

Ta sẽ hiện thực các thao tác CRUD cơ bản, expose resource `Book` kèm một vài validation đơn giản:

```java
@RestController
@RequestMapping("/api/books")
public class BookController {

    @Autowired
    private BookRepository bookRepository;

    @GetMapping
    public Iterable findAll() {
        return bookRepository.findAll();
    }

    @GetMapping("/title/{bookTitle}")
    public List findByTitle(@PathVariable String bookTitle) {
        return bookRepository.findByTitle(bookTitle);
    }

    @GetMapping("/{id}")
    public Book findOne(@PathVariable Long id) {
        return bookRepository.findById(id)
          .orElseThrow(BookNotFoundException::new);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Book create(@RequestBody Book book) {
        return bookRepository.save(book);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        bookRepository.findById(id)
          .orElseThrow(BookNotFoundException::new);
        bookRepository.deleteById(id);
    }

    @PutMapping("/{id}")
    public Book updateBook(@RequestBody Book book, @PathVariable Long id) {
        if (book.getId() != id) {
          throw new BookIdMismatchException();
        }
        bookRepository.findById(id)
          .orElseThrow(BookNotFoundException::new);
        return bookRepository.save(book);
    }
}
```

Vì phần này của ứng dụng là một API, ta dùng annotation `@RestController` — **tương đương `@Controller` cộng với `@ResponseBody`** — để mỗi method chuyển (marshal) resource trả về thẳng vào HTTP response.

Lưu ý rằng ở đây ta expose trực tiếp entity `Book` làm resource bên ngoài. Điều đó ổn với ứng dụng đơn giản này, nhưng trong ứng dụng thực tế, ta thường sẽ muốn [tách biệt hai khái niệm này](https://www.baeldung.com/entity-to-and-from-dto-for-a-java-spring-application) (entity và DTO).

## 8. Xử lý lỗi (Error Handling)

Giờ phần lõi của ứng dụng đã sẵn sàng, hãy tập trung vào một cơ chế **xử lý lỗi tập trung** đơn giản dùng `@ControllerAdvice`:

```java
@ControllerAdvice
public class RestExceptionHandler extends ResponseEntityExceptionHandler {

    @ExceptionHandler({ BookNotFoundException.class })
    protected ResponseEntity<Object> handleNotFound(
      Exception ex, WebRequest request) {
        return handleExceptionInternal(ex, "Book not found",
          new HttpHeaders(), HttpStatus.NOT_FOUND, request);
    }

    @ExceptionHandler({ BookIdMismatchException.class,
      ConstraintViolationException.class,
      DataIntegrityViolationException.class })
    public ResponseEntity<Object> handleBadRequest(
      Exception ex, WebRequest request) {
        return handleExceptionInternal(ex, ex.getLocalizedMessage(),
          new HttpHeaders(), HttpStatus.BAD_REQUEST, request);
    }
}
```

Ngoài các exception chuẩn đang xử lý ở đây, ta còn dùng một exception tùy chỉnh — `BookNotFoundException`:

```java
public class BookNotFoundException extends RuntimeException {

    public BookNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
    // ...
}
```

Điều này cho ta thấy những gì có thể làm được với cơ chế xử lý ngoại lệ toàn cục này. Để xem bản hiện thực đầy đủ, hãy đọc [bài hướng dẫn chuyên sâu](https://www.baeldung.com/exception-handling-for-rest-with-spring).

Lưu ý rằng Spring Boot cũng cung cấp sẵn mapping `/error` mặc định. Ta có thể tùy chỉnh view của nó bằng cách tạo một file `error.html` đơn giản:

```html
<html lang="en">
<head><title>Error Occurred</title></head>
<body>
    <h1>Error Occurred!</h1>
    <b>[<span th:text="${status}">status</span>]
        <span th:text="${error}">error</span>
    </b>
    <p th:text="${message}">message</p>
</body>
</html>
```

Giống hầu hết các khía cạnh khác trong Boot, ta có thể điều khiển nó bằng một property đơn giản:

```properties
server.error.path=/error2
```

## 9. Kiểm thử (Testing)

Cuối cùng, hãy kiểm thử Books API mới.

Ta có thể dùng [`@SpringBootTest`](https://www.baeldung.com/spring-boot-testing) để nạp application context và xác minh rằng không có lỗi khi chạy ứng dụng:

```java
@ExtendWith(SpringExtension.class)
@SpringBootTest
public class SpringContextTest {

    @Test
    public void contextLoads() {
    }
}
```

Tiếp theo, hãy thêm một JUnit test kiểm tra các lời gọi tới API vừa viết, dùng [REST Assured](https://www.baeldung.com/rest-assured-tutorial).

Đầu tiên, thêm dependency `rest-assured`:

```xml
<dependency>
    <groupId>io.rest-assured</groupId>
    <artifactId>rest-assured</artifactId>
    <version>5.5.5</version>
    <scope>test</scope>
</dependency>
```

Và giờ ta có thể thêm test:

```java
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class SpringBootBootstrapLiveTest {

    @LocalServerPort
    private int port;
    private String API_ROOT;

    @BeforeEach
    public void setUp() {
        API_ROOT = "http://localhost:" + port + "/api/books";
        RestAssured.port = port;
    }

    private Book createRandomBook() {
        final Book book = new Book();
        book.setTitle(randomAlphabetic(10));
        book.setAuthor(randomAlphabetic(15));
        return book;
    }

    private String createBookAsUri(Book book) {
        final Response response = RestAssured.given()
          .contentType(MediaType.APPLICATION_JSON_VALUE)
          .body(book)
          .post(API_ROOT);
        return API_ROOT + "/" + response.jsonPath().get("id");
    }
}
```

Đầu tiên, ta thử tìm sách bằng nhiều cách khác nhau:

```java
@Test
public void whenGetAllBooks_thenOK() {
    Response response = RestAssured.get(API_ROOT);

    assertEquals(HttpStatus.OK.value(), response.getStatusCode());
}

@Test
public void whenGetBooksByTitle_thenOK() {
    Book book = createRandomBook();
    createBookAsUri(book);
    Response response = RestAssured.get(
      API_ROOT + "/title/" + book.getTitle());

    assertEquals(HttpStatus.OK.value(), response.getStatusCode());
    assertTrue(response.as(List.class)
      .size() > 0);
}

@Test
public void whenGetCreatedBookById_thenOK() {
    Book book = createRandomBook();
    String location = createBookAsUri(book);
    Response response = RestAssured.get(location);

    assertEquals(HttpStatus.OK.value(), response.getStatusCode());
    assertEquals(book.getTitle(), response.jsonPath()
      .get("title"));
}

@Test
public void whenGetNotExistBookById_thenNotFound() {
    Response response = RestAssured.get(API_ROOT + "/" + randomNumeric(4));

    assertEquals(HttpStatus.NOT_FOUND.value(), response.getStatusCode());
}
```

Tiếp theo, ta kiểm thử việc tạo sách mới:

```java
@Test
public void whenCreateNewBook_thenCreated() {
    Book book = createRandomBook();
    Response response = RestAssured.given()
      .contentType(MediaType.APPLICATION_JSON_VALUE)
      .body(book)
      .post(API_ROOT);

    assertEquals(HttpStatus.CREATED.value(), response.getStatusCode());
}

@Test
public void whenInvalidBook_thenError() {
    Book book = createRandomBook();
    book.setAuthor(null);
    Response response = RestAssured.given()
      .contentType(MediaType.APPLICATION_JSON_VALUE)
      .body(book)
      .post(API_ROOT);

    assertEquals(HttpStatus.BAD_REQUEST.value(), response.getStatusCode());
}
```

Sau đó, ta cập nhật một cuốn sách đã có:

```java
@Test
public void whenUpdateCreatedBook_thenUpdated() {
    Book book = createRandomBook();
    String location = createBookAsUri(book);
    book.setId(Long.parseLong(location.split("api/books/")[1]));
    book.setAuthor("newAuthor");
    Response response = RestAssured.given()
      .contentType(MediaType.APPLICATION_JSON_VALUE)
      .body(book)
      .put(location);

    assertEquals(HttpStatus.OK.value(), response.getStatusCode());

    response = RestAssured.get(location);

    assertEquals(HttpStatus.OK.value(), response.getStatusCode());
    assertEquals("newAuthor", response.jsonPath()
      .get("author"));
}
```

Và ta có thể xóa một cuốn sách:

```java
@Test
public void whenDeleteCreatedBook_thenOk() {
    Book book = createRandomBook();
    String location = createBookAsUri(book);
    Response response = RestAssured.delete(location);

    assertEquals(HttpStatus.OK.value(), response.getStatusCode());

    response = RestAssured.get(location);
    assertEquals(HttpStatus.NOT_FOUND.value(), response.getStatusCode());
}
```

## 10. Kết luận

Đây là phần giới thiệu nhanh nhưng toàn diện về Spring Boot.

Tất nhiên, ta mới chỉ chạm tới bề mặt. Framework này còn nhiều thứ hơn những gì một bài giới thiệu có thể bao quát.

Đó chính là lý do Baeldung có rất nhiều bài viết về Boot trên trang.

Mã nguồn của bài viết có trên GitHub.
