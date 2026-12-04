# Spring Web MVC Framework (The "Spring Web MVC Framework")

> Nguồn: <https://docs.spring.io/spring-boot/reference/web/servlet.html#web.servlet.spring-mvc>

[Spring Web MVC framework](https://docs.spring.io/spring-framework/reference/7.1/web/webmvc.html) (thường gọi là "Spring MVC") là một web framework "model view controller" đầy đủ tính năng. Spring MVC cho phép bạn tạo các bean đặc biệt [`@Controller`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/stereotype/Controller.html) hoặc [`@RestController`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/web/bind/annotation/RestController.html) để xử lý các HTTP request gửi tới. Các method trong controller được ánh xạ tới HTTP bằng các annotation [`@RequestMapping`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/web/bind/annotation/RequestMapping.html).

Đoạn code sau cho thấy một [`@RestController`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/web/bind/annotation/RestController.html) điển hình trả về dữ liệu JSON:

**Java**

```java
import java.util.List;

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
	public User getUser(@PathVariable Long userId) {
		return this.userRepository.findById(userId).get();
	}

	@GetMapping("/{userId}/customers")
	public List<Customer> getUserCustomers(@PathVariable Long userId) {
		return this.userRepository.findById(userId).map(this.customerRepository::findByUser).get();
	}

	@DeleteMapping("/{userId}")
	public void deleteUser(@PathVariable Long userId) {
		this.userRepository.deleteById(userId);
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

@RestController
@RequestMapping("/users")
class MyRestController(private val userRepository: UserRepository, private val customerRepository: CustomerRepository) {

	@GetMapping("/{userId}")
	fun getUser(@PathVariable userId: Long): User {
		return userRepository.findById(userId).get()
	}

	@GetMapping("/{userId}/customers")
	fun getUserCustomers(@PathVariable userId: Long): List<Customer> {
		return userRepository.findById(userId).map(customerRepository::findByUser).get()
	}

	@DeleteMapping("/{userId}")
	fun deleteUser(@PathVariable userId: Long) {
		userRepository.deleteById(userId)
	}

}
```

"WebMvc.fn", biến thể functional, tách cấu hình routing khỏi phần xử lý request thực tế, như ví dụ sau:

**Java**

```java
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.MediaType;
import org.springframework.web.servlet.function.RequestPredicate;
import org.springframework.web.servlet.function.RouterFunction;
import org.springframework.web.servlet.function.ServerResponse;

import static org.springframework.web.servlet.function.RequestPredicates.accept;
import static org.springframework.web.servlet.function.RouterFunctions.route;

@Configuration(proxyBeanMethods = false)
public class MyRoutingConfiguration {

	private static final RequestPredicate ACCEPT_JSON = accept(MediaType.APPLICATION_JSON);

	@Bean
	public RouterFunction<ServerResponse> routerFunction(MyUserHandler userHandler) {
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
import org.springframework.web.servlet.function.RequestPredicates.accept
import org.springframework.web.servlet.function.RouterFunction
import org.springframework.web.servlet.function.RouterFunctions
import org.springframework.web.servlet.function.ServerResponse

@Configuration(proxyBeanMethods = false)
class MyRoutingConfiguration {

	@Bean
	fun routerFunction(userHandler: MyUserHandler): RouterFunction<ServerResponse> {
		return RouterFunctions.route()
			.GET("/{user}", ACCEPT_JSON, userHandler::getUser)
			.GET("/{user}/customers", ACCEPT_JSON, userHandler::getUserCustomers)
			.DELETE("/{user}", ACCEPT_JSON, userHandler::deleteUser)
			.build()
	}

	companion object {
		private val ACCEPT_JSON = accept(MediaType.APPLICATION_JSON)
	}

}
```

**Java**

```java
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.function.ServerRequest;
import org.springframework.web.servlet.function.ServerResponse;

@Component
public class MyUserHandler {

	public ServerResponse getUser(ServerRequest request) {
		...
	}

	public ServerResponse getUserCustomers(ServerRequest request) {
		...
	}

	public ServerResponse deleteUser(ServerRequest request) {
		...
	}

}
```

**Kotlin**

```kotlin
import org.springframework.stereotype.Component
import org.springframework.web.servlet.function.ServerRequest
import org.springframework.web.servlet.function.ServerResponse

@Component
class MyUserHandler {

	fun getUser(request: ServerRequest?): ServerResponse {
		...
	}

	fun getUserCustomers(request: ServerRequest?): ServerResponse {
		...
	}

	fun deleteUser(request: ServerRequest?): ServerResponse {
		...
	}

}
```

Spring MVC là một phần của Spring Framework cốt lõi, và thông tin chi tiết có trong [tài liệu reference](https://docs.spring.io/spring-framework/reference/7.1/web/webmvc.html). Ngoài ra còn có nhiều guide về Spring MVC tại [spring.io/guides](https://spring.io/guides).

> **TIP:** Bạn có thể định nghĩa bao nhiêu bean [`RouterFunction`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/web/servlet/function/RouterFunction.html) tùy thích để module hóa việc định nghĩa router. Các bean có thể được sắp thứ tự nếu bạn cần áp dụng độ ưu tiên.

## Auto-configuration cho Spring MVC (Spring MVC Auto-configuration)

Spring Boot cung cấp auto-configuration cho Spring MVC, hoạt động tốt với hầu hết ứng dụng. Nó thay thế nhu cầu dùng [`@EnableWebMvc`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/web/servlet/config/annotation/EnableWebMvc.html), và hai thứ này không thể dùng cùng nhau. Ngoài các mặc định của Spring MVC, auto-configuration còn cung cấp các tính năng sau:

- Thêm các bean [`ContentNegotiatingViewResolver`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/web/servlet/view/ContentNegotiatingViewResolver.html) và [`BeanNameViewResolver`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/web/servlet/view/BeanNameViewResolver.html).
- Hỗ trợ phục vụ static resource, bao gồm hỗ trợ WebJars (trình bày [ở phần sau tài liệu này](#nội-dung-tĩnh-static-content)).
- Tự động đăng ký các bean [`Converter`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/core/convert/converter/Converter.html), [`GenericConverter`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/core/convert/converter/GenericConverter.html) và [`Formatter`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/format/Formatter.html).
- Hỗ trợ [`HttpMessageConverters`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/http/converter/HttpMessageConverters.html) (trình bày [ở phần sau tài liệu này](#httpmessageconverters)).
- Tự động đăng ký [`MessageCodesResolver`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/validation/MessageCodesResolver.html) (trình bày [ở phần sau tài liệu này](#messagecodesresolver)).
- Hỗ trợ `index.html` tĩnh.
- Tự động dùng một bean [`ConfigurableWebBindingInitializer`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/web/bind/support/ConfigurableWebBindingInitializer.html) (trình bày [ở phần sau tài liệu này](#configurablewebbindinginitializer)).

Nếu bạn muốn giữ các tùy chỉnh Spring Boot MVC đó và thực hiện thêm [các tùy chỉnh MVC](https://docs.spring.io/spring-framework/reference/7.1/web/webmvc.html) (interceptor, formatter, view controller và các tính năng khác), bạn có thể thêm class [`@Configuration`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/context/annotation/Configuration.html) của riêng mình có kiểu [`WebMvcConfigurer`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/web/servlet/config/annotation/WebMvcConfigurer.html) nhưng **không có** [`@EnableWebMvc`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/web/servlet/config/annotation/EnableWebMvc.html).

Nếu bạn muốn cung cấp instance tùy chỉnh của [`RequestMappingHandlerMapping`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/web/servlet/mvc/method/annotation/RequestMappingHandlerMapping.html), [`RequestMappingHandlerAdapter`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/web/servlet/mvc/method/annotation/RequestMappingHandlerAdapter.html) hoặc [`ExceptionHandlerExceptionResolver`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/web/servlet/mvc/method/annotation/ExceptionHandlerExceptionResolver.html), mà vẫn giữ các tùy chỉnh Spring Boot MVC, bạn có thể khai báo một bean kiểu [`WebMvcRegistrations`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/webmvc/autoconfigure/WebMvcRegistrations.html) và dùng nó để cung cấp instance tùy chỉnh của các component đó. Các instance tùy chỉnh này sẽ tiếp tục được Spring MVC khởi tạo và cấu hình thêm. Để tham gia, và nếu muốn thì ghi đè, quá trình xử lý tiếp theo đó, nên dùng một [`WebMvcConfigurer`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/web/servlet/config/annotation/WebMvcConfigurer.html).

Nếu bạn không muốn dùng auto-configuration và muốn kiểm soát hoàn toàn Spring MVC, hãy thêm `@Configuration` của riêng bạn được đánh dấu [`@EnableWebMvc`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/web/servlet/config/annotation/EnableWebMvc.html). Hoặc, thêm một [`DelegatingWebMvcConfiguration`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/web/servlet/config/annotation/DelegatingWebMvcConfiguration.html) được đánh dấu `@Configuration` của riêng bạn, như mô tả trong tài liệu API của [`@EnableWebMvc`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/web/servlet/config/annotation/EnableWebMvc.html).

## Conversion Service của Spring MVC (Spring MVC Conversion Service)

Spring MVC dùng một [`ConversionService`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/core/convert/ConversionService.html) khác với cái dùng để chuyển đổi giá trị từ file `application.properties` hoặc `application.yaml`. Điều này có nghĩa là các converter cho [`Period`](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/time/Period.html), [`Duration`](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/time/Duration.html) và [`DataSize`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/util/unit/DataSize.html) không có sẵn, và các annotation [`@DurationUnit`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/convert/DurationUnit.html) và [`@DataSizeUnit`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/convert/DataSizeUnit.html) sẽ bị bỏ qua.

Nếu bạn muốn tùy chỉnh [`ConversionService`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/core/convert/ConversionService.html) mà Spring MVC dùng, bạn có thể cung cấp một bean [`WebMvcConfigurer`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/web/servlet/config/annotation/WebMvcConfigurer.html) có method `addFormatters`. Từ method này bạn có thể đăng ký bất kỳ converter nào bạn muốn, hoặc ủy quyền cho các static method có sẵn trên [`ApplicationConversionService`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/convert/ApplicationConversionService.html).

Việc chuyển đổi cũng có thể được tùy chỉnh bằng các configuration property `spring.mvc.format.*`. Khi không được cấu hình, các giá trị mặc định sau được dùng:

| Property | `DateTimeFormatter` | Định dạng cho |
|---|---|---|
| `spring.mvc.format.date` | `ofLocalizedDate(FormatStyle.SHORT)` | `java.util.Date` và [`LocalDate`](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/time/LocalDate.html) |
| `spring.mvc.format.time` | `ofLocalizedTime(FormatStyle.SHORT)` | [`LocalTime`](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/time/LocalTime.html) và [`OffsetTime`](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/time/OffsetTime.html) của java.time |
| `spring.mvc.format.date-time` | `ofLocalizedDateTime(FormatStyle.SHORT)` | [`LocalDateTime`](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/time/LocalDateTime.html), [`OffsetDateTime`](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/time/OffsetDateTime.html) và [`ZonedDateTime`](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/time/ZonedDateTime.html) của java.time |

## HttpMessageConverters

Spring MVC dùng interface [`HttpMessageConverter`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/http/converter/HttpMessageConverter.html) để chuyển đổi HTTP request và response. Các mặc định hợp lý đã có sẵn. Ví dụ, object có thể được tự động chuyển thành JSON (dùng thư viện Jackson) hoặc XML (dùng Jackson XML extension nếu có, hoặc dùng JAXB nếu không có Jackson XML extension). Mặc định, chuỗi được mã hóa bằng `UTF-8`.

Mọi bean [`HttpMessageConverter`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/http/converter/HttpMessageConverter.html) có trong context đều được thêm vào danh sách converter. Bạn cũng có thể ghi đè các converter mặc định theo cách tương tự.

Nếu bạn cần thêm hoặc tùy chỉnh converter, bạn có thể khai báo một hoặc nhiều [`ClientHttpMessageConvertersCustomizer`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/http/converter/autoconfigure/ClientHttpMessageConvertersCustomizer.html) hoặc [`ServerHttpMessageConvertersCustomizer`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/http/converter/autoconfigure/ServerHttpMessageConvertersCustomizer.html) dưới dạng bean. Ở đó, bạn có thể chọn các instance converter nên được thêm vào trước các converter mặc định (`addCustomConverter`) hay nên ghi đè một converter mặc định cụ thể (như `withJsonConverter`).

Xem ví dụ sau:

**Java**

```java
import java.text.SimpleDateFormat;

import tools.jackson.databind.json.JsonMapper;

import org.springframework.boot.http.converter.autoconfigure.ClientHttpMessageConvertersCustomizer;
import org.springframework.boot.http.converter.autoconfigure.ServerHttpMessageConvertersCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.converter.HttpMessageConverters.ClientBuilder;
import org.springframework.http.converter.HttpMessageConverters.ServerBuilder;
import org.springframework.http.converter.json.JacksonJsonHttpMessageConverter;

@Configuration(proxyBeanMethods = false)
public class MyHttpMessageConvertersConfiguration {

	@Bean
	public ClientHttpMessageConvertersCustomizer myClientConvertersCustomizer() {
		return (clientBuilder) -> clientBuilder.addCustomConverter(new AdditionalHttpMessageConverter())
			.addCustomConverter(new AnotherHttpMessageConverter());
	}

	@Bean
	public JacksonConverterCustomizer jacksonConverterCustomizer() {
		JsonMapper jsonMapper = JsonMapper.builder().defaultDateFormat(new SimpleDateFormat("yyyy-MM")).build();
		return new JacksonConverterCustomizer(jsonMapper);
	}

	// contribute a custom JSON converter to both client and server
	static class JacksonConverterCustomizer
			implements ClientHttpMessageConvertersCustomizer, ServerHttpMessageConvertersCustomizer {

		private final JsonMapper jsonMapper;

		JacksonConverterCustomizer(JsonMapper jsonMapper) {
			this.jsonMapper = jsonMapper;
		}

		@Override
		public void customize(ClientBuilder builder) {
			builder.withJsonConverter(new JacksonJsonHttpMessageConverter(this.jsonMapper));
		}

		@Override
		public void customize(ServerBuilder builder) {
			builder.withJsonConverter(new JacksonJsonHttpMessageConverter(this.jsonMapper));
		}

	}

}
```

**Kotlin**

```kotlin
import org.springframework.boot.http.converter.autoconfigure.ClientHttpMessageConvertersCustomizer
import org.springframework.boot.http.converter.autoconfigure.ServerHttpMessageConvertersCustomizer
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.http.converter.HttpMessageConverters
import org.springframework.http.converter.json.JacksonJsonHttpMessageConverter
import tools.jackson.databind.json.JsonMapper
import java.text.SimpleDateFormat

@Configuration(proxyBeanMethods = false)
class MyHttpMessageConvertersConfiguration {

	@Bean
	fun myClientConvertersCustomizer(): ClientHttpMessageConvertersCustomizer {
		return ClientHttpMessageConvertersCustomizer { clientBuilder: HttpMessageConverters.ClientBuilder ->
			clientBuilder
				.addCustomConverter(AdditionalHttpMessageConverter())
				.addCustomConverter(AnotherHttpMessageConverter())
		}
	}

	@Bean
	fun jacksonConverterCustomizer(): JacksonConverterCustomizer {
		val jsonMapper = JsonMapper.builder()
			.defaultDateFormat(SimpleDateFormat("yyyy-MM"))
			.build()
		return JacksonConverterCustomizer(jsonMapper)
	}

	// contribute a custom JSON converter to both client and server
	class JacksonConverterCustomizer(private val jsonMapper: JsonMapper) :
		ClientHttpMessageConvertersCustomizer, ServerHttpMessageConvertersCustomizer {

		override fun customize(builder: HttpMessageConverters.ClientBuilder) {
			builder.withJsonConverter(JacksonJsonHttpMessageConverter(this.jsonMapper))
		}

		override fun customize(builder: HttpMessageConverters.ServerBuilder) {
			builder.withJsonConverter(JacksonJsonHttpMessageConverter(this.jsonMapper))
		}
	}

}
```

*(Ghi chú người dịch: `// contribute a custom JSON converter to both client and server` = "đóng góp một JSON converter tùy chỉnh cho cả client và server".)*

## MessageCodesResolver

Spring MVC có một chiến lược để sinh mã lỗi (error code) nhằm hiển thị thông báo lỗi từ các lỗi binding: [`MessageCodesResolver`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/validation/MessageCodesResolver.html). Nếu bạn đặt property `spring.mvc.message-codes-resolver-format` là `PREFIX_ERROR_CODE` hoặc `POSTFIX_ERROR_CODE`, Spring Boot sẽ tạo một cái cho bạn (xem enum trong [`DefaultMessageCodesResolver.Format`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/validation/DefaultMessageCodesResolver.Format.html)).

## Nội dung tĩnh (Static Content)

Mặc định, Spring Boot phục vụ nội dung tĩnh từ một thư mục tên `/static` (hoặc `/public`, `/resources`, `/META-INF/resources`) trên classpath, hoặc từ gốc của [`ServletContext`](https://jakarta.ee/specifications/servlet/6.1/apidocs/jakarta.servlet/jakarta/servlet/ServletContext.html). Nó dùng [`ResourceHttpRequestHandler`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/web/servlet/resource/ResourceHttpRequestHandler.html) của Spring MVC, nên bạn có thể thay đổi hành vi đó bằng cách thêm [`WebMvcConfigurer`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/web/servlet/config/annotation/WebMvcConfigurer.html) của riêng mình và override method `addResourceHandlers`.

Trong một web application độc lập (stand-alone), default servlet của container không được bật. Có thể bật nó bằng property `server.servlet.register-default-servlet`.

Default servlet đóng vai trò dự phòng (fallback), phục vụ nội dung từ gốc của [`ServletContext`](https://jakarta.ee/specifications/servlet/6.1/apidocs/jakarta.servlet/jakarta/servlet/ServletContext.html) nếu Spring quyết định không xử lý request. Hầu như việc này không xảy ra (trừ khi bạn sửa cấu hình MVC mặc định), vì Spring luôn có thể xử lý request thông qua [`DispatcherServlet`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/web/servlet/DispatcherServlet.html).

Mặc định, resource được ánh xạ trên `/**`, nhưng bạn có thể điều chỉnh bằng property `spring.mvc.static-path-pattern`. Ví dụ, chuyển toàn bộ resource sang `/resources/**` có thể làm như sau:

**Properties**

```properties
spring.mvc.static-path-pattern=/resources/**
```

**YAML**

```yaml
spring:
  mvc:
    static-path-pattern: "/resources/**"
```

Bạn cũng có thể tùy chỉnh vị trí static resource bằng property `spring.web.resources.static-locations` (thay giá trị mặc định bằng một danh sách vị trí thư mục). Đường dẫn gốc của servlet context, `"/"`, cũng được tự động thêm vào làm một vị trí.

Ngoài các vị trí static resource "chuẩn" đã nói ở trên, có một trường hợp đặc biệt dành cho [nội dung Webjars](https://www.webjars.org/). Mặc định, mọi resource có đường dẫn trong `/webjars/**` được phục vụ từ file jar nếu chúng được đóng gói theo định dạng Webjars. Đường dẫn này có thể tùy chỉnh bằng property `spring.mvc.webjars-path-pattern`.

> **TIP:** Đừng dùng thư mục `src/main/webapp` nếu ứng dụng của bạn được đóng gói dạng jar. Dù thư mục này là một chuẩn phổ biến, nó **chỉ** hoạt động với đóng gói war, và bị hầu hết các build tool âm thầm bỏ qua nếu bạn tạo jar.

Spring Boot cũng hỗ trợ các tính năng xử lý resource nâng cao do Spring MVC cung cấp, cho phép các use case như cache-busting cho static resource hoặc dùng URL không phụ thuộc phiên bản (version agnostic) cho Webjars.

Để dùng URL không phụ thuộc phiên bản cho Webjars, hãy thêm dependency `org.webjars:webjars-locator-lite`. Sau đó khai báo Webjar của bạn. Lấy jQuery làm ví dụ, thêm `"/webjars/jquery/jquery.min.js"` sẽ cho ra `"/webjars/jquery/x.y.z/jquery.min.js"`, trong đó `x.y.z` là phiên bản Webjar.

Để dùng cache busting, cấu hình sau thiết lập giải pháp cache busting cho mọi static resource, thực chất là thêm một content hash vào URL, chẳng hạn `<link href="/css/spring-2a2d595e6ed9a0b24f027f2b63b134d6.css"/>`:

**Properties**

```properties
spring.web.resources.chain.strategy.content.enabled=true
spring.web.resources.chain.strategy.content.paths=/**
```

**YAML**

```yaml
spring:
  web:
    resources:
      chain:
        strategy:
          content:
            enabled: true
            paths: "/**"
```

> **NOTE:** Link tới resource được viết lại trong template lúc chạy, nhờ một [`ResourceUrlEncodingFilter`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/web/servlet/resource/ResourceUrlEncodingFilter.html) được auto-configure cho Thymeleaf và FreeMarker. Bạn nên tự khai báo filter này khi dùng JSP. Các template engine khác hiện chưa được hỗ trợ tự động, nhưng có thể hỗ trợ bằng các macro/helper template tùy chỉnh và việc dùng [`ResourceUrlProvider`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/web/servlet/resource/ResourceUrlProvider.html).

Khi load resource động, ví dụ bằng một JavaScript module loader, việc đổi tên file là không khả thi. Vì vậy các chiến lược khác cũng được hỗ trợ và có thể kết hợp với nhau. Chiến lược "fixed" thêm một chuỗi phiên bản tĩnh vào URL mà không đổi tên file, như ví dụ sau:

**Properties**

```properties
spring.web.resources.chain.strategy.content.enabled=true
spring.web.resources.chain.strategy.content.paths=/**
spring.web.resources.chain.strategy.fixed.enabled=true
spring.web.resources.chain.strategy.fixed.paths=/js/lib/
spring.web.resources.chain.strategy.fixed.version=v12
```

**YAML**

```yaml
spring:
  web:
    resources:
      chain:
        strategy:
          content:
            enabled: true
            paths: "/**"
          fixed:
            enabled: true
            paths: "/js/lib/"
            version: "v12"
```

Với cấu hình này, các JavaScript module nằm dưới `"/js/lib/"` dùng chiến lược phiên bản cố định (`"/v12/js/lib/mymodule.js"`), trong khi các resource khác vẫn dùng chiến lược content (`<link href="/css/spring-2a2d595e6ed9a0b24f027f2b63b134d6.css"/>`).

Xem [`WebProperties.Resources`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/autoconfigure/web/WebProperties.Resources.html) để biết thêm các option được hỗ trợ.

> **TIP:** Tính năng này đã được mô tả kỹ trong một [bài blog](https://spring.io/blog/2014/07/24/spring-framework-4-1-handling-static-web-resources) riêng và trong [tài liệu reference](https://docs.spring.io/spring-framework/reference/7.1/web/webmvc/mvc-config/static-resources.html) của Spring Framework.

## Trang chào mừng (Welcome Page)

Spring Boot hỗ trợ cả welcome page tĩnh và welcome page dạng template. Trước tiên nó tìm file `index.html` trong các vị trí static content đã cấu hình. Nếu không thấy, nó tìm template `index`. Nếu tìm thấy một trong hai, nó sẽ tự động được dùng làm welcome page của ứng dụng.

Đây chỉ là phương án dự phòng cho các route index thực sự do ứng dụng định nghĩa. Thứ tự được xác định bởi thứ tự các bean [`HandlerMapping`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/web/servlet/HandlerMapping.html), mặc định như sau:

| HandlerMapping | Xử lý |
|---|---|
| `RouterFunctionMapping` | Các endpoint khai báo bằng bean [`RouterFunction`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/web/servlet/function/RouterFunction.html) |
| `RequestMappingHandlerMapping` | Các endpoint khai báo trong bean [`@Controller`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/stereotype/Controller.html) |
| `WelcomePageHandlerMapping` | Hỗ trợ welcome page |

## Favicon tùy chỉnh (Custom Favicon)

Giống các static resource khác, Spring Boot kiểm tra file `favicon.ico` trong các vị trí static content đã cấu hình. Nếu có file đó, nó sẽ tự động được dùng làm favicon của ứng dụng.

## Path matching và content negotiation (Path Matching and Content Negotiation)

Spring MVC có thể ánh xạ HTTP request tới handler bằng cách xem đường dẫn request và so khớp với các mapping định nghĩa trong ứng dụng (ví dụ các annotation [`@GetMapping`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/web/bind/annotation/GetMapping.html) trên method của Controller).

Spring Boot chọn tắt suffix pattern matching theo mặc định, nghĩa là các request như `"GET /projects/spring-boot.json"` sẽ không khớp với mapping `@GetMapping("/projects/spring-boot")`. Đây được coi là một [best practice cho ứng dụng Spring MVC](https://docs.spring.io/spring-framework/reference/7.1/web/webmvc/mvc-controller/ann-requestmapping.html#mvc-ann-requestmapping-rfd). Trước đây tính năng này chủ yếu hữu ích cho các HTTP client không gửi request header "Accept" đúng; khi đó ta cần đảm bảo gửi đúng Content Type cho client. Ngày nay, Content Negotiation đáng tin cậy hơn nhiều.

Có những cách khác để xử lý các HTTP client không gửi header "Accept" đúng một cách nhất quán. Thay vì dùng suffix matching, ta có thể dùng một query parameter để đảm bảo các request như `"GET /projects/spring-boot?format=json"` được ánh xạ tới `@GetMapping("/projects/spring-boot")`:

**Properties**

```properties
spring.mvc.contentnegotiation.favor-parameter=true
```

**YAML**

```yaml
spring:
  mvc:
    contentnegotiation:
      favor-parameter: true
```

Hoặc nếu bạn muốn dùng tên parameter khác:

**Properties**

```properties
spring.mvc.contentnegotiation.favor-parameter=true
spring.mvc.contentnegotiation.parameter-name=myparam
```

**YAML**

```yaml
spring:
  mvc:
    contentnegotiation:
      favor-parameter: true
      parameter-name: "myparam"
```

Hầu hết các media type chuẩn đều được hỗ trợ sẵn, nhưng bạn cũng có thể định nghĩa media type mới:

**Properties**

```properties
spring.mvc.contentnegotiation.media-types.markdown=text/markdown
```

**YAML**

```yaml
spring:
  mvc:
    contentnegotiation:
      media-types:
        markdown: "text/markdown"
```

Spring Boot dùng chiến lược [`PathPatternParser`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/web/util/pattern/PathPatternParser.html) để so khớp đường dẫn request với controller. [`PathPatternParser`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/web/util/pattern/PathPatternParser.html) là một [implementation được tối ưu](https://spring.io/blog/2020/06/30/url-matching-with-pathpattern-in-spring-mvc), nhưng hạn chế việc dùng [một số biến thể path pattern](https://docs.spring.io/spring-framework/reference/7.1/web/webmvc/mvc-controller/ann-requestmapping.html#mvc-ann-requestmapping-uri-templates). Nó cũng không tương thích với việc cấu hình [`DispatcherServlet`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/web/servlet/DispatcherServlet.html) với một tiền tố đường dẫn (`spring.mvc.servlet.path`).

Spring MVC sẽ ném [`NoHandlerFoundException`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/web/servlet/NoHandlerFoundException.html) nếu không tìm thấy handler cho một request. Lưu ý rằng, mặc định, [việc phục vụ nội dung tĩnh](#nội-dung-tĩnh-static-content) được ánh xạ tới `/**` và do đó sẽ cung cấp handler cho mọi request. Nếu không có nội dung tĩnh nào, [`ResourceHttpRequestHandler`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/web/servlet/resource/ResourceHttpRequestHandler.html) sẽ ném [`NoResourceFoundException`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/web/servlet/resource/NoResourceFoundException.html). Để [`NoHandlerFoundException`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/web/servlet/NoHandlerFoundException.html) được ném ra, hãy đặt `spring.mvc.static-path-pattern` thành một giá trị cụ thể hơn như `/resources/**`, hoặc đặt `spring.web.resources.add-mappings` thành `false` để tắt hoàn toàn việc phục vụ nội dung tĩnh.

## ConfigurableWebBindingInitializer

Spring MVC dùng một [`WebBindingInitializer`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/web/bind/support/WebBindingInitializer.html) để khởi tạo một [`WebDataBinder`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/web/bind/WebDataBinder.html) cho một request cụ thể. Nếu bạn tạo [`@Bean`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/context/annotation/Bean.html) [`ConfigurableWebBindingInitializer`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/web/bind/support/ConfigurableWebBindingInitializer.html) của riêng mình, Spring Boot sẽ tự động cấu hình Spring MVC để dùng nó.

## Template engine (Template Engines)

Ngoài REST web service, bạn cũng có thể dùng Spring MVC để phục vụ nội dung HTML động. Spring MVC hỗ trợ nhiều công nghệ template, gồm Thymeleaf, FreeMarker và JSP. Ngoài ra, nhiều template engine khác cũng có tích hợp Spring MVC riêng.

Spring Boot có hỗ trợ auto-configuration cho các template engine sau:

- [FreeMarker](https://freemarker.apache.org/docs/)
- [Groovy](https://docs.groovy-lang.org/docs/next/html/documentation/template-engines.html#_the_markuptemplateengine)
- [Thymeleaf](https://www.thymeleaf.org)
- [Mustache](https://mustache.github.io/)

> **TIP:** Nếu có thể, nên tránh dùng JSP. Có một số [hạn chế đã biết](https://docs.spring.io/spring-boot/reference/web/servlet.html#web.servlet.embedded-container.jsp-limitations) khi dùng chúng với servlet container nhúng.

Khi bạn dùng một trong các template engine này với cấu hình mặc định, template của bạn được tự động lấy từ `src/main/resources/templates`.

> **TIP:** Tùy theo cách bạn chạy ứng dụng, IDE có thể sắp xếp classpath khác nhau. Chạy ứng dụng trong IDE từ method main cho ra thứ tự khác với khi chạy bằng Maven, Gradle hoặc từ jar đã đóng gói. Điều này có thể khiến Spring Boot không tìm thấy template mong đợi. Nếu gặp vấn đề này, bạn có thể sắp xếp lại classpath trong IDE để đặt class và resource của module lên trước.
