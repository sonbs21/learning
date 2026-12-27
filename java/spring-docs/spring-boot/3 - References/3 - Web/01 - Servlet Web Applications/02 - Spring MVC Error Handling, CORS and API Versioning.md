# Spring MVC: xử lý lỗi, CORS và API versioning (Error Handling, CORS Support, API Versioning)

> Nguồn: <https://docs.spring.io/spring-boot/reference/web/servlet.html#web.servlet.spring-mvc.error-handling>
>
> *(Ghi chú người dịch: file này là phần tiếp theo của mục "The Spring Web MVC Framework" trong [01 - Spring Web MVC Framework.md](01%20-%20Spring%20Web%20MVC%20Framework.md), được tách ra cho dễ đọc.)*

## Xử lý lỗi (Error Handling)

Mặc định, Spring Boot cung cấp một mapping `/error` xử lý mọi lỗi một cách hợp lý, và nó được đăng ký làm trang lỗi "toàn cục" (global) trong servlet container. Với client là máy, nó trả về một JSON response chứa chi tiết lỗi, HTTP status và thông điệp exception. Với client là trình duyệt, có một view lỗi "whitelabel" hiển thị cùng dữ liệu đó ở dạng HTML (để tùy chỉnh, hãy thêm một [`View`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/web/servlet/View.html) được resolve thành `error`).

Có một số property `spring.web.error` có thể đặt nếu bạn muốn tùy chỉnh hành vi xử lý lỗi mặc định. Xem mục [Web Properties](https://docs.spring.io/spring-boot/appendix/application-properties/index.html#appendix.application-properties.web) trong Phụ lục.

Để thay thế hoàn toàn hành vi mặc định, bạn có thể implement [`ErrorController`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/webmvc/error/ErrorController.html) và đăng ký một bean definition kiểu đó, hoặc thêm một bean kiểu [`ErrorAttributes`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/webmvc/error/ErrorAttributes.html) để dùng cơ chế sẵn có nhưng thay thế nội dung.

> **TIP:** [`BasicErrorController`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/webmvc/autoconfigure/error/BasicErrorController.html) có thể dùng làm base class cho một [`ErrorController`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/webmvc/error/ErrorController.html) tùy chỉnh. Điều này đặc biệt hữu ích nếu bạn muốn thêm handler cho một content type mới (mặc định là xử lý riêng `text/html` và cung cấp phương án dự phòng cho mọi thứ khác). Để làm vậy, hãy extend [`BasicErrorController`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/webmvc/autoconfigure/error/BasicErrorController.html), thêm một public method có [`@RequestMapping`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/web/bind/annotation/RequestMapping.html) với thuộc tính `produces`, và tạo một bean thuộc kiểu mới của bạn.

Kể từ Spring Framework 6.0, [RFC 9457 Problem Details](https://docs.spring.io/spring-framework/reference/7.1/web/webmvc/mvc-ann-rest-exceptions.html) được hỗ trợ. Spring MVC có thể tạo thông báo lỗi tùy chỉnh với media type `application/problem+json`, như:

```json
{
	"type": "https://example.org/problems/unknown-project",
	"title": "Unknown project",
	"status": 404,
	"detail": "No project found for id 'spring-unknown'",
	"instance": "/projects/spring-unknown"
}
```

Có thể bật tính năng này bằng cách đặt `spring.mvc.problemdetails.enabled` thành `true`.

Bạn cũng có thể định nghĩa một class được đánh dấu [`@ControllerAdvice`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/web/bind/annotation/ControllerAdvice.html) để tùy chỉnh tài liệu JSON trả về cho một controller và/hoặc kiểu exception cụ thể, như ví dụ sau:

**Java**

```java
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

@ControllerAdvice(basePackageClasses = SomeController.class)
public class MyControllerAdvice extends ResponseEntityExceptionHandler {

	@ResponseBody
	@ExceptionHandler(MyException.class)
	public ResponseEntity<?> handleControllerException(HttpServletRequest request, Throwable ex) {
		HttpStatus status = getStatus(request);
		return new ResponseEntity<>(new MyErrorBody(status.value(), ex.getMessage()), status);
	}

	private HttpStatus getStatus(HttpServletRequest request) {
		Integer code = (Integer) request.getAttribute(RequestDispatcher.ERROR_STATUS_CODE);
		HttpStatus status = HttpStatus.resolve(code);
		return (status != null) ? status : HttpStatus.INTERNAL_SERVER_ERROR;
	}

}
```

**Kotlin**

```kotlin
import jakarta.servlet.RequestDispatcher
import jakarta.servlet.http.HttpServletRequest
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.ControllerAdvice
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.ResponseBody
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler

@ControllerAdvice(basePackageClasses = [SomeController::class])
class MyControllerAdvice : ResponseEntityExceptionHandler() {

	@ResponseBody
	@ExceptionHandler(MyException::class)
	fun handleControllerException(request: HttpServletRequest, ex: Throwable): ResponseEntity<*> {
		val status = getStatus(request)
		return ResponseEntity(MyErrorBody(status.value(), ex.message), status)
	}

	private fun getStatus(request: HttpServletRequest): HttpStatus {
		val code = request.getAttribute(RequestDispatcher.ERROR_STATUS_CODE) as Int
		val status = HttpStatus.resolve(code)
		return status ?: HttpStatus.INTERNAL_SERVER_ERROR
	}

}
```

Trong ví dụ trên, nếu `MyException` bị ném ra bởi một controller được định nghĩa trong cùng package với `SomeController`, thì biểu diễn JSON của POJO `MyErrorBody` sẽ được dùng thay cho biểu diễn [`ErrorAttributes`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/webmvc/error/ErrorAttributes.html).

Trong một số trường hợp, các lỗi được xử lý ở cấp controller không được ghi nhận bởi web observation hay [hạ tầng metrics](https://docs.spring.io/spring-boot/reference/actuator/metrics.html#actuator.metrics.supported.spring-mvc). Ứng dụng có thể đảm bảo các exception đó được ghi nhận cùng observation bằng cách [đặt exception đã xử lý vào observation context](https://docs.spring.io/spring-framework/reference/7.1/integration/observability.html#observability.http-server.servlet).

### Trang lỗi tùy chỉnh (Custom Error Pages)

Nếu bạn muốn hiển thị một trang lỗi HTML tùy chỉnh cho một status code nhất định, bạn có thể thêm một file vào thư mục `/error`. Trang lỗi có thể là HTML tĩnh (tức là đặt trong bất kỳ thư mục static resource nào) hoặc được dựng bằng template. Tên file nên là chính xác status code hoặc một mặt nạ dãy (series mask).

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

Để ánh xạ mọi lỗi `5xx` bằng một template FreeMarker, cấu trúc thư mục sẽ như sau:

```
src/
 +- main/
     +- java/
     |   + <source code>
     +- resources/
         +- templates/
             +- error/
             |   +- 5xx.ftlh
             +- <other templates>
```

Với các ánh xạ phức tạp hơn, bạn cũng có thể thêm các bean implement interface [`ErrorViewResolver`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/webmvc/autoconfigure/error/ErrorViewResolver.html), như ví dụ sau:

**Java**

```java
import java.util.Map;

import jakarta.servlet.http.HttpServletRequest;

import org.springframework.boot.webmvc.autoconfigure.error.ErrorViewResolver;
import org.springframework.http.HttpStatus;
import org.springframework.web.servlet.ModelAndView;

public class MyErrorViewResolver implements ErrorViewResolver {

	@Override
	public ModelAndView resolveErrorView(HttpServletRequest request, HttpStatus status, Map<String, Object> model) {
		// Use the request or status to optionally return a ModelAndView
		if (status == HttpStatus.INSUFFICIENT_STORAGE) {
			// We could add custom model values here
			return new ModelAndView("myview");
		}
		return null;
	}

}
```

**Kotlin**

```kotlin
import jakarta.servlet.http.HttpServletRequest
import org.springframework.boot.webmvc.autoconfigure.error.ErrorViewResolver
import org.springframework.http.HttpStatus
import org.springframework.web.servlet.ModelAndView

class MyErrorViewResolver : ErrorViewResolver {

	override fun resolveErrorView(request: HttpServletRequest, status: HttpStatus,
			model: Map<String, Any>): ModelAndView? {
		// Use the request or status to optionally return a ModelAndView
		if (status == HttpStatus.INSUFFICIENT_STORAGE) {
			// We could add custom model values here
			return ModelAndView("myview")
		}
		return null
	}

}
```

*(Ghi chú người dịch: `// Use the request or status to optionally return a ModelAndView` = "Dùng request hoặc status để (tùy chọn) trả về một ModelAndView"; `// We could add custom model values here` = "Có thể thêm các giá trị model tùy chỉnh ở đây".)*

Bạn cũng có thể dùng các tính năng Spring MVC thông thường như [các method `@ExceptionHandler`](https://docs.spring.io/spring-framework/reference/7.1/web/webmvc/mvc-servlet/exceptionhandlers.html) và [`@ControllerAdvice`](https://docs.spring.io/spring-framework/reference/7.1/web/webmvc/mvc-controller/ann-advice.html). Khi đó [`ErrorController`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/webmvc/error/ErrorController.html) sẽ nhận mọi exception chưa được xử lý.

### Ánh xạ trang lỗi bên ngoài Spring MVC (Mapping Error Pages Outside of Spring MVC)

Với các ứng dụng không dùng Spring MVC, bạn có thể dùng interface [`ErrorPageRegistrar`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/web/error/ErrorPageRegistrar.html) để đăng ký trực tiếp các instance [`ErrorPage`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/web/error/ErrorPage.html). Lớp trừu tượng này làm việc trực tiếp với servlet container nhúng bên dưới, và hoạt động kể cả khi bạn không có [`DispatcherServlet`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/web/servlet/DispatcherServlet.html) của Spring MVC.

**Java**

```java
import org.springframework.boot.web.error.ErrorPage;
import org.springframework.boot.web.error.ErrorPageRegistrar;
import org.springframework.boot.web.error.ErrorPageRegistry;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;

@Configuration(proxyBeanMethods = false)
public class MyErrorPagesConfiguration {

	@Bean
	public ErrorPageRegistrar errorPageRegistrar() {
		return this::registerErrorPages;
	}

	private void registerErrorPages(ErrorPageRegistry registry) {
		registry.addErrorPages(new ErrorPage(HttpStatus.BAD_REQUEST, "/400"));
	}

}
```

**Kotlin**

```kotlin
import org.springframework.boot.web.error.ErrorPage
import org.springframework.boot.web.error.ErrorPageRegistrar
import org.springframework.boot.web.error.ErrorPageRegistry
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.http.HttpStatus

@Configuration(proxyBeanMethods = false)
class MyErrorPagesConfiguration {

	@Bean
	fun errorPageRegistrar(): ErrorPageRegistrar {
		return ErrorPageRegistrar { registry: ErrorPageRegistry -> registerErrorPages(registry) }
	}

	private fun registerErrorPages(registry: ErrorPageRegistry) {
		registry.addErrorPages(ErrorPage(HttpStatus.BAD_REQUEST, "/400"))
	}

}
```

> **NOTE:** Nếu bạn đăng ký một [`ErrorPage`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/web/error/ErrorPage.html) với một đường dẫn mà cuối cùng được xử lý bởi một [`Filter`](https://jakarta.ee/specifications/servlet/6.1/apidocs/jakarta.servlet/jakarta/servlet/Filter.html) (như thường gặp ở một số web framework không phải Spring, như Jersey và Wicket), thì [`Filter`](https://jakarta.ee/specifications/servlet/6.1/apidocs/jakarta.servlet/jakarta/servlet/Filter.html) đó phải được đăng ký tường minh là một dispatcher `ERROR`, như ví dụ sau:

**Java**

```java
import java.util.EnumSet;

import jakarta.servlet.DispatcherType;

import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration(proxyBeanMethods = false)
public class MyFilterConfiguration {

	@Bean
	public FilterRegistrationBean<MyFilter> myFilter() {
		FilterRegistrationBean<MyFilter> registration = new FilterRegistrationBean<>(new MyFilter());
		// ...
		registration.setDispatcherTypes(EnumSet.allOf(DispatcherType.class));
		return registration;
	}

}
```

**Kotlin**

```kotlin
import jakarta.servlet.DispatcherType
import org.springframework.boot.web.servlet.FilterRegistrationBean
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import java.util.EnumSet

@Configuration(proxyBeanMethods = false)
class MyFilterConfiguration {

	@Bean
	fun myFilter(): FilterRegistrationBean<MyFilter> {
		val registration = FilterRegistrationBean(MyFilter())
		// ...
		registration.setDispatcherTypes(EnumSet.allOf(DispatcherType::class.java))
		return registration
	}

}
```

Lưu ý rằng [`FilterRegistrationBean`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/web/servlet/FilterRegistrationBean.html) mặc định không bao gồm dispatcher type `ERROR`.

### Xử lý lỗi khi deploy WAR (Error Handling in a WAR Deployment)

Khi được deploy lên servlet container, Spring Boot dùng error page filter của nó để chuyển tiếp (forward) request có status lỗi tới trang lỗi phù hợp. Điều này cần thiết vì đặc tả servlet không cung cấp API để đăng ký trang lỗi. Tùy theo container bạn deploy file war lên và các công nghệ ứng dụng của bạn dùng, có thể cần thêm một số cấu hình.

Error page filter chỉ có thể chuyển tiếp request tới đúng trang lỗi nếu response chưa được commit. Mặc định, WebSphere Application Server 8.0 trở lên commit response khi method service của servlet hoàn tất thành công. Bạn nên tắt hành vi này bằng cách đặt `com.ibm.ws.webcontainer.invokeFlushAfterService` thành `false`.

## Hỗ trợ CORS (CORS Support)

[Cross-origin resource sharing](https://en.wikipedia.org/wiki/Cross-origin_resource_sharing) (CORS) là một [đặc tả W3C](https://www.w3.org/TR/cors/) được [hầu hết trình duyệt](https://caniuse.com/#feat=cors) implement, cho phép bạn chỉ định một cách linh hoạt loại request cross-domain nào được cho phép, thay vì dùng các cách kém an toàn và kém mạnh mẽ hơn như IFRAME hay JSONP.

Kể từ phiên bản 4.2, Spring MVC [hỗ trợ CORS](https://docs.spring.io/spring-framework/reference/7.1/web/webmvc-cors.html). Dùng [cấu hình CORS ở method controller](https://docs.spring.io/spring-framework/reference/7.1/web/webmvc-cors.html#mvc-cors-controller) với annotation [`@CrossOrigin`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/web/bind/annotation/CrossOrigin.html) trong ứng dụng Spring Boot không cần cấu hình gì đặc biệt. [Cấu hình CORS toàn cục](https://docs.spring.io/spring-framework/reference/7.1/web/webmvc-cors.html#mvc-cors-global) có thể được định nghĩa bằng cách đăng ký một bean [`WebMvcConfigurer`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/web/servlet/config/annotation/WebMvcConfigurer.html) với method `addCorsMappings(CorsRegistry)` tùy chỉnh, như ví dụ sau:

**Java**

```java
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration(proxyBeanMethods = false)
public class MyCorsConfiguration {

	@Bean
	public WebMvcConfigurer corsConfigurer() {
		return new WebMvcConfigurer() {

			@Override
			public void addCorsMappings(CorsRegistry registry) {
				registry.addMapping("/api/**");
			}

		};
	}

}
```

**Kotlin**

```kotlin
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.web.servlet.config.annotation.CorsRegistry
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer

@Configuration(proxyBeanMethods = false)
class MyCorsConfiguration {

	@Bean
	fun corsConfigurer(): WebMvcConfigurer {
		return object : WebMvcConfigurer {
			override fun addCorsMappings(registry: CorsRegistry) {
				registry.addMapping("/api/**")
			}
		}
	}

}
```

## API versioning (API Versioning)

Spring MVC hỗ trợ API versioning, có thể dùng để phát triển một HTTP API theo thời gian. Cùng một đường dẫn `@Controller` có thể được ánh xạ nhiều lần để hỗ trợ các phiên bản API khác nhau.

Để biết thêm chi tiết, xem [tài liệu reference của Spring Framework](https://docs.spring.io/spring-framework/reference/7.1/web/webmvc/mvc-controller/ann-requestmapping.html#mvc-ann-requestmapping-version).

Sau khi đã thêm mapping, bạn cần cấu hình thêm Spring MVC để nó có thể dùng thông tin phiên bản được gửi kèm request. Thông thường, phiên bản được gửi dưới dạng HTTP header, query parameter, parameter của media type, hoặc là một phần của đường dẫn.

Để cấu hình Spring MVC, bạn có thể dùng một bean [`WebMvcConfigurer`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/web/servlet/config/annotation/WebMvcConfigurer.html) và override method `configureApiVersioning(…)`, hoặc dùng property.

Ví dụ, cấu hình sau sẽ dùng HTTP header `X-Version` để lấy thông tin phiên bản, và mặc định là `1.0.0` khi không có header nào được gửi.

**Properties**

```properties
spring.mvc.apiversion.default=1.0.0
spring.mvc.apiversion.use.header=X-Version
```

**YAML**

```yaml
spring:
  mvc:
    apiversion:
      default: 1.0.0
      use:
        header: X-Version
```

> **NOTE:** Nếu thiết lập của bạn cần nhiều chiến lược, chẳng hạn header và query parameter, hãy cân nhắc khai báo thứ tự bằng code bằng cách override method `configureApiVersioning`.

Để kiểm soát đầy đủ hơn, bạn cũng có thể định nghĩa các bean [`ApiVersionResolver`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/web/accept/ApiVersionResolver.html), [`ApiVersionParser`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/web/accept/ApiVersionParser.html) và [`ApiVersionDeprecationHandler`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/web/accept/ApiVersionDeprecationHandler.html), chúng sẽ được inject vào cấu hình Spring MVC được auto-configure.

> **TIP:** API versioning cũng được hỗ trợ với cả `WebClient` và `RestClient`. Xem [API Versioning](https://docs.spring.io/spring-boot/reference/io/rest-client.html#io.rest-client.apiversioning) để biết chi tiết.
