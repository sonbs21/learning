# SpringApplication

> Nguồn: <https://docs.spring.io/spring-boot/reference/features/spring-application.html>

Class [`SpringApplication`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/SpringApplication.html) cung cấp một cách tiện lợi để bootstrap (khởi động) một ứng dụng Spring được chạy từ method `main()`. Trong nhiều trường hợp, bạn có thể giao việc này cho static method [`SpringApplication.run(Class, String...)`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/SpringApplication.html#run(java.lang.Class,java.lang.String...)), như trong ví dụ sau:

**Java**

```java
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class MyApplication {

	public static void main(String[] args) {
		SpringApplication.run(MyApplication.class, args);
	}

}
```

**Kotlin**

```kotlin
import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication

@SpringBootApplication
class MyApplication

fun main(args: Array<String>) {
	runApplication<MyApplication>(*args)
}
```

Khi ứng dụng khởi động, bạn sẽ thấy output tương tự như sau:

```
  .   ____          _            __ _ _
 /\\ / ___'_ __ _ _(_)_ __  __ _ \ \ \ \
( ( )\___ | '_ | '_| | '_ \/ _` | \ \ \ \
 \\/  ___)| |_)| | | | | || (_| |  ) ) ) )
  '  |____| .__|_| |_|_| |_\__, | / / / /
 =========|_|==============|___/=/_/_/_/

 :: Spring Boot ::                (v4.2.0)

2026-11-17T03:48:25.910Z  INFO 12658 --- [           main] o.s.b.d.f.logexample.MyApplication       : Starting MyApplication using Java 25.0.5.0.3 with PID 12658 (/opt/apps/myapp.jar started by myuser in /opt/apps/)
2026-11-17T03:48:25.917Z  INFO 12658 --- [           main] o.s.b.d.f.logexample.MyApplication       : No active profile set, falling back to 1 default profile: "default"
2026-11-17T03:48:28.021Z  INFO 12658 --- [           main] o.s.boot.tomcat.TomcatWebServer          : Tomcat initialized with port 8080 (http)
2026-11-17T03:48:28.064Z  INFO 12658 --- [           main] o.apache.catalina.core.StandardService   : Starting service [Tomcat]
2026-11-17T03:48:28.065Z  INFO 12658 --- [           main] o.apache.catalina.core.StandardEngine    : Starting Servlet engine: [Apache Tomcat/11.0.27]
2026-11-17T03:48:28.142Z  INFO 12658 --- [           main] b.w.c.s.WebApplicationContextInitializer : Root WebApplicationContext: initialization completed in 2067 ms
2026-11-17T03:48:28.979Z  INFO 12658 --- [           main] o.s.boot.tomcat.TomcatWebServer          : Tomcat started on port 8080 (http) with context path '/'
2026-11-17T03:48:28.991Z  INFO 12658 --- [           main] o.s.b.d.f.logexample.MyApplication       : Started MyApplication in 4.101 seconds (process running for 4.87)
2026-11-17T03:48:29.007Z  INFO 12658 --- [ionShutdownHook] o.s.boot.tomcat.GracefulShutdown         : Commencing graceful shutdown. Waiting for active requests to complete
2026-11-17T03:48:29.025Z  INFO 12658 --- [tomcat-shutdown] o.s.boot.tomcat.GracefulShutdown         : Graceful shutdown complete
```

Mặc định, các log message mức `INFO` được hiển thị, bao gồm một số thông tin liên quan đến quá trình khởi động, chẳng hạn như user đã chạy ứng dụng. Nếu bạn cần một log level khác `INFO`, bạn có thể đặt nó như mô tả trong [Log Levels](https://docs.spring.io/spring-boot/reference/features/logging.html#features.logging.log-levels). Phiên bản ứng dụng được xác định bằng implementation version lấy từ package của main application class. Có thể tắt việc log thông tin khởi động bằng cách đặt `spring.main.log-startup-info` thành `false`. Việc này cũng sẽ tắt luôn việc log các profile đang active của ứng dụng.

> **TIP:** Để thêm log trong lúc khởi động, bạn có thể override `logStartupInfo(boolean)` trong một subclass của [`SpringApplication`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/SpringApplication.html).

## Lỗi khi khởi động (Startup Failure)

Nếu ứng dụng của bạn khởi động thất bại, các bean [`FailureAnalyzer`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/diagnostics/FailureAnalyzer.html) đã được đăng ký sẽ có cơ hội đưa ra một thông báo lỗi riêng và một hành động cụ thể để khắc phục vấn đề. Ví dụ, nếu bạn khởi động một web application trên port `8080` mà port đó đã bị dùng, bạn sẽ thấy một thông báo tương tự như sau:

```
***************************
APPLICATION FAILED TO START
***************************

Description:

Embedded servlet container failed to start. Port 8080 was already in use.

Action:

Identify and stop the process that is listening on port 8080 or configure this application to listen on another port.
```

*(Ghi chú người dịch: thông báo trên nghĩa là "Ứng dụng khởi động thất bại. Mô tả: Servlet container nhúng không khởi động được. Port 8080 đã bị sử dụng. Hành động: Tìm và dừng process đang lắng nghe trên port 8080, hoặc cấu hình ứng dụng này lắng nghe trên một port khác.")*

> **NOTE:** Spring Boot cung cấp rất nhiều implementation của [`FailureAnalyzer`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/diagnostics/FailureAnalyzer.html), và bạn có thể [tự thêm implementation của riêng mình](https://docs.spring.io/spring-boot/how-to/application.html#howto.application.failure-analyzer).

Nếu không có failure analyzer nào xử lý được exception, bạn vẫn có thể hiển thị toàn bộ conditions report (báo cáo điều kiện) để hiểu rõ hơn điều gì đã xảy ra. Để làm vậy, bạn cần [bật property `debug`](https://docs.spring.io/spring-boot/reference/features/external-config.html) hoặc [bật log mức `DEBUG`](https://docs.spring.io/spring-boot/reference/features/logging.html#features.logging.log-levels) cho [`ConditionEvaluationReportLoggingListener`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/autoconfigure/logging/ConditionEvaluationReportLoggingListener.html).

Ví dụ, nếu bạn chạy ứng dụng bằng `java -jar`, bạn có thể bật property `debug` như sau:

```shell
$ java -jar myproject-0.0.1-SNAPSHOT.jar --debug
```

## Khởi tạo lười (Lazy Initialization)

[`SpringApplication`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/SpringApplication.html) cho phép một ứng dụng được khởi tạo theo kiểu lazy (lười). Khi bật lazy initialization, các bean được tạo khi cần đến, thay vì được tạo trong lúc ứng dụng khởi động. Nhờ vậy, bật lazy initialization có thể giảm thời gian khởi động ứng dụng. Trong một web application, bật lazy initialization sẽ khiến nhiều bean liên quan đến web không được khởi tạo cho đến khi nhận được một HTTP request.

Một nhược điểm của lazy initialization là nó có thể làm chậm việc phát hiện ra vấn đề của ứng dụng. Nếu một bean bị cấu hình sai được khởi tạo lazy, lỗi sẽ không còn xảy ra lúc khởi động nữa, và vấn đề chỉ lộ ra khi bean đó được khởi tạo. Bạn cũng cần cẩn thận để đảm bảo JVM có đủ bộ nhớ để chứa toàn bộ bean của ứng dụng, chứ không chỉ những bean được khởi tạo lúc khởi động. Vì những lý do này, lazy initialization không được bật mặc định, và bạn nên tinh chỉnh kích thước heap của JVM trước khi bật lazy initialization.

Có thể bật lazy initialization bằng code, dùng method `lazyInitialization` trên [`SpringApplicationBuilder`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/builder/SpringApplicationBuilder.html) hoặc method `setLazyInitialization` trên [`SpringApplication`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/SpringApplication.html). Ngoài ra, có thể bật nó bằng property `spring.main.lazy-initialization` như ví dụ sau:

**Properties**

```properties
spring.main.lazy-initialization=true
```

**YAML**

```yaml
spring:
  main:
    lazy-initialization: true
```

> **TIP:** Nếu bạn muốn tắt lazy initialization cho một số bean nhất định trong khi phần còn lại của ứng dụng vẫn dùng lazy initialization, bạn có thể đặt rõ thuộc tính lazy của chúng thành false bằng annotation `@Lazy(false)`.

## Tùy chỉnh banner (Customizing the Banner)

Banner được in ra lúc khởi động có thể thay đổi bằng cách thêm file `banner.txt` vào classpath, hoặc đặt property `spring.banner.location` trỏ tới vị trí của một file như vậy. Nếu file có encoding khác UTF-8, bạn có thể đặt `spring.banner.charset`.

Bên trong file `banner.txt`, bạn có thể dùng bất kỳ key nào có trong [`Environment`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/core/env/Environment.html), cũng như bất kỳ placeholder nào sau đây:

**Bảng 1. Các biến dùng trong banner**

| Biến | Mô tả |
|---|---|
| `${application.version}` | Số phiên bản của ứng dụng, như được khai báo trong `MANIFEST.MF`. Ví dụ, `Implementation-Version: 1.0` được in ra là `1.0`. |
| `${application.formatted-version}` | Số phiên bản của ứng dụng, như được khai báo trong `MANIFEST.MF`, và được định dạng để hiển thị (đặt trong ngoặc và có tiền tố `v`). Ví dụ `(v1.0)`. |
| `${spring-boot.version}` | Phiên bản Spring Boot bạn đang dùng. Ví dụ `4.2.0`. |
| `${spring-boot.formatted-version}` | Phiên bản Spring Boot bạn đang dùng, được định dạng để hiển thị (đặt trong ngoặc và có tiền tố `v`). Ví dụ `(v4.2.0)`. |
| `${Ansi.NAME}` (hoặc `${AnsiColor.NAME}`, `${AnsiBackground.NAME}`, `${AnsiStyle.NAME}`) | Trong đó `NAME` là tên của một ANSI escape code. Xem [`AnsiPropertySource`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/ansi/AnsiPropertySource.html) để biết chi tiết. |
| `${application.title}` | Tiêu đề ứng dụng của bạn, như được khai báo trong `MANIFEST.MF`. Ví dụ `Implementation-Title: MyApp` được in ra là `MyApp`. |

> **TIP:** Có thể dùng method `SpringApplication.setBanner(…)` nếu bạn muốn sinh banner bằng code. Hãy dùng interface [`Banner`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/Banner.html) và tự implement method `printBanner()`.

Bạn cũng có thể dùng property `spring.main.banner-mode` để quyết định banner sẽ được in ra [`System.out`](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/lang/System.html#out) (`console`), gửi tới logger đã cấu hình (`log`), hay không xuất ra gì cả (`off`).

Banner được in ra sẽ được đăng ký thành một singleton bean với tên sau: `springBootBanner`.

> **NOTE:** Các property `application.title`, `application.version` và `application.formatted-version` chỉ có sẵn nếu bạn dùng `java -jar` hoặc `java -cp` với các Spring Boot launcher. Các giá trị này sẽ không được resolve nếu bạn chạy một jar đã giải nén và khởi động bằng `java -cp <classpath> <mainclass>`, hoặc chạy ứng dụng dưới dạng native image.
>
> Để dùng các property `application.*`, hãy chạy ứng dụng dưới dạng jar đóng gói bằng `java -jar`, hoặc dưới dạng jar đã giải nén bằng `java org.springframework.boot.loader.launch.JarLauncher`. Cách này sẽ khởi tạo các banner property `application.*` trước khi build classpath và chạy ứng dụng của bạn.

## Tùy chỉnh SpringApplication (Customizing SpringApplication)

Nếu các giá trị mặc định của [`SpringApplication`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/SpringApplication.html) không hợp ý bạn, bạn có thể tự tạo một instance cục bộ và tùy chỉnh nó. Ví dụ, để tắt banner, bạn có thể viết:

**Java**

```java
import org.springframework.boot.Banner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class MyApplication {

	public static void main(String[] args) {
		SpringApplication application = new SpringApplication(MyApplication.class);
		application.setBannerMode(Banner.Mode.OFF);
		application.run(args);
	}

}
```

**Kotlin**

```kotlin
import org.springframework.boot.Banner
import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication

@SpringBootApplication
class MyApplication

fun main(args: Array<String>) {
	runApplication<MyApplication>(*args) {
		setBannerMode(Banner.Mode.OFF)
	}
}
```

> **NOTE:** Các tham số constructor truyền vào [`SpringApplication`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/SpringApplication.html) là các configuration source (nguồn cấu hình) cho Spring bean. Trong hầu hết trường hợp, đó là tham chiếu tới các class [`@Configuration`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/context/annotation/Configuration.html), nhưng cũng có thể là tham chiếu trực tiếp tới các class [`@Component`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/stereotype/Component.html).

Cũng có thể cấu hình [`SpringApplication`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/SpringApplication.html) bằng file `application.properties`. Xem [Externalized Configuration](https://docs.spring.io/spring-boot/reference/features/external-config.html) để biết chi tiết.

Để xem danh sách đầy đủ các tùy chọn cấu hình, hãy xem tài liệu API của [`SpringApplication`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/SpringApplication.html).

## Fluent Builder API

Nếu bạn cần xây dựng một hệ phân cấp [`ApplicationContext`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/context/ApplicationContext.html) (nhiều context có quan hệ cha/con), hoặc nếu bạn thích dùng kiểu fluent builder API, bạn có thể dùng [`SpringApplicationBuilder`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/builder/SpringApplicationBuilder.html).

[`SpringApplicationBuilder`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/builder/SpringApplicationBuilder.html) cho phép bạn nối chuỗi nhiều lời gọi method, và có các method `parent` và `child` để tạo hệ phân cấp, như ví dụ sau:

**Java**

```java
		new SpringApplicationBuilder().sources(Parent.class)
			.child(Application.class)
			.bannerMode(Banner.Mode.OFF)
			.run(args);
```

**Kotlin**

```kotlin
		SpringApplicationBuilder()
			.sources(Parent::class.java)
			.child(Application::class.java)
			.bannerMode(Banner.Mode.OFF)
			.run(*args)
```

> **NOTE:** Có một số hạn chế khi tạo hệ phân cấp [`ApplicationContext`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/context/ApplicationContext.html). Ví dụ, các Web component **bắt buộc** phải nằm trong context con, và cùng một [`Environment`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/core/env/Environment.html) được dùng cho cả context cha và con. Xem tài liệu API của [`SpringApplicationBuilder`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/builder/SpringApplicationBuilder.html) để biết đầy đủ chi tiết.

## Tính sẵn sàng của ứng dụng (Application Availability)

Khi được deploy trên các nền tảng, ứng dụng có thể cung cấp thông tin về tính sẵn sàng (availability) của mình cho nền tảng thông qua hạ tầng như [Kubernetes Probes](https://kubernetes.io/docs/tasks/configure-pod-container/configure-liveness-readiness-startup-probes/). Spring Boot hỗ trợ sẵn hai trạng thái availability thường dùng là "liveness" và "readiness". Nếu bạn dùng tính năng "actuator" của Spring Boot thì các trạng thái này được expose dưới dạng các health endpoint group.

Ngoài ra, bạn cũng có thể lấy các trạng thái availability bằng cách inject interface [`ApplicationAvailability`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/availability/ApplicationAvailability.html) vào bean của mình.

### Trạng thái Liveness (Liveness State)

Trạng thái "Liveness" của một ứng dụng cho biết trạng thái nội bộ của nó có cho phép nó hoạt động đúng hay không, hoặc có tự phục hồi được không nếu nó đang lỗi. Trạng thái "Liveness" bị hỏng nghĩa là ứng dụng đang ở trạng thái không thể tự phục hồi, và hạ tầng nên khởi động lại ứng dụng.

> **NOTE:** Nói chung, trạng thái "Liveness" không nên dựa vào các kiểm tra bên ngoài, chẳng hạn như [health check](https://docs.spring.io/spring-boot/reference/actuator/endpoints.html#actuator.endpoints.health). Nếu làm vậy, một hệ thống bên ngoài bị lỗi (database, Web API, cache bên ngoài) sẽ gây ra hàng loạt lần khởi động lại và lỗi dây chuyền trên toàn nền tảng.

Trạng thái nội bộ của các ứng dụng Spring Boot phần lớn được thể hiện bởi Spring [`ApplicationContext`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/context/ApplicationContext.html). Nếu application context đã khởi động thành công, Spring Boot cho rằng ứng dụng đang ở trạng thái hợp lệ. Một ứng dụng được coi là live ngay khi context đã được refresh, xem [Vòng đời ứng dụng Spring Boot và các Application Event liên quan](#các-sự-kiện-và-listener-của-ứng-dụng-application-events-and-listeners).

### Trạng thái Readiness (Readiness State)

Trạng thái "Readiness" của một ứng dụng cho biết ứng dụng đã sẵn sàng xử lý traffic hay chưa. Trạng thái "Readiness" thất bại báo cho nền tảng biết rằng tạm thời không nên điều hướng traffic tới ứng dụng. Điều này thường xảy ra trong lúc khởi động, khi các component [`CommandLineRunner`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/CommandLineRunner.html) và [`ApplicationRunner`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/ApplicationRunner.html) đang được xử lý, hoặc vào bất kỳ lúc nào nếu ứng dụng quyết định rằng nó đang quá bận để nhận thêm traffic.

Một ứng dụng được coi là ready ngay khi các application runner và command-line runner đã được gọi, xem [Vòng đời ứng dụng Spring Boot và các Application Event liên quan](#các-sự-kiện-và-listener-của-ứng-dụng-application-events-and-listeners).

> **TIP:** Các tác vụ cần chạy trong lúc khởi động nên được thực thi bởi các component [`CommandLineRunner`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/CommandLineRunner.html) và [`ApplicationRunner`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/ApplicationRunner.html), thay vì dùng các lifecycle callback của Spring component như [`@PostConstruct`](https://jakarta.ee/specifications/annotations/3.0/apidocs/jakarta.annotation/jakarta/annotation/PostConstruct.html).

### Quản lý trạng thái availability của ứng dụng (Managing the Application Availability State)

Các component của ứng dụng có thể lấy trạng thái availability hiện tại bất kỳ lúc nào, bằng cách inject interface [`ApplicationAvailability`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/availability/ApplicationAvailability.html) và gọi các method của nó. Thường gặp hơn là ứng dụng muốn lắng nghe các cập nhật trạng thái, hoặc cập nhật trạng thái của chính ứng dụng.

Ví dụ, ta có thể xuất trạng thái "Readiness" của ứng dụng ra một file để một Kubernetes "exec Probe" có thể đọc file này:

**Java**

```java
import org.springframework.boot.availability.AvailabilityChangeEvent;
import org.springframework.boot.availability.ReadinessState;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
public class MyReadinessStateExporter {

	@EventListener
	public void onStateChange(AvailabilityChangeEvent<ReadinessState> event) {
		switch (event.getState()) {
			case ACCEPTING_TRAFFIC -> {
				// create file /tmp/healthy
			}
			case REFUSING_TRAFFIC -> {
				// remove file /tmp/healthy
			}
		}
	}

}
```

**Kotlin**

```kotlin
import org.springframework.boot.availability.AvailabilityChangeEvent
import org.springframework.boot.availability.ReadinessState
import org.springframework.context.event.EventListener
import org.springframework.stereotype.Component

@Component
class MyReadinessStateExporter {

	@EventListener
	fun onStateChange(event: AvailabilityChangeEvent<ReadinessState>) {
		when (event.state) {
			ReadinessState.ACCEPTING_TRAFFIC -> {
				// create file /tmp/healthy
			}
			ReadinessState.REFUSING_TRAFFIC -> {
				// remove file /tmp/healthy
			}
		}
	}

}
```

*(Ghi chú người dịch: `// create file /tmp/healthy` = "tạo file /tmp/healthy"; `// remove file /tmp/healthy` = "xóa file /tmp/healthy".)*

Ta cũng có thể cập nhật trạng thái của ứng dụng khi ứng dụng bị hỏng và không thể phục hồi:

**Java**

```java
import org.springframework.boot.availability.AvailabilityChangeEvent;
import org.springframework.boot.availability.LivenessState;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

@Component
public class MyLocalCacheVerifier {

	private final ApplicationEventPublisher eventPublisher;

	public MyLocalCacheVerifier(ApplicationEventPublisher eventPublisher) {
		this.eventPublisher = eventPublisher;
	}

	public void checkLocalCache() {
		try {
			// ...
		}
		catch (CacheCompletelyBrokenException ex) {
			AvailabilityChangeEvent.publish(this.eventPublisher, ex, LivenessState.BROKEN);
		}
	}

}
```

**Kotlin**

```kotlin
import org.springframework.boot.availability.AvailabilityChangeEvent
import org.springframework.boot.availability.LivenessState
import org.springframework.context.ApplicationEventPublisher
import org.springframework.stereotype.Component

@Component
class MyLocalCacheVerifier(private val eventPublisher: ApplicationEventPublisher) {

	fun checkLocalCache() {
		try {
			// ...
		} catch (ex: CacheCompletelyBrokenException) {
			AvailabilityChangeEvent.publish(eventPublisher, ex, LivenessState.BROKEN)
		}
	}

}
```

Spring Boot cung cấp [các Kubernetes HTTP probe cho "Liveness" và "Readiness" thông qua Actuator Health Endpoint](https://docs.spring.io/spring-boot/reference/actuator/endpoints.html#actuator.endpoints.kubernetes-probes). Bạn có thể xem thêm hướng dẫn về [việc deploy ứng dụng Spring Boot lên Kubernetes trong phần riêng](https://docs.spring.io/spring-boot/how-to/deployment/cloud.html#howto.deployment.cloud.kubernetes).

## Các sự kiện và listener của ứng dụng (Application Events and Listeners)

Ngoài các event thông thường của Spring Framework, chẳng hạn như [`ContextRefreshedEvent`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/context/event/ContextRefreshedEvent.html), một [`SpringApplication`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/SpringApplication.html) còn gửi thêm một số application event khác.

> **NOTE:** Một số event thực ra được kích hoạt trước khi [`ApplicationContext`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/context/ApplicationContext.html) được tạo, vì vậy bạn không thể đăng ký listener cho các event đó dưới dạng một [`@Bean`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/context/annotation/Bean.html). Bạn có thể đăng ký chúng bằng method `SpringApplication.addListeners(…)` hoặc method `SpringApplicationBuilder.listeners(…)`.
>
> Nếu bạn muốn các listener đó được đăng ký tự động, bất kể ứng dụng được tạo theo cách nào, bạn có thể thêm file `META-INF/spring.factories` vào project và tham chiếu tới (các) listener của bạn bằng key [`ApplicationListener`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/context/ApplicationListener.html), như ví dụ sau:
>
> ```
> org.springframework.context.ApplicationListener=com.example.project.MyListener
> ```

Các application event được gửi theo thứ tự sau, trong khi ứng dụng chạy:

1. Một [`ApplicationStartingEvent`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/context/event/ApplicationStartingEvent.html) được gửi khi bắt đầu chạy, trước mọi xử lý khác, ngoại trừ việc đăng ký listener và initializer.
2. Một [`ApplicationEnvironmentPreparedEvent`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/context/event/ApplicationEnvironmentPreparedEvent.html) được gửi khi đã biết [`Environment`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/core/env/Environment.html) sẽ được dùng trong context, nhưng trước khi context được tạo.
3. Một [`ApplicationContextInitializedEvent`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/context/event/ApplicationContextInitializedEvent.html) được gửi khi [`ApplicationContext`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/context/ApplicationContext.html) đã được chuẩn bị và các ApplicationContextInitializer đã được gọi, nhưng trước khi bất kỳ bean definition nào được load.
4. Một [`ApplicationPreparedEvent`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/context/event/ApplicationPreparedEvent.html) được gửi ngay trước khi bắt đầu refresh, nhưng sau khi các bean definition đã được load.
5. Một [`ApplicationStartedEvent`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/context/event/ApplicationStartedEvent.html) được gửi sau khi context đã được refresh, nhưng trước khi bất kỳ application runner và command-line runner nào được gọi.
6. Một [`AvailabilityChangeEvent`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/availability/AvailabilityChangeEvent.html) được gửi ngay sau đó với [`LivenessState.CORRECT`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/availability/LivenessState.html#CORRECT) để cho biết ứng dụng được coi là đang live.
7. Một [`ApplicationReadyEvent`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/context/event/ApplicationReadyEvent.html) được gửi sau khi mọi [application runner và command-line runner](#sử-dụng-applicationrunner-hoặc-commandlinerunner-using-the-applicationrunner-or-commandlinerunner) đã được gọi.
8. Một [`AvailabilityChangeEvent`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/availability/AvailabilityChangeEvent.html) được gửi ngay sau đó với [`ReadinessState.ACCEPTING_TRAFFIC`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/availability/ReadinessState.html#ACCEPTING_TRAFFIC) để cho biết ứng dụng đã sẵn sàng phục vụ request.
9. Một [`ApplicationFailedEvent`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/context/event/ApplicationFailedEvent.html) được gửi nếu có exception lúc khởi động.

Danh sách trên chỉ bao gồm các `SpringApplicationEvent` gắn với một [`SpringApplication`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/SpringApplication.html). Ngoài chúng, các event sau cũng được publish sau [`ApplicationPreparedEvent`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/context/event/ApplicationPreparedEvent.html) và trước [`ApplicationStartedEvent`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/context/event/ApplicationStartedEvent.html):

- Một [`WebServerInitializedEvent`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/web/server/context/WebServerInitializedEvent.html) được gửi sau khi [`WebServer`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/web/server/WebServer.html) đã sẵn sàng. [`ServletWebServerInitializedEvent`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/web/server/servlet/context/ServletWebServerInitializedEvent.html) và [`ReactiveWebServerInitializedEvent`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/web/server/reactive/context/ReactiveWebServerInitializedEvent.html) lần lượt là biến thể cho servlet và reactive.
- Một [`ContextRefreshedEvent`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/context/event/ContextRefreshedEvent.html) được gửi khi một [`ApplicationContext`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/context/ApplicationContext.html) được refresh.

> **TIP:** Thường thì bạn không cần dùng đến application event, nhưng biết là chúng tồn tại cũng có ích. Bên trong, Spring Boot dùng event để xử lý nhiều loại tác vụ khác nhau.

> **NOTE:** Event listener không nên chạy các tác vụ có thể tốn nhiều thời gian, vì mặc định chúng chạy trên cùng một thread. Hãy cân nhắc dùng [application runner và command-line runner](#sử-dụng-applicationrunner-hoặc-commandlinerunner-using-the-applicationrunner-or-commandlinerunner) thay thế.

Application event được gửi bằng cơ chế publish event của Spring Framework. Một phần của cơ chế này đảm bảo rằng một event được publish tới các listener trong context con cũng sẽ được publish tới các listener trong mọi context tổ tiên. Do đó, nếu ứng dụng của bạn dùng một hệ phân cấp các instance [`SpringApplication`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/SpringApplication.html), một listener có thể nhận được nhiều instance của cùng một loại application event.

Để listener phân biệt được event dành cho context của nó với event dành cho một context con cháu, nó nên yêu cầu inject application context của mình, rồi so sánh context được inject với context của event. Context có thể được inject bằng cách implement [`ApplicationContextAware`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/context/ApplicationContextAware.html), hoặc nếu listener là một bean thì dùng [`@Autowired`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/beans/factory/annotation/Autowired.html).

## Môi trường web (Web Environment)

Một [`SpringApplication`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/SpringApplication.html) sẽ cố gắng thay bạn tạo đúng loại [`ApplicationContext`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/context/ApplicationContext.html). Thuật toán dùng để xác định một [`WebApplicationType`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/WebApplicationType.html) như sau:

- Nếu có Spring MVC, một [`AnnotationConfigServletWebServerApplicationContext`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/web/server/servlet/context/AnnotationConfigServletWebServerApplicationContext.html) sẽ được dùng
- Nếu không có Spring MVC nhưng có Spring WebFlux, một [`AnnotationConfigReactiveWebServerApplicationContext`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/web/server/reactive/context/AnnotationConfigReactiveWebServerApplicationContext.html) sẽ được dùng
- Ngược lại, [`AnnotationConfigApplicationContext`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/context/annotation/AnnotationConfigApplicationContext.html) sẽ được dùng

Điều này có nghĩa là nếu bạn dùng Spring MVC và [`WebClient`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/web/reactive/function/client/WebClient.html) mới của Spring WebFlux trong cùng một ứng dụng, Spring MVC sẽ được dùng mặc định. Bạn có thể dễ dàng thay đổi điều đó bằng cách gọi `setWebApplicationType(WebApplicationType)`.

Cũng có thể kiểm soát hoàn toàn loại [`ApplicationContext`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/context/ApplicationContext.html) được dùng bằng cách gọi `setApplicationContextFactory(…)`.

> **TIP:** Thường nên gọi `setWebApplicationType(WebApplicationType.NONE)` khi dùng [`SpringApplication`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/SpringApplication.html) bên trong một JUnit test.

## Truy cập tham số của ứng dụng (Accessing Application Arguments)

Nếu bạn cần truy cập các tham số (argument) đã được truyền vào `SpringApplication.run(…)`, bạn có thể inject một bean [`ApplicationArguments`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/ApplicationArguments.html). Interface [`ApplicationArguments`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/ApplicationArguments.html) cho phép truy cập cả mảng tham số thô `String[]` lẫn các tham số đã được parse thành `option` và `non-option`, như ví dụ sau:

**Java**

```java
import java.util.List;

import org.springframework.boot.ApplicationArguments;
import org.springframework.stereotype.Component;

@Component
public class MyBean {

	public MyBean(ApplicationArguments args) {
		boolean debug = args.containsOption("debug");
		List<String> files = args.getNonOptionArgs();
		if (debug) {
			System.out.println(files);
		}
		// if run with "--debug logfile.txt" prints ["logfile.txt"]
	}

}
```

**Kotlin**

```kotlin
import org.springframework.boot.ApplicationArguments
import org.springframework.stereotype.Component

@Component
class MyBean(args: ApplicationArguments) {

	init {
		val debug = args.containsOption("debug")
		val files = args.nonOptionArgs
		if (debug) {
			println(files)
		}
		// if run with "--debug logfile.txt" prints ["logfile.txt"]
	}

}
```

*(Ghi chú người dịch: comment `// if run with ...` nghĩa là "nếu chạy với `--debug logfile.txt` thì in ra `["logfile.txt"]`". Ở đây `--debug` là option, còn `logfile.txt` là non-option.)*

> **TIP:** Spring Boot cũng đăng ký một [`CommandLinePropertySource`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/core/env/CommandLinePropertySource.html) với Spring [`Environment`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/core/env/Environment.html). Nhờ vậy bạn cũng có thể inject từng tham số riêng lẻ của ứng dụng bằng annotation [`@Value`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/beans/factory/annotation/Value.html).

## Sử dụng ApplicationRunner hoặc CommandLineRunner (Using the ApplicationRunner or CommandLineRunner)

Nếu bạn cần chạy một đoạn code cụ thể sau khi [`SpringApplication`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/SpringApplication.html) đã khởi động, bạn có thể implement interface [`ApplicationRunner`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/ApplicationRunner.html) hoặc [`CommandLineRunner`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/CommandLineRunner.html). Cả hai interface hoạt động giống nhau và chỉ có một method `run`, được gọi ngay trước khi `SpringApplication.run(…)` hoàn tất.

> **NOTE:** Contract này rất phù hợp cho các tác vụ cần chạy sau khi ứng dụng khởi động nhưng trước khi nó bắt đầu nhận traffic.

Interface [`CommandLineRunner`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/CommandLineRunner.html) cho phép truy cập tham số ứng dụng dưới dạng mảng string, còn [`ApplicationRunner`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/ApplicationRunner.html) dùng interface [`ApplicationArguments`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/ApplicationArguments.html) đã nói ở trên. Ví dụ sau cho thấy một [`CommandLineRunner`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/CommandLineRunner.html) với method `run`:

**Java**

```java
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class MyCommandLineRunner implements CommandLineRunner {

	@Override
	public void run(String... args) {
		// Do something...
	}

}
```

**Kotlin**

```kotlin
import org.springframework.boot.CommandLineRunner
import org.springframework.stereotype.Component

@Component
class MyCommandLineRunner : CommandLineRunner {

	override fun run(vararg args: String) {
		// Do something...
	}

}
```

Nếu có nhiều bean [`CommandLineRunner`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/CommandLineRunner.html) hoặc [`ApplicationRunner`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/ApplicationRunner.html) được định nghĩa và phải được gọi theo một thứ tự cụ thể, bạn có thể implement thêm interface [`Ordered`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/core/Ordered.html) hoặc dùng annotation [`Order`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/core/annotation/Order.html).

## Thoát ứng dụng (Application Exit)

Mỗi [`SpringApplication`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/SpringApplication.html) đăng ký một shutdown hook với JVM để đảm bảo [`ApplicationContext`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/context/ApplicationContext.html) được đóng một cách an toàn (gracefully) khi thoát. Có thể dùng mọi lifecycle callback chuẩn của Spring (chẳng hạn interface [`DisposableBean`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/beans/factory/DisposableBean.html) hoặc annotation [`@PreDestroy`](https://jakarta.ee/specifications/annotations/3.0/apidocs/jakarta.annotation/jakarta/annotation/PreDestroy.html)).

Ngoài ra, các bean có thể implement interface [`ExitCodeGenerator`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/ExitCodeGenerator.html) nếu muốn trả về một exit code cụ thể khi `SpringApplication.exit()` được gọi. Exit code này sau đó có thể được truyền vào `System.exit()` để trả về dưới dạng status code, như ví dụ sau:

**Java**

```java
import org.springframework.boot.ExitCodeGenerator;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class MyApplication {

	@Bean
	public ExitCodeGenerator exitCodeGenerator() {
		return () -> 42;
	}

	public static void main(String[] args) {
		System.exit(SpringApplication.exit(SpringApplication.run(MyApplication.class, args)));
	}

}
```

**Kotlin**

```kotlin
import org.springframework.boot.ExitCodeGenerator
import org.springframework.boot.SpringApplication
import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication
import org.springframework.context.annotation.Bean

import kotlin.system.exitProcess

@SpringBootApplication
class MyApplication {

	@Bean
	fun exitCodeGenerator() = ExitCodeGenerator { 42 }

}

fun main(args: Array<String>) {
	exitProcess(SpringApplication.exit(
		runApplication<MyApplication>(*args)))
}
```

Ngoài ra, interface [`ExitCodeGenerator`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/ExitCodeGenerator.html) cũng có thể được implement bởi các exception. Khi gặp một exception như vậy, Spring Boot sẽ trả về exit code do method `getExitCode()` đã implement cung cấp.

Nếu có nhiều hơn một [`ExitCodeGenerator`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/ExitCodeGenerator.html), exit code khác 0 đầu tiên được sinh ra sẽ được dùng. Để kiểm soát thứ tự gọi các generator, hãy implement thêm interface [`Ordered`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/core/Ordered.html) hoặc dùng annotation [`Order`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/core/annotation/Order.html).

## Tính năng quản trị (Admin Features)

Có thể bật các tính năng liên quan đến quản trị (admin) cho ứng dụng bằng cách chỉ định property `spring.application.admin.enabled`. Việc này sẽ expose [`SpringApplicationAdminMXBean`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/admin/SpringApplicationAdminMXBean.html) trên [`MBeanServer`](https://docs.oracle.com/en/java/javase/17/docs/api/java.management/javax/management/MBeanServer.html) của nền tảng. Bạn có thể dùng tính năng này để quản trị ứng dụng Spring Boot từ xa. Tính năng này cũng có thể hữu ích cho bất kỳ implementation service wrapper nào.

> **TIP:** Nếu bạn muốn biết ứng dụng đang chạy trên HTTP port nào, hãy lấy property có key là `local.server.port`.

## Theo dõi quá trình khởi động ứng dụng (Application Startup tracking)

Trong quá trình khởi động ứng dụng, [`SpringApplication`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/SpringApplication.html) và [`ApplicationContext`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/context/ApplicationContext.html) thực hiện nhiều tác vụ liên quan đến vòng đời ứng dụng, vòng đời của bean, hay thậm chí xử lý các application event. Với [`ApplicationStartup`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/core/metrics/ApplicationStartup.html), Spring Framework [cho phép bạn theo dõi trình tự khởi động ứng dụng bằng các object `StartupStep`](https://docs.spring.io/spring-framework/reference/7.1/core/beans/context-introduction.html#context-functionality-startup) ([`StartupStep`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/core/metrics/StartupStep.html)). Dữ liệu này có thể được thu thập cho mục đích profiling, hoặc chỉ để hiểu rõ hơn quá trình khởi động của ứng dụng.

Bạn có thể chọn một implementation của [`ApplicationStartup`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/core/metrics/ApplicationStartup.html) khi thiết lập instance [`SpringApplication`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/SpringApplication.html). Ví dụ, để dùng [`BufferingApplicationStartup`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/context/metrics/buffering/BufferingApplicationStartup.html), bạn có thể viết:

**Java**

```java
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.metrics.buffering.BufferingApplicationStartup;

@SpringBootApplication
public class MyApplication {

	public static void main(String[] args) {
		SpringApplication application = new SpringApplication(MyApplication.class);
		application.setApplicationStartup(new BufferingApplicationStartup(2048));
		application.run(args);
	}

}
```

**Kotlin**

```kotlin
import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.context.metrics.buffering.BufferingApplicationStartup
import org.springframework.boot.runApplication

@SpringBootApplication
class MyApplication

fun main(args: Array<String>) {
	runApplication<MyApplication>(*args) {
		applicationStartup = BufferingApplicationStartup(2048)
	}
}
```

Implementation đầu tiên có sẵn, [`FlightRecorderApplicationStartup`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/core/metrics/jfr/FlightRecorderApplicationStartup.html), được cung cấp bởi Spring Framework. Nó thêm các startup event đặc thù của Spring vào một phiên Java Flight Recorder, và được dùng để profiling ứng dụng cũng như đối chiếu vòng đời Spring context với các event của JVM (như cấp phát bộ nhớ, GC, class loading…). Sau khi cấu hình xong, bạn có thể ghi dữ liệu bằng cách chạy ứng dụng với Flight Recorder được bật:

```shell
$ java -XX:StartFlightRecording:filename=recording.jfr,duration=10s -jar demo.jar
```

Spring Boot đi kèm biến thể [`BufferingApplicationStartup`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/context/metrics/buffering/BufferingApplicationStartup.html); implementation này dùng để buffer (đệm) các startup step rồi đẩy chúng sang một hệ thống metrics bên ngoài. Ứng dụng có thể yêu cầu bean kiểu [`BufferingApplicationStartup`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/context/metrics/buffering/BufferingApplicationStartup.html) trong bất kỳ component nào.

Spring Boot cũng có thể được cấu hình để expose một [endpoint `startup`](https://docs.spring.io/spring-boot/api/rest/actuator/startup.html) cung cấp thông tin này dưới dạng một tài liệu JSON.

## Virtual thread (Virtual threads)

Virtual thread yêu cầu Java 21 trở lên. Để có trải nghiệm tốt nhất, rất nên dùng Java 24 trở lên. Để bật virtual thread, hãy đặt property `spring.threads.virtual.enabled` thành `true`.

Trước khi bật tùy chọn này cho ứng dụng, bạn nên cân nhắc [đọc tài liệu chính thức của Java về virtual thread](https://docs.oracle.com/en/java/javase/24/core/virtual-threads.html). Trong một số trường hợp, ứng dụng có thể bị giảm throughput vì "Pinned Virtual Threads" (virtual thread bị ghim); trang đó cũng giải thích cách phát hiện những trường hợp này bằng JDK Flight Recorder hoặc CLI `jcmd`.

> **NOTE:** Nếu virtual thread được bật, các property cấu hình thread pool sẽ không còn tác dụng nữa. Đó là vì virtual thread được lập lịch trên một platform thread pool dùng chung cho toàn JVM, chứ không phải trên các thread pool riêng.

> **WARNING:** Một tác dụng phụ của virtual thread là chúng là daemon thread. JVM sẽ thoát nếu tất cả các thread của nó đều là daemon thread. Hành vi này có thể gây vấn đề khi, chẳng hạn, bạn dựa vào các bean [`@Scheduled`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/scheduling/annotation/Scheduled.html) để giữ cho ứng dụng tiếp tục chạy. Nếu bạn dùng virtual thread, thread của scheduler là một virtual thread, do đó là một daemon thread và sẽ không giữ JVM chạy. Điều này không chỉ ảnh hưởng tới scheduling mà cũng có thể xảy ra với các công nghệ khác. Để giữ JVM chạy trong mọi trường hợp, nên đặt property `spring.main.keep-alive` thành `true`. Việc này đảm bảo JVM được giữ chạy, kể cả khi tất cả các thread đều là virtual thread.
