# Sử dụng annotation @SpringBootApplication (Using the @SpringBootApplication Annotation)

> Nguồn: <https://docs.spring.io/spring-boot/reference/using/using-the-springbootapplication-annotation.html>

Nhiều lập trình viên Spring Boot muốn ứng dụng của họ dùng auto-configuration, component scan và có thể định nghĩa thêm cấu hình ngay trên "application class" (class ứng dụng) của mình. Chỉ một annotation [`@SpringBootApplication`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/autoconfigure/SpringBootApplication.html) là có thể bật cả ba tính năng đó, cụ thể là:

- [`@EnableAutoConfiguration`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/autoconfigure/EnableAutoConfiguration.html): bật [cơ chế auto-configuration của Spring Boot](https://docs.spring.io/spring-boot/reference/using/auto-configuration.html)
- [`@ComponentScan`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/context/annotation/ComponentScan.html): bật việc quét [`@Component`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/stereotype/Component.html) trên package chứa ứng dụng (xem [các best practice](https://docs.spring.io/spring-boot/reference/using/structuring-your-code.html))
- [`@SpringBootConfiguration`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/SpringBootConfiguration.html): cho phép đăng ký thêm bean vào context hoặc import thêm các class cấu hình. Đây là một lựa chọn thay thế cho [`@Configuration`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/context/annotation/Configuration.html) chuẩn của Spring, giúp hỗ trợ việc [phát hiện cấu hình (configuration detection)](https://docs.spring.io/spring-boot/reference/testing/spring-boot-applications.html#testing.spring-boot-applications.detecting-configuration) trong các integration test của bạn.

**Java**

```java
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

// Same as @SpringBootConfiguration @EnableAutoConfiguration @ComponentScan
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

// Same as @SpringBootConfiguration @EnableAutoConfiguration @ComponentScan
@SpringBootApplication
class MyApplication

fun main(args: Array<String>) {
	runApplication<MyApplication>(*args)
}
```

*(Ghi chú người dịch: comment `// Same as ...` nghĩa là "Tương đương với dùng cả `@SpringBootConfiguration`, `@EnableAutoConfiguration` và `@ComponentScan`".)*

> [`@SpringBootApplication`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/autoconfigure/SpringBootApplication.html) cũng cung cấp các alias (thuộc tính bí danh) để tùy chỉnh các thuộc tính của [`@EnableAutoConfiguration`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/autoconfigure/EnableAutoConfiguration.html) và [`@ComponentScan`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/context/annotation/ComponentScan.html).

Không tính năng nào trong số này là bắt buộc, và bạn có thể chọn thay annotation duy nhất này bằng bất kỳ tính năng nào mà nó bật. Ví dụ, bạn có thể không muốn dùng component scan hay configuration properties scan trong ứng dụng của mình:

**Java**

```java
import org.springframework.boot.SpringApplication;
import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.context.annotation.Import;

@SpringBootConfiguration(proxyBeanMethods = false)
@EnableAutoConfiguration
@Import({ SomeConfiguration.class, AnotherConfiguration.class })
public class MyApplication {

	public static void main(String[] args) {
		SpringApplication.run(MyApplication.class, args);
	}

}
```

**Kotlin**

```kotlin
import org.springframework.boot.SpringBootConfiguration
import org.springframework.boot.autoconfigure.EnableAutoConfiguration
import org.springframework.boot.docs.using.structuringyourcode.locatingthemainclass.MyApplication
import org.springframework.boot.runApplication
import org.springframework.context.annotation.Import

@SpringBootConfiguration(proxyBeanMethods = false)
@EnableAutoConfiguration
@Import(SomeConfiguration::class, AnotherConfiguration::class)
class MyApplication

fun main(args: Array<String>) {
	runApplication<MyApplication>(*args)
}
```

Trong ví dụ này, `MyApplication` giống hệt mọi ứng dụng Spring Boot khác, ngoại trừ việc các class có annotation [`@Component`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/stereotype/Component.html) và các class có annotation [`@ConfigurationProperties`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/context/properties/ConfigurationProperties.html) sẽ không được tự động phát hiện, còn các bean do người dùng định nghĩa được import một cách tường minh (xem [`@Import`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/context/annotation/Import.html)).
