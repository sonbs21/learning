# Khái niệm cơ bản: `@Bean` và `@Configuration` (Basic Concepts: `@Bean` and `@Configuration`)

> Nguồn: [Basic Concepts: `@Bean` and `@Configuration`](https://docs.spring.io/spring-framework/reference/core/beans/java/basic-concepts.html) (Spring Framework 7.1.0)

Các thành phần trung tâm trong hỗ trợ cấu hình Java của Spring là các class gắn `@Configuration` và các method gắn `@Bean`.

Annotation `@Bean` được dùng để chỉ ra rằng một method khởi tạo, cấu hình và khởi động (initialize) một object mới để Spring IoC container quản lý. Với những ai quen cấu hình XML `<beans/>` của Spring, annotation `@Bean` đóng vai trò giống phần tử `<bean/>`. Bạn có thể dùng các method gắn `@Bean` với bất kỳ `@Component` nào của Spring. Tuy nhiên, chúng thường được dùng nhất với các bean `@Configuration`.

Gắn `@Configuration` lên một class cho biết mục đích chính của nó là làm nguồn bean definition. Hơn nữa, các class `@Configuration` cho phép định nghĩa dependency giữa các bean bằng cách gọi các method `@Bean` khác trong cùng class. Class `@Configuration` đơn giản nhất có thể trông như sau:

**Java**

```java
@Configuration
public class AppConfig {

	@Bean
	public MyServiceImpl myService() {
		return new MyServiceImpl();
	}
}
```

**Kotlin**

```kotlin
@Configuration
class AppConfig {

	@Bean
	fun myService(): MyServiceImpl {
		return MyServiceImpl()
	}
}
```

Class `AppConfig` trên tương đương với đoạn XML `<beans/>` của Spring sau:

```xml
<beans>
	<bean id="myService" class="com.acme.services.MyServiceImpl"/>
</beans>
```

> **Class `@Configuration` có hay không có lời gọi cục bộ giữa các method `@Bean`? (@Configuration classes with or without local calls between @Bean methods?)**
>
> Trong các tình huống thông thường, method `@Bean` nên được khai báo trong class `@Configuration`, đảm bảo việc xử lý configuration class đầy đủ được áp dụng và do đó các tham chiếu chéo giữa method được chuyển hướng tới cơ chế quản lý vòng đời của container. Điều này ngăn cùng một method `@Bean` vô tình bị gọi qua lời gọi method Java thông thường, giúp giảm các bug tinh vi khó truy vết.
>
> Khi method `@Bean` được khai báo trong các class không gắn `@Configuration`, hoặc khi khai báo `@Configuration(proxyBeanMethods=false)`, chúng được gọi là xử lý ở chế độ "lite". Trong những tình huống đó, method `@Bean` thực chất là một cơ chế factory method đa dụng, không có xử lý đặc biệt lúc runtime (tức là không sinh CGLIB subclass cho nó). Một lời gọi Java tùy ý tới method như vậy sẽ không bị container chặn và do đó hoạt động như lời gọi method thông thường, tạo instance mới mỗi lần thay vì dùng lại instance singleton (hoặc có scope) đã có cho bean đó.
>
> Hệ quả là, method `@Bean` trên các class không có proxy lúc runtime hoàn toàn không nhằm khai báo dependency giữa các bean. Thay vào đó, chúng được kỳ vọng thao tác trên các field của component chứa chúng và, tùy chọn, trên các tham số mà factory method có thể khai báo để nhận các collaborator được autowire. Vì vậy, method `@Bean` như vậy không bao giờ cần gọi các method `@Bean` khác; mọi lời gọi như vậy đều có thể được thể hiện thông qua tham số của factory method. Tác dụng phụ tích cực ở đây là không phải áp dụng CGLIB subclassing lúc runtime, giảm chi phí và dung lượng bộ nhớ.

Các annotation `@Bean` và `@Configuration` được bàn sâu trong các phần tiếp theo. Tuy nhiên, trước hết chúng ta xem các cách khác nhau để tạo Spring container bằng cấu hình dựa trên Java.
