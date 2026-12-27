# Web application reactive (Reactive Web Applications)

> Nguồn: <https://docs.spring.io/spring-boot/reference/web/reactive.html>

Spring Boot đơn giản hóa việc phát triển reactive web application bằng cách cung cấp auto-configuration cho Spring Webflux.

## Spring WebFlux Framework (The "Spring WebFlux Framework")

Spring WebFlux là reactive web framework mới được giới thiệu trong Spring Framework 5.0. Không giống Spring MVC, nó không cần servlet API, hoàn toàn bất đồng bộ (asynchronous) và không chặn (non-blocking), và implement đặc tả [Reactive Streams](https://www.reactive-streams.org/) thông qua [dự án Reactor](https://projectreactor.io/).

Spring WebFlux có hai dạng: functional và dựa trên annotation. Dạng dựa trên annotation khá gần với mô hình Spring MVC, như ví dụ sau:

**Java**

```java
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/users")
public class MyRestController {

	private final UserRepository userRepository;

	private final CustomerRepository customerRepository;

	public MyRestController(UserRepository userRepository, CustomerRepository customerRepository) {
		this.userRepository = userRepository;
		this.customerRepository = customerRepository;
	}

	@GetMapping("/{userId}")
	public Mono<User> getUser(@PathVariable Long userId) {
		return this.userRepository.findById(userId);
	}

	@GetMapping("/{userId}/customers")
	public Flux<Customer> getUserCustomers(@PathVariable Long userId) {
		return this.userRepository.findById(userId).flatMapMany(this.customerRepository::findByUser);
	}

	@DeleteMapping("/{userId}")
	public Mono<Void> deleteUser(@PathVariable Long userId) {
		return this.userRepository.deleteById(userId);
	}

}
```

**Kotlin**

```kotlin
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import reactor.core.publisher.Flux
import reactor.core.publisher.Mono

@RestController
@RequestMapping("/users")
class MyRestController(private val userRepository: UserRepository, private val customerRepository: CustomerRepository) {

	@GetMapping("/{userId}")
	fun getUser(@PathVariable userId: Long): Mono<User> {
		return userRepository.findById(userId)
	}

	@GetMapping("/{userId}/customers")
	fun getUserCustomers(@PathVariable userId: Long): Flux<Customer> {
		return userRepository.findById(userId).flatMapMany { user: User ->
			customerRepository.findByUser(user)
		}
	}

	@DeleteMapping("/{userId}")
	fun deleteUser(@PathVariable userId: Long): Mono<Void> {
		return userRepository.deleteById(userId)
	}

}
```

WebFlux là một phần của Spring Framework, và thông tin chi tiết có trong [tài liệu reference](https://docs.spring.io/spring-framework/reference/7.1/web/webflux.html) của nó.

"WebFlux.fn", biến thể functional, tách cấu hình routing khỏi phần xử lý request thực tế, như ví dụ sau:

**Java**

```java
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.MediaType;
import org.springframework.web.reactive.function.server.RequestPredicate;
import org.springframework.web.reactive.function.server.RouterFunction;
import org.springframework.web.reactive.function.server.ServerResponse;

import static org.springframework.web.reactive.function.server.RequestPredicates.accept;
import static org.springframework.web.reactive.function.server.RouterFunctions.route;

@Configuration(proxyBeanMethods = false)
public class MyRoutingConfiguration {

	private static final RequestPredicate ACCEPT_JSON = accept(MediaType.APPLICATION_JSON);

	@Bean
	public RouterFunction<ServerResponse> monoRouterFunction(MyUserHandler userHandler) {
		return route()
				.GET("/{user}", ACCEPT_JSON, userHandler::getUser)
				.GET("/{user}/customers", ACCEPT_JSON, userHandler::getUserCustomers)
				.DELETE("/{user}", ACCEPT_JSON, userHandler::deleteUser)
				.build();
	}

}
```

**Kotlin**

```kotlin
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.http.MediaType
import org.springframework.web.reactive.function.server.RequestPredicates.DELETE
import org.springframework.web.reactive.function.server.RequestPredicates.GET
import org.springframework.web.reactive.function.server.RequestPredicates.accept
import org.springframework.web.reactive.function.server.RouterFunction
import org.springframework.web.reactive.function.server.RouterFunctions
import org.springframework.web.reactive.function.server.ServerResponse

@Configuration(proxyBeanMethods = false)
class MyRoutingConfiguration {

	@Bean
	fun monoRouterFunction(userHandler: MyUserHandler): RouterFunction<ServerResponse> {
		return RouterFunctions.route(
			GET("/{user}").and(ACCEPT_JSON), userHandler::getUser).andRoute(
			GET("/{user}/customers").and(ACCEPT_JSON), userHandler::getUserCustomers).andRoute(
			DELETE("/{user}").and(ACCEPT_JSON), userHandler::deleteUser)
	}

	companion object {
		private val ACCEPT_JSON = accept(MediaType.APPLICATION_JSON)
	}

}
```

**Java**

```java
import reactor.core.publisher.Mono;

import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;

@Component
public class MyUserHandler {

	public Mono<ServerResponse> getUser(ServerRequest request) {
		...
	}

	public Mono<ServerResponse> getUserCustomers(ServerRequest request) {
		...
	}

	public Mono<ServerResponse> deleteUser(ServerRequest request) {
		...
	}

}
```

**Kotlin**

```kotlin
import org.springframework.stereotype.Component
import org.springframework.web.reactive.function.server.ServerRequest
import org.springframework.web.reactive.function.server.ServerResponse
import reactor.core.publisher.Mono

@Component
class MyUserHandler {

	fun getUser(request: ServerRequest?): Mono<ServerResponse> {
		...
	}

	fun getUserCustomers(request: ServerRequest?): Mono<ServerResponse> {
		...
	}

	fun deleteUser(request: ServerRequest?): Mono<ServerResponse> {
		...
	}

}
```

"WebFlux.fn" là một phần của Spring Framework, và thông tin chi tiết có trong [tài liệu reference](https://docs.spring.io/spring-framework/reference/7.1/web/webflux-functional.html) của nó.

> **TIP:** Bạn có thể định nghĩa bao nhiêu bean [`RouterFunction`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/web/reactive/function/server/RouterFunction.html) tùy thích để module hóa việc định nghĩa router. Các bean có thể được sắp thứ tự nếu bạn cần áp dụng độ ưu tiên.

Để bắt đầu, hãy thêm module `spring-boot-starter-webflux` vào ứng dụng của bạn.

> **NOTE:** Thêm cả hai module `spring-boot-starter-web` và `spring-boot-starter-webflux` vào ứng dụng sẽ khiến Spring Boot auto-configure Spring MVC chứ không phải WebFlux. Hành vi này được chọn vì nhiều lập trình viên Spring thêm `spring-boot-starter-webflux` vào ứng dụng Spring MVC của họ để dùng [`WebClient`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/web/reactive/function/client/WebClient.html) reactive. Bạn vẫn có thể ép lựa chọn của mình bằng cách đặt kiểu ứng dụng mong muốn qua `SpringApplication.setWebApplicationType(WebApplicationType.REACTIVE)`.

### Auto-configuration cho Spring WebFlux (Spring WebFlux Auto-configuration)

Spring Boot cung cấp auto-configuration cho Spring WebFlux, hoạt động tốt với hầu hết ứng dụng.

Auto-configuration thêm các tính năng sau bên trên các mặc định của Spring:

- Cấu hình codec cho các instance [`HttpMessageReader`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/http/codec/HttpMessageReader.html) và [`HttpMessageWriter`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/http/codec/HttpMessageWriter.html) (mô tả [ở phần sau tài liệu này](#http-codec-với-httpmessagereader-và-httpmessagewriter-http-codecs-with-httpmessagereaders-and-httpmessagewriters)).
- Hỗ trợ phục vụ static resource, bao gồm hỗ trợ WebJars (mô tả [ở phần sau tài liệu này](https://docs.spring.io/spring-boot/reference/web/servlet.html#web.servlet.spring-mvc.static-content)).

Nếu bạn muốn giữ các tính năng Spring Boot WebFlux và muốn thêm [cấu hình WebFlux](https://docs.spring.io/spring-framework/reference/7.1/web/webflux/config.html), bạn có thể thêm class [`@Configuration`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/context/annotation/Configuration.html) của riêng mình có kiểu [`WebFluxConfigurer`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/web/reactive/config/WebFluxConfigurer.html) nhưng **không có** [`@EnableWebFlux`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/web/reactive/config/EnableWebFlux.html).

Nếu bạn muốn tùy chỉnh thêm [`HttpHandler`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/http/server/reactive/HttpHandler.html) được auto-configure, bạn có thể định nghĩa các bean kiểu [`WebHttpHandlerBuilderCustomizer`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/webflux/autoconfigure/WebHttpHandlerBuilderCustomizer.html) và dùng chúng để sửa đổi [`WebHttpHandlerBuilder`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/web/server/adapter/WebHttpHandlerBuilder.html).

Nếu bạn muốn kiểm soát hoàn toàn Spring WebFlux, bạn có thể thêm `@Configuration` của riêng mình được đánh dấu [`@EnableWebFlux`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/web/reactive/config/EnableWebFlux.html).

### Conversion Service của Spring WebFlux (Spring WebFlux Conversion Service)

Nếu bạn muốn tùy chỉnh [`ConversionService`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/core/convert/ConversionService.html) mà Spring WebFlux dùng, bạn có thể cung cấp một bean [`WebFluxConfigurer`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/web/reactive/config/WebFluxConfigurer.html) có method `addFormatters`.

Việc chuyển đổi cũng có thể được tùy chỉnh bằng các configuration property `spring.webflux.format.*`. Khi không được cấu hình, các giá trị mặc định sau được dùng:

| Property | `DateTimeFormatter` | Định dạng cho |
|---|---|---|
| `spring.webflux.format.date` | `ofLocalizedDate(FormatStyle.SHORT)` | `java.util.Date` và [`LocalDate`](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/time/LocalDate.html) |
| `spring.webflux.format.time` | `ofLocalizedTime(FormatStyle.SHORT)` | [`LocalTime`](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/time/LocalTime.html) và [`OffsetTime`](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/time/OffsetTime.html) của java.time |
| `spring.webflux.format.date-time` | `ofLocalizedDateTime(FormatStyle.SHORT)` | [`LocalDateTime`](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/time/LocalDateTime.html), [`OffsetDateTime`](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/time/OffsetDateTime.html) và [`ZonedDateTime`](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/time/ZonedDateTime.html) của java.time |

### HTTP codec với HttpMessageReader và HttpMessageWriter (HTTP Codecs with HttpMessageReaders and HttpMessageWriters)

Spring WebFlux dùng các interface [`HttpMessageReader`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/http/codec/HttpMessageReader.html) và [`HttpMessageWriter`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/http/codec/HttpMessageWriter.html) để chuyển đổi HTTP request và response. Chúng được cấu hình bằng [`CodecConfigurer`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/http/codec/CodecConfigurer.html) để có các mặc định hợp lý, dựa trên các thư viện có trên classpath.

Spring Boot cung cấp các configuration property riêng cho codec, `spring.http.codecs.*`. Nó cũng áp dụng thêm tùy chỉnh bằng các instance [`CodecCustomizer`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/http/codec/CodecCustomizer.html). Ví dụ, các configuration key `spring.jackson.*` được áp dụng cho Jackson codec.

Nếu bạn cần thêm hoặc tùy chỉnh codec, bạn có thể tạo một component [`CodecCustomizer`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/http/codec/CodecCustomizer.html) tùy chỉnh, như ví dụ sau:

**Java**

```java
import org.springframework.boot.http.codec.CodecCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.codec.ServerSentEventHttpMessageReader;

@Configuration(proxyBeanMethods = false)
public class MyCodecsConfiguration {

	@Bean
	public CodecCustomizer myCodecCustomizer() {
		return (configurer) -> {
			configurer.registerDefaults(false);
			configurer.customCodecs().register(new ServerSentEventHttpMessageReader());
			// ...
		};
	}

}
```

**Kotlin**

```kotlin
import org.springframework.boot.http.codec.CodecCustomizer
import org.springframework.context.annotation.Bean
import org.springframework.http.codec.CodecConfigurer
import org.springframework.http.codec.ServerSentEventHttpMessageReader

class MyCodecsConfiguration {

	@Bean
	fun myCodecCustomizer(): CodecCustomizer {
		return CodecCustomizer { configurer: CodecConfigurer ->
			configurer.registerDefaults(false)
			configurer.customCodecs().register(ServerSentEventHttpMessageReader())
		}
	}

}
```

Bạn cũng có thể tận dụng [các JSON serializer và deserializer tùy chỉnh của Boot](https://docs.spring.io/spring-boot/reference/features/json.html#features.json.jackson.custom-serializers-and-deserializers).

### Nội dung tĩnh (Static Content)

Mặc định, Spring Boot phục vụ nội dung tĩnh từ một thư mục tên `/static` (hoặc `/public`, `/resources`, `/META-INF/resources`) trên classpath. Nó dùng [`ResourceWebHandler`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/web/reactive/resource/ResourceWebHandler.html) của Spring WebFlux, nên bạn có thể thay đổi hành vi đó bằng cách thêm [`WebFluxConfigurer`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/web/reactive/config/WebFluxConfigurer.html) của riêng mình và override method `addResourceHandlers`.

Mặc định, resource được ánh xạ trên `/**`, nhưng bạn có thể điều chỉnh bằng property `spring.webflux.static-path-pattern`. Ví dụ, chuyển toàn bộ resource sang `/resources/**` có thể làm như sau:

**Properties**

```properties
spring.webflux.static-path-pattern=/resources/**
```

**YAML**

```yaml
spring:
  webflux:
    static-path-pattern: "/resources/**"
```

Bạn cũng có thể tùy chỉnh vị trí static resource bằng `spring.web.resources.static-locations`. Làm vậy sẽ thay các giá trị mặc định bằng một danh sách vị trí thư mục. Khi đó, việc phát hiện welcome page mặc định sẽ chuyển sang các vị trí tùy chỉnh của bạn. Vì vậy, nếu có `index.html` ở bất kỳ vị trí nào của bạn lúc khởi động, nó sẽ là trang chủ của ứng dụng.

Ngoài các vị trí static resource "chuẩn" đã liệt kê ở trên, có một trường hợp đặc biệt dành cho [nội dung Webjars](https://www.webjars.org/). Mặc định, mọi resource có đường dẫn trong `/webjars/**` được phục vụ từ file jar nếu chúng được đóng gói theo định dạng Webjars. Đường dẫn này có thể tùy chỉnh bằng property `spring.webflux.webjars-path-pattern`.

> **TIP:** Ứng dụng Spring WebFlux không phụ thuộc chặt vào servlet API, nên chúng không thể được deploy dưới dạng file war và không dùng thư mục `src/main/webapp`.

### Trang chào mừng (Welcome Page)

Spring Boot hỗ trợ cả welcome page tĩnh và welcome page dạng template. Trước tiên nó tìm file `index.html` trong các vị trí static content đã cấu hình. Nếu không thấy, nó tìm template `index`. Nếu tìm thấy một trong hai, nó sẽ tự động được dùng làm welcome page của ứng dụng.

Đây chỉ là phương án dự phòng cho các route index thực sự do ứng dụng định nghĩa. Thứ tự được xác định bởi thứ tự các bean [`HandlerMapping`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/web/reactive/HandlerMapping.html), mặc định như sau:

| HandlerMapping | Xử lý |
|---|---|
| `org.springframework.web.reactive.function.server.support.RouterFunctionMapping` | Các endpoint khai báo bằng bean [`RouterFunction`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/web/reactive/function/server/RouterFunction.html) |
| `org.springframework.web.reactive.result.method.annotation.RequestMappingHandlerMapping` | Các endpoint khai báo trong bean [`@Controller`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/stereotype/Controller.html) |
| `RouterFunctionMapping` cho Welcome Page | Hỗ trợ welcome page |

### Template engine (Template Engines)

Ngoài REST web service, bạn cũng có thể dùng Spring WebFlux để phục vụ nội dung HTML động. Spring WebFlux hỗ trợ nhiều công nghệ template, gồm Thymeleaf, FreeMarker và Mustache.

Spring Boot có hỗ trợ auto-configuration cho các template engine sau:

- [FreeMarker](https://freemarker.apache.org/docs/)
- [Thymeleaf](https://www.thymeleaf.org)
- [Mustache](https://mustache.github.io/)

> **NOTE:** Không phải mọi tính năng của FreeMarker đều được hỗ trợ với WebFlux. Để biết thêm chi tiết, hãy xem mô tả của từng property.

Khi bạn dùng một trong các template engine này với cấu hình mặc định, template của bạn được tự động lấy từ `src/main/resources/templates`.

### Xử lý lỗi (Error Handling)

Spring Boot cung cấp một [`WebExceptionHandler`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/web/server/WebExceptionHandler.html) xử lý mọi lỗi một cách hợp lý. Vị trí của nó trong thứ tự xử lý là ngay trước các handler do WebFlux cung cấp, vốn được xét sau cùng. Với client là máy, nó trả về một JSON response chứa chi tiết lỗi, HTTP status và thông điệp exception. Với client là trình duyệt, có một error handler "whitelabel" hiển thị cùng dữ liệu đó ở dạng HTML. Bạn cũng có thể cung cấp template HTML của riêng mình để hiển thị lỗi (xem [mục tiếp theo](#trang-lỗi-tùy-chỉnh-custom-error-pages)).

Trước khi tùy chỉnh trực tiếp việc xử lý lỗi trong Spring Boot, bạn có thể tận dụng hỗ trợ [RFC 9457 Problem Details](https://docs.spring.io/spring-framework/reference/7.1/web/webflux/ann-rest-exceptions.html) trong Spring WebFlux. Spring WebFlux có thể tạo thông báo lỗi tùy chỉnh với media type `application/problem+json`, như:

```json
{
	"type": "https://example.org/problems/unknown-project",
	"title": "Unknown project",
	"status": 404,
	"detail": "No project found for id 'spring-unknown'",
	"instance": "/projects/spring-unknown"
}
```

Có thể bật tính năng này bằng cách đặt `spring.webflux.problemdetails.enabled` thành `true`.

Bước đầu tiên để tùy chỉnh tính năng này thường là dùng cơ chế sẵn có nhưng thay thế hoặc bổ sung nội dung lỗi. Để làm vậy, bạn có thể thêm một bean kiểu [`ErrorAttributes`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/webflux/error/ErrorAttributes.html).

Để thay đổi hành vi xử lý lỗi, bạn có thể implement [`ErrorWebExceptionHandler`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/webflux/error/ErrorWebExceptionHandler.html) và đăng ký một bean definition kiểu đó. Vì [`ErrorWebExceptionHandler`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/webflux/error/ErrorWebExceptionHandler.html) khá cấp thấp (low-level), Spring Boot cũng cung cấp [`AbstractErrorWebExceptionHandler`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/webflux/autoconfigure/error/AbstractErrorWebExceptionHandler.html) tiện lợi để bạn xử lý lỗi theo cách functional của WebFlux, như ví dụ sau:

**Java**

```java
import reactor.core.publisher.Mono;

import org.springframework.boot.autoconfigure.web.WebProperties;
import org.springframework.boot.webflux.autoconfigure.error.AbstractErrorWebExceptionHandler;
import org.springframework.boot.webflux.error.ErrorAttributes;
import org.springframework.context.ApplicationContext;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.codec.ServerCodecConfigurer;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.RouterFunction;
import org.springframework.web.reactive.function.server.RouterFunctions;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import org.springframework.web.reactive.function.server.ServerResponse.BodyBuilder;

@Component
public class MyErrorWebExceptionHandler extends AbstractErrorWebExceptionHandler {

	public MyErrorWebExceptionHandler(ErrorAttributes errorAttributes, WebProperties webProperties,
			ApplicationContext applicationContext, ServerCodecConfigurer serverCodecConfigurer) {
		super(errorAttributes, webProperties.getResources(), applicationContext);
		setMessageReaders(serverCodecConfigurer.getReaders());
		setMessageWriters(serverCodecConfigurer.getWriters());
	}

	@Override
	protected RouterFunction<ServerResponse> getRoutingFunction(ErrorAttributes errorAttributes) {
		return RouterFunctions.route(this::acceptsXml, this::handleErrorAsXml);
	}

	private boolean acceptsXml(ServerRequest request) {
		return request.headers().accept().contains(MediaType.APPLICATION_XML);
	}

	public Mono<ServerResponse> handleErrorAsXml(ServerRequest request) {
		BodyBuilder builder = ServerResponse.status(HttpStatus.INTERNAL_SERVER_ERROR);
		// ... additional builder calls
		return builder.build();
	}

}
```

**Kotlin**

```kotlin
import org.springframework.boot.autoconfigure.web.WebProperties
import org.springframework.boot.webflux.error.ErrorAttributes
import org.springframework.boot.webflux.autoconfigure.error.AbstractErrorWebExceptionHandler
import org.springframework.context.ApplicationContext
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType
import org.springframework.http.codec.ServerCodecConfigurer
import org.springframework.stereotype.Component
import org.springframework.web.reactive.function.server.RouterFunction
import org.springframework.web.reactive.function.server.RouterFunctions
import org.springframework.web.reactive.function.server.ServerRequest
import org.springframework.web.reactive.function.server.ServerResponse
import reactor.core.publisher.Mono

@Component
class MyErrorWebExceptionHandler(
		errorAttributes: ErrorAttributes, webProperties: WebProperties,
		applicationContext: ApplicationContext, serverCodecConfigurer: ServerCodecConfigurer
) : AbstractErrorWebExceptionHandler(errorAttributes, webProperties.resources, applicationContext) {

	init {
		setMessageReaders(serverCodecConfigurer.readers)
		setMessageWriters(serverCodecConfigurer.writers)
	}

	override fun getRoutingFunction(errorAttributes: ErrorAttributes): RouterFunction<ServerResponse> {
		return RouterFunctions.route(this::acceptsXml, this::handleErrorAsXml)
	}

	private fun acceptsXml(request: ServerRequest): Boolean {
		return request.headers().accept().contains(MediaType.APPLICATION_XML)
	}

	fun handleErrorAsXml(request: ServerRequest): Mono<ServerResponse> {
		val builder = ServerResponse.status(HttpStatus.INTERNAL_SERVER_ERROR)
		// ... additional builder calls
		return builder.build()
	}

}
```

*(Ghi chú người dịch: `// ... additional builder calls` = "... các lời gọi builder bổ sung".)*

Để có bức tranh đầy đủ hơn, bạn cũng có thể kế thừa trực tiếp [`DefaultErrorWebExceptionHandler`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/webflux/autoconfigure/error/DefaultErrorWebExceptionHandler.html) và override các method cụ thể.

Trong một số trường hợp, các lỗi được xử lý ở cấp controller không được ghi nhận bởi web observation hay [hạ tầng metrics](https://docs.spring.io/spring-boot/reference/actuator/metrics.html#actuator.metrics.supported.spring-webflux). Ứng dụng có thể đảm bảo các exception đó được ghi nhận cùng observation bằng cách [đặt exception đã xử lý vào observation context](https://docs.spring.io/spring-framework/reference/7.1/integration/observability.html#observability.http-server.reactive).

#### Trang lỗi tùy chỉnh (Custom Error Pages)

Nếu bạn muốn hiển thị một trang lỗi HTML tùy chỉnh cho một status code nhất định, bạn có thể thêm các view được resolve từ `error/*`, ví dụ bằng cách thêm file vào thư mục `/error`. Trang lỗi có thể là HTML tĩnh (tức là đặt trong bất kỳ thư mục static resource nào) hoặc được dựng bằng template. Tên file nên là chính xác status code, một mặt nạ dãy status code (series mask), hoặc `error` làm mặc định nếu không có gì khác khớp. Lưu ý rằng đường dẫn tới view lỗi mặc định là `error/error`, trong khi với Spring MVC view lỗi mặc định là `error`.

Ví dụ, để ánh xạ `404` tới một file HTML tĩnh, cấu trúc thư mục sẽ như sau:

```
src/
 +- main/
     +- java/
     |   + <source code>
     +- resources/
         +- public/
             +- error/
             |   +- 404.html
             +- <other public assets>
```

Để ánh xạ mọi lỗi `5xx` bằng một template Mustache, cấu trúc thư mục sẽ như sau:

```
src/
 +- main/
     +- java/
     |   + <source code>
     +- resources/
         +- templates/
             +- error/
             |   +- 5xx.mustache
             +- <other templates>
```

### Web filter (Web Filters)

Spring WebFlux cung cấp interface [`WebFilter`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/web/server/WebFilter.html), có thể implement để lọc các trao đổi (exchange) HTTP request-response. Các bean [`WebFilter`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/web/server/WebFilter.html) tìm thấy trong application context sẽ được tự động dùng để lọc mỗi exchange.

Khi thứ tự của các filter là quan trọng, chúng có thể implement [`Ordered`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/core/Ordered.html) hoặc được đánh dấu [`@Order`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/core/annotation/Order.html). Auto-configuration của Spring Boot có thể cấu hình sẵn web filter cho bạn. Khi đó, thứ tự trong bảng sau sẽ được dùng:

| Web Filter | Thứ tự (Order) |
|---|---|
| [`WebFilterChainProxy`](https://docs.spring.io/spring-security/reference/7.2/api/java/org/springframework/security/web/server/WebFilterChainProxy.html) (Spring Security) | `-100` |
| [`HttpExchangesWebFilter`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/webflux/actuate/web/exchanges/HttpExchangesWebFilter.html) | `Ordered.LOWEST_PRECEDENCE - 10` |

### API versioning (API Versioning)

Spring WebFlux hỗ trợ API versioning, có thể dùng để phát triển một HTTP API theo thời gian. Cùng một đường dẫn `@Controller` có thể được ánh xạ nhiều lần để hỗ trợ các phiên bản API khác nhau.

Để biết thêm chi tiết, xem [tài liệu reference của Spring Framework](https://docs.spring.io/spring-framework/reference/7.1/web/webflux/controller/ann-requestmapping.html#webflux-ann-requestmapping-version).

Sau khi đã thêm mapping, bạn cần cấu hình thêm Spring WebFlux để nó có thể dùng thông tin phiên bản được gửi kèm request. Thông thường, phiên bản được gửi dưới dạng HTTP header, query parameter, parameter của media type, hoặc là một phần của đường dẫn.

Để cấu hình Spring WebFlux, bạn có thể dùng một bean [`WebFluxConfigurer`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/web/reactive/config/WebFluxConfigurer.html) và override method `configureApiVersioning(…)`, hoặc dùng property.

Ví dụ, cấu hình sau sẽ dùng HTTP header `X-Version` để lấy thông tin phiên bản, và mặc định là `1.0.0` khi không có header nào được gửi.

**Properties**

```properties
spring.webflux.apiversion.default=1.0.0
spring.webflux.apiversion.use.header=X-Version
```

**YAML**

```yaml
spring:
  webflux:
    apiversion:
      default: 1.0.0
      use:
        header: X-Version
```

> **NOTE:** Nếu thiết lập của bạn cần nhiều chiến lược, chẳng hạn header và query parameter, hãy cân nhắc khai báo thứ tự bằng code bằng cách override method `configureApiVersioning`.

Để kiểm soát đầy đủ hơn, bạn cũng có thể định nghĩa các bean [`ApiVersionResolver`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/web/reactive/accept/ApiVersionResolver.html), [`ApiVersionParser`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/web/accept/ApiVersionParser.html) và [`ApiVersionDeprecationHandler`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/web/reactive/accept/ApiVersionDeprecationHandler.html), chúng sẽ được inject vào cấu hình Spring WebFlux được auto-configure.

> **TIP:** API versioning cũng được hỗ trợ ở phía client với cả `WebClient` và `RestClient`. Xem [API Versioning](https://docs.spring.io/spring-boot/reference/io/rest-client.html#io.rest-client.apiversioning) để biết chi tiết.

## Hỗ trợ reactive server nhúng (Embedded Reactive Server Support)

Spring Boot có hỗ trợ các reactive web server nhúng sau: Reactor Netty, Tomcat và Jetty. Hầu hết lập trình viên dùng starter phù hợp để có một instance được cấu hình đầy đủ. Mặc định, server nhúng lắng nghe HTTP request trên cổng 8080.

### Tùy chỉnh reactive server (Customizing Reactive Servers)

Các thiết lập reactive web server thông dụng có thể được cấu hình bằng các property của Spring [`Environment`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/core/env/Environment.html). Thường thì bạn định nghĩa các property trong file `application.properties` hoặc `application.yaml`.

Các thiết lập server thông dụng gồm:

- Thiết lập mạng: cổng lắng nghe HTTP request (`server.port`), địa chỉ interface để bind (`server.address`), v.v.
- Quản lý lỗi: vị trí trang lỗi (`spring.web.error.path`), v.v.
- [SSL](https://docs.spring.io/spring-boot/how-to/webserver.html#howto.webserver.configure-ssl)
- [Nén HTTP (HTTP compression)](https://docs.spring.io/spring-boot/how-to/webserver.html#howto.webserver.enable-response-compression)

Spring Boot cố gắng expose các thiết lập chung nhiều nhất có thể, nhưng không phải lúc nào cũng làm được. Với những trường hợp đó, các namespace riêng như `server.netty.*` cung cấp tùy chỉnh dành riêng cho từng server.

> **TIP:** Xem class [`ServerProperties`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/web/server/autoconfigure/ServerProperties.html) để có danh sách đầy đủ.

#### Tùy chỉnh bằng code (Programmatic Customization)

Nếu bạn cần cấu hình reactive web server bằng code, bạn có thể đăng ký một Spring bean implement interface [`WebServerFactoryCustomizer`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/web/server/WebServerFactoryCustomizer.html). [`WebServerFactoryCustomizer`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/web/server/WebServerFactoryCustomizer.html) cho phép truy cập [`ConfigurableReactiveWebServerFactory`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/web/server/reactive/ConfigurableReactiveWebServerFactory.html), vốn có rất nhiều setter method để tùy chỉnh. Ví dụ sau cho thấy cách đặt cổng bằng code:

**Java**

```java
import org.springframework.boot.web.server.WebServerFactoryCustomizer;
import org.springframework.boot.web.server.reactive.ConfigurableReactiveWebServerFactory;
import org.springframework.stereotype.Component;

@Component
public class MyWebServerFactoryCustomizer implements WebServerFactoryCustomizer<ConfigurableReactiveWebServerFactory> {

	@Override
	public void customize(ConfigurableReactiveWebServerFactory server) {
		server.setPort(9000);
	}

}
```

**Kotlin**

```kotlin
import org.springframework.boot.web.server.WebServerFactoryCustomizer
import org.springframework.boot.web.server.reactive.ConfigurableReactiveWebServerFactory
import org.springframework.stereotype.Component

@Component
class MyWebServerFactoryCustomizer : WebServerFactoryCustomizer<ConfigurableReactiveWebServerFactory> {

	override fun customize(server: ConfigurableReactiveWebServerFactory) {
		server.setPort(9000)
	}

}
```

[`JettyReactiveWebServerFactory`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/jetty/reactive/JettyReactiveWebServerFactory.html), [`NettyReactiveWebServerFactory`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/reactor/netty/NettyReactiveWebServerFactory.html) và [`TomcatReactiveWebServerFactory`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/tomcat/reactive/TomcatReactiveWebServerFactory.html) là các biến thể chuyên dụng của [`ConfigurableReactiveWebServerFactory`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/web/server/reactive/ConfigurableReactiveWebServerFactory.html), có thêm các setter method tùy chỉnh lần lượt cho Jetty, Reactor Netty và Tomcat. Ví dụ sau cho thấy cách tùy chỉnh [`NettyReactiveWebServerFactory`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/reactor/netty/NettyReactiveWebServerFactory.html), cho phép truy cập các option cấu hình riêng của Reactor Netty:

**Java**

```java
import java.time.Duration;

import org.springframework.boot.reactor.netty.NettyReactiveWebServerFactory;
import org.springframework.boot.web.server.WebServerFactoryCustomizer;
import org.springframework.stereotype.Component;

@Component
public class MyNettyWebServerFactoryCustomizer implements WebServerFactoryCustomizer<NettyReactiveWebServerFactory> {

	@Override
	public void customize(NettyReactiveWebServerFactory factory) {
		factory.addServerCustomizers((server) -> server.idleTimeout(Duration.ofSeconds(20)));
	}

}
```

**Kotlin**

```kotlin
import org.springframework.boot.web.server.WebServerFactoryCustomizer
import org.springframework.boot.reactor.netty.NettyReactiveWebServerFactory
import org.springframework.stereotype.Component
import java.time.Duration

@Component
class MyNettyWebServerFactoryCustomizer : WebServerFactoryCustomizer<NettyReactiveWebServerFactory> {

	override fun customize(factory: NettyReactiveWebServerFactory) {
		factory.addServerCustomizers({ server -> server.idleTimeout(Duration.ofSeconds(20)) })
	}

}
```

#### Tùy chỉnh trực tiếp ConfigurableReactiveWebServerFactory (Customizing ConfigurableReactiveWebServerFactory Directly)

Với các use case nâng cao hơn đòi hỏi bạn phải extend từ [`ReactiveWebServerFactory`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/web/server/reactive/ReactiveWebServerFactory.html), bạn có thể tự expose một bean thuộc kiểu đó.

Có sẵn setter cho nhiều option cấu hình. Một số protected method "hook" cũng được cung cấp phòng khi bạn cần làm điều gì đó đặc biệt hơn. Xem tài liệu API của [`ConfigurableReactiveWebServerFactory`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/web/server/reactive/ConfigurableReactiveWebServerFactory.html) để biết chi tiết.

> **NOTE:** Các customizer được auto-configure vẫn được áp dụng lên factory tùy chỉnh của bạn, vì vậy hãy dùng option này một cách cẩn thận.

## Cấu hình resource cho reactive server (Reactive Server Resources Configuration)

Khi auto-configure một server Reactor Netty hoặc Jetty, Spring Boot sẽ tạo các bean cụ thể cung cấp HTTP resource cho instance server: [`ReactorResourceFactory`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/http/client/ReactorResourceFactory.html) hoặc [`JettyResourceFactory`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/http/client/reactive/JettyResourceFactory.html).

Mặc định, các resource đó cũng được chia sẻ với client Reactor Netty và Jetty để đạt hiệu năng tối ưu, với điều kiện:

- cùng một công nghệ được dùng cho cả server và client
- instance client được tạo bằng bean [`WebClient.Builder`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/web/reactive/function/client/WebClient.Builder.html) do Spring Boot auto-configure

Lập trình viên có thể ghi đè cấu hình resource cho Jetty và Reactor Netty bằng cách cung cấp một bean [`ReactorResourceFactory`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/http/client/ReactorResourceFactory.html) hoặc [`JettyResourceFactory`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/http/client/reactive/JettyResourceFactory.html) tùy chỉnh. Bean này sẽ được áp dụng cho cả client và server.

Bạn có thể tìm hiểu thêm về cấu hình resource ở phía client trong mục [WebClient Runtime](https://docs.spring.io/spring-boot/reference/io/rest-client.html#io.rest-client.webclient.runtime).
