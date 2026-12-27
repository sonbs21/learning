# Tổ chức code (Structuring Your Code)

> Nguồn: <https://docs.spring.io/spring-boot/reference/using/structuring-your-code.html>

Spring Boot không yêu cầu bất kỳ cách bố trí code (code layout) cụ thể nào để hoạt động. Tuy nhiên, có một số best practice (thực hành tốt) sẽ giúp ích.

Nếu bạn muốn áp đặt một cấu trúc dựa trên domain (miền nghiệp vụ), hãy xem qua [Spring Modulith](https://spring.io/projects/spring-modulith#overview).

## Sử dụng package "mặc định" (Using the "default" Package)

Khi một class không có khai báo `package`, nó được coi là nằm trong "default package" (package mặc định). Việc dùng "default package" nói chung không được khuyến khích và nên tránh. Nó có thể gây ra những vấn đề đặc biệt cho các ứng dụng Spring Boot dùng các annotation [`@ComponentScan`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/context/annotation/ComponentScan.html), [`@ConfigurationPropertiesScan`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/context/properties/ConfigurationPropertiesScan.html), [`@EntityScan`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/persistence/autoconfigure/EntityScan.html) hoặc [`@SpringBootApplication`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/autoconfigure/SpringBootApplication.html), vì khi đó mọi class trong mọi file jar đều bị đọc (quét).

> Chúng tôi khuyên bạn nên tuân theo quy ước đặt tên package được Java khuyến nghị, tức là dùng tên miền đảo ngược (reversed domain name), ví dụ `com.example.project`.

## Đặt vị trí class ứng dụng chính (Locating the Main Application Class)

Chúng tôi thường khuyến nghị bạn đặt class ứng dụng chính (main application class) trong một root package (package gốc) nằm phía trên các class khác. [Annotation `@SpringBootApplication`](https://docs.spring.io/spring-boot/reference/using/using-the-springbootapplication-annotation.html) thường được đặt trên class chính của bạn, và nó ngầm định nghĩa một "search package" (package gốc để tìm kiếm) cho một số thành phần nhất định. Ví dụ, nếu bạn đang viết một ứng dụng JPA, package của class được đánh dấu [`@SpringBootApplication`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/autoconfigure/SpringBootApplication.html) sẽ được dùng để tìm các [`@Entity`](https://jakarta.ee/specifications/persistence/3.2/apidocs/jakarta.persistence/jakarta/persistence/Entity.html). Dùng một root package cũng giúp component scan chỉ áp dụng trong phạm vi project của bạn.

> Nếu bạn không muốn dùng [`@SpringBootApplication`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/autoconfigure/SpringBootApplication.html), hai annotation [`@EnableAutoConfiguration`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/autoconfigure/EnableAutoConfiguration.html) và [`@ComponentScan`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/context/annotation/ComponentScan.html) mà nó import vào chính là thứ định nghĩa hành vi đó, nên bạn cũng có thể dùng chúng thay thế.

Ví dụ sau cho thấy một bố cục điển hình:

```
com
 +- example
     +- myapplication
         +- MyApplication.java
         |
         +- customer
         |   +- Customer.java
         |   +- CustomerController.java
         |   +- CustomerService.java
         |   +- CustomerRepository.java
         |
         +- order
             +- Order.java
             +- OrderController.java
             +- OrderService.java
             +- OrderRepository.java
```

File `MyApplication.java` sẽ khai báo method `main`, cùng với annotation [`@SpringBootApplication`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/autoconfigure/SpringBootApplication.html) cơ bản, như sau:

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
