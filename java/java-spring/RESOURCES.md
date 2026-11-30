# Spring Boot Resources

## Knowledge

- [Spring Boot Reference — Auto-configuration](https://docs.spring.io/spring-boot/reference/using/auto-configuration.html)
  Nguồn chính thức. Use for: auto-configuration "lùi lại" (back off), `--debug`, exclude.
- [Spring Boot Reference — Creating Your Own Auto-configuration](https://docs.spring.io/spring-boot/reference/features/developing-auto-configuration.html)
  Cơ chế thật bên dưới: `AutoConfiguration.imports`, `@Conditional*`, thứ tự nạp. Use for: mọi câu hỏi "Boot quyết định thế nào".
- [Spring Boot Reference — Using @SpringBootApplication](https://docs.spring.io/spring-boot/reference/using/using-the-springbootapplication-annotation.html)
  Annotation này gồm những gì. Use for: câu hỏi phỏng vấn về `@SpringBootApplication`.
- [Spring Framework Reference — The IoC Container](https://docs.spring.io/spring-framework/reference/core/beans.html)
  Bản chất ApplicationContext, bean definition, lifecycle. Use for: bean, scope, BeanPostProcessor.
- [Spring Framework Reference — Bean Scopes](https://docs.spring.io/spring-framework/reference/core/beans/factory-scopes.html)
  Singleton/prototype/web scopes; prototype không gọi destroy callback. Use for: bài 4.
- [Spring Framework Reference — @Primary](https://docs.spring.io/spring-framework/reference/core/beans/annotation-config/autowired-primary.html) / [@Qualifier](https://docs.spring.io/spring-framework/reference/core/beans/annotation-config/autowired-qualifiers.html)
  Use for: chọn bean khi có nhiều ứng viên.
- [Spring Framework Reference — @Bean and @Configuration](https://docs.spring.io/spring-framework/reference/core/beans/java/basic-concepts.html)
  Use for: tạo bean cho class thư viện.
- [Spring Boot Reference — Externalized Configuration](https://docs.spring.io/spring-boot/reference/features/external-config.html)
  Thứ tự nguồn cấu hình, profile, `@ConfigurationProperties`. Use for: bài 5.
- [Spring MVC — Annotated Controllers](https://docs.spring.io/spring-framework/reference/web/webmvc/mvc-controller/ann.html) và [Spring Guide: Building a RESTful Web Service](https://spring.io/guides/gs/rest-service)
  Use for: REST API.
- [MDN — HTTP request methods](https://developer.mozilla.org/en-US/docs/Web/HTTP/Reference/Methods) và [HTTP status codes](https://developer.mozilla.org/en-US/docs/Web/HTTP/Status)
  Nguồn chuẩn về HTTP (mỗi method ghi rõ Safe/Idempotent). Use for: bài 9–12.
- [Spring Guide — Building REST services with Spring](https://spring.io/guides/tutorials/rest)
  API nhân viên/đơn hàng hoàn chỉnh, cấu trúc giống Mốc 1. Use for: Mốc 1.
- [Spring Guide — Accessing Data with JPA](https://spring.io/guides/gs/accessing-data-jpa)
  Repository trên database thật. Use for: phần Database / Mốc 2.
- [Spring Data JPA Reference — Query Methods](https://docs.spring.io/spring-data/jpa/reference/jpa/query-methods.html)
  Bảng đầy đủ từ khoá trong tên method. Use for: bài 17, mọi derived query.
- [Spring Boot How-to — Database Initialization](https://docs.spring.io/spring-boot/how-to/data-initialization.html)
  Mặc định `ddl-auto` (create-drop cho DB nhúng, none cho còn lại). Use for: bài 16.
- [Spring Boot Reference — Validation](https://docs.spring.io/spring-boot/reference/io/validation.html) và [Spring MVC — Validation](https://docs.spring.io/spring-framework/reference/web/webmvc/mvc-controller/ann-validation.html)
  `@Valid`, `MethodArgumentNotValidException`. Use for: bài 20, 22.
- [Spring MVC — Exceptions (@ExceptionHandler)](https://docs.spring.io/spring-framework/reference/web/webmvc/mvc-controller/ann-exceptionhandler.html) và [Controller Advice](https://docs.spring.io/spring-framework/reference/web/webmvc/mvc-controller/ann-advice.html)
  Khớp exception theo class con và theo cause (mọi tầng). Use for: bài 21.
- [H2 — Features / Database URL](https://www.h2database.com/html/features.html#database_url)
  Cú pháp `jdbc:h2:mem:` / `jdbc:h2:file:`. Use for: bài 16.
- [Spring Framework Reference — Proxying Mechanisms (AOP)](https://docs.spring.io/spring-framework/reference/core/aop/proxying.html)
  JDK vs CGLIB proxy, self-invocation. Use for: vì sao `@Transactional` không chạy.
- [Spring Framework Reference — Transaction Management](https://docs.spring.io/spring-framework/reference/data-access/transaction.html)
  Use for: propagation, rollback rules, declarative transactions.
- [Source: spring-boot-autoconfigure trên GitHub](https://github.com/spring-projects/spring-boot/tree/main/spring-boot-project/spring-boot-autoconfigure)
  Đọc code auto-config thật. Use for: kiểm chứng điều kiện của một auto-config cụ thể.
- [Vlad Mihalcea — blog về JPA/Hibernate](https://vladmihalcea.com/blog/)
  Chuyên gia Hibernate. Use for: N+1, fetching, transaction, hiệu năng DB.
- [Spring Boot Reference — Testing Spring Boot Applications (3.5)](https://docs.spring.io/spring-boot/3.5/reference/testing/spring-boot-applications.html)
  Nguồn chính bài 27–28. Use for: `@SpringBootTest`, `@WebMvcTest`, `@MockitoBean`, test không gọi `main`.
- [JUnit 5 User Guide (5.12.2)](https://junit.org/junit5/docs/5.12.2/user-guide/index.html)
  Use for: annotation, thứ tự chạy test ("deterministic but intentionally nonobvious").
- [AssertJ Core](https://assertj.github.io/doc/)
  Use for: `assertThat`, `assertThatThrownBy`.
- [Martin Fowler — The Practical Test Pyramid](https://martinfowler.com/articles/practical-test-pyramid.html)
  Use for: vì sao cần nhiều loại test, mỗi loại bao nhiêu.
- [Spring Framework Reference — Task Execution, @Async](https://docs.spring.io/spring-framework/reference/integration/scheduling.html#scheduling-annotation-support-async)
  Nguồn chính bài 39. Use for: `@Async`, `@EnableAsync`, exception trong method async.
- [Spring Framework Reference — Declarative Caching](https://docs.spring.io/spring-framework/reference/integration/cache/annotations.html)
  Nguồn chính bài 40. Use for: `@Cacheable`, `@CacheEvict`, ghi chú proxy mode / self-invocation.
- [Spring Security Reference — Servlet Architecture](https://docs.spring.io/spring-security/reference/servlet/architecture.html)
  Nguồn chính bài 41. Use for: chuỗi filter, `SecurityFilterChain`.
- [Spring Security Reference — Authorize HttpServletRequests](https://docs.spring.io/spring-security/reference/servlet/authorization/authorize-http-requests.html)
  Nguồn chính bài 42. Use for: `permitAll`/`hasRole`, thứ tự quy tắc. Kèm [CSRF](https://docs.spring.io/spring-security/reference/features/exploits/csrf.html) và [Password Storage](https://docs.spring.io/spring-security/reference/features/authentication/password-storage.html).
- [Spring Security Reference — OAuth 2.0 Resource Server JWT](https://docs.spring.io/spring-security/reference/servlet/oauth2/resource-server/jwt.html)
  Nguồn chính bài 43. Use for: `withSecretKey`, `SCOPE_`, clock skew 60s. Định nghĩa gốc: [RFC 7519](https://datatracker.ietf.org/doc/html/rfc7519).
- [Spring Security Reference — Testing OAuth 2.0 (MockMvc)](https://docs.spring.io/spring-security/reference/servlet/test/mockmvc/oauth2.html)
  Nguồn chính bài 44. Use for: `jwt()` RequestPostProcessor, giá trị mặc định.
- [Spring Boot How-to — Database Initialization / Flyway (3.5)](https://docs.spring.io/spring-boot/3.5/how-to/data-initialization.html#howto.data-initialization.migration-tool)
  Nguồn chính bài 46–47. Use for: `db/migration`, `V<VERSION>__<NAME>`, module riêng cho PostgreSQL.
- [Flyway Documentation (Redgate)](https://documentation.red-gate.com/fd/migrations-271585107.html)
  Use for: versioned migrations, checksum, baseline, [PostgreSQL](https://documentation.red-gate.com/fd/postgresql-database-277579325.html).
- [postgres trên Docker Hub](https://hub.docker.com/_/postgres)
  Use for: biến môi trường `POSTGRES_USER/PASSWORD/DB`, phiên bản image.
- [Spring Boot Reference — Auto-configured Data JPA Tests (3.5)](https://docs.spring.io/spring-boot/3.5/reference/testing/spring-boot-applications.html#testing.spring-boot-applications.autoconfigured-spring-data-jpa)
  Nguồn chính bài 48. Use for: `@DataJpaTest`, `TestEntityManager`, rollback, `@AutoConfigureTestDatabase`.
- [Spring Boot Reference — Testcontainers (3.5)](https://docs.spring.io/spring-boot/3.5/reference/testing/testcontainers.html)
  Nguồn chính bài 49. Use for: `@ServiceConnection`, JUnit extension, dùng chung container.
- [Spring Academy](https://spring.academy/courses)
  Khoá học chính thức của team Spring (miễn phí). Use for: lộ trình có cấu trúc, lab.

## Wisdom (Communities)

- [Stack Overflow — tag spring-boot](https://stackoverflow.com/questions/tagged/spring-boot)
  Use for: lỗi cụ thể, có thể tìm câu trả lời của chính các maintainer.
- [r/SpringBoot](https://www.reddit.com/r/SpringBoot/) và [r/java](https://www.reddit.com/r/java/)
  Use for: hỏi về thiết kế, review cách làm, kinh nghiệm thực tế.
- [GitHub Issues của spring-boot](https://github.com/spring-projects/spring-boot/issues)
  Use for: hành vi lạ nghi là bug, đọc lý do thiết kế từ maintainer.

## Gaps
- Chưa có cộng đồng Spring Boot tiếng Việt uy tín đã kiểm chứng.
