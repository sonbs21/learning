# JAX-RS và Jersey (JAX-RS and Jersey)

> Nguồn: <https://docs.spring.io/spring-boot/reference/web/servlet.html#web.servlet.jersey>

Nếu bạn thích mô hình lập trình JAX-RS cho các REST endpoint, bạn có thể dùng một trong các implementation có sẵn thay cho Spring MVC. [Jersey](https://jersey.github.io/) và [Apache CXF](https://cxf.apache.org/) hoạt động khá tốt ngay khi dùng. CXF yêu cầu bạn đăng ký [`Servlet`](https://jakarta.ee/specifications/servlet/6.1/apidocs/jakarta.servlet/jakarta/servlet/Servlet.html) hoặc [`Filter`](https://jakarta.ee/specifications/servlet/6.1/apidocs/jakarta.servlet/jakarta/servlet/Filter.html) của nó dưới dạng một [`@Bean`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/context/annotation/Bean.html) trong application context. Jersey có một số hỗ trợ Spring gốc, nên chúng tôi cũng cung cấp hỗ trợ auto-configuration cho nó trong Spring Boot, kèm theo một starter.

Để bắt đầu với Jersey, hãy thêm dependency `spring-boot-starter-jersey`, sau đó bạn cần một [`@Bean`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/context/annotation/Bean.html) kiểu [`ResourceConfig`](https://javadoc.io/doc/org.glassfish.jersey.core/jersey-server/4.0.3/org/glassfish/jersey/server/ResourceConfig.html), trong đó bạn đăng ký mọi endpoint, như ví dụ sau:

**Java**

```java
import org.glassfish.jersey.server.ResourceConfig;

import org.springframework.stereotype.Component;

@Component
public class MyJerseyConfig extends ResourceConfig {

	public MyJerseyConfig() {
		register(MyEndpoint.class);
	}

}
```

**Kotlin**

```kotlin
import org.glassfish.jersey.server.ResourceConfig
import org.springframework.stereotype.Component

@Component
class MyJerseyConfig : ResourceConfig() {

	init {
		register(MyEndpoint::class.java)
	}

}
```

> **WARNING:** Khả năng quét (scan) các executable archive của Jersey khá hạn chế. Ví dụ, nó không thể quét endpoint trong một package nằm trong [file jar thực thi hoàn chỉnh (fully executable jar)](https://docs.spring.io/spring-boot/how-to/deployment/installing.html) hoặc trong `WEB-INF/classes` khi chạy một file war thực thi. Để tránh hạn chế này, không nên dùng method `packages`, và nên đăng ký từng endpoint riêng lẻ bằng method `register`, như ví dụ trên.

Để tùy chỉnh nâng cao hơn, bạn cũng có thể đăng ký số lượng tùy ý các bean implement [`ResourceConfigCustomizer`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/jersey/autoconfigure/ResourceConfigCustomizer.html).

Mọi endpoint được đăng ký nên là một [`@Component`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/stereotype/Component.html) có các annotation HTTP resource (`@GET` và các annotation khác), như ví dụ sau:

**Java**

```java
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;

import org.springframework.stereotype.Component;

@Component
@Path("/hello")
public class MyEndpoint {

	@GET
	public String message() {
		return "Hello";
	}

}
```

**Kotlin**

```kotlin
import jakarta.ws.rs.GET
import jakarta.ws.rs.Path
import org.springframework.stereotype.Component

@Component
@Path("/hello")
class MyEndpoint {

	@GET
	fun message(): String {
		return "Hello"
	}

}
```

Vì [`@Endpoint`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/actuate/endpoint/annotation/Endpoint.html) là một Spring [`@Component`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/stereotype/Component.html), vòng đời của nó do Spring quản lý, và bạn có thể dùng annotation [`@Autowired`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/beans/factory/annotation/Autowired.html) để inject dependency và annotation [`@Value`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/beans/factory/annotation/Value.html) để inject cấu hình bên ngoài. Mặc định, Jersey servlet được đăng ký và ánh xạ tới `/*`. Bạn có thể thay đổi mapping bằng cách thêm [`@ApplicationPath`](https://jakarta.ee/specifications/restful-ws/4.0/apidocs/jakarta.ws.rs/jakarta/ws/rs/ApplicationPath.html) vào [`ResourceConfig`](https://javadoc.io/doc/org.glassfish.jersey.core/jersey-server/4.0.3/org/glassfish/jersey/server/ResourceConfig.html) của bạn.

*(Ghi chú người dịch: câu gốc viết "`@Endpoint`" nhưng ngữ cảnh đang nói về endpoint Jersey như `MyEndpoint` ở trên, vốn là một `@Component`; mình giữ nguyên link như bản gốc.)*

Mặc định, Jersey được thiết lập như một servlet trong một [`@Bean`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/context/annotation/Bean.html) kiểu [`ServletRegistrationBean`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/web/servlet/ServletRegistrationBean.html) tên là `jerseyServletRegistration`. Mặc định, servlet được khởi tạo lazy, nhưng bạn có thể tùy chỉnh hành vi đó bằng cách đặt `spring.jersey.servlet.load-on-startup`. Bạn có thể tắt hoặc ghi đè bean đó bằng cách tự tạo một bean cùng tên. Bạn cũng có thể dùng filter thay cho servlet bằng cách đặt `spring.jersey.type=filter` (khi đó, [`@Bean`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/context/annotation/Bean.html) cần thay thế hoặc ghi đè là `jerseyFilterRegistration`). Filter có một [`@Order`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/core/annotation/Order.html), bạn có thể đặt bằng `spring.jersey.filter.order`. Khi dùng Jersey dạng filter, phải có một servlet để xử lý mọi request không bị Jersey chặn lại. Nếu ứng dụng của bạn không có servlet như vậy, bạn có thể muốn bật default servlet bằng cách đặt `server.servlet.register-default-servlet` thành `true`. Cả đăng ký servlet lẫn filter đều có thể nhận init parameter bằng cách dùng `spring.jersey.init.*` để chỉ định một map các property.
