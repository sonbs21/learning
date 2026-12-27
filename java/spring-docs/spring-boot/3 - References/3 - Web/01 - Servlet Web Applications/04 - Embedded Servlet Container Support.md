# Hỗ trợ servlet container nhúng (Embedded Servlet Container Support)

> Nguồn: <https://docs.spring.io/spring-boot/reference/web/servlet.html#web.servlet.embedded-container>

Với ứng dụng servlet, Spring Boot có hỗ trợ các server [Tomcat](https://tomcat.apache.org/) và [Jetty](https://www.eclipse.org/jetty/) nhúng. Hầu hết lập trình viên dùng starter phù hợp để có một instance được cấu hình đầy đủ. Mặc định, server nhúng lắng nghe HTTP request trên cổng `8080`.

## Servlet, filter và listener (Servlets, Filters, and Listeners)

Khi dùng servlet container nhúng, bạn có thể đăng ký servlet, filter và mọi listener (chẳng hạn [`HttpSessionListener`](https://jakarta.ee/specifications/servlet/6.1/apidocs/jakarta.servlet/jakarta/servlet/http/HttpSessionListener.html)) của đặc tả servlet, bằng cách dùng Spring bean hoặc bằng cách quét các servlet component.

### Đăng ký servlet, filter và listener dưới dạng Spring bean (Registering Servlets, Filters, and Listeners as Spring Beans)

Mọi instance [`Servlet`](https://jakarta.ee/specifications/servlet/6.1/apidocs/jakarta.servlet/jakarta/servlet/Servlet.html), [`Filter`](https://jakarta.ee/specifications/servlet/6.1/apidocs/jakarta.servlet/jakarta/servlet/Filter.html) hoặc servlet `*Listener` là Spring bean đều được đăng ký với container nhúng. Điều này đặc biệt tiện nếu bạn muốn tham chiếu tới một giá trị trong `application.properties` khi cấu hình.

Mặc định, nếu context chỉ chứa một Servlet duy nhất, nó được ánh xạ tới `/`. Trong trường hợp có nhiều servlet bean, tên bean được dùng làm tiền tố đường dẫn. Filter được ánh xạ tới `/*`.

Nếu việc ánh xạ theo quy ước không đủ linh hoạt, bạn có thể dùng các class [`ServletRegistrationBean`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/web/servlet/ServletRegistrationBean.html), [`FilterRegistrationBean`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/web/servlet/FilterRegistrationBean.html) và [`ServletListenerRegistrationBean`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/web/servlet/ServletListenerRegistrationBean.html) để kiểm soát hoàn toàn. Nếu bạn thích annotation hơn [`ServletRegistrationBean`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/web/servlet/ServletRegistrationBean.html) và [`FilterRegistrationBean`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/web/servlet/FilterRegistrationBean.html), bạn cũng có thể dùng [`@ServletRegistration`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/web/servlet/ServletRegistration.html) và [`@FilterRegistration`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/web/servlet/FilterRegistration.html) để thay thế.

Thường thì để các filter bean không có thứ tự là an toàn. Nếu cần một thứ tự cụ thể, bạn nên đánh dấu [`Filter`](https://jakarta.ee/specifications/servlet/6.1/apidocs/jakarta.servlet/jakarta/servlet/Filter.html) bằng [`@Order`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/core/annotation/Order.html) hoặc cho nó implement [`Ordered`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/core/Ordered.html). Bạn không thể cấu hình thứ tự của một [`Filter`](https://jakarta.ee/specifications/servlet/6.1/apidocs/jakarta.servlet/jakarta/servlet/Filter.html) bằng cách đánh dấu method bean của nó bằng [`@Order`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/core/annotation/Order.html). Nếu bạn không thể sửa class [`Filter`](https://jakarta.ee/specifications/servlet/6.1/apidocs/jakarta.servlet/jakarta/servlet/Filter.html) để thêm [`@Order`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/core/annotation/Order.html) hoặc implement [`Ordered`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/core/Ordered.html), bạn phải định nghĩa một [`FilterRegistrationBean`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/web/servlet/FilterRegistrationBean.html) cho [`Filter`](https://jakarta.ee/specifications/servlet/6.1/apidocs/jakarta.servlet/jakarta/servlet/Filter.html) đó và đặt thứ tự của registration bean bằng method `setOrder(int)`. Hoặc, nếu thích annotation, bạn cũng có thể dùng [`@FilterRegistration`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/web/servlet/FilterRegistration.html) và đặt thuộc tính `order`. Tránh cấu hình một filter đọc request body ở `Ordered.HIGHEST_PRECEDENCE`, vì nó có thể đi ngược lại cấu hình character encoding của ứng dụng. Nếu một servlet filter bọc (wrap) request, nó nên được cấu hình với thứ tự nhỏ hơn hoặc bằng `OrderedFilter.REQUEST_WRAPPER_FILTER_MAX_ORDER`.

> **TIP:** Để xem thứ tự của mọi [`Filter`](https://jakarta.ee/specifications/servlet/6.1/apidocs/jakarta.servlet/jakarta/servlet/Filter.html) trong ứng dụng, hãy bật logging mức debug cho [logging group](https://docs.spring.io/spring-boot/reference/features/logging.html#features.logging.log-groups) `web` (`logging.level.web=debug`). Khi đó, chi tiết các filter đã đăng ký, gồm thứ tự và URL pattern của chúng, sẽ được ghi log lúc khởi động.

> **WARNING:** Hãy cẩn thận khi đăng ký các bean [`Filter`](https://jakarta.ee/specifications/servlet/6.1/apidocs/jakarta.servlet/jakarta/servlet/Filter.html), vì chúng được khởi tạo rất sớm trong vòng đời ứng dụng. Nếu bạn cần đăng ký một [`Filter`](https://jakarta.ee/specifications/servlet/6.1/apidocs/jakarta.servlet/jakarta/servlet/Filter.html) tương tác với các bean khác, hãy cân nhắc dùng [`DelegatingFilterProxyRegistrationBean`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/web/servlet/DelegatingFilterProxyRegistrationBean.html) thay thế.

## Khởi tạo servlet context (Servlet Context Initialization)

Servlet container nhúng không trực tiếp thực thi interface [`ServletContainerInitializer`](https://jakarta.ee/specifications/servlet/6.1/apidocs/jakarta.servlet/jakarta/servlet/ServletContainerInitializer.html) hay interface [`WebApplicationInitializer`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/web/WebApplicationInitializer.html) của Spring. Đây là một quyết định thiết kế có chủ ý, nhằm giảm rủi ro các thư viện bên thứ ba được thiết kế để chạy trong war làm hỏng ứng dụng Spring Boot.

Nếu bạn cần khởi tạo servlet context trong ứng dụng Spring Boot, bạn nên đăng ký một bean implement interface [`ServletContextInitializer`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/web/servlet/ServletContextInitializer.html). Method duy nhất `onStartup` cho phép truy cập [`ServletContext`](https://jakarta.ee/specifications/servlet/6.1/apidocs/jakarta.servlet/jakarta/servlet/ServletContext.html) và, nếu cần, có thể dễ dàng dùng làm adapter cho một [`WebApplicationInitializer`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/web/WebApplicationInitializer.html) có sẵn.

### Init parameter (Init Parameters)

Init parameter có thể được cấu hình trên [`ServletContext`](https://jakarta.ee/specifications/servlet/6.1/apidocs/jakarta.servlet/jakarta/servlet/ServletContext.html) bằng các property `server.servlet.context-parameters.*`. Ví dụ, property `server.servlet.context-parameters.com.example.parameter=example` sẽ cấu hình một init parameter của `ServletContext` tên `com.example.parameter` với giá trị `example`.

### Quét servlet, filter và listener (Scanning for Servlets, Filters, and listeners)

Khi dùng container nhúng, có thể bật việc tự động đăng ký các class được đánh dấu [`@WebServlet`](https://jakarta.ee/specifications/servlet/6.1/apidocs/jakarta.servlet/jakarta/servlet/annotation/WebServlet.html), [`@WebFilter`](https://jakarta.ee/specifications/servlet/6.1/apidocs/jakarta.servlet/jakarta/servlet/annotation/WebFilter.html) và [`@WebListener`](https://jakarta.ee/specifications/servlet/6.1/apidocs/jakarta.servlet/jakarta/servlet/annotation/WebListener.html) bằng [`@ServletComponentScan`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/web/server/servlet/context/ServletComponentScan.html).

> **TIP:** [`@ServletComponentScan`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/web/server/servlet/context/ServletComponentScan.html) không có tác dụng trong container độc lập (standalone), nơi các cơ chế phát hiện có sẵn của container được dùng thay thế.

## ServletWebServerApplicationContext (The ServletWebServerApplicationContext)

Bên dưới, Spring Boot dùng một loại [`ApplicationContext`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/context/ApplicationContext.html) khác để hỗ trợ servlet container nhúng. [`ServletWebServerApplicationContext`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/web/server/servlet/context/ServletWebServerApplicationContext.html) là một loại [`WebApplicationContext`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/web/context/WebApplicationContext.html) đặc biệt, tự khởi động (bootstrap) bằng cách tìm một bean [`ServletWebServerFactory`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/web/server/servlet/ServletWebServerFactory.html) duy nhất. Thường thì một [`TomcatServletWebServerFactory`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/tomcat/servlet/TomcatServletWebServerFactory.html) hoặc [`JettyServletWebServerFactory`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/jetty/servlet/JettyServletWebServerFactory.html) đã được auto-configure.

> **NOTE:** Thường thì bạn không cần biết tới các class implementation này. Hầu hết ứng dụng được auto-configure, và [`ApplicationContext`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/context/ApplicationContext.html) cùng [`ServletWebServerFactory`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/web/server/servlet/ServletWebServerFactory.html) phù hợp sẽ được tạo thay cho bạn.

Trong thiết lập container nhúng, [`ServletContext`](https://jakarta.ee/specifications/servlet/6.1/apidocs/jakarta.servlet/jakarta/servlet/ServletContext.html) được thiết lập như một phần của quá trình khởi động server, diễn ra trong lúc khởi tạo application context. Vì vậy, các bean trong [`ApplicationContext`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/context/ApplicationContext.html) không thể được khởi tạo một cách đáng tin cậy với một [`ServletContext`](https://jakarta.ee/specifications/servlet/6.1/apidocs/jakarta.servlet/jakarta/servlet/ServletContext.html). Một cách giải quyết là inject [`ApplicationContext`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/context/ApplicationContext.html) làm dependency của bean và chỉ truy cập [`ServletContext`](https://jakarta.ee/specifications/servlet/6.1/apidocs/jakarta.servlet/jakarta/servlet/ServletContext.html) khi cần. Cách khác là dùng một callback khi server đã khởi động xong. Có thể làm việc này bằng một [`ApplicationListener`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/context/ApplicationListener.html) lắng nghe [`ApplicationStartedEvent`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/context/event/ApplicationStartedEvent.html) như sau:

**Java**

```java
import jakarta.servlet.ServletContext;

import org.springframework.boot.context.event.ApplicationStartedEvent;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationListener;
import org.springframework.web.context.WebApplicationContext;

public class MyDemoBean implements ApplicationListener<ApplicationStartedEvent> {

	private ServletContext servletContext;

	@Override
	public void onApplicationEvent(ApplicationStartedEvent event) {
		ApplicationContext applicationContext = event.getApplicationContext();
		this.servletContext = ((WebApplicationContext) applicationContext).getServletContext();
	}

}
```

**Kotlin**

```kotlin
import jakarta.servlet.ServletContext
import org.springframework.boot.context.event.ApplicationStartedEvent
import org.springframework.context.ApplicationContext
import org.springframework.context.ApplicationListener
import org.springframework.web.context.WebApplicationContext

class MyDemoBean : ApplicationListener<ApplicationStartedEvent> {

	private var servletContext: ServletContext? = null

	override fun onApplicationEvent(event: ApplicationStartedEvent) {
		val applicationContext: ApplicationContext = event.applicationContext
		this.servletContext = (applicationContext as WebApplicationContext).servletContext
	}

}
```

## Tùy chỉnh servlet container nhúng (Customizing Embedded Servlet Containers)

Các thiết lập servlet container thông dụng có thể được cấu hình bằng các property của Spring [`Environment`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/core/env/Environment.html). Thường thì bạn định nghĩa các property trong file `application.properties` hoặc `application.yaml`.

Các thiết lập server thông dụng gồm:

- Thiết lập mạng: cổng lắng nghe HTTP request (`server.port`), địa chỉ interface để bind (`server.address`), v.v.
- Thiết lập session: session có được lưu bền (persistent) hay không (`server.servlet.session.persistent`), timeout của session (`server.servlet.session.timeout`), vị trí lưu dữ liệu session (`server.servlet.session.store-dir`), và cấu hình session-cookie (`server.servlet.session.cookie.*`).
- Quản lý lỗi: vị trí trang lỗi (`spring.web.error.path`), v.v.
- [SSL](https://docs.spring.io/spring-boot/how-to/webserver.html#howto.webserver.configure-ssl)
- [Nén HTTP (HTTP compression)](https://docs.spring.io/spring-boot/how-to/webserver.html#howto.webserver.enable-response-compression)

Spring Boot cố gắng expose các thiết lập chung nhiều nhất có thể, nhưng không phải lúc nào cũng làm được. Với những trường hợp đó, các namespace riêng cung cấp tùy chỉnh dành riêng cho từng server (xem `server.tomcat`). Ví dụ, [access log](https://docs.spring.io/spring-boot/how-to/webserver.html#howto.webserver.configure-access-logs) có thể được cấu hình với các tính năng riêng của servlet container nhúng.

> **TIP:** Xem class [`ServerProperties`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/web/server/autoconfigure/ServerProperties.html) để có danh sách đầy đủ.

### SameSite cookie (SameSite Cookies)

Thuộc tính cookie `SameSite` có thể được trình duyệt dùng để kiểm soát việc cookie có được gửi trong các request cross-site hay không, và gửi như thế nào. Thuộc tính này đặc biệt quan trọng với các trình duyệt hiện đại, vốn đã bắt đầu thay đổi giá trị mặc định được dùng khi thiếu thuộc tính này.

Nếu bạn muốn thay đổi thuộc tính `SameSite` của session cookie, bạn có thể dùng property `server.servlet.session.cookie.same-site`. Property này được hỗ trợ bởi các server Tomcat và Jetty được auto-configure. Nó cũng được dùng để cấu hình các bean [`SessionRepository`](https://docs.spring.io/spring-session/reference/4.2.0/api/java/org/springframework/session/SessionRepository.html) dựa trên servlet của Spring Session.

Ví dụ, nếu bạn muốn session cookie có thuộc tính `SameSite` là `None`, bạn có thể thêm đoạn sau vào file `application.properties` hoặc `application.yaml`:

**Properties**

```properties
server.servlet.session.cookie.same-site=none
```

**YAML**

```yaml
server:
  servlet:
    session:
      cookie:
        same-site: "none"
```

Nếu bạn muốn thay đổi thuộc tính `SameSite` của các cookie khác được thêm vào [`HttpServletResponse`](https://jakarta.ee/specifications/servlet/6.1/apidocs/jakarta.servlet/jakarta/servlet/http/HttpServletResponse.html), bạn có thể dùng một [`CookieSameSiteSupplier`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/web/server/servlet/CookieSameSiteSupplier.html). [`CookieSameSiteSupplier`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/web/server/servlet/CookieSameSiteSupplier.html) nhận vào một [`Cookie`](https://jakarta.ee/specifications/servlet/6.1/apidocs/jakarta.servlet/jakarta/servlet/http/Cookie.html) và có thể trả về một giá trị `SameSite`, hoặc `null`.

Có một số factory method và filter method tiện lợi mà bạn có thể dùng để nhanh chóng khớp các cookie cụ thể. Ví dụ, thêm bean sau sẽ tự động áp dụng `SameSite` là `Lax` cho mọi cookie có tên khớp biểu thức chính quy `myapp.*`.

**Java**

```java
import org.springframework.boot.web.server.servlet.CookieSameSiteSupplier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration(proxyBeanMethods = false)
public class MySameSiteConfiguration {

	@Bean
	public CookieSameSiteSupplier applicationCookieSameSiteSupplier() {
		return CookieSameSiteSupplier.ofLax().whenHasNameMatching("myapp.*");
	}

}
```

**Kotlin**

```kotlin
import org.springframework.boot.web.server.servlet.CookieSameSiteSupplier
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration(proxyBeanMethods = false)
class MySameSiteConfiguration {

	@Bean
	fun applicationCookieSameSiteSupplier(): CookieSameSiteSupplier {
		return CookieSameSiteSupplier.ofLax().whenHasNameMatching("myapp.*")
	}

}
```

### Mã hóa ký tự (Character Encoding)

Hành vi mã hóa ký tự (character encoding) của servlet container nhúng khi xử lý request và response có thể được cấu hình bằng các configuration property `server.servlet.encoding.*`.

Khi header `Accept-Language` của một request chỉ ra locale cho request đó, nó sẽ được servlet container tự động ánh xạ tới một charset. Mỗi container cung cấp các ánh xạ mặc định từ locale sang charset, và bạn nên kiểm tra xem chúng có đáp ứng nhu cầu ứng dụng hay không. Nếu không, hãy dùng configuration property `server.servlet.encoding.mapping` để tùy chỉnh ánh xạ, như ví dụ sau:

**Properties**

```properties
server.servlet.encoding.mapping.ko=UTF-8
```

**YAML**

```yaml
server:
  servlet:
    encoding:
      mapping:
        ko: "UTF-8"
```

Trong ví dụ trên, locale `ko` (tiếng Hàn) được ánh xạ tới `UTF-8`. Điều này tương đương với một mục `<locale-encoding-mapping-list>` trong file `web.xml` của một bản deploy war truyền thống.

### Tùy chỉnh bằng code (Programmatic Customization)

Nếu bạn cần cấu hình servlet container nhúng bằng code, bạn có thể đăng ký một Spring bean implement interface [`WebServerFactoryCustomizer`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/web/server/WebServerFactoryCustomizer.html). [`WebServerFactoryCustomizer`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/web/server/WebServerFactoryCustomizer.html) cho phép truy cập [`ConfigurableServletWebServerFactory`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/web/server/servlet/ConfigurableServletWebServerFactory.html), vốn có rất nhiều setter method để tùy chỉnh. Ví dụ sau cho thấy cách đặt cổng bằng code:

**Java**

```java
import org.springframework.boot.web.server.WebServerFactoryCustomizer;
import org.springframework.boot.web.server.servlet.ConfigurableServletWebServerFactory;
import org.springframework.stereotype.Component;

@Component
public class MyWebServerFactoryCustomizer implements WebServerFactoryCustomizer<ConfigurableServletWebServerFactory> {

	@Override
	public void customize(ConfigurableServletWebServerFactory server) {
		server.setPort(9000);
	}

}
```

**Kotlin**

```kotlin
import org.springframework.boot.web.server.servlet.ConfigurableServletWebServerFactory
import org.springframework.boot.web.server.WebServerFactoryCustomizer
import org.springframework.stereotype.Component

@Component
class MyWebServerFactoryCustomizer : WebServerFactoryCustomizer<ConfigurableServletWebServerFactory> {

	override fun customize(server: ConfigurableServletWebServerFactory) {
		server.setPort(9000)
	}

}
```

[`TomcatServletWebServerFactory`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/tomcat/servlet/TomcatServletWebServerFactory.html) và [`JettyServletWebServerFactory`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/jetty/servlet/JettyServletWebServerFactory.html) là các biến thể chuyên dụng của [`ConfigurableServletWebServerFactory`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/web/server/servlet/ConfigurableServletWebServerFactory.html), có thêm các setter method tùy chỉnh lần lượt cho Tomcat và Jetty. Ví dụ sau cho thấy cách tùy chỉnh [`TomcatServletWebServerFactory`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/tomcat/servlet/TomcatServletWebServerFactory.html), cho phép truy cập các option cấu hình riêng của Tomcat:

**Java**

```java
import java.time.Duration;

import org.springframework.boot.tomcat.servlet.TomcatServletWebServerFactory;
import org.springframework.boot.web.server.WebServerFactoryCustomizer;
import org.springframework.stereotype.Component;

@Component
public class MyTomcatWebServerFactoryCustomizer implements WebServerFactoryCustomizer<TomcatServletWebServerFactory> {

	@Override
	public void customize(TomcatServletWebServerFactory server) {
		server.addConnectorCustomizers((connector) -> connector.setAsyncTimeout(Duration.ofSeconds(20).toMillis()));
	}

}
```

**Kotlin**

```kotlin
import org.springframework.boot.web.server.WebServerFactoryCustomizer
import org.springframework.boot.tomcat.servlet.TomcatServletWebServerFactory
import org.springframework.stereotype.Component
import java.time.Duration

@Component
class MyTomcatWebServerFactoryCustomizer : WebServerFactoryCustomizer<TomcatServletWebServerFactory> {

	override fun customize(server: TomcatServletWebServerFactory) {
		server.addConnectorCustomizers({ connector -> connector.asyncTimeout = Duration.ofSeconds(20).toMillis() })
	}

}
```

### Tùy chỉnh trực tiếp ConfigurableServletWebServerFactory (Customizing ConfigurableServletWebServerFactory Directly)

Với các use case nâng cao hơn đòi hỏi bạn phải extend từ [`ServletWebServerFactory`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/web/server/servlet/ServletWebServerFactory.html), bạn có thể tự expose một bean thuộc kiểu đó.

Có sẵn setter cho nhiều option cấu hình. Một số protected method "hook" cũng được cung cấp phòng khi bạn cần làm điều gì đó đặc biệt hơn. Xem tài liệu API của [`ConfigurableServletWebServerFactory`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/web/server/servlet/ConfigurableServletWebServerFactory.html) để biết chi tiết.

> **NOTE:** Các customizer được auto-configure vẫn được áp dụng lên factory tùy chỉnh của bạn, vì vậy hãy dùng option này một cách cẩn thận.

## Hạn chế của JSP (JSP Limitations)

Khi chạy một ứng dụng Spring Boot dùng servlet container nhúng (và được đóng gói thành executable archive), có một số hạn chế trong việc hỗ trợ JSP.

- Với Jetty và Tomcat, nó sẽ hoạt động nếu bạn dùng đóng gói war. Một war thực thi sẽ chạy được khi khởi động bằng `java -jar`, và cũng deploy được lên bất kỳ container chuẩn nào. JSP không được hỗ trợ khi dùng jar thực thi.
- Tạo một trang `error.jsp` tùy chỉnh không ghi đè view mặc định cho [xử lý lỗi](02%20-%20Spring%20MVC%20Error%20Handling,%20CORS%20and%20API%20Versioning.md#xử-lý-lỗi-error-handling). Thay vào đó nên dùng [trang lỗi tùy chỉnh](02%20-%20Spring%20MVC%20Error%20Handling,%20CORS%20and%20API%20Versioning.md#trang-lỗi-tùy-chỉnh-custom-error-pages).
- Nếu bạn chạy ứng dụng bằng `mvn spring-boot:run` hoặc `gradle bootRun` và bạn dùng cấu trúc thư mục khác với `src/main/webapp` chuẩn, bạn có thể cần đặt biến môi trường `WAR_SOURCE_DIRECTORY` để Spring Boot tìm được các file JSP của bạn.
