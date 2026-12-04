# Khởi tạo Spring Container bằng `AnnotationConfigApplicationContext`

> Nguồn: [Instantiating the Spring Container by Using `AnnotationConfigApplicationContext`](https://docs.spring.io/spring-framework/reference/core/beans/java/instantiating-container.html) (Spring Framework 7.1.0)

Các phần sau mô tả `AnnotationConfigApplicationContext` của Spring, được giới thiệu từ Spring 3.0. Implementation `ApplicationContext` đa năng này có thể nhận đầu vào không chỉ là các class `@Configuration` mà còn cả các class `@Component` thông thường và các class gắn metadata JSR-330.

Khi các class `@Configuration` được cung cấp làm đầu vào, chính class `@Configuration` được đăng ký là một bean definition và mọi method `@Bean` khai báo trong class cũng được đăng ký là bean definition.

Khi các class `@Component` và JSR-330 được cung cấp, chúng được đăng ký là bean definition, và giả định rằng các metadata DI như `@Autowired` hoặc `@Inject` được dùng trong các class đó khi cần.

<a id="beans-java-instantiating-container-constructor"></a>
## Khởi tạo đơn giản (Simple Construction)

Giống như cách các file XML của Spring được dùng làm đầu vào khi khởi tạo `ClassPathXmlApplicationContext`, bạn có thể dùng các class `@Configuration` làm đầu vào khi khởi tạo `AnnotationConfigApplicationContext`. Điều này cho phép dùng Spring container hoàn toàn không cần XML, như ví dụ sau:

**Java**

```java
public static void main(String[] args) {
	ApplicationContext ctx = new AnnotationConfigApplicationContext(AppConfig.class);
	MyService myService = ctx.getBean(MyService.class);
	myService.doStuff();
}
```

**Kotlin**

```kotlin
import org.springframework.beans.factory.getBean

fun main() {
	val ctx = AnnotationConfigApplicationContext(AppConfig::class.java)
	val myService = ctx.getBean<MyService>()
	myService.doStuff()
}
```

Như đã đề cập, `AnnotationConfigApplicationContext` không chỉ giới hạn làm việc với các class `@Configuration`. Bất kỳ class nào gắn `@Component` hoặc annotation JSR-330 đều có thể được truyền làm đầu vào cho constructor, như ví dụ sau:

**Java**

```java
public static void main(String[] args) {
	ApplicationContext ctx = new AnnotationConfigApplicationContext(MyServiceImpl.class, Dependency1.class, Dependency2.class);
	MyService myService = ctx.getBean(MyService.class);
	myService.doStuff();
}
```

**Kotlin**

```kotlin
import org.springframework.beans.factory.getBean

fun main() {
	val ctx = AnnotationConfigApplicationContext(MyServiceImpl::class.java, Dependency1::class.java, Dependency2::class.java)
	val myService = ctx.getBean<MyService>()
	myService.doStuff()
}
```

Ví dụ trên giả định rằng `MyServiceImpl`, `Dependency1` và `Dependency2` dùng các annotation dependency injection của Spring như `@Autowired`.

<a id="beans-java-instantiating-container-register"></a>
## Xây dựng Container bằng code với `register(Class<?>…)`

Bạn có thể khởi tạo `AnnotationConfigApplicationContext` bằng constructor không tham số rồi cấu hình nó bằng method `register()`. Cách này đặc biệt hữu ích khi xây dựng `AnnotationConfigApplicationContext` bằng code. Ví dụ sau cho thấy cách làm:

**Java**

```java
public static void main(String[] args) {
	AnnotationConfigApplicationContext ctx = new AnnotationConfigApplicationContext();
	ctx.register(AppConfig.class, OtherConfig.class);
	ctx.register(AdditionalConfig.class);
	ctx.refresh();
	MyService myService = ctx.getBean(MyService.class);
	myService.doStuff();
}
```

**Kotlin**

```kotlin
import org.springframework.beans.factory.getBean

fun main() {
	val ctx = AnnotationConfigApplicationContext()
	ctx.register(AppConfig::class.java, OtherConfig::class.java)
	ctx.register(AdditionalConfig::class.java)
	ctx.refresh()
	val myService = ctx.getBean<MyService>()
	myService.doStuff()
}
```

<a id="beans-java-instantiating-container-scan"></a>
## Bật Component Scanning với `scan(String…)`

Để bật component scanning, bạn có thể gắn annotation cho class `@Configuration` như sau:

**Java**

```java
@Configuration
@ComponentScan(basePackages = "com.acme") (1)
public class AppConfig  {
	// ...
}
```

1. Annotation này bật component scanning.

**Kotlin**

```kotlin
@Configuration
@ComponentScan(basePackages = ["com.acme"]) (1)
class AppConfig  {
	// ...
}
```

1. Annotation này bật component scanning.

> **Mẹo (Tip)**
>
> Người dùng Spring có kinh nghiệm có thể đã quen với khai báo XML tương đương từ namespace `context:` của Spring, như ví dụ sau:
>
> ```xml
> <beans>
> 	<context:component-scan base-package="com.acme"/>
> </beans>
> ```

Trong ví dụ trên, package `com.acme` được quét để tìm mọi class gắn `@Component`, và các class đó được đăng ký là Spring bean definition trong container. `AnnotationConfigApplicationContext` cung cấp method `scan(String…)` để có cùng chức năng component scanning, như ví dụ sau:

**Java**

```java
public static void main(String[] args) {
	AnnotationConfigApplicationContext ctx = new AnnotationConfigApplicationContext();
	ctx.scan("com.acme");
	ctx.refresh();
	MyService myService = ctx.getBean(MyService.class);
}
```

**Kotlin**

```kotlin
fun main() {
	val ctx = AnnotationConfigApplicationContext()
	ctx.scan("com.acme")
	ctx.refresh()
	val myService = ctx.getBean<MyService>()
}
```

> **Ghi chú (Note)**
>
> Hãy nhớ rằng các class `@Configuration` được [meta-annotate](https://docs.spring.io/spring-framework/reference/core/beans/classpath-scanning.html#beans-meta-annotations) bằng `@Component`, nên chúng là ứng viên cho component scanning. Trong ví dụ trên, giả sử `AppConfig` được khai báo trong package `com.acme` (hoặc bất kỳ package con nào), nó sẽ được nhận trong lời gọi `scan()`. Khi `refresh()`, mọi method `@Bean` của nó được xử lý và đăng ký là bean definition trong container.

<a id="beans-java-instantiating-container-web"></a>
## Hỗ trợ ứng dụng Web với `AnnotationConfigWebApplicationContext`

Một biến thể `WebApplicationContext` của `AnnotationConfigApplicationContext` có sẵn là `AnnotationConfigWebApplicationContext`. Bạn có thể dùng implementation này khi cấu hình servlet listener `ContextLoaderListener` của Spring, `DispatcherServlet` của Spring MVC, v.v. Đoạn `web.xml` sau cấu hình một ứng dụng web Spring MVC điển hình (để ý cách dùng context-param và init-param `contextClass`):

```xml
<web-app>
	<!-- Configure ContextLoaderListener to use AnnotationConfigWebApplicationContext
		instead of the default XmlWebApplicationContext -->
	<context-param>
		<param-name>contextClass</param-name>
		<param-value>
			org.springframework.web.context.support.AnnotationConfigWebApplicationContext
		</param-value>
	</context-param>

	<!-- Configuration locations must consist of one or more comma- or space-delimited
		fully-qualified @Configuration classes. Fully-qualified packages may also be
		specified for component-scanning -->
	<context-param>
		<param-name>contextConfigLocation</param-name>
		<param-value>com.acme.AppConfig</param-value>
	</context-param>

	<!-- Bootstrap the root application context as usual using ContextLoaderListener -->
	<listener>
		<listener-class>org.springframework.web.context.ContextLoaderListener</listener-class>
	</listener>

	<!-- Declare a Spring MVC DispatcherServlet as usual -->
	<servlet>
		<servlet-name>dispatcher</servlet-name>
		<servlet-class>org.springframework.web.servlet.DispatcherServlet</servlet-class>
		<!-- Configure DispatcherServlet to use AnnotationConfigWebApplicationContext
			instead of the default XmlWebApplicationContext -->
		<init-param>
			<param-name>contextClass</param-name>
			<param-value>
				org.springframework.web.context.support.AnnotationConfigWebApplicationContext
			</param-value>
		</init-param>
		<!-- Again, config locations must consist of one or more comma- or space-delimited
			and fully-qualified @Configuration classes -->
		<init-param>
			<param-name>contextConfigLocation</param-name>
			<param-value>com.acme.web.MvcConfig</param-value>
		</init-param>
	</servlet>

	<!-- map all requests for /app/* to the dispatcher servlet -->
	<servlet-mapping>
		<servlet-name>dispatcher</servlet-name>
		<url-pattern>/app/*</url-pattern>
	</servlet-mapping>
</web-app>
```

> **Ghi chú (Note)**
>
> Với các tình huống dùng bằng code, `GenericWebApplicationContext` có thể được dùng thay cho `AnnotationConfigWebApplicationContext`. Xem javadoc của [`GenericWebApplicationContext`](https://docs.spring.io/spring-framework/docs/7.1.0/javadoc-api/org/springframework/web/context/support/GenericWebApplicationContext.html) để biết chi tiết.
